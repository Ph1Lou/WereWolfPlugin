package fr.ph1lou.werewolfplugin.roles.villagers;

import fr.ph1lou.werewolfapi.annotations.Configuration;
import fr.ph1lou.werewolfapi.annotations.ConfigurationBasic;
import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.RequireAbility;
import fr.ph1lou.werewolfapi.annotations.RequireAlive;
import fr.ph1lou.werewolfapi.annotations.RequirePower;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.events.UpdateNameTagEvent;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.events.game.day_cycle.NightEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.FinalDeathEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.impl.RoleImpl;
import fr.ph1lou.werewolfapi.role.interfaces.IPower;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolfapi.role.interfaces.IRoleExtended;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfapi.utils.Wrapper;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import fr.ph1lou.werewolfplugin.Register;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;


@Role(key = RoleBase.INTERPRETER,
        category = Category.VILLAGER,
        attribute = RoleAttribute.VILLAGER,
        defaultAura = Aura.NEUTRAL,
        configurations = @Configuration(config = @ConfigurationBasic(key = ConfigBase.INTERPRETER_EVERY_OTHER_DAY, defaultValue = true)))
public class Interpreter extends RoleImpl implements IPower {

    /** Nombre d'épisodes pleins à attendre avant de reprendre le même rôle. */
    private static final int REUSE_DELAY = 2;

    private final List<Wrapper<IRole, Role>> roles = new ArrayList<>();
    /** Rôles déjà incarnés, gardés dans l'état où l'Interprète les a laissés. */
    private final Map<String, IRole> playedRoles = new HashMap<>();
    /** Numéro de la proposition pendant laquelle chaque rôle a été choisi pour la dernière fois. */
    private final Map<String, Integer> lastPlayed = new HashMap<>();
    private int proposalNumber = 0;
    private boolean power = false;
    @Nullable
    private IRole role;
    private int proposalTimer = 0;

    /**
     * Spec : 4 rôles du Village absents de la composition, dont un à informations majeures,
     * un à informations mineures et deux autres.
     */
    public Interpreter(WereWolfAPI game, IPlayerWW playerWW) {
        super(game, playerWW);
        this.pickRoles(attribute -> attribute == RoleAttribute.INFORMATION, 1);
        this.pickRoles(attribute -> attribute == RoleAttribute.MINOR_INFORMATION, 1);
        this.pickRoles(attribute -> attribute != RoleAttribute.INFORMATION
                && attribute != RoleAttribute.MINOR_INFORMATION
                && attribute != RoleAttribute.HYBRID, 2);
    }

    private void pickRoles(Predicate<RoleAttribute> attributeFilter, int number) {

        List<Wrapper<IRole, Role>> available = Register.get().getRolesRegister()
                .stream()
                .filter(roleRegister -> roleRegister.getMetaDatas().category() == Category.VILLAGER)
                .filter(roleRegister -> !roleRegister.getMetaDatas().requireDouble())
                .filter(roleRegister -> !roleRegister.getMetaDatas().key().equals(RoleBase.INTERPRETER))
                .filter(roleRegister -> game.getConfig().getRoleCount(roleRegister.getMetaDatas().key()) == 0)
                .filter(roleRegister -> attributeFilter.test(roleRegister.getMetaDatas().attribute()))
                .collect(Collectors.toList());

        Collections.shuffle(available, game.getRandom());

        this.roles.addAll(available.subList(0, Math.min(number, available.size())));
    }

    @Override
    public @NotNull String getDescription() {
        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.interpreter.description"))
                .setPower(game.translate("werewolf.roles.interpreter.power",
                        Formatter.format("&roles&",
                                this.roles.stream().map(roleRegister -> game.translate(roleRegister.getMetaDatas().key()))
                                        .collect(Collectors.joining(", ")))))
                .build();
    }

    @GameEventHandler(priority = HandlerPriority.LOWEST)
    public void onNight(NightEvent nightEvent) {

        // Un épisode commence un jour impair : on ne propose que la nuit qui le précède,
        // 2 minutes avant la fin pour une nuit de 5 minutes
        if (nightEvent.getNumber() % 2 == 1 && game.getConfig().isConfigActive(ConfigBase.INTERPRETER_EVERY_OTHER_DAY)) return;

        BukkitUtils.scheduleSyncDelayedTask(game, this::proposeRoles,
                game.getConfig().getTimerValue(TimerBase.DAY_DURATION) * 20L * 3 / 5L);

    }

    private void proposeRoles() {

        if (!this.isAbilityEnabled()) {
            return;
        }

        if (!this.getPlayerWW().isState(StatePlayer.ALIVE)) {
            return;
        }

        this.setPower(true);
        this.proposalTimer = game.getTimer();
        this.proposalNumber++;

        this.roles.stream()
                .filter(roleRegister -> this.isAvailable(roleRegister.getMetaDatas().key()))
                .forEach(roleRegister -> this.getPlayerWW()
                .sendMessage(changeRole(roleRegister.getMetaDatas().key())));
    }

