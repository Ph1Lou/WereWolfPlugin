package fr.ph1lou.werewolfplugin.commands.admin.ingame;

import fr.ph1lou.werewolfapi.annotations.AdminCommand;
import fr.ph1lou.werewolfapi.annotations.IntArg;
import fr.ph1lou.werewolfapi.annotations.Params;
import fr.ph1lou.werewolfapi.annotations.PlayerArg;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.commands.CommandContext;
import fr.ph1lou.werewolfapi.commands.IParameterizedPlayerCommand;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.Position;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;

@AdminCommand(key = "werewolf.commands.admin.tp_group.command",
        descriptionKey = "werewolf.commands.admin.tp_group.description",
        argNumbers = {1, 2},
        moderatorAccess = true,
        statesGame = StateGame.GAME,
        args = @Params(
                players = @PlayerArg(index = 0, states = { StatePlayer.ALIVE }),
                integers = @IntArg(index = 1, required = false)))
public class CommandTPGroup implements IParameterizedPlayerCommand {

    @Override
    public void execute(WereWolfAPI game, OnlinePlayer player, CommandContext ctx) {

        IPlayerWW playerWW = ctx.player(0);
        OnlinePlayer playerArg = GameServer.getPlayer(playerWW.getUUID());
        String playerName = player.getName();

        if (playerArg == null) {
            player.sendMessage(game.translate(Prefix.RED, "werewolf.check.offline_player"));
            return;
        }

        int d = ctx.has(1) ? ctx.intValue(1) : 20;
        int size = game.getGroup();
        double r = Math.random() * 2 * Math.PI;

        Position location = playerArg.getPosition();
        StringBuilder sb = new StringBuilder();

        for (OnlinePlayer p : GameServer.getOnlinePlayers()) {
            IPlayerWW playerWW1 = game.getPlayerWW(p.getUniqueId()).orElse(null);

            if (size > 0 && playerWW1 != null && playerWW1.isState(StatePlayer.ALIVE)) {
                if (p.getWorld().equals(playerArg.getWorld())) {
                    if (p.getPosition().distance(location) <= d) {
                        size--;
                        sb.append(p.getName()).append(" ");
                        playerWW1.sendMessageWithKey(Prefix.YELLOW, "werewolf.commands.admin.tp_group.perform",
                                Formatter.player(playerName));
                        game.getMapManager().transportation(playerWW1, r);
                    }
                }
            }
        }
        GameServer.sendConsoleMessage(game.translate(Prefix.YELLOW, "werewolf.commands.admin.tp_group.broadcast",
                Formatter.format("&players&", sb.toString()),
                Formatter.player(playerName)));
    }
}
