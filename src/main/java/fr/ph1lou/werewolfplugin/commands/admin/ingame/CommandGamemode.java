package fr.ph1lou.werewolfplugin.commands.admin.ingame;

import fr.ph1lou.werewolfapi.annotations.AdminCommand;
import fr.ph1lou.werewolfapi.annotations.IntArg;
import fr.ph1lou.werewolfapi.annotations.Params;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.commands.CommandContext;
import fr.ph1lou.werewolfapi.commands.IParameterizedPlayerCommand;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.PlayerMode;
import fr.ph1lou.werewolfapi.player.utils.Formatter;

import java.util.UUID;

@AdminCommand(key = "werewolf.commands.admin.gamemode.command",
        descriptionKey = "werewolf.commands.admin.gamemode.description",
        moderatorAccess = true,
        argNumbers = 1,
        args = @Params(integers = @IntArg(index = 0)))
public class CommandGamemode implements IParameterizedPlayerCommand {

    @Override
    public void execute(WereWolfAPI game, OnlinePlayer player, CommandContext ctx) {

        UUID uuid = player.getUniqueId();
        int gamemode = ctx.intValue(0);
        PlayerMode mode = PlayerMode.ADVENTURE;
        if (gamemode == 0) {
            mode = PlayerMode.SURVIVAL;
        } else if (gamemode == 1) {
            mode = PlayerMode.CREATIVE;
        } else if (gamemode == 3) {
            mode = PlayerMode.SPECTATOR;
        }

        player.setMode(mode);
        String message = game.translate(Prefix.YELLOW, "werewolf.commands.admin.gamemode.send",
                Formatter.player(player.getName()),
                Formatter.number(gamemode));

        game.getModerationManager().alertHostsAndModerators(message);
        if (!game.getModerationManager().isStaff(uuid)) {
            player.sendMessage(message);
        }
    }
}
