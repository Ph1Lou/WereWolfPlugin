package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.events.CraftPreviewEvent;

@Scenario(key = ScenarioBase.HASTEY_BOYS, defaultValue = true,
        incompatibleScenarios = ScenarioBase.HASTEY_BABIES)
public class HasteyBoys extends ListenerWerewolf {

    public HasteyBoys(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler
    public void onCraft(CraftPreviewEvent event) {
        HasteyTools.enchant(event, 3, 2);
    }
}
