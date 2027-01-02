package fr.ph1lou.werewolfplugin.configs;

import fr.ph1lou.werewolfapi.annotations.Configuration;
import fr.ph1lou.werewolfapi.annotations.ConfigurationBasic;
import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.LoverBase;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.events.game.utils.WinConditionsCheckEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.lovers.ILover;

@Configuration(config = @ConfigurationBasic(key = ConfigBase.VICTORY_LOVERS))
public class VictoryLovers extends ListenerWerewolf {

    public VictoryLovers(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler(priority = HandlerPriority.LOW)
    public void onDetectVictoryCancel(WinConditionsCheckEvent event) {

        if (event.isWin()) return;

        WereWolfAPI game = this.getGame();

        if (game.getLoversManager().getLovers().stream()
                .filter(ILover::isAlive).anyMatch(ILover -> ILover.isKey(LoverBase.LOVER))) {
            event.setWin();
            return;
        }

        if (game.getLoversManager().getLovers().stream()
                .filter(ILover::isAlive).anyMatch(ILover -> ILover.isKey(LoverBase.AMNESIAC_LOVER))) {
            event.setWin();
        }
    }


}
