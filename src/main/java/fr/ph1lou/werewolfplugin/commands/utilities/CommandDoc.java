package fr.ph1lou.werewolfplugin.commands.utilities;

import fr.ph1lou.werewolfapi.annotations.PlayerCommand;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.commands.IPlayerCommand;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.ChatMessage;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;

@PlayerCommand(key = "werewolf.commands.player.doc.command",
        descriptionKey = "werewolf.commands.player.doc.description",
        argNumbers = 0)
public class CommandDoc implements IPlayerCommand {

    @Override
    public void execute(WereWolfAPI game, OnlinePlayer player, String[] args) {

        ChatMessage textComponent1 = ChatMessage.openUrl(game.translate(Prefix.ORANGE, "werewolf.commands.player.doc.link"),
                game.translate("werewolf.description.doc"));

        player.sendMessage(textComponent1);
    }
}
