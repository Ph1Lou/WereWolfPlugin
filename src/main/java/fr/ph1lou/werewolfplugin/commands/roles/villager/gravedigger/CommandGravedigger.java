package fr.ph1lou.werewolfplugin.commands.roles.villager.gravedigger;

import fr.ph1lou.werewolfapi.annotations.RoleCommand;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.commands.CommandContext;
import fr.ph1lou.werewolfapi.commands.IParameterizedCommandRole;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfplugin.roles.villagers.Gravedigger;

/**
 * /lg fossoyer : une fois par épisode, le Fossoyeur traque le prochain joueur dont la mort sera annoncée.
 */
@RoleCommand(key = "werewolf.roles.gravedigger.command",
        roleKeys = RoleBase.GRAVEDIGGER,
        requiredPower = true,
        argNumbers = 0)
public class CommandGravedigger implements IParameterizedCommandRole {

    @Override
    public void execute(WereWolfAPI game, IPlayerWW playerWW, CommandContext commandContext) {

        if (!(playerWW.getRole() instanceof Gravedigger)) return;

        Gravedigger gravedigger = (Gravedigger) playerWW.getRole();

        if (!gravedigger.startTracking()) {
            playerWW.sendMessageWithKey(Prefix.RED, "werewolf.roles.gravedigger.already_tracking");
            return;
        }

        playerWW.sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.gravedigger.tracking_pending");
    }
}
