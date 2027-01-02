package fr.ph1lou.werewolfplugin.commands.roles.villager.info.analyst;

import java.util.stream.Collectors;
import java.util.Set;
import fr.ph1lou.werewolfapi.annotations.Params;
import fr.ph1lou.werewolfapi.annotations.PlayerArg;
import fr.ph1lou.werewolfapi.annotations.RoleCommand;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.commands.CommandContext;
import fr.ph1lou.werewolfapi.commands.IParameterizedCommandRole;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfapi.events.roles.analyst.AnalystEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.interfaces.IAffectedPlayers;
import fr.ph1lou.werewolfapi.role.interfaces.ILimitedUse;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfapi.utils.Utils;
import fr.ph1lou.werewolfplugin.roles.villagers.Analyst;

import java.util.Arrays;
import java.util.List;

@RoleCommand(key = "werewolf.roles.analyst.command_see",
        roleKeys = RoleBase.ANALYST,
        argNumbers = 1,
        requiredLimitedUse = 5,
        args = @Params(players = @PlayerArg(index = 0, states = { StatePlayer.ALIVE })))
public class CommandAnalystSee implements IParameterizedCommandRole {

    @Override
    public void execute(WereWolfAPI game, IPlayerWW playerWW, CommandContext ctx) {

        IRole analyst = playerWW.getRole();

        IPlayerWW playerWW1 = ctx.player(0);

        if (game.getConfig().getTimerValue(TimerBase.ANALYSE_DURATION) > 0) {
            playerWW.sendMessageWithKey(Prefix.RED, "werewolf.roles.analyst.timers.analyse_duration", Formatter.timer(Utils.conversion(game.getConfig().getTimerValue(TimerBase.ANALYSE_DURATION))));
            return;
        }

        List<UniversalPotionEffectType> effects = Arrays.asList(UniversalPotionEffectType.STRENGTH,
                UniversalPotionEffectType.RESISTANCE, UniversalPotionEffectType.WEAKNESS, UniversalPotionEffectType.SPEED,
                UniversalPotionEffectType.INVISIBILITY, UniversalPotionEffectType.ABSORPTION);

        if (((Analyst) analyst).isCoolDownDisabledPower()) {
            playerWW.sendMessageWithKey(Prefix.RED, "werewolf.roles.analyst.cooldown", Formatter.timer(Utils.conversion(game.getConfig().getTimerValue(TimerBase.DAY_DURATION))));
            return;
        }

        ((Analyst) analyst).setCoolDownDisabledPower(true);

        BukkitUtils.scheduleSyncDelayedTask(game, () -> ((Analyst) analyst).setCoolDownDisabledPower(false),
                game.getConfig().getTimerValue(TimerBase.DAY_DURATION) * 20L);


        ((ILimitedUse) analyst).setUse(((ILimitedUse) analyst).getUse() + 1);

        Set<UniversalPotionEffectType> activeEffects = getActiveEffects(playerWW1);

        AnalystEvent analystEvent = new AnalystEvent(playerWW, playerWW1,
                activeEffects.stream().anyMatch(effects::contains));

        GameEvents.call(analystEvent);

        if (analystEvent.isCancelled()) {
            playerWW.sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
            return;
        }

        if (analyst instanceof IAffectedPlayers) {
            ((IAffectedPlayers) analyst).addAffectedPlayer(playerWW1);
            // Spec : l'analyse porte sur les effets présents au moment de l'observation.
            ((Analyst) analyst).observe(playerWW1, activeEffects);
        }

        if (analystEvent.hasEffect()) {
            playerWW.sendMessageWithKey(Prefix.GREEN, "werewolf.roles.analyst.has_effects",
                    Formatter.player(playerWW1.getName()));
        } else {
            playerWW.sendMessageWithKey(Prefix.RED, "werewolf.roles.analyst.no_effects",
                    Formatter.player(playerWW1.getName()));
        }
    }

    private static Set<UniversalPotionEffectType> getActiveEffects(IPlayerWW playerWW) {

        Set<UniversalPotionEffectType> activeEffects = playerWW.getPotionModifiers()
                .stream()
                .filter(PotionModifier::isAdd)
                .map(PotionModifier::getPotionEffectType)
                .collect(Collectors.toSet());

        // L'Absorption d'une pomme d'or est un effet de Minecraft, que le plugin ne suit pas.
        OnlinePlayer player = GameServer.getPlayer(playerWW.getUUID());
        if (player != null && player.hasPotionEffect(UniversalPotionEffectType.ABSORPTION)) {
            activeEffects.add(UniversalPotionEffectType.ABSORPTION);
        }
        return activeEffects;
    }
}
