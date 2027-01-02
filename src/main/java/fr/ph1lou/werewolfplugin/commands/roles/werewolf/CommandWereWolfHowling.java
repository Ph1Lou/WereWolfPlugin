package fr.ph1lou.werewolfplugin.commands.roles.werewolf;

import fr.ph1lou.werewolfapi.annotations.RoleCommand;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.commands.CommandContext;
import fr.ph1lou.werewolfapi.commands.IParameterizedCommandRole;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.events.werewolf.WereWolfCanHowlingEvent;
import fr.ph1lou.werewolfapi.events.werewolf.WereWolfHowlingEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.Position;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;

@RoleCommand(key = "werewolf.configurations.werewolf_howling.command",
        roleKeys = {},
        statesPlayer = StatePlayer.ALIVE,
        statesGame = StateGame.GAME,
        argNumbers = {})
public class CommandWereWolfHowling implements IParameterizedCommandRole {

    @Override
    public void execute(WereWolfAPI game, IPlayerWW playerWW, CommandContext commandContext) {

        WereWolfCanHowlingEvent wereWolfCanHowlingEvent = new WereWolfCanHowlingEvent(playerWW);

        GameEvents.call(wereWolfCanHowlingEvent);

        if (!wereWolfCanHowlingEvent.isCanHowling()) {
            playerWW.sendMessageWithKey(Prefix.RED, "werewolf.configurations.werewolf_howling.not_allowed");
            return;
        }


        Position location = playerWW.getPosition();

        game.getAlivePlayersWW()
                .stream().filter(playerWW1 -> !playerWW1.equals(playerWW))
                .forEach(playerWW1 -> GameEvents.call(new WereWolfHowlingEvent(playerWW, playerWW1, location)));

        int numberOfNearWolves = (int) game.getAlivePlayersWW()
                .stream()
                .filter(playerWW1 -> !playerWW1.equals(playerWW))
                .filter(playerWW1 -> playerWW1.getRole().isWereWolf())
                .filter(playerWW1 -> playerWW1.distance(playerWW) < 50)
                .count();

        playerWW.sendMessageWithKey(Prefix.GREEN,
                "werewolf.configurations.werewolf_howling.message",
                Formatter.number(numberOfNearWolves));

    }
}
