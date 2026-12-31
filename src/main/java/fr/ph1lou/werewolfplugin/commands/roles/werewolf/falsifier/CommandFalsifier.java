package fr.ph1lou.werewolfplugin.commands.roles.werewolf.falsifier;

import fr.ph1lou.werewolfapi.annotations.RoleCommand;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.commands.ICommandRole;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfplugin.roles.werewolfs.FalsifierWereWolf;

@RoleCommand(key = "werewolf.roles.falsifier_werewolf.command",
        roleKeys = RoleBase.FALSIFIER_WEREWOLF,
        requiredPower = true,
        autoCompletion = false,
        argNumbers = 1)
public class CommandFalsifier implements ICommandRole {

    @Override
    public void execute(WereWolfAPI game, IPlayerWW playerWW, String[] args) {

        FalsifierWereWolf falsifier = (FalsifierWereWolf) playerWW.getRole();

        if (falsifier.isProposed(args[0])) {
            falsifier.chooseRole(args[0]);
        }
    }
}
