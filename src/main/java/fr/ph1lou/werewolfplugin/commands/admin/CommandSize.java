package fr.ph1lou.werewolfplugin.commands.admin;

import fr.ph1lou.werewolfapi.annotations.AdminCommand;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.commands.IPlayerCommand;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.ChatMessage;
import fr.ph1lou.werewolfapi.platform.GameWorld;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.Position;
import fr.ph1lou.werewolfapi.player.utils.Formatter;

@AdminCommand(key = "werewolf.commands.admin.size.command",
        descriptionKey = "werewolf.commands.admin.size.description",
        argNumbers = 0,
        statesGame = StateGame.LOBBY,
        moderatorAccess = true)
public class CommandSize implements IPlayerCommand {


    @Override
    public void execute(WereWolfAPI game, OnlinePlayer player, String[] args) {

        GameWorld world = game.getMapManager().getGameWorld();

        player.sendMessage(game.translate(Prefix.YELLOW, "werewolf.commands.admin.size.begin"));
        int size = world.getBiomeSize(world.getSpawn());
        player.sendMessage(game.translate(Prefix.GREEN, "werewolf.commands.admin.size.result",
                Formatter.number(size)));

        ChatMessage msg = ChatMessage.runCommand(game.translate(Prefix.YELLOW, "werewolf.commands.admin.size.change"),
                String.format("/a %s", game.translate("werewolf.commands.admin.change.command")));
        player.sendMessage(msg);
    }
}
