package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import org.bukkit.Bukkit;
import org.bukkit.event.entity.PlayerDeathEvent;


@Scenario(key = ScenarioBase.COMPASS_TARGET_LAST_DEATH,
        incompatibleScenarios = ScenarioBase.COMPASS_MIDDLE)
public class CompassTargetLastDeath extends ListenerWerewolf {

    public CompassTargetLastDeath(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler
    private void onPlayerDeath(PlayerDeathEvent event) {

        WereWolfAPI game = this.getGame();

        if (!game.getPlayerWW(event.getEntity().getUniqueId()).isPresent()) return;

        Bukkit.getOnlinePlayers()
                .forEach(player -> player.setCompassTarget(event.getEntity().getLocation()));
    }

}