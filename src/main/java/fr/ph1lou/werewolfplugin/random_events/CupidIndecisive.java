package fr.ph1lou.werewolfplugin.random_events;


import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.RandomEvent;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.EventBase;
import fr.ph1lou.werewolfapi.events.game.timers.RepartitionEvent;
import fr.ph1lou.werewolfapi.events.random_events.CupidIndecisiveEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.utils.EventUtils;

@RandomEvent(key = EventBase.CUPID_INDECISIVE,
        loreKey = "werewolf.random_events.cupid_indecisive.description"
)
public class CupidIndecisive extends ListenerWerewolf {

    @GameEventHandler(ignoreCancelled = true)
    public void onRepartition(RepartitionEvent event) {

        if (!EventUtils.callCancellable(new CupidIndecisiveEvent())) return;

        getGame().getConfig().switchConfigValue(ConfigBase.RANDOM_CUPID);
    }

    public CupidIndecisive(WereWolfAPI game) {
        super(game);
    }
}
