package fr.ph1lou.werewolfplugin.roles.neutrals;

import fr.ph1lou.werewolfapi.annotations.Configuration;
import fr.ph1lou.werewolfapi.annotations.ConfigurationBasic;
import fr.ph1lou.werewolfapi.annotations.IntValue;
import fr.ph1lou.werewolfapi.annotations.RequireAbility;
import fr.ph1lou.werewolfapi.annotations.RequireAlive;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.annotations.Timer;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.buildings.IBuilding;
import fr.ph1lou.werewolfapi.buildings.IVoteOffice;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.enums.UniversalParticle;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.events.roles.pyromane.PyromaneIgniteEvent;
import fr.ph1lou.werewolfapi.events.roles.pyromane.PyromaneTrapEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.impl.RoleNeutral;
import fr.ph1lou.werewolfapi.role.interfaces.IPowers;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import fr.ph1lou.werewolfapi.role.utils.Powers;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfapi.utils.EventUtils;
import fr.ph1lou.werewolfapi.utils.Utils;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import fr.ph1lou.werewolfplugin.buildings.Building;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Role(key = RoleBase.PYROMANE,
        category = Category.NEUTRAL,
        attribute = RoleAttribute.NEUTRAL,
        defaultAura = Aura.LIGHT,
        sharpnessDiamondModifier = 1,
        sharpnessIronModifier = 1,
        configurations = {@Configuration(config = @ConfigurationBasic(key = ConfigBase.PYROMANE_EVERY_OTHER_DAY, defaultValue = true))},
        configValues = {@IntValue(key = IntValueBase.PYROMANE_HEART_LOSS_AMOUNT,
                defaultValue = 4, meetUpValue = 4, step = 1, item = UniversalMaterial.RED_DYE),
                @IntValue(key = IntValueBase.PYROMANE_FIRE_PROXIMITY,
                        defaultValue = 15, meetUpValue = 15, step = 1, item = UniversalMaterial.COMPASS),
                @IntValue(key = IntValueBase.PYROMANE_MIN_BURN_RESISTANCE,
                        defaultValue = 150, meetUpValue = 150, step = 10, item = UniversalMaterial.SHIELD),
                @IntValue(key = IntValueBase.PYROMANE_BURN_INITIAL,
                        defaultValue = 75, meetUpValue = 75, step = 5, item = UniversalMaterial.SHIELD),
                @IntValue(key = IntValueBase.PYROMANE_BURN_INCREMENT,
                        defaultValue = 25, meetUpValue = 25, step = 5, item = UniversalMaterial.SHIELD),
                @IntValue(key = IntValueBase.PYROMANE_BURN_DAMAGE_FACTOR,
                        defaultValue = 20, meetUpValue = 20, step = 5, item = UniversalMaterial.SHIELD)},
        timers = {@Timer(key = TimerBase.PYROMANE_COVER_COOLDOWN,
                defaultValue = 10 * 60, meetUpValue = 10 * 60, step = 30),
                @Timer(key = TimerBase.PYROMANE_HEART_LOSS_DURATION,
                        defaultValue = 10 * 60, meetUpValue = 10 * 60, step = 30),
                @Timer(key = TimerBase.PYROMANE_FIRE_DURATION,
                        defaultValue = 20 * 60, meetUpValue = 20 * 60, step = 60)})
public class Pyromane extends RoleNeutral implements IPowers {

    // Clés des pouvoirs nommés (servent aussi de clés de traduction du nom affiché
    // dans la commande admin role). Toujours garder en minuscules (cf. LanguageLoader).
    public static final String POWER_IGNITE = "werewolf.roles.pyromane.powers.ignite";
    public static final String POWER_BURN = "werewolf.roles.pyromane.powers.burn";

    private final Set<UUID> coveredPlayers = new HashSet<>();
    private final Map<UUID, Float> burnResistance = new HashMap<>();
    private final Powers powers = new Powers();

    private int lastCoverTimer = 0;

