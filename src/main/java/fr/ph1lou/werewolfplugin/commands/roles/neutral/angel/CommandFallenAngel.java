package fr.ph1lou.werewolfplugin.commands.roles.neutral.angel;


import fr.ph1lou.werewolfapi.annotations.RoleCommand;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.commands.CommandContext;
import fr.ph1lou.werewolfapi.commands.IParameterizedCommandRole;
import fr.ph1lou.werewolfapi.enums.AngelForm;
import fr.ph1lou.werewolfapi.enums.Day;
import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfapi.events.roles.angel.AngelChoiceEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfplugin.roles.neutrals.Angel;

@RoleCommand(key = "werewolf.roles.angel.command_2",
        roleKeys = RoleBase.ANGEL,
        autoCompletion = false,
        argNumbers = 0)
public class CommandFallenAngel implements IParameterizedCommandRole {

    @Override
    public void execute(WereWolfAPI game, IPlayerWW playerWW, CommandContext commandContext) {

        Angel role = (Angel) playerWW.getRole();

        if (!role.isChoice(AngelForm.ANGEL)) {
            playerWW.sendMessageWithKey(Prefix.RED, "werewolf.check.power");
            return;
        }

        role.setChoice(AngelForm.FALLEN_ANGEL);
        GameEvents.call(new AngelChoiceEvent(playerWW, AngelForm.FALLEN_ANGEL));
        playerWW.sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.angel.angle_choice_click",
                Formatter.format("&form&", game.translate(RoleBase.FALLEN_ANGEL)),
                Formatter.timer(game, TimerBase.ANGEL_DURATION));

        if (game.isDay(Day.NIGHT)) {
            playerWW.addPotionModifier(PotionModifier.remove(UniversalPotionEffectType.RESISTANCE, playerWW.getRole().getKey(), 0));

        }
    }
}
