package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.Sound;
import fr.ph1lou.werewolfapi.events.game.timers.RepartitionEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import org.bukkit.Bukkit;

@Scenario(key = ScenarioBase.FINAL_HEAL, defaultValue = true, meetUpValue = true)
public class FinalHeal extends ListenerWerewolf {

    public FinalHeal(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler(priority = HandlerPriority.LOWEST)
    public void onRepartition(RepartitionEvent event) {
        Bukkit.getOnlinePlayers().forEach(player1 -> {
            player1.setHealth(VersionUtils.getVersionUtils().getPlayerMaxHealth(player1));
            Sound.NOTE_STICKS.play(player1);
            player1.sendMessage(this.getGame().translate(Prefix.ORANGE, "werewolf.commands.admin.final_heal.send"));
        });
    }
}
