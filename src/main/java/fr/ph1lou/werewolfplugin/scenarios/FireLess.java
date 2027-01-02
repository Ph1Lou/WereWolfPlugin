package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.events.DamageCause;
import fr.ph1lou.werewolfapi.platform.events.PlayerDamageEvent;

@Scenario(key = ScenarioBase.FIRE_LESS, defaultValue = true, meetUpValue = true)
public class FireLess extends ListenerWerewolf {

    public FireLess(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler
    private void onPlayerDamage(PlayerDamageEvent event) {


        if (event.getCause() == DamageCause.LAVA ||
                event.getCause() == DamageCause.FIRE ||
                event.getCause() == DamageCause.FIRE_TICK) {
            event.setCancelled(true);
        }

    }
}
