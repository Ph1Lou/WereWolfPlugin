package fr.ph1lou.werewolfplugin.roles.werewolfs;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.annotations.Timer;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.events.game.life_cycle.FinalDeathEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.impl.RoleWereWolf;
import fr.ph1lou.werewolfapi.role.interfaces.IAffectedPlayers;
import fr.ph1lou.werewolfapi.role.interfaces.IPower;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfapi.utils.Utils;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Spec Loup-Garou Sanguinaire (https://doc.uhcworld.fr/loup-garou/roles/loups-garous/loup-garou-sanguinaire/) :
 * - Force la nuit (selon l'Honneur), Speed + 2♥ d'Absorption 1 min après un kill, hurlement
 *   une fois par partie : comportements communs aux Loups-Garous ;
 * - il suit les traces des joueurs qui ont des plaies récentes grâce à des particules rouges au sol ;
 *   une plaie cicatrise avec le temps et laisse de moins en moins de traces ;
 * - /lg traquer : les traces du joueur traqué sont mises en évidence et restent plus longtemps.
 */
@Role(key = RoleBase.BLOODTHIRSTY_WEREWOLF,
        defaultAura = Aura.DARK,
        category = Category.WEREWOLF,
        attribute = RoleAttribute.WEREWOLF,
        timers = {
                @Timer(key = TimerBase.BLOODTHIRSTY_COOL_DOWN,
                        defaultValue = 15 * 60,
                        meetUpValue = 5 * 60,
                        step = 30
                )}
)
public class BloodthirstyWereWolf extends RoleWereWolf implements IAffectedPlayers, IPower {

    /** Durée de cicatrisation d'une plaie (s). */
    private static final int HEAL_DURATION = 2 * 60;
    /** Durée de vie d'une trace au sol (s). */
    private static final int TRACE_LIFETIME = 60;
    /** Multiplicateur appliqué au joueur traqué (cicatrisation et traces). */
    private static final int TRACKED_MULTIPLIER = 3;
    private static final double VIEW_DISTANCE = 40;
    private static final double MIN_TRACE_SPACING = 1.5;

    private final List<IPlayerWW> affectedPlayers = new ArrayList<>();
    /** Joueur blessé -> instant (timer de la partie, en s) de sa dernière plaie. */
    private final Map<UUID, Integer> wounds = new HashMap<>();
    private final List<Trace> traces = new ArrayList<>();
    private final Map<UUID, Location> lastTraces = new HashMap<>();
    private boolean havePower = false;
    @Nullable
    private IPlayerWW trackedPlayerWW = null;

    public BloodthirstyWereWolf(WereWolfAPI game, IPlayerWW playerWW) {
        super(game, playerWW);
    }

    @Override
    public @NotNull String getDescription() {
        String powerString;
        if (this.havePower) {
            powerString = game.translate("werewolf.roles.bloodthirsty_werewolf.power_enable");
        } else if (this.trackedPlayerWW != null) {
            powerString = game.translate("werewolf.roles.bloodthirsty_werewolf.power_already_used",
                    Formatter.player(this.trackedPlayerWW.getName()));
        } else {
            powerString = game.translate("werewolf.roles.bloodthirsty_werewolf.power_disable");
        }
        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.bloodthirsty_werewolf.description",
                        Formatter.format("&time&", Utils.conversion(
                                game.getConfig().getTimerValue(TimerBase.BLOODTHIRSTY_COOL_DOWN)))))
                .setEffects(game.translate("werewolf.description.werewolf"))
                .setPower(powerString)
                .build();
    }

    @Override
    public void recoverPower() {
        if (!this.hasPower()) {
            this.getPlayerWW().sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.bloodthirsty_werewolf.recover_power");
            this.havePower = true;
        }
    }

    @Override
    public void addAffectedPlayer(IPlayerWW trackedPlayer) {
        this.affectedPlayers.add(trackedPlayer);
        this.setPower(false);
        this.trackedPlayerWW = trackedPlayer;
        this.getPlayerWW().sendMessageWithKey("werewolf.roles.bloodthirsty_werewolf.hunt_down_confirm",
                Formatter.player(trackedPlayer.getName()));
    }

    @Override
    public void removeAffectedPlayer(IPlayerWW iPlayerWW) {
        this.affectedPlayers.remove(iPlayerWW);
        if (this.affectedPlayers.isEmpty()) {
            this.clearAffectedPlayer();
        }
    }

    @Override
    public void clearAffectedPlayer() {
        this.affectedPlayers.clear();
        this.trackedPlayerWW = null;
    }

    @Override
    public List<? extends IPlayerWW> getAffectedPlayers() {
        return this.affectedPlayers;
    }

    @Override
    public void setPower(boolean b) {
        this.havePower = b;
    }

    @Override
    public boolean hasPower() {
        return this.havePower;
    }

    private boolean isTracked(UUID uuid) {
        return this.trackedPlayerWW != null && this.trackedPlayerWW.getUUID().equals(uuid);
    }

    /**
     * Une plaie = un coup reçu d'une entité (mêlée ou projectile).
     */
    @GameEventHandler(priority = HandlerPriority.MONITOR, ignoreCancelled = true)
    public void onWound(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        if (event.getFinalDamage() <= 0) return;
        UUID uuid = event.getEntity().getUniqueId();
        if (uuid.equals(this.getPlayerUUID())) return;
        if (!game.getPlayerWW(uuid).isPresent()) return;
        this.wounds.put(uuid, game.getTimer());
    }

    @Override
    public void second() {

        int now = game.getTimer();
        this.dropTraces(now);
        this.traces.removeIf(trace -> now - trace.time > TRACE_LIFETIME * (trace.tracked ? TRACKED_MULTIPLIER : 1));

        if (!this.getPlayerWW().isState(StatePlayer.ALIVE) || !this.isAbilityEnabled()) return;

        Player player = Bukkit.getPlayer(this.getPlayerUUID());
        if (player == null) return;
        Location location = player.getLocation();

        for (Trace trace : this.traces) {
            if (trace.location.getWorld() != location.getWorld()) continue;
            if (trace.location.distance(location) > VIEW_DISTANCE) continue;
            float size = trace.tracked ? 2.0f : 1.0f;
            VersionUtils.getVersionUtils().spawnColoredParticle(player, trace.location, Color.RED,
                    trace.tracked ? 4 : 2, 0.15, size);
        }
    }

    /**
     * Chaque seconde, un joueur blessé laisse une trace avec une probabilité qui diminue à mesure
     * que sa plaie cicatrise.
     */
    private void dropTraces(int now) {

        Iterator<Map.Entry<UUID, Integer>> iterator = this.wounds.entrySet().iterator();

        while (iterator.hasNext()) {

            Map.Entry<UUID, Integer> wound = iterator.next();
            UUID uuid = wound.getKey();
            boolean tracked = this.isTracked(uuid);
            int healDuration = HEAL_DURATION * (tracked ? TRACKED_MULTIPLIER : 1);
            int elapsed = now - wound.getValue();

            if (elapsed >= healDuration) {
                iterator.remove();
                this.lastTraces.remove(uuid);
                continue;
            }

            IPlayerWW playerWW = game.getPlayerWW(uuid).orElse(null);
            if (playerWW == null || !playerWW.isState(StatePlayer.ALIVE)) {
                iterator.remove();
                this.lastTraces.remove(uuid);
                continue;
            }

            double intensity = 1 - (double) elapsed / healDuration;
            if (game.getRandom().nextDouble() > intensity) continue;

            Player player = Bukkit.getPlayer(uuid);
            if (player == null || !player.isOnGround()) continue;

            Location ground = player.getLocation().add(0, 0.1, 0);
            Location last = this.lastTraces.get(uuid);
            if (last != null && last.getWorld() == ground.getWorld()
                && last.distance(ground) < MIN_TRACE_SPACING) {
                continue;
            }

            this.lastTraces.put(uuid, ground);
            this.traces.add(new Trace(ground, now, tracked));
        }
    }

    @GameEventHandler(priority = HandlerPriority.NORMAL)
    public void onPlayerFinalDeath(FinalDeathEvent event) {

        if (!event.getPlayerWW().equals(this.trackedPlayerWW)) {
            return;
        }

        int coolDownValue = game.getConfig().getTimerValue(TimerBase.BLOODTHIRSTY_COOL_DOWN);
        this.getPlayerWW().sendMessageWithKey(Prefix.ORANGE,
                "werewolf.roles.bloodthirsty_werewolf.player_death",
                Formatter.format("&time&", Utils.conversion(coolDownValue)));
        BukkitUtils.scheduleSyncDelayedTask(this.game, BloodthirstyWereWolf.this::recoverPower,
                (long) coolDownValue * 20);
        this.trackedPlayerWW = null;
    }

    private static final class Trace {

        private final Location location;
        private final int time;
        private final boolean tracked;

        private Trace(Location location, int time, boolean tracked) {
            this.location = location;
            this.time = time;
            this.tracked = tracked;
        }
    }
}
