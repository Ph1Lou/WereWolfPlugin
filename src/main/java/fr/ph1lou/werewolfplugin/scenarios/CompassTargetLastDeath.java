package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.events.PlayerKilledEvent;


@Scenario(key = ScenarioBase.COMPASS_TARGET_LAST_DEATH,
        incompatibleScenarios = ScenarioBase.COMPASS_MIDDLE)
public class CompassTargetLastDeath extends ListenerWerewolf {

    public CompassTargetLastDeath(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler
    private void onPlayerDeath(PlayerKilledEvent event) {

        WereWolfAPI game = this.getGame();

        if (!game.getPlayerWW(event.getPlayerUUID()).isPresent()) return;

        GameServer.getOnlinePlayers()
                .forEach(player -> player.setCompassTarget(event.getPlayer().getPosition()));
    }

}