    /**
     * @return la durée du rôle interprété, en ticks
     */
    private long getInterpretationDuration(boolean everyOtherDay) {
        long dayDuration = game.getConfig().getTimerValue(TimerBase.DAY_DURATION);
        if (!everyOtherDay) {
            return dayDuration * 2 * 20L;
        }
        // Finit au moment de la proposition suivante, deux cycles après celle-ci
        return Math.max(1, dayDuration * 4 - (game.getTimer() - this.proposalTimer)) * 20L;
    }

    @GameEventHandler(priority = HandlerPriority.LOWEST)
    public void onDeath(FinalDeathEvent event) {

        if (!event.getPlayerWW().equals(this.getPlayerWW())) {
            return;
        }

        if (this.getPlayerWW().getRole().equals(this)) {
            return;
        }

        if(this.role == null){
            return;
        }

        GameEvents.unregister(this.role);

        this.role = null;
        this.getPlayerWW().setRole(this);
    }

    @GameEventHandler(priority = HandlerPriority.LOWEST)
    @RequireAbility
    @RequireAlive
    @RequirePower
    public void onDay(DayEvent event) {

        if (!this.getPlayerWW().getRole().equals(this)) {
            return;
        }

        this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.end_selection");

        this.setPower(false);

    }

    private boolean isAvailable(String roleKey) {
        Integer last = this.lastPlayed.get(roleKey);
        return last == null || this.proposalNumber - last > REUSE_DELAY;
    }

    public boolean isRoleValid(String roleKey) {
        return this.roles.stream()
                .anyMatch(roleRegister -> roleRegister.getMetaDatas().key().equals(roleKey))
                && this.isAvailable(roleKey);
    }

    /**
     * @return le rôle à incarner, repris dans l'état où il avait été laissé s'il a déjà servi
     */
    @Nullable
    private IRole getOrCreateRole(String roleKey) {

        IRole played = this.playedRoles.get(roleKey);

        if (played != null) {
            return played;
        }

        Wrapper<IRole, Role> wrapper = this.roles.stream()
                .filter(roleRegister -> roleRegister.getMetaDatas().key().equals(roleKey))
                .findFirst()
                .orElse(null);

        if (wrapper == null) {
            return null;
        }

        try {
            IRole created = (IRole) wrapper.getClazz()
                    .getConstructor(WereWolfAPI.class, IPlayerWW.class)
                    .newInstance(game, this.getPlayerWW());
            this.playedRoles.put(roleKey, created);
            return created;
        } catch (ReflectiveOperationException exception) {
            Bukkit.getLogger().warning("[WereWolfPlugin] Interpreter: " + roleKey + " could not be created: " + exception);
            return null;
        }
    }

    public void activateRole(String roleKey) {

        IRole newRole = this.getOrCreateRole(roleKey);

        if (newRole == null) {
            return;
        }

        this.role = newRole;
        this.lastPlayed.put(roleKey, this.proposalNumber);

        if (this.isWereWolf()) {
            newRole.setInfected();
        }
        if (this.isNeutral()) {
            newRole.setTransformedToNeutral(true);
        }

        newRole.recoverPotionEffects();

        BukkitUtils.registerListener(newRole);

        GameEvents.unregister(this);

        this.getPlayerWW().setRole(newRole);

        this.getPlayerWW().addDeathRole(this.getKey());

        GameEvents.call(new UpdateNameTagEvent(this.getPlayerWW()));

        this.getPlayerWW().sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.interpreter.perform",
                Formatter.role(game.translate(roleKey)));

        boolean everyOtherDay = game.getConfig().isConfigActive(ConfigBase.INTERPRETER_EVERY_OTHER_DAY);

        BukkitUtils.scheduleSyncDelayedTask(game, () -> {

            if (this.getPlayerWW().getRole().equals(this)) {
                return; // Si interprete ne fait rien sinon redevient interprete
            }

            if (this.role == null) {
                return;
            }

            if (!this.getPlayerWW().isState(StatePlayer.DEATH)) {

                GameEvents.unregister(this.role);
                BukkitUtils.registerListener(this);

                // Retire vitesse, invisibilité... sans toucher à l'état du rôle, qui pourra resservir
                if (this.role instanceof IRoleExtended) {
                    ((IRoleExtended) this.role).disableAbilitiesRole();
                }

                this.role = null;
                this.getPlayerWW().clearPotionEffects(this.getPlayerWW().getRole().getKey());
                this.getPlayerWW().setRole(this);
                this.getPlayerWW().removeDeathRole(this.getKey());

                GameEvents.call(new UpdateNameTagEvent(this.getPlayerWW()));
                this.getPlayerWW().sendMessageWithKey(Prefix.GREEN, "werewolf.roles.interpreter.end");

                // Le rôle interprété n'écoutait pas la nuit : la proposition se fait ici
                if (everyOtherDay) {
                    this.proposeRoles();
                }
            }
        }, this.getInterpretationDuration(everyOtherDay));
    }

    @Override
    public void recoverPower() {

    }

    private TextComponent changeRole(String roleKey) {
        return VersionUtils.getVersionUtils().createClickableText(
                this.game.translate(Prefix.GREEN, "werewolf.roles.interpreter.click",
                Formatter.role(game.translate(roleKey))),
                String.format("/ww %s %s",
                        this.game.translate("werewolf.roles.interpreter.command"), roleKey),
                ClickEvent.Action.RUN_COMMAND,
                this.game.translate(roleKey)
                );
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
