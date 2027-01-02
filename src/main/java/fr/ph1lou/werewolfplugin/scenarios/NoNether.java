package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.events.PlayerPortalCrossingEvent;
import fr.ph1lou.werewolfapi.platform.events.PlayerTeleportationEvent;

@Scenario(key = ScenarioBase.NO_NETHER, defaultValue = true, meetUpValue = true)
public class NoNether extends ListenerWerewolf {

    public NoNether(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler
    private void onPlayerTeleport(PlayerTeleportationEvent event) {

        if (event.isNetherPortal()) {
            event.setCancelled(true);
        }
    }

    /**
     * Le passage d'un portail a sa propre liste d'écouteurs : la méthode précédente ne le reçoit pas.
     */
    @GameEventHandler
    private void onPlayerPortal(PlayerPortalCrossingEvent event) {
        this.onPlayerTeleport(event);
    }
}
