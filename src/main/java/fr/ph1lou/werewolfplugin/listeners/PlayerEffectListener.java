package fr.ph1lou.werewolfplugin.listeners;

import fr.ph1lou.werewolfapi.events.game.game_cycle.StopEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.FinalJoinEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.ResurrectionEvent;
import fr.ph1lou.werewolfapi.events.werewolf.RequestResistanceRateEvent;
import fr.ph1lou.werewolfapi.events.werewolf.RequestStrengthRateEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.effects.PlayerEffects;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class PlayerEffectListener implements Listener {

    private final WereWolfAPI game;
    private final PlayerEffects effects;

    public PlayerEffectListener(WereWolfAPI game) {
        this.game = game;
        this.effects = new PlayerEffects(game);
        // GameManager crée ses listeners avant d'initialiser la liste des tâches.
        Main plugin = JavaPlugin.getPlugin(Main.class);
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (plugin.getWereWolfAPI() == this.game) {
                BukkitUtils.scheduleSyncRepeatingTask(this.game, this.effects::applyAll, 10L, 10L);
            }
        });
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onStrengthRate(RequestStrengthRateEvent event) {
        event.setStrengthRate(this.effects.strengthRate(event.getPlayerWW(), event.getStrengthRate()));
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onResistanceRate(RequestResistanceRateEvent event) {
        event.setResistanceRate(this.effects.resistanceRate(event.getPlayerWW(), event.getResistanceRate()));
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        this.game.getPlayerWW(event.getPlayer().getUniqueId()).ifPresent(this.effects::applySpeed);
    }

    @EventHandler
    public void onFinalJoin(FinalJoinEvent event) {
        this.effects.applySpeed(event.getPlayerWW());
    }

    @EventHandler
    public void onResurrection(ResurrectionEvent event) {
        this.effects.applySpeed(event.getPlayerWW());
    }

    @EventHandler
    public void onStop(StopEvent event) {
        if (event.getWereWolfAPI() == this.game) {
            this.effects.clear();
        }
    }
}
