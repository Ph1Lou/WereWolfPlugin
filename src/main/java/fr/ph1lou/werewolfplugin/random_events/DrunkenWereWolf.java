package fr.ph1lou.werewolfplugin.random_events;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.RandomEvent;
import fr.ph1lou.werewolfapi.basekeys.EventBase;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.events.game.timers.WereWolfListEvent;
import fr.ph1lou.werewolfapi.events.random_events.DrunkenWereWolfEvent;
import fr.ph1lou.werewolfapi.events.werewolf.AppearInWereWolfListEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RandomEvent(key = EventBase.DRUNKEN_WEREWOLF, loreKey = "werewolf.random_events.drunken_werewolf.description")
public class DrunkenWereWolf extends ListenerWerewolf {

    private final Set<IPlayerWW> fakeList = new HashSet<>();
    private IPlayerWW temp;


    public DrunkenWereWolf(WereWolfAPI main) {
        super(main);
    }


    @GameEventHandler(priority = HandlerPriority.LOW)
    public void onWereWolfList(WereWolfListEvent event) {

        if (this.temp != null) {
            return;
        }

        WereWolfAPI game = this.getGame();

        List<IPlayerWW> playerWWS = game.getAlivePlayersWW().stream()
                .filter(playerWW -> playerWW.getRole().isWereWolf())
                .collect(Collectors.toList());

        if (playerWWS.isEmpty()) return;

        this.temp = playerWWS.get((int) Math.floor(game.getRandom().nextDouble() * playerWWS.size()));

        DrunkenWereWolfEvent event1 = new DrunkenWereWolfEvent(this.temp);

        GameEvents.call(event1);

        if (event1.isCancelled()) {
            this.temp = null;
            return;
        }

        List<IPlayerWW> fakeListPool = new ArrayList<>(game.getAlivePlayersWW());

        if (fakeListPool.size() < playerWWS.size()) {
            this.temp = null;
            GameServer.getLogger().warning("[WereWolfPlugin] Failure in FakeList Creation For Drunken Werewolf");
            return;
        }

        Collections.shuffle(fakeListPool, game.getRandom());

        this.fakeList.add(this.temp);

        this.fakeList.addAll(game.getAlivePlayersWW().stream()
                .filter(playerWW -> playerWW.getRole().isKey(RoleBase.ALPHA_WEREWOLF))
                .filter(playerWW -> !playerWW.equals(this.temp))
                .collect(Collectors.toList()));

        for (IPlayerWW p : fakeListPool) {
            if (this.fakeList.size() >= playerWWS.size()) break;
            this.fakeList.add(p);
        }
    }

    @GameEventHandler(priority = HandlerPriority.HIGHEST)
    public void onAppearInWereWolfList(AppearInWereWolfListEvent event) {

        if (this.temp == null) return;

        if (!event.getPlayerWW().equals(this.temp)) {
            return;
        }

        event.setAppear(this.fakeList.contains(event.getTargetWW()));
    }
}
