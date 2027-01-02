package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.GameBlock;
import fr.ph1lou.werewolfapi.platform.events.PlayerPlaceBlockEvent;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;

@Scenario(key = ScenarioBase.AUTO_BREAK, meetUpValue = true)
public class AutoBreak extends ListenerWerewolf {

    public AutoBreak(WereWolfAPI game) {
        super(game);
    }

    @GameEventHandler
    public void onBlockPlace(PlayerPlaceBlockEvent event) {

        if (getGame().isState(StateGame.LOBBY)) {
            return;
        }

        GameBlock block = event.getBlock();
        String placedType = block.getTypeName();

        BukkitUtils.scheduleSyncDelayedTask(getGame(), () -> {
            // Le bloc a pu être remplacé entre-temps.
            if (block.getTypeName().equals(placedType)) {
                block.setType(UniversalMaterial.AIR);
            }
        }, 30 * 20);
    }
}
