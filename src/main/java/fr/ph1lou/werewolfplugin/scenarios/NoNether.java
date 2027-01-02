package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

@Scenario(key = ScenarioBase.NO_NETHER, defaultValue = true, meetUpValue = true)
public class NoNether extends ListenerWerewolf {

    public NoNether(WereWolfAPI main) {
        super(main);
    }

    @EventHandler
    private void onPlayerTeleport(PlayerTeleportEvent event) {

        if (event.getCause().equals(PlayerTeleportEvent.TeleportCause.NETHER_PORTAL)) {
            event.setCancelled(true);
        }
    }

    /**
     * PlayerPortalEvent a sa propre liste d'écouteurs : la méthode précédente ne le reçoit pas.
     */
    @EventHandler
    private void onPlayerPortal(PlayerPortalEvent event) {
        this.onPlayerTeleport(event);
    }
}
