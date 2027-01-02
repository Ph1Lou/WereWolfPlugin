package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.events.PlayerHitEvent;

@Scenario(key = ScenarioBase.SLOW_BOW)
public class SlowBow extends ListenerWerewolf {

    public SlowBow(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler
    private void onPlayerDamageByEntity(PlayerHitEvent event) {

        OnlinePlayer shooter = event.getArrowShooter();

        if (shooter == null) return;
        OnlinePlayer player = event.getPlayer();

        shooter.addPotionEffect(UniversalPotionEffectType.SPEED, 160, 0);
        player.removePotionEffect(UniversalPotionEffectType.SLOWNESS);
        player.addPotionEffect(UniversalPotionEffectType.SLOWNESS, 160, 0);
    }
}
