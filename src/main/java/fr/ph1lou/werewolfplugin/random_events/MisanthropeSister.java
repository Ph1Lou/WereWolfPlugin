package fr.ph1lou.werewolfplugin.random_events;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.RandomEvent;
import fr.ph1lou.werewolfapi.basekeys.EventBase;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.events.game.timers.WereWolfListEvent;
import fr.ph1lou.werewolfapi.events.random_events.MysanthropeSisterEvent;
import fr.ph1lou.werewolfapi.events.werewolf.AppearInWereWolfListEvent;
import fr.ph1lou.werewolfapi.events.werewolf.NewWereWolfEvent;
import fr.ph1lou.werewolfapi.events.werewolf.WereWolfCanSpeakInChatEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RandomEvent(key = EventBase.SISTER_MISANTHROPE, loreKey = "werewolf.random_events.sister_misanthrope.description")
public class MisanthropeSister extends ListenerWerewolf {

    @Nullable()
    private IPlayerWW sisterWW;

    public MisanthropeSister(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler
    public void onWerewolfList(WereWolfListEvent event) {
        WereWolfAPI game = this.getGame();
        List<IPlayerWW> sisters = game.getAlivePlayersWW()
                .stream()
                .filter(playerWW -> playerWW.getRole().isKey(RoleBase.SISTER))
                .collect(Collectors.toList());

        if (sisters.size() < 2) {
            return;
        }
        Collections.shuffle(sisters, game.getRandom());

        this.sisterWW = sisters.get(0);

        if (this.sisterWW.getRole().isWereWolf()) {
            return;
        }

        MysanthropeSisterEvent mysanthropeSisterEvent = new MysanthropeSisterEvent(this.sisterWW);

        GameEvents.call(mysanthropeSisterEvent);

        if (mysanthropeSisterEvent.isCancelled()) {
            return;
        }

        this.sisterWW.sendMessageWithKey(Prefix.BLUE, "werewolf.random_events.sister_misanthrope.message");
        this.sisterWW.getRole().setInfected();
        GameEvents.call(new NewWereWolfEvent(this.sisterWW));
    }

    @GameEventHandler
    public void onWerewolfChat(WereWolfCanSpeakInChatEvent event) {
        if (event.getPlayerWW().equals(this.sisterWW)) {
            event.setCanSpeak(false);
        }
    }

    @GameEventHandler
    public void onRequestWerewolfList(AppearInWereWolfListEvent event) {
        if (event.getTargetWW().equals(this.sisterWW)) {
            event.setAppear(false);
        }
    }
}