    @Nullable private Building burnedBuilding;
    @Nullable private Location fireLocation;
    /** Fin du piège, et de l'incendie s'il s'est déclenché. */
    private int trapEndTimer = 0;
    private boolean burnActive = false;
    private int dayNumber = -8;

    public Pyromane(WereWolfAPI api, IPlayerWW playerWW) {
        super(api, playerWW);
        powers.add(POWER_IGNITE, 0).add(POWER_BURN, 0);
    }

    @Override
    public Powers getPowers() {
        return powers;
    }

    public boolean canCover() {
        return game.getTimer() - this.lastCoverTimer >= game.getConfig().getTimerValue(TimerBase.PYROMANE_COVER_COOLDOWN);
    }

    public int getCoverRemaining() {
        return game.getConfig().getTimerValue(TimerBase.PYROMANE_COVER_COOLDOWN) - (game.getTimer() - this.lastCoverTimer);
    }

    public boolean hasMet(IPlayerWW target) {
        return this.getPlayerWW().getPlayersMet().stream()
                .anyMatch(p -> p.getUUID().equals(target.getUUID()));
    }

    public void cover(IPlayerWW target) {
        this.coveredPlayers.add(target.getUUID());
        target.sendMessageWithKey(Prefix.RED, "werewolf.roles.pyromane.covered_notify");
    }

    public void onCovered() {
        this.lastCoverTimer = game.getTimer();
    }

    public void ignite() {
        Set<IPlayerWW> targets = new HashSet<>();
        for (UUID uuid : new HashSet<>(this.coveredPlayers)) {
            IPlayerWW p = game.getPlayerWW(uuid).orElse(null);
            if (p != null && p.isState(StatePlayer.ALIVE)) {
                targets.add(p);
            }
        }

        PyromaneIgniteEvent event = new PyromaneIgniteEvent(this.getPlayerWW(), targets);
        if (!EventUtils.callCancellable(event, this.getPlayerWW())) return;

        usePower(POWER_IGNITE);

        for (IPlayerWW target : targets) {
            this.coveredPlayers.remove(target.getUUID());

            target.removePlayerMaxHealth(game.getConfig().getValue(IntValueBase.PYROMANE_HEART_LOSS_AMOUNT));
            final UUID targetUUID = target.getUUID();
            BukkitUtils.scheduleSyncDelayedTask(game, () -> {
                IPlayerWW p = game.getPlayerWW(targetUUID).orElse(null);
                if (p != null) {
                    p.addPlayerMaxHealth(game.getConfig().getValue(IntValueBase.PYROMANE_HEART_LOSS_AMOUNT));
                }
            }, game.getConfig().getTimerValue(TimerBase.PYROMANE_HEART_LOSS_DURATION) * 20L);

            float current = this.burnResistance.getOrDefault(targetUUID, 0f);
            if (current == 0f) {
                current = -game.getConfig().getValue(IntValueBase.PYROMANE_BURN_INITIAL) / 100f;
            } else {
                current = Math.max(-game.getConfig().getValue(IntValueBase.PYROMANE_MIN_BURN_RESISTANCE) / 100f, current - game.getConfig().getValue(IntValueBase.PYROMANE_BURN_INCREMENT) / 100f);
            }
            this.burnResistance.put(targetUUID, current);

            target.sendMessageWithKey(Prefix.RED, "werewolf.roles.pyromane.ignited_target",
                    Formatter.player(this.getPlayerWW().getName()));
        }

        this.getPlayerWW().sendMessageWithKey(Prefix.GREEN, "werewolf.roles.pyromane.ignited_perform",
                Formatter.number(targets.size()));
    }

    /**
     * @return le bâtiment dans lequel se trouve le Pyromane
     */
    @Nullable
    public Building findCurrentBuilding() {

        Location location = this.getPlayerWW().getLocation();
        List<IBuilding> buildings = new ArrayList<>(game.getBuildingsManager().getVoteOffices());
        buildings.addAll(game.getBuildingsManager().getCouncilChambers());
        buildings.addAll(game.getBuildingsManager().getSanctuaries());

        return buildings.stream()
                .filter(building -> building instanceof Building)
                .map(building -> (Building) building)
                .filter(building -> building.isInside(location))
                .findFirst()
                .orElse(null);
    }

