package fr.ph1lou.werewolfplugin.random_events;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.RandomEvent;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.events.random_events.GrumpyBearEvent;
import fr.ph1lou.werewolfapi.events.roles.bear_trainer.GrowlEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.utils.EventUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Spec « Ours mal léché » (nécessite le Montreur d'Ours) : lorsque l'Ours grogne, il grogne
 * une fois de plus ou une fois de moins que prévu. Le sens (+1 / -1) est tiré au sort à chaque
 * épisode (un épisode = deux cycles jour/nuit, il commence aux jours impairs).
 */
@RandomEvent(key = GrumpyBear.KEY, loreKey = "werewolf.random_events.grumpy_bear.description")
public class GrumpyBear extends ListenerWerewolf {

    public static final String KEY = "werewolf.random_events.grumpy_bear.name";

    private boolean oneMore;

    public GrumpyBear(WereWolfAPI game) {
        super(game);
        this.oneMore = game.getRandom().nextBoolean();
    }

    @GameEventHandler
    public void onDay(DayEvent event) {
        if (event.getNumber() % 2 == 1) {
            this.oneMore = this.getGame().getRandom().nextBoolean();
        }
    }

    /**
     * Priorité HIGH : avant que le Montreur d'Ours (HIGHEST) n'affiche les grognements.
     */
    @GameEventHandler(priority = HandlerPriority.HIGH, ignoreCancelled = true)
    public void onGrowl(GrowlEvent event) {

        WereWolfAPI game = this.getGame();
        Set<IPlayerWW> growled = event.getPlayerWWS();

        if (this.oneMore) {
            List<IPlayerWW> others = game.getAlivePlayersWW().stream()
                    .filter(playerWW -> !growled.contains(playerWW))
                    .filter(playerWW -> !playerWW.equals(event.getPlayerWW()))
                    .collect(Collectors.toList());
            if (!others.isEmpty() && EventUtils.callCancellable(new GrumpyBearEvent(event.getPlayerWW(), 1))) {
                growled.add(others.get(game.getRandom().nextInt(others.size())));
            }
        } else if (!growled.isEmpty() && EventUtils.callCancellable(new GrumpyBearEvent(event.getPlayerWW(), -1))) {
            List<IPlayerWW> current = new ArrayList<>(growled);
            growled.remove(current.get(game.getRandom().nextInt(current.size())));
        }
    }
}
