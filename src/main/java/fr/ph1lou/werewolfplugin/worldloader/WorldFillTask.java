package fr.ph1lou.werewolfplugin.worldloader;

import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import io.papermc.lib.PaperLib;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.World;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;


public class WorldFillTask implements Runnable {
    private static final Runtime rt = Runtime.getRuntime();
    private static final Method ASYNC_CHUNK = findAsyncChunkMethod();
    private World world;
    private final FillRate fillRate;
    private final boolean forceLoad;
    private final CoordXZ lastChunk = new CoordXZ(0, 0);
    // general task-related reference data
    private Server server;
    private final BorderData border;
    private final WorldFileData worldData;
    private boolean readyToGo = false;
    private boolean paused = false;
    private boolean pausedForMemory = false;
    private int taskID = -1;
    // values for the spiral pattern check which fills out the map to the border
    private int x = 0;
    private int z = 0;
    private boolean isZLeg = false;
    private boolean isNeg = false;
    private int length = -1;
    private int current = 0;
    private boolean insideBorder = true;
    // for reporting progress back to user occasionally
    private long lastReport = System.currentTimeMillis();
    private long lastAutosave = System.currentTimeMillis();
    private int reportTarget = 0;
    private int reportTotal = 0;
    private int reportNum = 0;
    // A map that holds to-be-loaded chunks, and their coordinates
    private Map<CompletableFuture<Void>, CoordXZ> pendingChunks;

    // and a set of "Chunk a needed for Chunk b" dependencies, which
    // unfortunately can't be a Map as a chunk might be needed for
    // several others.
    private Set<UnloadDependency> preventUnload;
    private boolean ended = false;
    // pour donner la durée de la génération à la fin
    private final long startTime = System.currentTimeMillis();
    private long lastRun = 0;
    private long longestPause = 0;
    private int requestedChunks = 0;

    public WorldFillTask(World world,
                         int chunksPerRun,
                         boolean forceLoad,
                         int radius) {
        this.server = Bukkit.getServer();
        this.fillRate = new FillRate(chunksPerRun);
        this.forceLoad = forceLoad;

        this.world = world;

        // La partie se joue autour du point d'apparition, placé dans la forêt trouvée, et non autour de 0, 0.
        Location center = world.getSpawnLocation();
        this.border = new BorderData(center.getBlockX(), center.getBlockZ(), radius, radius, true, false);


        // load up a new WorldFileData for the world in question, used to scan region files for which chunks are already fully generated and such
        worldData = WorldFileData.create(world);
        if (worldData == null) {
            this.stop();
            return;
        }

        pendingChunks = new HashMap<>();
        preventUnload = new HashSet<>();

        // these are only stored for saving task to config
        int fillDistance = 208;
        this.border.setRadiusX(border.getRadiusX() + fillDistance);
        this.border.setRadiusZ(border.getRadiusZ() + fillDistance);
        this.x = CoordXZ.blockToChunk((int) border.getX());
        this.z = CoordXZ.blockToChunk((int) border.getZ());
        this.lastChunk.x = this.x;
        this.lastChunk.z = this.z;

        int chunkWidthX = (int) Math.ceil((double) ((border.getRadiusX() + 16) * 2) / 16);
        int chunkWidthZ = (int) Math.ceil((double) ((border.getRadiusZ() + 16) * 2) / 16);
        int biggerWidth = Math.max(chunkWidthX, chunkWidthZ); //We need to calculate the reportTarget with the bigger width, since the spiral will only stop if it has a size of biggerWidth x biggerWidth
        this.reportTarget = (biggerWidth * biggerWidth) + biggerWidth + 1;

        //This would be another way to calculate reportTarget, it assumes that we don't need time to check if the chunk is outside and then skip it (it calculates the area of the rectangle/ellipse)
        //this.reportTarget = (this.border.getShape()) ? ((int) Math.ceil(chunkWidthX * chunkWidthZ / 4 * Math.PI + 2 * chunkWidthX)) : (chunkWidthX * chunkWidthZ);
        //                                                                       Area of the ellipse                 just to be safe      area of the rectangle

        this.readyToGo = true;
    }

    public void setTaskID(int id) {
        if (id == -1) this.stop();
        this.taskID = id;
    }

