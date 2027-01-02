package fr.ph1lou.werewolfplugin.roles.neutrals;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.IntValue;
import fr.ph1lou.werewolfapi.annotations.RequireAbility;
import fr.ph1lou.werewolfapi.annotations.RequireAlive;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.annotations.Timer;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.LoverBase;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.Camp;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.Day;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfapi.events.UpdateNameTagEvent;
import fr.ph1lou.werewolfapi.events.game.day_cycle.NightEvent;
import fr.ph1lou.werewolfapi.events.roles.InvisibleEvent;
import fr.ph1lou.werewolfapi.events.roles.will_o_the_wisp.WillOTheWispRecoverRoleEvent;
import fr.ph1lou.werewolfapi.events.roles.will_o_the_wisp.WillOTheWispTeleportEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.GameScheduler;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.ParticleColor;
import fr.ph1lou.werewolfapi.platform.Position;
import fr.ph1lou.werewolfapi.platform.events.DamageCause;
import fr.ph1lou.werewolfapi.platform.events.PlayerClickEvent;
import fr.ph1lou.werewolfapi.platform.events.PlayerClickPlayerEvent;
import fr.ph1lou.werewolfapi.platform.events.PlayerCloseInventoryEvent;
import fr.ph1lou.werewolfapi.platform.events.PlayerDamageEvent;
import fr.ph1lou.werewolfapi.platform.events.PlayerHitEvent;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.impl.RoleNeutral;
import fr.ph1lou.werewolfapi.role.interfaces.IInvisible;
import fr.ph1lou.werewolfapi.role.interfaces.ILimitedUse;
import fr.ph1lou.werewolfapi.role.interfaces.IPower;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfapi.utils.Utils;
import org.javatuples.Pair;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Role(key = RoleBase.WILL_O_THE_WISP,
        category = Category.NEUTRAL, attribute = RoleAttribute.NEUTRAL,
        sharpnessDiamondModifier = 1,
        sharpnessIronModifier = 1,
        configValues = { @IntValue(key = IntValueBase.WILL_O_THE_WISP_DISTANCE,
                defaultValue = 50, meetUpValue = 50, step = 5, item = UniversalMaterial.YELLOW_WOOL) },
        timers = { @Timer(key = TimerBase.WILL_O_THE_WISP_INVISIBILITY_DURATION, defaultValue = 10 * 60, meetUpValue = 10 * 60),
                @Timer(key = TimerBase.WILL_O_THE_WISP_DURATION_INCENDIARY_MADNESS, defaultValue = 60, meetUpValue = 60),
                @Timer(key = TimerBase.WILL_O_THE_WISP_COOLDOWN_INCENDIARY_MADNESS, defaultValue = 10 * 60, meetUpValue = 5 * 60),
                @Timer(key = TimerBase.WILL_O_THE_WISP_COOLDOWN_TP, defaultValue = 10 * 60, meetUpValue = 5 * 60) })
public class WillOTheWisp extends RoleNeutral implements IInvisible, ILimitedUse, IPower {

    public final static String INCENDIARY_MADNESS = "incendiary_madness";
    /** Demi-angle du champ dans lequel il suit les traces de pas. */
    private static final double TRACK_ANGLE = Math.toRadians(45);
    private static final int FOOTPRINTS = 6;

    private boolean invisible = false;
    private int invisibilityStart = 0;
    /** Faux une fois sa durée écoulée, jusqu'à ce qu'il remette une pièce d'armure. */
    private boolean canVanish = true;
    private int use = 0;
    private boolean power = true;

    private boolean canBeTeleported = true;
    private boolean canRevealRole = true;
    private final Map<UUID, Integer> onFirePlayers = new HashMap<>();

    public WillOTheWisp(WereWolfAPI game, IPlayerWW playerWW) {
        super(game, playerWW);
    }

    @Override
    public @NotNull String getDescription() {
        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.will_o_the_wisp.description"))
                .setEffects(game.translate("werewolf.roles.will_o_the_wisp.effects",
                        Formatter.timer(Utils.conversion(game.getConfig().getTimerValue(TimerBase.WILL_O_THE_WISP_INVISIBILITY_DURATION)))))
                .addExtraLines(game.translate("werewolf.roles.will_o_the_wisp.feather",
                        Formatter.number(game.getConfig().getValue(IntValueBase.WILL_O_THE_WISP_DISTANCE)),
                        Formatter.timer(Utils.conversion(game.getConfig().getTimerValue(TimerBase.WILL_O_THE_WISP_COOLDOWN_TP)))))
                .setCommand(game.translate("werewolf.roles.will_o_the_wisp.incendiary_madness",
                        Formatter.timer(Utils.conversion(game.getConfig().getTimerValue(TimerBase.WILL_O_THE_WISP_COOLDOWN_INCENDIARY_MADNESS))),
                        Formatter.format("&timer2&", Utils.conversion(game.getConfig().getTimerValue(TimerBase.WILL_O_THE_WISP_DURATION_INCENDIARY_MADNESS)))))
                .build();
    }

