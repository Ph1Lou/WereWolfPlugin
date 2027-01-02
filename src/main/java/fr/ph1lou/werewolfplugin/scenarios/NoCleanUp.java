package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.events.PlayerKilledEvent;

@Scenario(key = ScenarioBase.NO_CLEAN_UP)
public class NoCleanUp extends ListenerWerewolf {

    public NoCleanUp(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler(priority = HandlerPriority.LOWEST)
    private void onPlayerDeath(PlayerKilledEvent event) {

        OnlinePlayer killer = event.getKiller();
        if (killer == null) return;
        killer.setHealth(Math.min(killer.getHealth() + 4,
                killer.getMaxHealth()));
    }
}
