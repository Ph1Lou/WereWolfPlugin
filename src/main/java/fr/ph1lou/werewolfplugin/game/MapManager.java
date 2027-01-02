package fr.ph1lou.werewolfplugin.game;

import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfapi.game.IMapManager;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.worldloader.ForestTerrain;
import fr.ph1lou.werewolfplugin.worldloader.WorldFillTask;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.logging.Level;


public class MapManager implements IMapManager {

    public static final String NO_FALL = "no_fall";
    private final WereWolfAPI game;
    private World world;
    private WorldFillTask wft = null;

    public MapManager(WereWolfAPI game) {
        this.game = game;
        Main main = JavaPlugin.getPlugin(Main.class);
        File mapFolder = new File(main.getDataFolder() +
                File.separator + "maps");
        if (!mapFolder.exists()) {
            if (!mapFolder.mkdirs()) {
                Bukkit.getLogger().warning("[WereWolfPlugin] Folder Map Creation Failed");
            }
        }
    }

    public void init() {
        setLobbyWorld();
        createMap(true);
    }

    @Override
    public void generateMap(int mapRadius) {

        int chunksPerRun = 80;
        if (this.wft == null) {
            this.wft = new WorldFillTask(
                    world,
                    chunksPerRun,
                    false,
                    mapRadius);

            this.wft.setTaskID(BukkitUtils.scheduleSyncRepeatingTask(game, this.wft, 1, 1));
        }
    }


    @Override
    public void createMap() {
        createMap(true);
    }


    public void createMap(boolean roofed) {
        Bukkit.broadcastMessage(game.translate(Prefix.RED, "werewolf.commands.admin.preview.create"));
        WorldCreator wc = new WorldCreator("werewolf_map");
        wc.environment(World.Environment.NORMAL);
        wc.type(WorldType.NORMAL);
        long start = System.currentTimeMillis();
        this.world = ForestTerrain.createWorld(wc);
        Bukkit.getLogger().info("[WereWolfPlugin] World created in " + (System.currentTimeMillis() - start) + " ms");
        setWorld(roofed);
    }

    @Override
    public void loadMap() {
        loadMap(null);
    }

    @Override
    public void loadMap(@Nullable File map) {

        File werewolfWorld = this.world.getWorldFolder();

        deleteMap();
        if (map != null && map.exists()) {
            try {
                FileUtils.copyDirectory(map, werewolfWorld);
                createMap(false);
            } catch (IOException e) {
                Bukkit.getLogger().log(Level.WARNING, "[WereWolfPlugin] Failed to copy map " + map.getName(), e);
                this.createMap();
            }
        } else {
            this.createMap();
        }

    }