    @Override
    public void recoverPower() {

    }

    @Override
    public void second() {

        OnlinePlayer player = GameServer.getPlayer(getPlayerUUID());

        if (player == null) {
            return;
        }

        if (!this.getPlayerWW().isState(StatePlayer.ALIVE)) {
            return;
        }

        if (!this.isInvisible()) {
            return;
        }

        if (game.getTimer() - this.invisibilityStart >= this.getInvisibilityDuration()) {
            this.canVanish = false;
            this.appear();
            return;
        }

        this.getTrackedPlayer().ifPresent(target -> this.showFootprints(player, target.getPosition()));

        game.getAlivePlayersWW()
                .stream()
                .map(IPlayerWW::getRole)
                .filter(roles -> !roles.equals(this))
                .filter(roles -> roles instanceof IInvisible)
                .map(roles -> (IInvisible) roles)
                .filter(IInvisible::isInvisible)
                .map(IInvisible -> {
                    if (((IRole) IInvisible).isWereWolf()) {
                        return new Pair<>(UniversalMaterial.REDSTONE_BLOCK,
                                ((IRole) IInvisible).getPlayerUUID());
                    } else return new Pair<>(UniversalMaterial.LAPIS_BLOCK,
                            ((IRole) IInvisible).getPlayerUUID());
                })
                .map(objects -> new Pair<>(objects.getValue0(),
                        GameServer.getPlayer(objects.getValue1())))
                .filter(objects -> objects.getValue1() != null)
                .map(objects -> new Pair<>(objects.getValue0(),
                        objects.getValue1().getPosition()))
                .forEach(objects -> player.showBlockBreak(objects.getValue1(), objects.getValue0()));

    }


    /**
     * Spec : 10 minutes, ou moitié moins s'il est le dernier à empêcher la partie de finir.
     */
    private int getInvisibilityDuration() {
        int duration = game.getConfig().getTimerValue(TimerBase.WILL_O_THE_WISP_INVISIBILITY_DURATION);
        return this.isLastObstacle() ? duration / 2 : duration;
    }

    private boolean isLastObstacle() {

        // Un joueur en sursis peut encore ressusciter.
        if (game.getPlayersWW().stream().anyMatch(playerWW -> playerWW.isState(StatePlayer.JUDGEMENT))) return false;

        List<IPlayerWW> others = game.getAlivePlayersWW()
                .stream()
                .filter(playerWW -> !playerWW.equals(this.getPlayerWW()))
                .collect(Collectors.toList());

        if (others.size() == 1) return true;

        return others.stream().allMatch(playerWW -> playerWW.getRole().isCamp(Camp.VILLAGER))
                || others.stream().allMatch(playerWW -> playerWW.getRole().isCamp(Camp.WEREWOLF))
                || game.getLoversManager().getLovers()
                .stream()
                .filter(lover -> lover.isKey(LoverBase.LOVER) || lover.isKey(LoverBase.AMNESIAC_LOVER))
                .anyMatch(lover -> lover.getLovers().containsAll(others));
    }

    /**
     * @return le joueur le plus proche dans la direction de son regard
     */
    public Optional<IPlayerWW> getTrackedPlayer() {

        Position location = this.getPlayerWW().getPosition();

        return game.getAlivePlayersWW()
                .stream()
                .filter(playerWW -> !playerWW.equals(this.getPlayerWW()))
                .filter(playerWW -> Objects.equals(playerWW.getPosition().getWorld(), location.getWorld()))
                .filter(playerWW -> isAimedAt(location, playerWW.getPosition()))
                .map(playerWW -> (IPlayerWW) playerWW)
                .min(Comparator.comparingDouble(playerWW -> playerWW.getPosition().distanceSquared(location)));
    }

    private static boolean isAimedAt(Position from, Position to) {
        double x = to.getX() - from.getX();
        double z = to.getZ() - from.getZ();
        double distance = Math.sqrt(x * x + z * z);
        if (distance < 0.1) return true;
        double cos = (x * lookX(from) + z * lookZ(from)) / distance;
        return Math.acos(Math.max(-1, Math.min(1, cos))) <= TRACK_ANGLE;
    }

