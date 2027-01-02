package fr.ph1lou.werewolfplugin.commands.admin.ingame;

import fr.ph1lou.werewolfapi.annotations.AdminCommand;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.commands.IPlayerCommand;
import fr.ph1lou.werewolfapi.game.IModerationManager;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfplugin.utils.AsyncTeleport;

import java.util.UUID;

@AdminCommand(key = "werewolf.commands.admin.teleportation.command",
        descriptionKey = "werewolf.commands.admin.teleportation.description",
        argNumbers = {1, 2},
        moderatorAccess = true)
public class CommandTP implements IPlayerCommand {

    @Override
    public void execute(WereWolfAPI game, OnlinePlayer player, String[] args) {

        UUID uuid = player.getUniqueId();
        OnlinePlayer playerArg1 = GameServer.getPlayer(args[0]);
        IModerationManager moderationManager = game.getModerationManager();


        if (args.length == 1) {

            if (args[0].equals("@a")) {

                GameServer.getOnlinePlayers()
                        .forEach(player1 ->
                                player.performCommand("a tp " + player1.getName()));
                return;
            }

            if (playerArg1 == null) {
                player.sendMessage(game.translate(Prefix.RED, "werewolf.check.offline_player"));
                return;
            }
            AsyncTeleport.teleport(player, playerArg1.getPosition());

            String message = game.translate(Prefix.YELLOW, "werewolf.commands.admin.teleportation.send",
                    Formatter.format("&player1&", player.getName()),
                    Formatter.format("&player2&", playerArg1.getName()));
            moderationManager.alertHostsAndModerators(message);
            if (!moderationManager.isStaff(uuid)) {
                player.sendMessage(message);
            }
            return;
        }

        if (args[0].equals("@a")) {

            GameServer.getOnlinePlayers()
                    .forEach(player1 -> player.performCommand("a tp " + player1.getName() + " " + args[1]));
            return;
        }

        if (args[1].equals("@a")) {

            GameServer.getOnlinePlayers()
                    .forEach(player1 -> player.performCommand("a tp " + args[0] + " " + player1.getName()));
            return;
        }

        OnlinePlayer playerArg2 = GameServer.getPlayer(args[1]);

        if (playerArg2 == null || playerArg1 == null) {
            player.sendMessage(game.translate(Prefix.RED, "werewolf.check.offline_player"));
            return;
        }
        AsyncTeleport.teleport(playerArg1, playerArg2.getPosition());

        String message = game.translate(Prefix.YELLOW, "werewolf.commands.admin.teleportation.send",
                Formatter.format("&player1&", playerArg1.getName()),
                Formatter.format("&player2&", playerArg2.getName()));
        moderationManager.alertHostsAndModerators(message);
        if (!moderationManager.isStaff(uuid)) {
            player.sendMessage(message);
        }

    }

}
