package fr.ph1lou.werewolfplugin.listeners;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.events.game.game_cycle.StopEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.events.PlayerArrivalEvent;
import fr.ph1lou.werewolfplugin.effects.PlayerEffects;

public class PlayerEffectListener extends ListenerWerewolf {

    private final WereWolfAPI game;
    private final PlayerEffects effects;

    public PlayerEffectListener(WereWolfAPI game) {
        super(game);
        this.game = game;
        this.effects = new PlayerEffects(game);
    }

    /**
     * La vitesse a pu changer pendant que le joueur était déconnecté.
     */
    @GameEventHandler
    public void onJoin(PlayerArrivalEvent event) {
        this.game.getPlayerWW(event.getPlayerUUID()).ifPresent(PlayerEffects::updateSpeed);
    }

    @GameEventHandler
    public void onStop(StopEvent event) {
        if (event.getWereWolfAPI() == this.game) {
            this.effects.clear();
        }
    }
}
