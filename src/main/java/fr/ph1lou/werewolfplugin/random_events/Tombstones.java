package fr.ph1lou.werewolfplugin.random_events;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.RandomEvent;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.Sound;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.enums.UpdateCompositionReason;
import fr.ph1lou.werewolfapi.events.game.game_cycle.UpdateCompositionEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.AnnouncementDeathEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.FinalDeathEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfplugin.game.GameManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Spec « Pierres tombales » : toutes les morts sont cachées. Le mort laisse une pierre tombale
 * portant son nom (sauf si l'Honneur brouille son nom). Un joueur qui s'en approche apprend
 * combien de joueurs sont déjà passés devant sans l'annoncer ; un clic sur la pierre envoie
 * le message de mort.
 */
@RandomEvent(key = Tombstones.KEY, loreKey = "werewolf.random_events.tombstones.description")
public class Tombstones extends ListenerWerewolf {

    public static final String KEY = "werewolf.random_events.tombstones.name";
    private static final double NEAR_DISTANCE = 5;
    private static final int MAX_CLIMB = 6;

    private final Map<UUID, Tombstone> tombstones = new HashMap<>();

    public Tombstones(WereWolfAPI game) {
        super(game);
    }

    /**
     * Passe après les autres listeners (Honneur, Not All..., etc.) : on capture le message
     * exactement tel qu'il aurait été envoyé à chaque joueur, puis on le retient.
     */
    @GameEventHandler(priority = HandlerPriority.HIGHEST, ignoreCancelled = true)
    public void onAnnouncement(AnnouncementDeathEvent event) {

        IPlayerWW dead = event.getPlayerWW();
        if (dead.getDeathLocation() == null || dead.getDeathLocation().getWorld() == null) {
            return;
        }

        WereWolfAPI game = this.getGame();
        Tombstone tombstone = this.tombstones.computeIfAbsent(dead.getUUID(), uuid -> new Tombstone(dead));

        if (tombstone.isPlaced()) {
            return;
        }

        String format = event.getFormat();
        List<Formatter> formatters = new ArrayList<>(event.getFormatters());
        formatters.add(Formatter.player(event.getPlayerName()));
        formatters.add(Formatter.role(game.translate(event.getRole())));
        IPlayerWW target = event.getTargetPlayer();

        if (!event.getPlayerName().equals(dead.getName())) {
            tombstone.scrambled = true;
        }

        tombstone.messages.put(target, () -> {
            target.sendMessageWithKey("werewolf.utils.bar");
            target.sendMessageWithKey(Prefix.RED, format, formatters.toArray(new Formatter[0]));
            target.sendMessageWithKey("werewolf.utils.bar");
            target.sendSound(Sound.AMBIENCE_THUNDER);
        });

        event.setCancelled(true);
    }

    /**
     * La composition ne doit pas trahir une mort encore cachée : on retient la mise à jour
     * et on la rejoue à l'annonce.
     */
    @GameEventHandler(priority = HandlerPriority.HIGHEST, ignoreCancelled = true)
    public void onComposition(UpdateCompositionEvent event) {

        if (event.getReason() != UpdateCompositionReason.DEATH) return;
        if (event.getPlayerWW() == null) return;

        Tombstone tombstone = this.tombstones.get(event.getPlayerWW().getUUID());
        if (tombstone == null || tombstone.isPlaced() || tombstone.messages.isEmpty()) return;

        tombstone.compositionKey = event.getKey();
        event.setCancelled(true);
    }

    @GameEventHandler(priority = HandlerPriority.MONITOR)
    public void onFinalDeath(FinalDeathEvent event) {

        Tombstone tombstone = this.tombstones.get(event.getPlayerWW().getUUID());

        if (tombstone == null || tombstone.isPlaced()) {
            return;
        }

        if (tombstone.messages.isEmpty()) {
            this.tombstones.remove(event.getPlayerWW().getUUID());
            return;
        }

        this.place(tombstone);
    }

    @GameEventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {

        Location to = event.getTo();
        if (to == null) return;
        if (event.getFrom().getBlockX() == to.getBlockX()
            && event.getFrom().getBlockY() == to.getBlockY()
            && event.getFrom().getBlockZ() == to.getBlockZ()) {
            return;
        }

        WereWolfAPI game = this.getGame();
        if (!game.isState(StateGame.GAME)) return;

        IPlayerWW playerWW = game.getPlayerWW(event.getPlayer().getUniqueId()).orElse(null);
        if (playerWW == null || !playerWW.isState(StatePlayer.ALIVE)) return;

        for (Tombstone tombstone : this.tombstones.values()) {
            if (!tombstone.isPlaced()) continue;
            if (tombstone.block.getWorld() != to.getWorld()) continue;
            if (tombstone.block.distance(to) > NEAR_DISTANCE) continue;
            if (!tombstone.passers.add(playerWW.getUUID())) continue;

            playerWW.sendMessageWithKey(Prefix.ORANGE, "werewolf.random_events.tombstones.near",
                    Formatter.number(tombstone.passers.size() - 1));
        }
    }

    @GameEventHandler
    public void onInteract(PlayerInteractEvent event) {

        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Block block = event.getClickedBlock();
        if (block == null) return;

        Tombstone tombstone = this.getTombstone(block.getLocation());
        if (tombstone == null) return;

        event.setCancelled(true);

        WereWolfAPI game = this.getGame();
        IPlayerWW playerWW = game.getPlayerWW(event.getPlayer().getUniqueId()).orElse(null);
        if (playerWW == null || !playerWW.isState(StatePlayer.ALIVE)) return;

        this.reveal(tombstone);
    }

    @GameEventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (this.getTombstone(event.getBlock().getLocation()) != null) {
            event.setCancelled(true);
        }
    }

    private void place(Tombstone tombstone) {

        Location death = tombstone.dead.getDeathLocation();
        World world = death.getWorld();
        if (world == null) return;

        Block block = death.getBlock();
        for (int i = 0; i < MAX_CLIMB && !UniversalMaterial.isAir(block.getType()); i++) {
            block = block.getRelative(0, 1, 0);
        }
        block.setType(UniversalMaterial.MOSSY_STONE_BRICK_WALL.getType(), false);
        tombstone.block = block.getLocation();

        String name = tombstone.scrambled
                ? this.getGame().translate("werewolf.random_events.tombstones.unknown")
                : tombstone.dead.getName();

        ArmorStand stand = world.spawn(tombstone.block.clone().add(0.5, 0.1, 0.5), ArmorStand.class);
        stand.setVisible(false);
        stand.setGravity(false);
        stand.setMarker(true);
        if (BukkitUtils.loadServerVersion() >= 9) { // absent en 1.8, où un marqueur n'a de toute façon pas de hitbox
            stand.setInvulnerable(true);
        }
        stand.setCustomName(this.getGame().translate("werewolf.random_events.tombstones.label",
                Formatter.player(name)));
        stand.setCustomNameVisible(true);
        tombstone.stand = stand;
    }

    private void reveal(Tombstone tombstone) {

        this.tombstones.remove(tombstone.dead.getUUID());

        WereWolfAPI game = this.getGame();
        tombstone.messages.values().forEach(Runnable::run);

        if (game instanceof GameManager) {
            ((GameManager) game).setPlayerSize(game.getPlayersCount() - 1);
        }

        if (tombstone.compositionKey != null) {
            UpdateCompositionEvent compositionEvent = new UpdateCompositionEvent(tombstone.dead,
                    tombstone.compositionKey, UpdateCompositionReason.DEATH, -1);
            GameEvents.call(compositionEvent);
            if (!compositionEvent.isCancelled()) {
                game.getConfig().removeOneRole(tombstone.compositionKey);
            }
        }

        if (tombstone.block != null) {
            tombstone.block.getBlock().setType(Material.AIR, false);
        }
        if (tombstone.stand != null) {
            tombstone.stand.remove();
        }
    }

    @Nullable
    private Tombstone getTombstone(Location location) {
        for (Tombstone tombstone : this.tombstones.values()) {
            Location block = tombstone.block;
            if (block == null || block.getWorld() != location.getWorld()) continue;
            if (block.getBlockX() == location.getBlockX()
                && block.getBlockY() == location.getBlockY()
                && block.getBlockZ() == location.getBlockZ()) {
                return tombstone;
            }
        }
        return null;
    }

    private static final class Tombstone {

        private final IPlayerWW dead;
        private final Map<IPlayerWW, Runnable> messages = new LinkedHashMap<>();
        private final Set<UUID> passers = new HashSet<>();
        private boolean scrambled = false;
        @Nullable
        private String compositionKey;
        @Nullable
        private Location block;
        @Nullable
        private ArmorStand stand;

        private Tombstone(IPlayerWW dead) {
            this.dead = dead;
        }

        private boolean isPlaced() {
            return this.block != null;
        }
    }
}