    @Override
    public void run() {
        if (pausedForMemory) {    // if available memory gets too low, we automatically pause, so handle that
            if (AvailableMemoryTooLow())
                return;

            pausedForMemory = false;
            readyToGo = true;
            sendMessage("Available memory is sufficient, automatically continuing.");
        }

        if (server == null || !readyToGo || paused)
            return;

        // this is set so it only does one iteration at a time, no matter how frequently the timer fires
        readyToGo = false;
        // and this is tracked to keep one iteration from dragging on too long and possibly choking the system if the user specified a really high frequency
        long loopStartTime = System.currentTimeMillis();
        long millisSinceLastRun = lastRun == 0 ? 0 : loopStartTime - lastRun;
        lastRun = loopStartTime;
        longestPause = Math.max(longestPause, millisSinceLastRun);

        // Process async results from last time. We don't make a difference
        // whether they were really async, or sync.

        // First, Check which chunk generations have been finished.
        // Mark those chunks as existing and unloadable, and remove
        // them from the pending set.
        int chunksProcessedLastTick = 0;
        Map<CompletableFuture<Void>, CoordXZ> newPendingChunks = new HashMap<>();
        Set<CoordXZ> chunksToUnload = new HashSet<>();
        for (CompletableFuture<Void> cf : pendingChunks.keySet()) {
            if (cf.isDone()) {
                ++chunksProcessedLastTick;
                // If cf.get() returned the chunk reliably, pendingChunks could
                // be a set and we wouldn't have to map CFs to coords ...
                CoordXZ xz = pendingChunks.get(cf);
                worldData.chunkExistsNow(xz.x, xz.z);
                chunksToUnload.add(xz);
            } else
                newPendingChunks.put(cf, pendingChunks.get(cf));
        }
        pendingChunks = newPendingChunks;

        // Next, check which chunks had been loaded because a to-be-generated
        // chunk needed them, and don't have to remain in memory any more.
        Set<UnloadDependency> newPreventUnload = new HashSet<>();
        for (UnloadDependency dependency : preventUnload) {
            if (worldData.doesChunkExist(dependency.forX, dependency.forZ))
                chunksToUnload.add(new CoordXZ(dependency.neededX, dependency.neededZ));
            else
                newPreventUnload.add(dependency);
        }
        preventUnload = newPreventUnload;

        // Unload all chunks that aren't needed anymore. NB a chunk could have
        // been needed for two different others, or been generated and needed
        // for one other chunk, so it might be in the unload set wrongly.
        // The ChunkUnloadListener checks this anyway, but it doesn't hurt to
        // save a few µs by not even requesting the unload.

        for (CoordXZ unload : chunksToUnload) {
            if (!chunkOnUnloadPreventionList(unload.x, unload.z)) {
                VersionUtils.getVersionUtils().setChunkForceLoaded(world, unload.x, unload.z, false);
                world.unloadChunk(unload.x, unload.z);
                //world.unloadChunkRequest(unload.x, unload.z);
            }
        }

        // Put some damper on chunksPerRun. We don't want the queue to be too
        // full; only fill it to a bit more than what we can
        // process per tick. This ensures the background task can run at
        // full speed and we recover from a temporary drop in generation rate,
        // but doesn't push user-induced chunk generations behind a very
        // long queue of fill-generations.

        int chunksToProcess = fillRate.chunksToRequest(chunksProcessedLastTick, pendingChunks.size(), millisSinceLastRun);

        for (int loop = 0; loop < chunksToProcess; loop++) {
            // in case the task has been paused while we're repeating...
            if (paused || pausedForMemory)
                return;

            long now = System.currentTimeMillis();

            // every 5 seconds or so, give basic progress report to let user know how it's going
            if (now > lastReport + 5000)
                reportProgress();

            // if this iteration has been running for 45ms (almost 1 tick) or more, stop to take a breather
            if (now > loopStartTime + 45) {
                readyToGo = true;
                return;
            }

            // if we've made it at least partly outside the border, skip past any such chunks
            while (!border.insideBorder(CoordXZ.chunkToBlock(x) + 8, CoordXZ.chunkToBlock(z) + 8)) {
                if (!moveToNext())
                    return;
            }
            insideBorder = true;

            if (!forceLoad) {
                // skip past any chunks which are confirmed as fully generated using our super-special isChunkFullyGenerated routine
                int rLoop = 0;
                while (worldData.isChunkFullyGenerated(x, z)) {
                    rLoop++;
                    insideBorder = true;
                    if (!moveToNext())
                        return;

                    if (rLoop > 255) {    // only skim through max 256 chunks (~8 region files) at a time here, to allow process to take a break if needed
                        readyToGo = true;
                        return;
                    }
                }
            }

            pendingChunks.put(loadChunk(world, x, z, true), new CoordXZ(x, z));
            requestedChunks++;

            // There need to be enough nearby chunks loaded to make the server populate a chunk with trees, snow, etc.
            // So, we keep the last few chunks loaded, and need to also temporarily load an extra inside chunk (neighbor closest to center of map)
            int popX = !isZLeg ? x : (x + (isNeg ? -1 : 1));
            int popZ = isZLeg ? z : (z + (!isNeg ? -1 : 1));

            pendingChunks.put(loadChunk(world, popX, popZ, false), new CoordXZ(popX, popZ));
            preventUnload.add(new UnloadDependency(popX, popZ, x, z));

            // make sure the previous chunk in our spiral is loaded as well (might have already existed and been skipped over)
            pendingChunks.put(loadChunk(world, lastChunk.x, lastChunk.z, false), new CoordXZ(lastChunk.x, lastChunk.z)); // <-- new CoordXZ as lastChunk isn't immutable
            preventUnload.add(new UnloadDependency(lastChunk.x, lastChunk.z, x, z));

            // move on to next chunk
            if (!moveToNext())
                return;
        }
        // ready for the next iteration to run
        readyToGo = true;
    }

