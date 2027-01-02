package fr.ph1lou.werewolfplugin.commands.utilities;

import fr.ph1lou.werewolfapi.annotations.PlayerCommand;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.commands.IPlayerCommand;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.game.IModerationManager;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.ChatMessage;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.player.utils.Formatter;

import java.util.UUID;

@PlayerCommand(key = "werewolf.commands.player.anonymous_chat.command",
        descriptionKey = "werewolf.commands.player.anonymous_chat.description",
        statesGame = { StateGame.START, StateGame.GAME },
        statesPlayer = StatePlayer.ALIVE)
public class CommandAnonymeChat implements IPlayerCommand {

    @Override
    public void execute(WereWolfAPI game, OnlinePlayer player, String[] args) {

        StringBuilder sb = new StringBuilder();


        if (args.length == 0) {
            player.sendMessage(game.translate(Prefix.RED, "werewolf.commands.player.anonymous_chat.empty"));
            return;
        }


        for (String w : args) {
            sb.append(w).append(" ");
        }
        IModerationManager moderationManager = game.getModerationManager();

        if (args.length > 2 && args[0].charAt(0) == '?') {

            if (moderationManager.getHosts().contains(player.getUniqueId())) {
                try{
                    UUID uuid = UUID.fromString(args[1]);
                    OnlinePlayer player1 = GameServer.getPlayer(uuid);
                    if (player1 != null) {
                        String response = sb.substring(args[0].length() + args[1].length() + 2);
                        player1.sendMessage(game.translate("werewolf.commands.player.message.received",
                                Formatter.player(player.getName()),
                                Formatter.format("&message&", response)));
                        player.sendMessage(game.translate("werewolf.commands.player.message.send",
                                Formatter.player(game.translate("werewolf.commands.player.anonymous_chat.anonyme")),
                                Formatter.format("&message&", response)));
                    }
                }
                catch (IllegalArgumentException ignored){
                }

            }
            return;
        }

        int i = 0;

        for (UUID uuid : moderationManager.getModerators()) {
            OnlinePlayer player1 = GameServer.getPlayer(uuid);

            if (player1 != null) {
                ChatMessage anonymizeMessage = ChatMessage.suggestCommand(game.translate("werewolf.commands.player.anonymous_chat.send",
                        Formatter.player(player.getName()),
                        Formatter.format("&message&", sb.toString())),
                        String.format("/tell %s", player.getName()));
                player1.sendMessage(anonymizeMessage);
                i++;
            }
        }

        if (i == 0) {
            for (UUID uuid : moderationManager.getHosts()) {
                OnlinePlayer player1 = GameServer.getPlayer(uuid);

                if (player1 != null) {
                    ChatMessage anonymeMessage =
                            ChatMessage.suggestCommand(game.translate(
                                            "werewolf.commands.player.anonymous_chat.send",
                                            Formatter.player(game.translate("werewolf.commands.player.anonymous_chat.anonyme")),
                                            Formatter.format("&message&", sb.toString())),
                                    String.format("/ww %s ? %s ",
                                            game.translate("werewolf.commands.player.anonymous_chat.command"),
                                            player.getUniqueId())
                            );
                    player1.sendMessage(anonymeMessage);
                    i++;
                }
            }
        }

        if (i == 0) {
            player.sendMessage(game.translate(Prefix.RED, "werewolf.commands.player.anonymous_chat.failure"));
        } else
            player.sendMessage(game.translate("werewolf.commands.player.message.send",
                    Formatter.player(game.translate("werewolf.commands.admin.moderator.name")),
                    Formatter.format("&message&", sb.toString())));


    }
}
