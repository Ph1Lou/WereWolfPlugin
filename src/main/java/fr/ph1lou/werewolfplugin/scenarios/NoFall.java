package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.events.DamageCause;
import fr.ph1lou.werewolfapi.platform.events.PlayerDamageEvent;

@Scenario(key = ScenarioBase.NO_FALL)
public class NoFall extends ListenerWerewolf {

    public NoFall(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler
    private void onPlayerFall(PlayerDamageEvent event) {


        if (event.getCause() == DamageCause.FALL) {
            event.setCancelled(true);
        }
    }

}