    /** Direction du regard à plat, définie même s'il regarde droit vers le haut ou le bas. */
    private static double lookX(Position position) {
        return -Math.sin(Math.toRadians(position.getYaw()));
    }

    private static double lookZ(Position position) {
        return Math.cos(Math.toRadians(position.getYaw()));
    }

    private void showFootprints(OnlinePlayer player, Position target) {

        Position start = player.getPosition();
        double x = target.getX() - start.getX();
        double z = target.getZ() - start.getZ();
        double distance = Math.sqrt(x * x + z * z);

        if (distance < 1) return;

        x /= distance;
        z /= distance;

        for (int i = 1; i <= FOOTPRINTS && i * 1.2 < distance; i++) {
            double side = i % 2 == 0 ? 0.2 : -0.2;
            Position step = start.add(x * i * 1.2 - z * side, 0, z * i * 1.2 + x * side);
            player.showColoredParticle(onGround(step), ParticleColor.WHITE, 2, 0.05, 1f);
        }
    }

    /** Pose la trace sur le sol, s'il est à quelques blocs au-dessus ou en dessous. */
    private static Position onGround(Position location) {
        for (int dy = 3; dy >= -6; dy--) {
            Position ground = location.add(0, dy, 0);
            if (ground.getBlock().isSolid() && !ground.add(0, 1, 0).getBlock().isSolid()) {
                return ground.withY(ground.getBlockY() + 1.1);
            }
        }
        return location;
    }

    @GameEventHandler
    public void onNight(NightEvent event) {
        this.canRevealRole = true;
    }

