package fr.ph1lou.werewolfplugin.commands.admin.ingame;

import fr.ph1lou.werewolfapi.annotations.AdminCommand;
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

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@AdminCommand(key = "werewolf.commands.admin.group.command",
        descriptionKey = "werewolf.commands.admin.group.description",
        moderatorAccess = true,
        argNumbers = {0, 1},
        statesGame = StateGame.GAME,
        args = @Params(players = @PlayerArg(index = 0, states = { StatePlayer.ALIVE }, required = false)))
public class CommandGroup implements IParameterizedPlayerCommand {

    @Override
    public void execute(WereWolfAPI game, OnlinePlayer player, CommandContext ctx) {

        OnlinePlayer playerArg = ctx.has(0) ? GameServer.getPlayer(ctx.player(0).getUUID()) : null;

        List<OnlinePlayer> players = new ArrayList<>(GameServer.getOnlinePlayers());

        if (playerArg != null) {
            int d = 20;
            Position location = playerArg.getPosition();

            players = players.stream().filter(p -> {
                IPlayerWW playerWW1 = game.getPlayerWW(p.getUniqueId()).orElse(null);

                if (playerWW1 != null && playerWW1.isState(StatePlayer.ALIVE)) {
                    if (p.getWorld().equals(playerArg.getWorld())) {
                        return p.getPosition().distance(location) <= d;
                    }
                }
                return false;
            }).collect(Collectors.toList());
        }

        for (OnlinePlayer p : players) {
            p.sendTitle(game.translate("werewolf.commands.admin.group.top_title"), game.translate("werewolf.commands.admin.group.bot_title",
                    Formatter.number(game.getGroup())), 20, 60, 20);
            p.sendMessage(game.translate(Prefix.YELLOW, "werewolf.commands.admin.group.respect_limit",
                    Formatter.number(game.getGroup())));
        }
    }
}
