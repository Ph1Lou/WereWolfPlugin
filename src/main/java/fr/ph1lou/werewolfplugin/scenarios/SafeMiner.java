package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.events.DamageCause;
import fr.ph1lou.werewolfapi.platform.events.PlayerDamageEvent;

@Scenario(key = ScenarioBase.SAFE_MINER)
public class SafeMiner extends ListenerWerewolf {

    public SafeMiner(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler
    public void onDamage(PlayerDamageEvent event) {

        if (getGame().getConfig().getTimerValue(TimerBase.DIGGING) <= 0) {
            return;
        }
        if (event.getCause() == DamageCause.ENTITY_ATTACK) {
            return;
        }

        int y = event.getPlayer().getPosition().getBlockY();
        if (y > 0 && y < 30) {
            event.setCancelled(true);
        }
    }
}
