package fr.ph1lou.werewolfplugin.random_events;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.RandomEvent;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.buildings.IVoteOffice;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.events.buildings.UrnVote3StartEvent;
import fr.ph1lou.werewolfapi.events.random_events.CampfireEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.EventUtils;
import fr.ph1lou.werewolfapi.utils.HandUtils;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import fr.ph1lou.werewolfplugin.buildings.BuildingsManager;
import fr.ph1lou.werewolfplugin.buildings.VoteOffice;
import fr.ph1lou.werewolfplugin.game.GameManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Spec « Feu de Camp » : au dernier vote, les votes ont lieu dans des urnes disposées autour
 * d'un feu de camp, qui apparaît dans un rayon de 50 blocs autour de 0 0, et non dans les
 * bureaux de vote habituels.
 */
@RandomEvent(key = Campfire.KEY, loreKey = "werewolf.random_events.campfire.description")
public class Campfire extends ListenerWerewolf {

    public static final String KEY = "werewolf.random_events.campfire.name";
    private static final int RADIUS = 50;
    private static final int URN_DISTANCE = 3;

    private final List<Location> protectedBlocks = new ArrayList<>();
    private final List<Location> oldUrns = new ArrayList<>();
    private boolean triggered = false;

    public Campfire(WereWolfAPI game) {
        super(game);
    }

    /**
     * Priorité LOWEST : on remplace les bureaux avant que la session 3 ne démarre (UrnVote).
     */
    @GameEventHandler(priority = HandlerPriority.LOWEST)
    public void onLastVote(UrnVote3StartEvent event) {

        WereWolfAPI game = this.getGame();

        if (this.triggered) return;
        if (!game.getConfig().isConfigActive(ConfigBase.URN_VOTE)) return;
        if (!game.getConfig().isConfigActive(ConfigBase.BUILDINGS)) return;
        if (!(game instanceof GameManager)) return;

        World world = game.getMapManager().getWorld();
        if (world == null) return;

        this.triggered = true;
        if (!EventUtils.callCancellable(new CampfireEvent())) return;

        double angle = game.getRandom().nextDouble() * 2 * Math.PI;
        double distance = Math.sqrt(game.getRandom().nextDouble()) * RADIUS;
        int x = (int) Math.round(Math.cos(angle) * distance);
        int z = (int) Math.round(Math.sin(angle) * distance);

        Location fire = this.placeOnGround(world, x, z, UniversalMaterial.CAMPFIRE.getType());
        if (UniversalMaterial.CAMPFIRE.getType() == Material.NETHERRACK) {
            // Avant la 1.14 : pas de bloc feu de camp, un feu sur de la netherrack le remplace.
            fire.clone().add(0, 1, 0).getBlock().setType(Material.FIRE, false);
        }
        Location chest = this.placeOnGround(world, x + 2, z + 2, Material.CHEST);

        int capacity = game.getAlivePlayersWW().size() + 1;
        List<IVoteOffice> offices = new ArrayList<>();
        int[][] offsets = {{URN_DISTANCE, 0}, {-URN_DISTANCE, 0}, {0, URN_DISTANCE}, {0, -URN_DISTANCE}};
        for (int[] offset : offsets) {
            Location urn = this.placeOnGround(world, x + offset[0], z + offset[1], Material.JUKEBOX);
            offices.add(new VoteOffice(world, urn.getBlockX(), urn.getBlockY(), urn.getBlockZ(),
                    fire, urn, chest, capacity));
        }

        BuildingsManager buildingsManager = ((GameManager) game).getBuildingsManager();
        List<IVoteOffice> voteOffices = buildingsManager.getVoteOffices();
        voteOffices.stream()
                .map(IVoteOffice::getUrnLocation)
                .filter(java.util.Objects::nonNull)
                .forEach(this.oldUrns::add);
        voteOffices.clear();
        voteOffices.addAll(offices);

        GameServer.broadcast(game.translate(Prefix.ORANGE, "werewolf.random_events.campfire.message",
                Formatter.format("&x&", fire.getBlockX()),
                Formatter.format("&z&", fire.getBlockZ())));
    }

    @GameEventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (contains(this.protectedBlocks, event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    @GameEventHandler
    public void onOldUrn(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Block block = event.getClickedBlock();
        if (block == null || block.getType() != Material.JUKEBOX) return;
        if (!contains(this.oldUrns, block.getLocation())) return;
        event.setCancelled(true);
        if (HandUtils.isOffHand(event)) return; // un seul message par clic
        event.getPlayer().sendMessage(this.getGame().translate(Prefix.RED,
                "werewolf.random_events.campfire.old_urn"));
    }

    private static boolean contains(List<Location> locations, Location location) {
        for (Location block : locations) {
            if (block.getWorld() == location.getWorld()
                && block.getBlockX() == location.getBlockX()
                && block.getBlockY() == location.getBlockY()
                && block.getBlockZ() == location.getBlockZ()) {
                return true;
            }
        }
        return false;
    }

    private Location placeOnGround(World world, int x, int z, Material material) {
        int y = VersionUtils.getVersionUtils().getFirstFreeY(world, x, z);
        Block block = world.getBlockAt(x, y, z);
        block.setType(material, false);
        Location location = block.getLocation();
        this.protectedBlocks.add(location);
        return location;
    }
}