    // step through chunks in spiral pattern from center; returns false if we're done, otherwise returns true
    public boolean moveToNext() {
        if (paused || pausedForMemory)
            return false;

        reportNum++;

        // make sure of the direction we're moving (X or Z? negative or positive?)
        if (current < length)
            current++;
        else {    // one leg/side of the spiral down...
            current = 0;
            isZLeg ^= true;
            if (isZLeg) {    // every second leg (between X and Z legs, negative or positive), length increases
                isNeg ^= true;
                length++;
            }
        }

        // keep track of the last chunk we were at
        lastChunk.x = x;
        lastChunk.z = z;

        // move one chunk further in the appropriate direction
        if (isZLeg)
            z += (isNeg) ? -1 : 1;
        else
            x += (isNeg) ? -1 : 1;

        // if we've been around one full loop (4 legs)...
        if (isZLeg && isNeg && current == 0) {    // see if we've been outside the border for the whole loop
            if (!insideBorder) {    // and finish if so
                finish();
                return false;
            }    // otherwise, reset the "inside border" flag
            else
                insideBorder = false;
        }
        return true;

        /* reference diagram used, should move in this pattern:
         *  8 [>][>][>][>][>] etc.
         * [^][6][>][>][>][>][>][6]
         * [^][^][4][>][>][>][4][v]
         * [^][^][^][2][>][2][v][v]
         * [^][^][^][^][0][v][v][v]
         * [^][^][^][1][1][v][v][v]
         * [^][^][3][<][<][3][v][v]
         * [^][5][<][<][<][<][5][v]
         * [7][<][<][<][<][<][<][7]
         */
    }

    // for successful completion
    public void finish() {
        this.paused = true;
        reportProgress();
        world.save();
        this.ended = true;
        sendMessage("task successfully completed for world \"" + refWorld() + "\"! " + requestedChunks + " chunks in "
                + (System.currentTimeMillis() - startTime) / 1000 + " s, longest pause between two runs: " + longestPause + " ms");
        this.stop();
    }

    // for cancelling prematurely
    public void cancel() {
        this.stop();
    }

    // we're done, whether finished or cancelled
    private void stop() {
        if (server == null)
            return;

        readyToGo = false;
        if (taskID != -1) {
            server.getScheduler().cancelTask(taskID);
        }
        server = null;
        // Chunks encore en attente : les libérer dès qu'ils sont prêts, sinon ils restent chargés jusqu'à l'arrêt du serveur.
        if (pendingChunks != null) {
            World filledWorld = world;
            pendingChunks.forEach((future, chunk) -> future.thenRun(() ->
                    VersionUtils.getVersionUtils().setChunkForceLoaded(filledWorld, chunk.x, chunk.z, false)));
            pendingChunks.clear();
        }
        // go ahead and unload any chunks we still have loaded
        // Set preventUnload to empty first so the ChunkUnloadEvent Listener
        // doesn't get in our way
        if (preventUnload != null) {
            Set<UnloadDependency> tempPreventUnload = preventUnload;
            preventUnload = null;
            for (UnloadDependency entry : tempPreventUnload) {
                VersionUtils.getVersionUtils().setChunkForceLoaded(world, entry.neededX, entry.neededZ, false);
                world.unloadChunkRequest(entry.neededX, entry.neededZ);
            }
        }
        world = null;
    }

    public boolean chunkOnUnloadPreventionList(int x, int z) {
        if (preventUnload != null) {
            for (UnloadDependency entry : preventUnload) {
                if (entry.neededX == x && entry.neededZ == z)
                    return true;
            }
        }
        return false;
    }

    public World getWorld() {
        return world;
    }

