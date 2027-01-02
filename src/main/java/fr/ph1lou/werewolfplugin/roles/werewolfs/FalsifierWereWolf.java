package fr.ph1lou.werewolfplugin.roles.werewolfs;

import fr.ph1lou.werewolfapi.annotations.Configuration;
import fr.ph1lou.werewolfapi.annotations.ConfigurationBasic;
import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.RequireAlive;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Camp;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.events.game.day_cycle.NightEvent;
import fr.ph1lou.werewolfapi.events.roles.falsifier_werewolf.NewDisplayRole;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.player.impl.AuraModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.impl.RoleWereWolf;
import fr.ph1lou.werewolfapi.role.interfaces.IPower;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.md_5.bungee.api.chat.ClickEvent;

@Role(key = RoleBase.FALSIFIER_WEREWOLF,
        auraDescriptionSpecialUseCase = "werewolf.roles.falsifier_werewolf.aura",
        defaultAura = Aura.DARK,
        category = Category.WEREWOLF,
        attribute = RoleAttribute.WEREWOLF,
        configurations = @Configuration(config = @ConfigurationBasic(key = ConfigBase.FALSIFIER_WEREWOLF_EVERY_OTHER_DAY, defaultValue = true)))
public class FalsifierWereWolf extends RoleWereWolf implements IPower {

    /** Rôles proposés en attente d'un choix. */
    private final List<String> proposedRoles = new ArrayList<>();
    /** Rôles proposés mais non choisis : ils ne sont plus jamais proposés. */
    private final Set<String> rejectedRoles = new HashSet<>();
    private boolean power = false;

    public FalsifierWereWolf(WereWolfAPI api, IPlayerWW playerWW) {
        super(api, playerWW);
        this.setDisplayCamp(Camp.VILLAGER.getKey());
        this.setDisplayRole(RoleBase.VILLAGER);
    }

    /**
     * Spec : 2 rôles sont proposés 1 minute avant le milieu de chaque épisode.
     * Un épisode dure deux jours, son milieu est donc la fin de la nuit d'un jour impair.
     */
    @GameEventHandler
    public void onNight(NightEvent event) {

        if (event.getNumber() % 2 == 0 && game.getConfig().isConfigActive(ConfigBase.FALSIFIER_WEREWOLF_EVERY_OTHER_DAY)) {
            return;
        }

        BukkitUtils.scheduleSyncDelayedTask(game, this::proposeRoles,
                Math.max(1, game.getConfig().getTimerValue(TimerBase.DAY_DURATION) - 60) * 20L);
    }

    private void proposeRoles() {

        if (!this.getPlayerWW().isState(StatePlayer.ALIVE) || !this.isAbilityEnabled()) return;

        List<String> roles = game.getAlivePlayersWW()
                .stream()
                .map(IPlayerWW::getRole)
                .filter(role -> !role.isWereWolf())
                .map(IRole::getKey)
                .filter(key -> !this.rejectedRoles.contains(key))
                .distinct()
                .collect(Collectors.toList());

        if (roles.isEmpty()) return;

        Collections.shuffle(roles, game.getRandom());

        this.proposedRoles.clear();
        this.proposedRoles.addAll(roles.subList(0, Math.min(2, roles.size())));
        this.setPower(true);

        this.getPlayerWW().sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.falsifier_werewolf.choose");
        this.proposedRoles.forEach(key -> this.getPlayerWW().sendMessage(
                VersionUtils.getVersionUtils().createClickableText(
                        game.translate(Prefix.GREEN, "werewolf.roles.falsifier_werewolf.click",
                                Formatter.role(game.translate(key))),
                        String.format("/ww %s %s", game.translate("werewolf.roles.falsifier_werewolf.command"), key),
                        ClickEvent.Action.RUN_COMMAND,
                        game.translate(key))));
    }

    @GameEventHandler
    @RequireAlive
    public void onDay(DayEvent event) {

        if (!isAbilityEnabled()) {
            this.setPower(false);
            this.proposedRoles.clear();
            this.setDisplayCamp(Camp.WEREWOLF.getKey());
            this.setDisplayRole(this.getKey());
            this.addAuraModifier(new AuraModifier(this.getKey(), Aura.DARK, 1, false));
            return;
        }

        // Sans choix de sa part, un des deux rôles est pris au hasard
        if (!this.proposedRoles.isEmpty()) {
            this.chooseRole(this.proposedRoles.get(game.getRandom().nextInt(this.proposedRoles.size())));
        }
    }

    public boolean isProposed(String key) {
        return this.proposedRoles.contains(key);
    }

    public void chooseRole(String key) {

        this.setPower(false);
        this.proposedRoles.stream().filter(role -> !role.equals(key)).forEach(this.rejectedRoles::add);
        this.proposedRoles.clear();

        IRole role = game.getAlivePlayersWW().stream()
                .map(IPlayerWW::getRole)
                .filter(role1 -> role1.isKey(key))
                .findFirst()
                .orElse(null);

        // Le dernier joueur qui avait ce rôle est mort entre-temps
        if (role == null) return;

        NewDisplayRole newDisplayRole = new NewDisplayRole(this.getPlayerWW(), role.getKey(), role.getCamp().getKey());
        GameEvents.call(newDisplayRole);

        if (newDisplayRole.isCancelled()) {
            this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
            setDisplayCamp(Camp.WEREWOLF.getKey());
            setDisplayRole(RoleBase.FALSIFIER_WEREWOLF);
            this.addAuraModifier(new AuraModifier(this.getKey(), Aura.DARK, 1, false));
        } else {
            setDisplayRole(role.getKey());
            setDisplayCamp(newDisplayRole.getNewDisplayCamp());
            this.addAuraModifier(new AuraModifier(this.getKey(), role.getDefaultAura(), 1, false));
        }
        this.getPlayerWW().sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.falsifier_werewolf.display_role_message",
                Formatter.role(game.translate(getDisplayRole())));
    }

    @Override
    public void setPower(boolean power) {
        this.power = power;
    }

    @Override
    public boolean hasPower() {
        return this.power;
    }

    @Override
    public @NotNull String getDescription() {

        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.falsifier_werewolf.description"))
                .setEffects(game.translate("werewolf.description.werewolf"))
                .addExtraLines(game.translate("werewolf.roles.falsifier_werewolf.role",
                        Formatter.role(game.translate(this.getDisplayRole()))))
                .build();
    }

    @Override
    public void recoverPower() {

    }
}
