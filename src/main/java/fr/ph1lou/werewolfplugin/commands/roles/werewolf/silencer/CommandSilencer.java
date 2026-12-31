package fr.ph1lou.werewolfplugin.commands.roles.werewolf.silencer;

import fr.ph1lou.werewolfapi.annotations.Params;
import fr.ph1lou.werewolfapi.annotations.PlayerArg;
import fr.ph1lou.werewolfapi.annotations.RoleCommand;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.commands.CommandContext;
import fr.ph1lou.werewolfapi.commands.IParameterizedCommandRole;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfplugin.roles.werewolfs.SilencerWerewolf;

@RoleCommand(key = "werewolf.roles.silencer_werewolf.command",
        roleKeys = RoleBase.SILENCER_WEREWOLF,
        requiredPower = true,
        argNumbers = 1,
        args = @Params(players = @PlayerArg(index = 0, states = { StatePlayer.ALIVE }, excludeSelf = true)))
public class CommandSilencer implements IParameterizedCommandRole {

    @Override
    public void execute(WereWolfAPI game, IPlayerWW playerWW, CommandContext ctx) {

        SilencerWerewolf silencer = (SilencerWerewolf) playerWW.getRole();
        IPlayerWW target = ctx.player(0);

        silencer.setPower(false);
        silencer.addAffectedPlayer(target);

        playerWW.sendMessageWithKey(Prefix.GREEN, "werewolf.roles.silencer_werewolf.perform",
                Formatter.player(target.getName()));

        // Spec : tous les Loups-Garous sont notifiés du joueur ciblé
        game.getAlivePlayersWW().stream()
                .filter(wolf -> !wolf.equals(playerWW))
                .filter(wolf -> wolf.getRole().isWereWolf())
                .forEach(wolf -> wolf.sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.silencer_werewolf.wolves_notified",
                        Formatter.player(target.getName())));
    }
}