    public boolean hasTrap() {
        return this.burnedBuilding != null;
    }

    /**
     * Spec : le bâtiment est piégé pendant 20 minutes et s'enflamme dès qu'un joueur y entre.
     */
    public void trapBuilding(Building building) {
        if (!EventUtils.callCancellable(new PyromaneTrapEvent(this.getPlayerWW(), building), this.getPlayerWW())) return;

        usePower(POWER_BURN);
        this.burnedBuilding = building;
        this.trapEndTimer = game.getTimer() + game.getConfig().getTimerValue(TimerBase.PYROMANE_FIRE_DURATION);
        this.getPlayerWW().sendMessageWithKey(Prefix.GREEN, "werewolf.roles.pyromane.burn_pending",
                Formatter.timer(Utils.conversion(game.getConfig().getTimerValue(TimerBase.PYROMANE_FIRE_DURATION))));
    }

    private void checkTrap() {
        game.getAlivePlayersWW().stream()
                .filter(p -> !p.equals(this.getPlayerWW()))
                .filter(p -> this.burnedBuilding != null && this.burnedBuilding.isInside(p.getLocation()))
                .findFirst()
                .ifPresent(p -> startFire());
    }

    private void startFire() {
        if (this.burnedBuilding == null) return;
        this.burnActive = true;
        this.fireLocation = this.burnedBuilding.getMiddle();

        ((fr.ph1lou.werewolfplugin.buildings.BuildingsManager) game.getBuildingsManager())
                .setDisabled(this.burnedBuilding, true);

        this.getPlayerWW().sendMessageWithKey(Prefix.GREEN, "werewolf.roles.pyromane.burn_start");
    }

    private void endFire() {
        this.burnActive = false;
        ((fr.ph1lou.werewolfplugin.buildings.BuildingsManager) game.getBuildingsManager())
                .setDisabled(this.burnedBuilding, false);
        if (this.burnedBuilding instanceof IVoteOffice) {
            IVoteOffice office = (IVoteOffice) this.burnedBuilding;
            int newCap = office.getCapacity() / 2;
            office.reduceCapacity(office.getCapacity() - newCap);
        }
        this.getPlayerWW().sendMessageWithKey(Prefix.GREEN, "werewolf.roles.pyromane.burn_end");
        this.burnedBuilding = null;
        this.fireLocation = null;
    }

    private void spawnFireParticles() {
        if (this.fireLocation == null) return;
        org.bukkit.World w = this.fireLocation.getWorld();
        if (w == null) return;
        double cx = this.fireLocation.getX();
        double cy = this.fireLocation.getY();
        double cz = this.fireLocation.getZ();
        Location base = new Location(w, cx, cy, cz);
        double t = game.getTimer();
        VersionUtils versionUtils = VersionUtils.getVersionUtils();

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.getLocation().getWorld() != w) continue;
            try {
                if (online.getLocation().distance(this.fireLocation) > 48) continue;
            } catch (Throwable ignored) {
                continue;
            }

            versionUtils.spawnParticle(online, UniversalParticle.FLAME, base.clone().add(0, 1.5, 0), 60, 5.0, 3.0, 5.0, 0.02);
            versionUtils.spawnParticle(online, UniversalParticle.FLAME, base.clone().add(0, 3.0, 0), 40, 3.5, 2.0, 3.5, 0.01);

            double[] radii = {2.0, 4.0, 6.0};
            for (int r = 0; r < radii.length; r++) {
                double radius = radii[r];
                int count = 20;
                for (int i = 0; i < count; i++) {
                    double angle = (Math.PI * 2 * i) / count + t * 0.15 * (r + 1);
                    Location loc = new Location(w, cx + Math.cos(angle) * radius, cy + 0.8 + r * 0.6, cz + Math.sin(angle) * radius);
                    versionUtils.spawnParticle(online, UniversalParticle.FLAME, loc, 2, 0.15, 0.15, 0.15, 0.01);
                }
            }

