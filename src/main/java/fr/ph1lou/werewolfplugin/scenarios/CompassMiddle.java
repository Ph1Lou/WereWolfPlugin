package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.events.PlayerArrivalEvent;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;

@Scenario(key = ScenarioBase.COMPASS_MIDDLE, defaultValue = true, meetUpValue = true,
        incompatibleScenarios = ScenarioBase.COMPASS_TARGET_LAST_DEATH)
public class CompassMiddle extends ListenerWerewolf {

    public CompassMiddle(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler
    public void onDay(DayEvent event) {

        if (event.getNumber() != 1) return;

        GameServer.getOnlinePlayers()
                .forEach(player -> player.setCompassTarget(player
                        .getWorld()
                        .getSpawn()));
    }


    @GameEventHandler(priority = HandlerPriority.HIGHEST)
    public void onPlayerJoin(PlayerArrivalEvent event) {
        OnlinePlayer player = event.getPlayer();
        player.setCompassTarget(player
                .getWorld()
                .getSpawn());
    }

    @Override
    public void register(boolean isActive) {

        WereWolfAPI game = this.getGame();

        if (isActive) {
            if (!isRegister()) {
                BukkitUtils.registerListener(this);
                GameServer.getOnlinePlayers()
                        .forEach(player -> player.setCompassTarget(player
                                .getWorld()
                                .getSpawn()));
                register = true;
            }
        } else if (isRegister()) {

            register = false;
            GameEvents.unregister(this);
            GameServer.getOnlinePlayers()
                    .forEach(player -> game.getPlayerWW(player.getUniqueId())
                            .ifPresent(playerWW -> player.setCompassTarget(playerWW.getSpawnPosition())));

        }
    }
}
