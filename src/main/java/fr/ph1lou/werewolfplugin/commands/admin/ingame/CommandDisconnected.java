package fr.ph1lou.werewolfplugin.commands.admin.ingame;

import fr.ph1lou.werewolfapi.annotations.AdminCommand;
import fr.ph1lou.werewolfapi.commands.IPlayerCommand;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.Utils;

@AdminCommand(key = "werewolf.commands.admin.disconnected.command",
        descriptionKey = "werewolf.commands.admin.disconnected.description",
        moderatorAccess = true,
        statesGame = {StateGame.START, StateGame.GAME},
        argNumbers = 0)
public class CommandDisconnected implements IPlayerCommand {

    @Override
    public void execute(WereWolfAPI game, OnlinePlayer player, String[] args) {


        for (IPlayerWW playerWW : game.getPlayersWW()) {
            OnlinePlayer player1 = GameServer.getPlayer(playerWW.getUUID());
            if (playerWW.isState(StatePlayer.ALIVE) && player1 == null) {
                player.sendMessage(game.translate("werewolf.commands.admin.disconnected.send",
                        Formatter.player(playerWW.getName()),
                        Formatter.timer(Utils.conversion(game.getTimer() - playerWW.getDisconnectedTime()))));
            }
        }
    }
}