            versionUtils.spawnParticle(online, UniversalParticle.LAVA, base, 8, 4.0, 0.8, 4.0, 1.0);
            versionUtils.spawnParticle(online, UniversalParticle.LAVA, base.clone().add(0, 1.5, 0), 5, 2.5, 0.5, 2.5, 1.0);
        }
    }

    @Override
    public void second() {

        if (this.burnedBuilding != null && game.getTimer() >= this.trapEndTimer) {
            if (this.burnActive) {
                endFire();
            } else {
                this.burnedBuilding = null;
                this.getPlayerWW().sendMessageWithKey(Prefix.ORANGE, "werewolf.roles.pyromane.trap_expired");
            }
            return;
        }

        if (!isAbilityEnabled()) return;
        if (!this.getPlayerWW().isState(StatePlayer.ALIVE)) return;

        if (this.burnedBuilding != null && !this.burnActive) {
            checkTrap();
        }

        if (this.burnActive && this.fireLocation != null) {
            spawnFireParticles();
            for (IPlayerWW p : game.getAlivePlayersWW()) {
                if (p.equals(this.getPlayerWW())) continue;
                if (this.coveredPlayers.contains(p.getUUID())) continue;
                Location pl = p.getLocation();
                if (pl.getWorld() != this.fireLocation.getWorld()) continue;
                if (pl.distance(this.fireLocation) <= game.getConfig().getValue(IntValueBase.PYROMANE_FIRE_PROXIMITY)) {
                    this.coveredPlayers.add(p.getUUID());
                    p.sendMessageWithKey(Prefix.RED, "werewolf.roles.pyromane.covered_by_fire");
                    this.getPlayerWW().sendMessageWithKey(Prefix.GREEN,
                            "werewolf.roles.pyromane.fire_covered",
                            Formatter.player(p.getName()));
                }
            }
        }
    }

    @EventHandler
    @RequireAbility
    @RequireAlive
    public void onDay(DayEvent event) {
        if (game.getConfig().isConfigActive(ConfigBase.PYROMANE_EVERY_OTHER_DAY)
                && event.getNumber() == dayNumber + 1) {
            return;
        }
        dayNumber = event.getNumber();
        setPowerUses(POWER_IGNITE, 1);
        setPowerUses(POWER_BURN, 1);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) return;
        if (!(event.getEntity() instanceof Player)) return;

        Player damager = (Player) event.getDamager();
        if (!damager.getUniqueId().equals(this.getPlayerWW().getUUID())) return;
        if (!isAbilityEnabled()) return;

        Player entity = (Player) event.getEntity();
        float res = this.burnResistance.getOrDefault(entity.getUniqueId(), 0f);
        if (res != 0f) {
            event.setDamage(event.getDamage() * (1 - res * game.getConfig().getValue(IntValueBase.PYROMANE_BURN_DAMAGE_FACTOR) / 100.0));
        }
    }

    public Set<UUID> getCoveredPlayers() {
        return this.coveredPlayers;
    }

    @Override
    public void recoverPower() {
        this.lastCoverTimer = -game.getConfig().getTimerValue(TimerBase.PYROMANE_COVER_COOLDOWN);
    }

    @Override
    public @NotNull String getDescription() {
        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.pyromane.description",
                        Formatter.timer(game, TimerBase.PYROMANE_COVER_COOLDOWN),
                        Formatter.format("&number&", g -> String.valueOf(g.getConfig().getValue(IntValueBase.PYROMANE_HEART_LOSS_AMOUNT) / 2)),
                        Formatter.format("&timer1&", Utils.conversion(game.getConfig().getTimerValue(TimerBase.PYROMANE_HEART_LOSS_DURATION))),
                        Formatter.format("&timer2&", Utils.conversion(game.getConfig().getTimerValue(TimerBase.PYROMANE_FIRE_DURATION)))))
                .setCommand(game.translate("werewolf.roles.pyromane.cover_command"))
                .build();
    }
}
