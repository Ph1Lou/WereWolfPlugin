package fr.ph1lou.werewolfplugin.random_events;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.RandomEvent;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.events.buildings.UrnVote1StartEvent;
import fr.ph1lou.werewolfapi.events.game.vote.VoteResultEvent;
import fr.ph1lou.werewolfapi.events.random_events.AuroraBorealisEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfapi.utils.EventUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Spec « Aurore Boréale » : après le premier vote, trois duos de joueurs ayant la même aura
 * sont envoyés dans le chat. Les trois auras ne sont pas forcément représentées et plusieurs
 * duos peuvent partager la même aura.
 */
@RandomEvent(key = AuroraBorealis.KEY, loreKey = "werewolf.random_events.aurora_borealis.description")
public class AuroraBorealis extends ListenerWerewolf {

    public static final String KEY = "werewolf.random_events.aurora_borealis.name";
    private static final int PAIRS = 3;

    private boolean triggered = false;

    public AuroraBorealis(WereWolfAPI game) {
        super(game);
    }

    @GameEventHandler
    public void onFirstUrnVote(UrnVote1StartEvent event) {
        WereWolfAPI game = this.getGame();
        long delay = (game.getConfig().getTimerValue(TimerBase.URN_VOTE_DURATION) + 2) * 20L;
        BukkitUtils.scheduleSyncDelayedTask(game, this::trigger, delay);
    }

    @GameEventHandler
    public void onFirstClassicVote(VoteResultEvent event) {
        BukkitUtils.scheduleSyncDelayedTask(this.getGame(), this::trigger, 40L);
    }

    private void trigger() {

        if (this.triggered || !this.isRegister()) {
            return;
        }
        this.triggered = true;

        WereWolfAPI game = this.getGame();

        Map<Aura, List<IPlayerWW>> byAura = new EnumMap<>(Aura.class);
        game.getAlivePlayersWW().forEach(playerWW -> byAura
                .computeIfAbsent(playerWW.getRole().getAura(), aura -> new ArrayList<>())
                .add(playerWW));

        List<List<IPlayerWW>> pairs = new ArrayList<>();
        for (List<IPlayerWW> players : byAura.values()) {
            Collections.shuffle(players, game.getRandom());
            for (int i = 0; i + 1 < players.size(); i += 2) {
                pairs.add(Arrays.asList(players.get(i), players.get(i + 1)));
            }
        }
        Collections.shuffle(pairs, game.getRandom());

        List<List<IPlayerWW>> announced = pairs.stream().limit(PAIRS).collect(Collectors.toList());

        if (announced.isEmpty() || !EventUtils.callCancellable(new AuroraBorealisEvent(announced))) {
            this.register(false);
            return;
        }

        GameServer.broadcast(game.translate(Prefix.LIGHT_BLUE, "werewolf.random_events.aurora_borealis.message"));
        announced.forEach(pair -> GameServer.broadcast(
                game.translate("werewolf.random_events.aurora_borealis.pair",
                        Formatter.format("&player1&", pair.get(0).getName()),
                        Formatter.format("&player2&", pair.get(1).getName()))));

        this.register(false);
    }
}
