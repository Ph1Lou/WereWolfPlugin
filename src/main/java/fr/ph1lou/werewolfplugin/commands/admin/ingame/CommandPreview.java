package fr.ph1lou.werewolfplugin.commands.admin.ingame;

import fr.ph1lou.werewolfapi.annotations.AdminCommand;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.commands.IPlayerCommand;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.game.IMapManager;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;

@AdminCommand(key = "werewolf.commands.admin.preview.command",
        descriptionKey = "werewolf.commands.admin.preview.description",
        statesGame = StateGame.LOBBY,
        argNumbers = 0,
        moderatorAccess = true)
public class CommandPreview implements IPlayerCommand {

    @Override
    public void execute(WereWolfAPI game, OnlinePlayer player, String[] args) {

        IMapManager mapManager = game.getMapManager();

        if (player.getWorld().equals(game.getMapManager().getGameWorld())) {
            player.teleport(GameServer.getLobbyWorld().getSpawn());
            player.sendMessage(game.translate(Prefix.YELLOW, "werewolf.commands.admin.preview.lobby"));
        } else {
            player.teleport(game.getMapManager().getGameWorld().getSpawn());
            player.sendMessage(game.translate(Prefix.YELLOW, "werewolf.commands.admin.preview.map"));
        }


    }
}