    @Override
    public void deleteMap() {

        if (world == null) {
            return;
        }

        if (wft != null) {
            wft.cancel();
            wft = null;
        }

        World lobby = Bukkit.getWorlds().get(0);

        new ArrayList<>(Bukkit.getOnlinePlayers())
                .stream()
                .filter(player -> player.getWorld().equals(world))
                .forEach(player -> player.teleport(lobby.getSpawnLocation()));

        // Sur les anciennes versions, la cible de la boussole retient le monde supprimé tant que le joueur reste connecté.
        Bukkit.getOnlinePlayers().forEach(player -> player.setCompassTarget(lobby.getSpawnLocation()));

        try {
            if (!Bukkit.unloadWorld(world, false)) {
                Bukkit.getLogger().warning("[WereWolfPlugin] Failed to unload world " + world.getName());
                return;
            }
            File worldFolder = world.getWorldFolder();
            this.world = null;
            FileUtils.deleteDirectory(worldFolder);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Quand la carte est gardée pour la partie suivante : rend les chunks que cette génération retenait.
     */
    void stopGeneration() {
        if (wft != null) {
            wft.cancel();
            wft = null;
        }
    }

    private void generatePlatform(World world, int x, int z) {

        world.setSpawnLocation(x, 151, z);

        for (int i = -16; i <= 16; i++) {

            for (int j = -16; j <= 16; j++) {
                Location location1 = new Location(world, i + x, 150, j + z);
                Location location2 = new Location(world, i + x, 154, j + z);

                location1.getBlock().setType(Material.BARRIER, false);
                location2.getBlock().setType(Material.BARRIER, false);
            }
            for (int j = 151; j < 154; j++) {

                Location location1 = new Location(world, i + x, j, z - 16);
                Location location2 = new Location(world, i + x, j, z + 16);
                Location location3 = new Location(world, x - 16, j, i + z);
                Location location4 = new Location(world, x + 16, j, i + z);

                location1.getBlock().setType(Material.BARRIER, false);
                location2.getBlock().setType(Material.BARRIER, false);
                location3.getBlock().setType(Material.BARRIER, false);
                location4.getBlock().setType(Material.BARRIER, false);
            }
        }
        if (world.equals(this.world)) {
            generateMap(game.getConfig().getBorderMax() / 2);
        }
    }

    @Override
    public void changeBorder(int mapRadius) {

        if (!game.isState(StateGame.LOBBY)) {
            return;
        }

        if (wft != null) {
            wft.cancel();
            wft = null;
            generateMap(mapRadius);
        }
    }

    @Override
    public void transportation(IPlayerWW playerWW, double d) {

        Player player = Bukkit.getPlayer(playerWW.getUUID());

        if (player != null) {
            player.setFoodLevel(20);
            player.setSaturation(20);
            player.setGameMode(GameMode.SURVIVAL);
        }

        WorldBorder wb = world.getWorldBorder();

        double radius = wb.getSize() / 3;

        if (radius <= 50) {
            playerWW.teleport(this.world.getSpawnLocation().add(new Vector(0, -3, 0)));
        } else {
            int x = (int) (Math.round(radius * Math.cos(d) + world.getSpawnLocation().getX()));
            int z = (int) (Math.round(radius * Math.sin(d) + world.getSpawnLocation().getZ()));
            playerWW.teleport(new Location(world, x, world.getHighestBlockYAt(x, z) + 100, z));
        }
        playerWW.addPotionModifier(PotionModifier.add(UniversalPotionEffectType.WITHER, 400, 0, NO_FALL));
    }

    @Override
    public World getWorld() {
        return this.world;
    }

    public void setWorld(boolean roofed) {

        world.setAutoSave(false);
        world.setWeatherDuration(0);
        world.setThundering(false);
        world.setTime(0);
        world.setPVP(false);
        VersionUtils.getVersionUtils().setGameRuleValue(world, "doFireTick", false);
        VersionUtils.getVersionUtils().setGameRuleValue(world, "reducedDebugInfo", true);
        VersionUtils.getVersionUtils().setGameRuleValue(world, "naturalRegeneration", false);
        VersionUtils.getVersionUtils().setGameRuleValue(world, "keepInventory", true);
        VersionUtils.getVersionUtils().setGameRuleValue(world, "announceAdvancements", false);
        world.save();

        world.getWorldBorder().reset();

        if (roofed) {
            VersionUtils.getVersionUtils().findBiome(world)
                    .thenAccept(location -> BukkitUtils.scheduleSyncDelayedTask(game, () -> {
                        // La recherche peut finir après l'arrêt de la partie : ne pas relancer une génération pour elle.
                        if (!game.isState(StateGame.END)) {
                            this.generatePlatform(world, location.getBlockX(), location.getBlockZ());
                        }
                    }));
        } else {
            this.generatePlatform(world, world.getSpawnLocation().getBlockX(), world.getSpawnLocation().getBlockZ());
        }
    }

    @Override
    public double getPercentageGenerated() {
        if (wft == null) return 0;

        return wft.getPercentageCompleted();
    }

    public void setLobbyWorld() {

        Main main = JavaPlugin.getPlugin(Main.class);

        World world = Bukkit.getWorlds().get(0);
        world.setWeatherDuration(0);
        world.setThundering(false);
        VersionUtils.getVersionUtils().setGameRuleValue(world, "doFireTick", false);
        VersionUtils.getVersionUtils().setGameRuleValue(world, "reducedDebugInfo", true);
        VersionUtils.getVersionUtils().setGameRuleValue(world, "naturalRegeneration", false);
        VersionUtils.getVersionUtils().setGameRuleValue(world, "keepInventory", true);
        VersionUtils.getVersionUtils().setGameRuleValue(world, "announceAdvancements", false);
        int x = world.getSpawnLocation().getBlockX();
        int z = world.getSpawnLocation().getBlockZ();
        world.getWorldBorder().reset();

        if (main.getConfig().getBoolean("default_lobby")) {
            this.generatePlatform(world, x, z);
        }
    }
}
