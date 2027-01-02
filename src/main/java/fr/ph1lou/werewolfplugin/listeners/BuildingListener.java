package fr.ph1lou.werewolfplugin.listeners;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.events.PlayerBreakBlockEvent;
import fr.ph1lou.werewolfapi.platform.events.PlayerPlaceBlockEvent;

public class BuildingListener extends ListenerWerewolf {

    private final WereWolfAPI game;

    public BuildingListener(WereWolfAPI game) {
        super(game);
        this.game = game;
    }

    @GameEventHandler
    public void onBlockBreak(PlayerBreakBlockEvent event) {
        if (game.getState() != StateGame.GAME) {
            return;
        }
        if (game.getBuildingsManager().isProtected(event.getBlock().getPosition())) {
            event.setCancelled(true);
        }
    }

    @GameEventHandler
    public void onBlockPlace(PlayerPlaceBlockEvent event) {
        if (game.getState() != StateGame.GAME) {
            return;
        }
        if (game.getBuildingsManager().isProtected(event.getBlock().getPosition())) {
            event.setCancelled(true);
        }
    }
}