    /**
     * Spec : une fois par nuit, un clic droit sur un joueur en étant invisible donne son rôle.
     */
    @GameEventHandler
    @RequireAbility
    @RequireAlive
    public void onRightClickPlayer(PlayerClickPlayerEvent event) {

        if (!event.getPlayerUUID().equals(this.getPlayerUUID())) return;
        if (!this.canRevealRole || !this.isInvisible() || !game.isDay(Day.NIGHT)) return;

        IPlayerWW target = game.getPlayerWW(event.getTarget().getUniqueId()).orElse(null);

        if (target == null || !target.isState(StatePlayer.ALIVE)) return;

        this.canRevealRole = false;

        WillOTheWispRecoverRoleEvent event1 = new WillOTheWispRecoverRoleEvent(this.getPlayerWW(),
                target,
                target.getRole().getDisplayRole());

        GameEvents.call(event1);

        if (event1.isCancelled()) {
            this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
            return;
        }

        this.getPlayerWW().sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.will_o_the_wisp.role_reveal",
                Formatter.player(target.getName()),
                Formatter.role(game.translate(event1.getRoleKey())));
    }

    @GameEventHandler
    @RequireAlive
    public void onInteraction(PlayerHitEvent event) {

        // Spec : au corps-à-corps, ou à distance avec une flèche.
        OnlinePlayer attacker = event.getAttacker();

        if (attacker == null || !attacker.getUniqueId().equals(this.getPlayerUUID())) {
            return;
        }


        if (this.getPlayerWW().getPotionModifiers().stream()
                .noneMatch(potionModifier -> potionModifier.getIdentifier().equals(INCENDIARY_MADNESS))) {
            return;
        }

        OnlinePlayer damagedPlayer = event.getPlayer();

        if (this.onFirePlayers.containsKey(damagedPlayer.getUniqueId())) {
            GameScheduler.cancel(this.onFirePlayers.get(damagedPlayer.getUniqueId()));
        }

        this.onFirePlayers.put(damagedPlayer.getUniqueId(), BukkitUtils.scheduleSyncDelayedTask(game,
                () -> this.onFirePlayers.remove(damagedPlayer.getUniqueId()),
                8 * 20));
        damagedPlayer.setFireTicks(8 * 20);
    }

    @GameEventHandler(priority = HandlerPriority.HIGH)
    private void onPlayerDamage(PlayerDamageEvent event) {


        if (!event.isCancelled()) {
            return;
        }

        if (event.getCause() == DamageCause.FIRE_TICK
            && this.onFirePlayers.containsKey(event.getPlayerUUID())) {
            event.setCancelled(false);
        }
    }


    @GameEventHandler
    public void onInteractWithFeather(PlayerClickEvent event) {


        if (!event.isItem(UniversalMaterial.FEATHER) || !event.isRightClick()) {
            return;
        }

        if (!event.getPlayerUUID().equals(this.getPlayerUUID())) {
            return;
        }

        if (!this.canBeTeleported) {
            this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.roles.will_o_the_wisp.wait_cooldown_tp");
            return;
        }

        this.canBeTeleported = false;
        BukkitUtils.scheduleSyncDelayedTask(game, () -> {
            this.canBeTeleported = true;
            if (this.getPlayerWW().isState(StatePlayer.ALIVE)) {
                this.getPlayerWW().sendMessageWithKey(Prefix.GREEN, "werewolf.roles.will_o_the_wisp.colldown_end_tp");
            }
        }, game.getConfig().getTimerValue(TimerBase.WILL_O_THE_WISP_COOLDOWN_TP) * 20L);

        WillOTheWispTeleportEvent willOTheWispTeleportEvent = new WillOTheWispTeleportEvent(this.getPlayerWW(), this.getUse());
        GameEvents.call(willOTheWispTeleportEvent);
        this.setUse(this.getUse() + 1);

        if (willOTheWispTeleportEvent.isCancelled()) {
            this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
            return;
        }

        Position start = this.getPlayerWW().getPosition();
        int distance = game.getConfig().getValue(IntValueBase.WILL_O_THE_WISP_DISTANCE);
        Position destination = start.add(lookX(start) * distance, 0, lookZ(start) * distance);

        this.getPlayerWW().teleport(destination.withY(
                destination.getWorld().getHighestBlockY(destination.getBlockX(), destination.getBlockZ()) + 1));
    }

    @GameEventHandler
    public void onCloseInvent(PlayerCloseInventoryEvent event) {

        OnlinePlayer player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        if (!uuid.equals(this.getPlayerUUID())) return;

        if (!this.game.isState(StateGame.GAME)) return;

        if (!this.getPlayerWW().isState(StatePlayer.ALIVE)) return;

        if (!player.isWearingArmor()) {
            this.vanish();
            return;
        }

        this.canVanish = true;

        if (this.isInvisible()) {
            this.appear();
        }
    }

    private void vanish() {

        if (this.isInvisible() || !this.canVanish) return;

        if (!this.isAbilityEnabled()) {
            this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.ability_disabled");
            return;
        }

        this.getPlayerWW().sendMessageWithKey(Prefix.GREEN, "werewolf.roles.little_girl.remove_armor_perform");
        this.getPlayerWW().addPotionModifier(PotionModifier.add(UniversalPotionEffectType.INVISIBILITY, this.getKey()));

        if (this.isInfected() && game.isDay(Day.NIGHT)) {
            this.getPlayerWW().addPotionModifier(PotionModifier
                    .remove(UniversalPotionEffectType.STRENGTH, RoleBase.WEREWOLF, 0));
        }

        this.invisibilityStart = game.getTimer();
        this.updateInvisibility(true);
    }

    private void appear() {

        this.getPlayerWW().sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.little_girl.visible");

        if (this.isInfected() && game.isDay(Day.NIGHT)) {
            this.getPlayerWW().addPotionModifier(PotionModifier
                    .add(UniversalPotionEffectType.STRENGTH, RoleBase.WEREWOLF));
        }
        this.getPlayerWW().addPotionModifier(PotionModifier.remove(UniversalPotionEffectType.INVISIBILITY, this.getKey(), 0));
        this.updateInvisibility(false);
    }

    private void updateInvisibility(boolean invisible) {
        this.setInvisible(invisible);
        GameEvents.call(new InvisibleEvent(this.getPlayerWW(), invisible));
        GameEvents.call(new UpdateNameTagEvent(this.getPlayerWW()));
    }

    @Override
    public void disableAbilitiesRole() {

        if (!this.isInvisible()) return;

        this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.roles.little_girl.ability_disabled");
        this.getPlayerWW().addPotionModifier(PotionModifier.remove(UniversalPotionEffectType.STRENGTH, RoleBase.WEREWOLF, 0));
        this.getPlayerWW().addPotionModifier(PotionModifier.remove(UniversalPotionEffectType.INVISIBILITY, this.getKey(), 0));
        this.updateInvisibility(false);
    }

    @Override
    public boolean isInvisible() {
        return this.invisible;
    }

    @Override
    public void setInvisible(boolean invisible) {
        this.invisible = invisible;
    }

    @Override
    public int getUse() {
        return this.use;
    }

    @Override
    public void setUse(int use) {
        this.use = use;
    }

    @Override
    public void setPower(boolean power) {
        this.power = power;
    }

    @Override
    public boolean hasPower() {
        return this.power;
    }
}
