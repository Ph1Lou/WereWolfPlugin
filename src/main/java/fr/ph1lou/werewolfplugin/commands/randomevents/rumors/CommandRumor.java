package fr.ph1lou.werewolfplugin.commands.randomevents.rumors;

import fr.ph1lou.werewolfapi.annotations.PlayerCommand;
import fr.ph1lou.werewolfapi.basekeys.EventBase;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.commands.IPlayerCommand;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.events.random_events.RumorsWriteEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;

import java.util.UUID;

@PlayerCommand(key = "werewolf.random_events.rumors.command", descriptionKey = "",
        statesGame = StateGame.GAME,
        statesPlayer = StatePlayer.ALIVE,
        autoCompletion = false)
public class CommandRumor implements IPlayerCommand {

    @Override
    public void execute(WereWolfAPI game, OnlinePlayer player, String[] args) {
        UUID uuid = player.getUniqueId();
        IPlayerWW playerWW = game.getPlayerWW(uuid).orElse(null);

        if (playerWW == null) {
            return;
        }

        if (args.length == 0) {
            player.sendMessage(game.translate(Prefix.RED, "werewolf.check.parameters", Formatter.number(1)));
            return;
        }

        game.getListenersManager().getRandomEvent(EventBase.RUMORS)
                .ifPresent(listenerWerewolf -> {
                    if (listenerWerewolf.isRegister()) {

                        StringBuilder sb = new StringBuilder();

                        for (String w : args) {
                            sb.append(w).append(" ");
                        }

                        RumorsWriteEvent event = new RumorsWriteEvent(playerWW, sb.toString());
                        GameEvents.call(event);

                        if (event.isCancelled()) {
                            playerWW.sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
                            return;
                        }

                        playerWW.sendMessageWithKey(Prefix.YELLOW, "werewolf.random_events.rumors.perform");
                    } else {
                        playerWW.sendMessageWithKey(Prefix.RED, "werewolf.random_events.rumors.no_rumor");
                    }
                });
    }
}
