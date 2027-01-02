package fr.ph1lou.werewolfplugin.commands.admin;

import fr.ph1lou.werewolfapi.annotations.AdminCommand;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.commands.IPlayerCommand;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;

@AdminCommand(key = "werewolf.commands.admin.change.command",
        descriptionKey = "werewolf.commands.admin.change.description",
        statesGame = StateGame.LOBBY,
        argNumbers = 0)
public class CommandChange implements IPlayerCommand {

    @Override
    public void execute(WereWolfAPI game, OnlinePlayer player, String[] args) {

        player.sendMessage(game.translate(Prefix.YELLOW, "werewolf.commands.admin.change.in_progress"));
        game.getMapManager().loadMap();
        player.sendMessage(game.translate(Prefix.GREEN, "werewolf.commands.admin.change.finished"));

    }
}
