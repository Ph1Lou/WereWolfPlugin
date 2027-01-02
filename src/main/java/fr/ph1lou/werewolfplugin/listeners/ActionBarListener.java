package fr.ph1lou.werewolfplugin.listeners;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.events.ActionBarEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.Utils;

import java.text.DecimalFormat;

public class ActionBarListener extends ListenerWerewolf {

    private final WereWolfAPI game;

    public ActionBarListener(WereWolfAPI game) {
        super(game);
        this.game = game;
    }


    @GameEventHandler(priority = HandlerPriority.LOW)
    public void onActionBarEvent(ActionBarEvent event) {

        if (game.isState(StateGame.LOBBY)) return;

        if (game.isState(StateGame.TRANSPORTATION)) return;

        OnlinePlayer player = GameServer.getPlayer(event.getPlayerUUID());

        if (player == null) return;

        int d = Utils.midDistance(player);
        event.getActionBar().append(game.translate("werewolf.action_bar.in_game",
                Formatter.format("&min&", d),
                Formatter.format("&max&", d + 300),
                Formatter.format("&height&", (int) Math.floor(player.getPosition().getY()))));
    }

    @GameEventHandler
    public void onActionBarEventLobby(ActionBarEvent event) {

        if (!game.isState(StateGame.LOBBY)) return;

        OnlinePlayer player = GameServer.getPlayer(event.getPlayerUUID());

        if (player == null) return;

        StringBuilder actionBar = event.getActionBar();
        if (game.getMapManager().getPercentageGenerated() == 0) {

            if (game.getModerationManager()
                    .checkAccessAdminCommand(
                            "werewolf.commands.admin.generation.command",
                            player,
                            false)) {
                actionBar.append(game.translate("werewolf.action_bar.generation"));
            }

            return;
        }


        if (game.getMapManager().getPercentageGenerated() < 100) {
            actionBar.append(game.translate("werewolf.action_bar.progress",
                    Formatter.format("&progress&", new DecimalFormat("0.0")
                            .format(game.getMapManager()
                                    .getPercentageGenerated()))));

            return;
        }
        actionBar.append(game.translate("werewolf.action_bar.complete"));
    }
}
