package fr.ph1lou.werewolfplugin.timers;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Timer;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.events.TrollLoverEvent;
import fr.ph1lou.werewolfapi.events.lovers.LoversRepartitionEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.lovers.ILover;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfplugin.game.LoversManagement;
import fr.ph1lou.werewolfplugin.roles.lovers.FakeLover;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Timer(key = TimerBase.LOVER_DURATION,
        defaultValue = 4 * 60,
        meetUpValue = 4 * 60,
        decrementAfterRole = true,
        onZero = LoversRepartitionEvent.class)
public class LoverDuration extends ListenerWerewolf {


    public LoverDuration(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler(priority = HandlerPriority.LOWEST)
    public void onLover(LoversRepartitionEvent event) {
        if (this.getGame().getConfig().isConfigActive(ConfigBase.TROLL_LOVER)) {
            GameEvents.call(new TrollLoverEvent());
            event.setCancelled(true);
        }
    }

    @GameEventHandler(ignoreCancelled = true)
    public void onLoverRepartition(LoversRepartitionEvent event) {
        ((LoversManagement) this.getGame().getLoversManager()).repartition();
    }

    @GameEventHandler
    public void onTrollLover(TrollLoverEvent event) {

        WereWolfAPI game = this.getGame();

        List<ILover> loverAPIS = new ArrayList<>();

        List<IPlayerWW> playerWWS = new ArrayList<>(game.getAlivePlayersWW());

        if (playerWWS.isEmpty()) return;

        while (playerWWS.size() > 3) {
            loverAPIS.add(new FakeLover(game,
                    Arrays.asList(playerWWS.remove(0),
                            playerWWS.remove(0))));
        }
        if (playerWWS.size() == 3) {
            loverAPIS.add(new FakeLover(game,
                    Arrays.asList(playerWWS.remove(0),
                            playerWWS.remove(0),
                            playerWWS.remove(0))));
        } else if (playerWWS.size() == 2) {
            loverAPIS.add(new FakeLover(game,
                    Arrays.asList(playerWWS.remove(0),
                            playerWWS.remove(0))));
        }

        loverAPIS.forEach(BukkitUtils::registerListener);
        loverAPIS.forEach(iLover -> ((FakeLover) iLover).announceLovers());

        BukkitUtils.scheduleSyncDelayedTask(game, () -> {
            loverAPIS.forEach(GameEvents::unregister);
            game.getPlayersWW()
                    .forEach(playerWW -> {
                        playerWW
                                .sendMessageWithKey(Prefix.GREEN, "werewolf.announcement.lover_troll");
                        loverAPIS.forEach(((IPlayerWW) playerWW)::removeLover);
                    });
            game.getConfig().setConfig(ConfigBase.TROLL_LOVER, false);
            GameEvents.call(new LoversRepartitionEvent());
        }, 1200L);
    }
}