    // let the user know how things are coming along
    private void reportProgress() {
        lastReport = System.currentTimeMillis();
        double perc = getPercentageCompleted();
        if (perc > 100) perc = 100;
        sendMessage(reportNum + " more chunks processed (" + (reportTotal + reportNum) + " total, ~" + new DecimalFormat("0.0").format(perc) + "%" + ")");
        reportTotal += reportNum;
        reportNum = 0;

        // go ahead and save world to disk every 30 seconds or so by default, just in case; can take a couple of seconds or more, so we don't want to run it too often
        if (lastAutosave + (30 * 1000) < lastReport) {
            lastAutosave = lastReport;
            sendMessage("Saving the world to disk, just to be on the safe side.");
            world.save();
        }
    }

    // send a message to the server console/log and possibly to an in-game player
    private void sendMessage(String text) {
        // Due to chunk generation eating up memory and Java being too slow about GC, we need to track memory availability
        int availMem = AvailableMemory();

        GameServer.getLogger().info("[Fill] " + text + " (free mem: " + availMem + " MB)");

        if (availMem < 200) {    // running low on memory, auto-pause
            pausedForMemory = true;
            text = "Available memory is very low, task is pausing. A cleanup will be attempted now, and the task will automatically continue if/when sufficient memory is freed up.\n Alternatively, if you restart the server, this task will automatically continue once the server is back up.";
            GameServer.getLogger().info("[Fill] " + text);
            // prod Java with a request to go ahead and do GC to clean unloaded chunks from memory; this seems to work wonders almost immediately
            // yes, explicit calls to System.gc() are normally bad, but in this case it otherwise can take a long long long time for Java to recover memory
            System.gc();
        }
    }

    public String refWorld() {
        return world.getName();
    }

    /**
     * Get the percentage completed for the fill task.
     *
     * @return Percentage
     */
    public double getPercentageCompleted() {
        if (this.ended) {
            return 100;
        }
        return ((double) (reportTotal + reportNum) / (double) reportTarget) * 100;
    }

    /**
     * Chargement asynchrone de Paper (1.13+), null sur Spigot. PaperLib ne sait pas lire la version « 26.1.2 » et
     * chargerait alors les chunks sur le fil du serveur : on cherche donc la méthode elle-même.
     */
    private static Method findAsyncChunkMethod() {
        try {
            Method method = World.class.getMethod("getChunkAtAsync", int.class, int.class, boolean.class);
            return CompletableFuture.class.isAssignableFrom(method.getReturnType()) ? method : null;
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static CompletableFuture<Chunk> getChunk(World world, int x, int z, boolean gen) {
        if (ASYNC_CHUNK != null) {
            try {
                return (CompletableFuture<Chunk>) ASYNC_CHUNK.invoke(world, x, z, gen);
            } catch (IllegalAccessException | InvocationTargetException e) {
                // PaperLib prend le relais
            }
        }
        return PaperLib.getChunkAtAsync(world, x, z, gen);
    }

    private CompletableFuture<Void> loadChunk(World world, int x, int z, boolean gen) {
        return getChunk(world, x, z, gen).thenAccept((Chunk chunk) ->
        {
            if (chunk != null) {
                // toggle "force loaded" flag on for chunk to prevent it from being unloaded while we need it
                VersionUtils.getVersionUtils().setChunkForceLoaded(world, x, z, true);
            }
        });
    }

    public int AvailableMemory() {
        return (int) ((rt.maxMemory() - rt.totalMemory() + rt.freeMemory()) / 1048576);  // 1024*1024 = 1048576 (bytes in 1 MB)
    }

    public boolean AvailableMemoryTooLow() {
        int fillMemoryTolerance = 500;
        return AvailableMemory() < fillMemoryTolerance;
    }

    private static class UnloadDependency {
        final int neededX;
        final int neededZ;
        final int forX;
        final int forZ;

        UnloadDependency(int neededX, int neededZ, int forX, int forZ) {
            this.neededX = neededX;
            this.neededZ = neededZ;
            this.forX = forX;
            this.forZ = forZ;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof UnloadDependency))
                return false;

            return this.neededX == ((UnloadDependency) other).neededX
                    && this.neededZ == ((UnloadDependency) other).neededZ
                    && this.forX == ((UnloadDependency) other).forX
                    && this.forZ == ((UnloadDependency) other).forZ;
        }

        @Override
        public int hashCode() {
            int hash = 7;
            hash = 79 * hash + this.neededX;
            hash = 79 * hash + this.neededZ;
            hash = 79 * hash + this.forX;
            hash = 79 * hash + this.forZ;
            return hash;
        }
    }
}