package fr.ph1lou.werewolfplugin.listeners;


import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfapi.events.werewolf.RequestResistanceRateEvent;
import fr.ph1lou.werewolfapi.events.werewolf.RequestStrengthRateEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import fr.ph1lou.werewolfplugin.effects.PlayerEffectType;
import fr.ph1lou.werewolfplugin.effects.PlayerEffects;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.Collection;
import java.util.Optional;

public class PatchPotions implements Listener {

    private final WereWolfAPI game;

    public PatchPotions(WereWolfAPI game) {
        this.game = game;
    }

    @EventHandler
    private void onPatchPotion(EntityDamageByEntityEvent event) {

        if (!(event.getEntity() instanceof Player)) return;

        if (!(event.getDamager() instanceof Player)) return;
        Player damager = (Player) event.getDamager();
        Player player = (Player) event.getEntity();

        IPlayerWW damagerWW = game.getPlayerWW(damager.getUniqueId()).orElse(null);

        if (damagerWW == null) {
            return;
        }

        if (damager.hasPotionEffect(UniversalPotionEffectType.STRENGTH.getPotionEffectType())) {

            RequestStrengthRateEvent requestStrengthRateEvent = new RequestStrengthRateEvent(damagerWW,
                    PlayerEffects.potionRate(game, damagerWW, PlayerEffectType.STRENGTH));
            Bukkit.getPluginManager().callEvent(requestStrengthRateEvent);

            if (damager.getActivePotionEffects().stream()
                        .filter(potionEffect -> potionEffect.getType().equals(UniversalPotionEffectType.STRENGTH.getPotionEffectType())).map(PotionEffect::getAmplifier).findFirst().orElse(-1) == 0) {
                event.setDamage(event.getDamage() / 2.3f *
                                (1 + requestStrengthRateEvent.getStrengthRate() / 100f));
            } else event.setDamage(event.getDamage() *
                                   (1 + requestStrengthRateEvent.getStrengthRate() / 100f));
        }
        if (player.hasPotionEffect(UniversalPotionEffectType.RESISTANCE.getPotionEffectType())) {
            int resistanceRate = game.getConfig().getResistanceRate();
            IPlayerWW playerWW = game.getPlayerWW(player.getUniqueId()).orElse(null);

            if (playerWW != null) {
                RequestResistanceRateEvent requestResistanceRateEvent = new RequestResistanceRateEvent(playerWW,
                        PlayerEffects.potionRate(game, playerWW, PlayerEffectType.RESISTANCE));
                Bukkit.getPluginManager().callEvent(requestResistanceRateEvent);
                resistanceRate = requestResistanceRateEvent.getResistanceRate();
            }

            if (resistanceRate >= 100) {
                event.setCancelled(true);
                return;
            }
            event.setDamage(event.getDamage() * (100 - resistanceRate) / 80f);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEffectGet(PotionSplashEvent event) {

        event.getAffectedEntities().stream()
                .map(livingEntity -> game.getPlayerWW(livingEntity.getUniqueId()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .filter(playerWW -> playerWW.isState(StatePlayer.ALIVE))
                .forEach(playerWW -> event.getPotion().getEffects().forEach(potionEffect -> {
                    UniversalPotionEffectType type = UniversalPotionEffectType.getUniversalPotionEffectType(potionEffect.getType());
                    if (type != null && potionEffect.getDuration() != 1) { // !Instant splash potion
                        event.setCancelled(true);
                        playerWW.addPotionModifier(PotionModifier.add(
                                type,
                                potionEffect.getDuration(),
                                potionEffect.getAmplifier(),
                                "splash_potion"));
                    }
                }));
    }


    @EventHandler
    public void onDrinkPotionEvent(PlayerItemConsumeEvent event) {

        Player player = event.getPlayer();
        ItemStack itemStack = event.getItem();
        Collection<PotionEffect> potionEffectList = VersionUtils.getVersionUtils()
                .getPotionEffect(itemStack);

        if (!potionEffectList.isEmpty()) {

            event.setCancelled(true);
            BukkitUtils.scheduleSyncDelayedTask(game, () ->
            {
                // Retirer la potion de la main qui la tenait, sans toucher à l'item de l'autre main.
                if (VersionUtils.getVersionUtils().consumeItemInHand(player, itemStack)) {
                    player.getInventory().addItem(new ItemStack(Material.GLASS_BOTTLE));
                }
            });

            game.getPlayerWW(player.getUniqueId())
                    .ifPresent(playerWW -> potionEffectList
                            .forEach(potionEffect -> {
                                UniversalPotionEffectType type = UniversalPotionEffectType
                                        .getUniversalPotionEffectType(potionEffect.getType());
                                if (type == null) { // effet inconnu de l'API : comportement normal du jeu
                                    player.addPotionEffect(potionEffect);
                                    return;
                                }
                                playerWW.addPotionModifier(
                                        PotionModifier.add(
                                                type,
                                                potionEffect.getDuration(),
                                                potionEffect.getAmplifier(),
                                                "potion_drink"));
                            }));
        }
    }
}
