package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.events.EntityDropsEvent;


@Scenario(key = ScenarioBase.BETA_ZOMBIES)
public class BetaZombies extends ListenerWerewolf {

    public BetaZombies(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler
    public void onEntityDeath(EntityDropsEvent event) {
        event.replaceDrops(UniversalMaterial.ROTTEN_FLESH, UniversalMaterial.FEATHER);
    }
}
