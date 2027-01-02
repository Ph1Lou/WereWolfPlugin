package fr.ph1lou.werewolfplugin.listeners;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.events.PlayerHitEvent;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfplugin.game.PlayerWW;

public class DamagesListener extends ListenerWerewolf {

    private final WereWolfAPI game;

    public DamagesListener(WereWolfAPI game) {
        super(game);
        this.game = game;
    }

    @GameEventHandler
    private void onPlayerDamageByPlayer(PlayerHitEvent event) {

        if (!game.isState(StateGame.GAME)) {
            return;
        }


        OnlinePlayer player = event.getPlayer();

        OnlinePlayer striker = event.getAttacker();

        if (striker == null) return;

        game.getPlayerWW(player.getUniqueId())
                .ifPresent(playerWW -> game.getPlayerWW(striker.getUniqueId())
                        .ifPresent(strikerWW -> {
                            ((PlayerWW) playerWW).addLastMinutesDamagedPlayer(strikerWW);
                            BukkitUtils.scheduleSyncDelayedTask(game, () -> ((PlayerWW) playerWW).removeLastMinutesDamagedPlayer(strikerWW), 60 * 20);
                        }));
    }

}
