package fr.ph1lou.werewolfplugin.listeners;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.events.game.honor.HonorChangeEvent;
import fr.ph1lou.werewolfapi.events.werewolf.RequestStrengthRateEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfplugin.game.GameManager;

public class DebugListener extends ListenerWerewolf {

    private final GameManager gameManager;

    public DebugListener(WereWolfAPI gameManager) {
        super(gameManager);
        this.gameManager = (GameManager) gameManager;
    }

    @GameEventHandler(ignoreCancelled = true, priority = HandlerPriority.MONITOR)
    public void onHonorChange(HonorChangeEvent honorChangeEvent) {
        if (gameManager.isDebug()) {
            GameServer.broadcast(String.format("[DEBUG] Le joueur %s a maintenant un honneur de %d",
                    honorChangeEvent.getPlayerWW().getName(),
                    honorChangeEvent.getPlayerWW().getHonor()));
        }
    }

    @GameEventHandler(ignoreCancelled = true, priority = HandlerPriority.MONITOR)
    public void onHonorChange(RequestStrengthRateEvent requestStrengthRateEvent) {
        if (gameManager.isDebug()) {
            GameServer.broadcast(String.format("[DEBUG] Le joueur %s a maintenant un taux de force de %d%%",
                    requestStrengthRateEvent.getPlayerWW().getName(),
                    requestStrengthRateEvent.getStrengthRate()));
        }
    }
}
