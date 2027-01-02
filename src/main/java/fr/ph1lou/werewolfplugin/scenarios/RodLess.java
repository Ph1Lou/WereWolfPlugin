package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.events.CraftPreviewEvent;

@Scenario(key = ScenarioBase.ROD_LESS, defaultValue = true, meetUpValue = true)
public class RodLess extends ListenerWerewolf {

    public RodLess(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler
    public void onCraft(CraftPreviewEvent event) {

        if (event.isResult(UniversalMaterial.FISHING_ROD)) {
            event.setResult(UniversalMaterial.AIR.getStack());
        }
    }
}
