package fr.ph1lou.werewolfplugin.commands.admin.ingame;

import fr.ph1lou.werewolfapi.annotations.AdminCommand;
import fr.ph1lou.werewolfapi.annotations.Params;
import fr.ph1lou.werewolfapi.annotations.PlayerBukkitArg;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.commands.CommandContext;
import fr.ph1lou.werewolfapi.commands.IParameterizedPlayerCommand;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.events.UpdateNameTagEvent;
import fr.ph1lou.werewolfapi.events.game.permissions.ModeratorEvent;
import fr.ph1lou.werewolfapi.game.IModerationManager;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.PlayerMode;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfplugin.game.GameManager;

import java.util.UUID;

@AdminCommand(key = "werewolf.commands.admin.moderator.command",
        descriptionKey = "",
        argNumbers = 1,
        args = @Params(bukkitPlayers = @PlayerBukkitArg(index = 0)))
public class CommandModerator implements IParameterizedPlayerCommand {


    @Override
    public void execute(WereWolfAPI game, OnlinePlayer player, CommandContext ctx) {


        IModerationManager moderationManager = game.getModerationManager();
        OnlinePlayer moderator = ctx.onlinePlayer(0);

        UUID argUUID = moderator.getUniqueId();
        IPlayerWW playerWW1 = game.getPlayerWW(argUUID).orElse(null);

        if (moderationManager.getModerators().contains(argUUID)) {
            GameServer.broadcast(game.translate(Prefix.RED, "werewolf.commands.admin.moderator.remove",
                    Formatter.player(moderator.getName())));
            moderationManager.getModerators().remove(argUUID);

            if (game.isState(StateGame.LOBBY)) {
                ((GameManager) game).finalJoin(moderator);
            }
            GameEvents.call(new ModeratorEvent(argUUID, false));
            GameEvents.call(new UpdateNameTagEvent(moderator));
            return;
        }

        if (!game.isState(StateGame.LOBBY)) {
            if (playerWW1 != null && !playerWW1.isState(StatePlayer.DEATH)) {
                player.sendMessage(game.translate(Prefix.RED, "werewolf.commands.admin.moderator.player_living"));
                return;
            }
        } else {
            if (playerWW1 != null) {
                ((GameManager) game).remove(argUUID);
            } else {
                moderationManager.getQueue().remove(argUUID);
            }
            game.getModerationManager().checkQueue();
        }
        moderator.setMode(PlayerMode.SPECTATOR);
        moderationManager.addModerator(argUUID);
        GameServer.broadcast(game.translate(Prefix.GREEN, "werewolf.commands.admin.moderator.add",
                Formatter.player(moderator.getName())));
        GameEvents.call(new ModeratorEvent(argUUID, true));
        GameEvents.call(new UpdateNameTagEvent(moderator));
    }
}
