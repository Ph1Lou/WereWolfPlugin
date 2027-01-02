package fr.ph1lou.werewolfplugin.commands.roles.villager.illusionist;

import fr.ph1lou.werewolfapi.annotations.RoleCommand;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.commands.CommandContext;
import fr.ph1lou.werewolfapi.commands.IParameterizedCommandRole;
import fr.ph1lou.werewolfapi.events.roles.illusionist.IllusionistActivatePowerEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfplugin.roles.villagers.Illusionist;

@RoleCommand(key = "werewolf.roles.illusionist.command",
        roleKeys = RoleBase.ILLUSIONIST,
        argNumbers = 0,
        requiredPower = true)
public class CommandIllusionist implements IParameterizedCommandRole {

    @Override
    public void execute(WereWolfAPI game, IPlayerWW playerWW, CommandContext commandContext) {

        Illusionist illusionist = (Illusionist) playerWW.getRole();

        illusionist.setPower(false);

        IllusionistActivatePowerEvent event = new IllusionistActivatePowerEvent(playerWW);
        GameEvents.call(event);

        if (event.isCancelled()) {
            playerWW.sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
            return;
        }

        illusionist.setWait(true);
        playerWW.sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.illusionist.perform");
    }
}
