package fr.ph1lou.werewolfplugin.listeners;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.events.game.game_cycle.StopEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfplugin.effects.PlayerEffects;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerEffectListener implements Listener {

    private final WereWolfAPI game;
    private final PlayerEffects effects;

    public PlayerEffectListener(WereWolfAPI game) {
        this.game = game;
        this.effects = new PlayerEffects(game);
    }

    /**
     * La vitesse a pu changer pendant que le joueur était déconnecté.
     */
    @GameEventHandler
    public void onJoin(PlayerJoinEvent event) {
        this.game.getPlayerWW(event.getPlayer().getUniqueId()).ifPresent(PlayerEffects::updateSpeed);
    }

    @GameEventHandler
    public void onStop(StopEvent event) {
        if (event.getWereWolfAPI() == this.game) {
            this.effects.clear();
        }
    }
}
