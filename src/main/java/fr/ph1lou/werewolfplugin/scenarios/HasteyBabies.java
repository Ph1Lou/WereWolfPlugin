package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.events.CraftPreviewEvent;

@Scenario(key = ScenarioBase.HASTEY_BABIES, incompatibleScenarios = ScenarioBase.HASTEY_BOYS)
public class HasteyBabies extends ListenerWerewolf {

    public HasteyBabies(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler
    public void onCraft(CraftPreviewEvent event) {
        HasteyTools.enchant(event, 1, 3);
    }

}
