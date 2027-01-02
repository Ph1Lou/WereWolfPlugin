package fr.ph1lou.werewolfplugin.random_events;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.RandomEvent;
import fr.ph1lou.werewolfapi.annotations.Timer;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.events.game.timers.RepartitionEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Spec « Exposed Inversé » : cinq joueurs voient leur pseudo affiché dans le chat à côté d'un
 * rôle, qui est celui de l'un d'entre eux.
 * La spec ne donne pas le moment de déclenchement : on reprend le principe de l'Exposed
 * (un déclenchement dans une période réglable après l'annonce des rôles).
 */
@RandomEvent(key = ReverseExposed.KEY, loreKey = "werewolf.random_events.reverse_exposed.description",
        timers = {@Timer(key = ReverseExposed.TIMER_START, defaultValue = 50 * 60, meetUpValue = 15 * 60, step = 30),
                @Timer(key = ReverseExposed.PERIOD, defaultValue = 20 * 60, meetUpValue = 10 * 60, step = 30)})
public class ReverseExposed extends ListenerWerewolf {

    public static final String KEY = "werewolf.random_events.reverse_exposed.name";
    public static final String TIMER_START = "werewolf.random_events.reverse_exposed.timer_start";
    public static final String PERIOD = "werewolf.random_events.reverse_exposed.period";
    private static final int PLAYERS = 5;

    public ReverseExposed(WereWolfAPI game) {
        super(game);
    }

    @GameEventHandler(ignoreCancelled = true)
    public void onRepartition(RepartitionEvent event) {
        WereWolfAPI game = this.getGame();
        long delay = (long) (20L * game.getConfig().getTimerValue(TIMER_START)
                             + game.getRandom().nextDouble() * game.getConfig().getTimerValue(PERIOD) * 20);
        BukkitUtils.scheduleSyncDelayedTask(game, () -> {
            if (this.isRegister()) {
                this.announce();
                this.register(false);
            }
        }, delay);
    }

    private void announce() {

        WereWolfAPI game = this.getGame();
        List<IPlayerWW> players = new ArrayList<>(game.getAlivePlayersWW());

        if (players.size() < PLAYERS) {
            return;
        }

        Collections.shuffle(players, game.getRandom());
        List<IPlayerWW> chosen = new ArrayList<>(players.subList(0, PLAYERS));
        IPlayerWW owner = chosen.get(game.getRandom().nextInt(PLAYERS));
        Collections.shuffle(chosen, game.getRandom());

        GameServer.broadcast(game.translate(Prefix.LIGHT_BLUE, "werewolf.random_events.reverse_exposed.message",
                Formatter.role(game.translate(owner.getRole().getDisplayRole())),
                Formatter.format("&players&", chosen.stream()
                        .map(IPlayerWW::getName)
                        .collect(Collectors.joining(", ")))));
    }
}
