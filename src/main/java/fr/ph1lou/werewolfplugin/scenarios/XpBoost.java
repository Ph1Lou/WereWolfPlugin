package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.IntValue;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.events.BlockExperienceEvent;

@Scenario(key = ScenarioBase.XP_BOOST,
        defaultValue = true,
        configValues = @IntValue(key = IntValueBase.XP_BOOST,
                defaultValue = 500,
                meetUpValue = 500,
                step = 10, item = UniversalMaterial.EXPERIENCE_BOTTLE))
public class XpBoost extends ListenerWerewolf {


    public XpBoost(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler(priority = HandlerPriority.HIGHEST)
    public void onXp(BlockExperienceEvent event) {
        WereWolfAPI game = this.getGame();
        event.setExperience((int) (event.getExperience() *
                game.getConfig().getValue(IntValueBase.XP_BOOST) / 100f));
    }
}
