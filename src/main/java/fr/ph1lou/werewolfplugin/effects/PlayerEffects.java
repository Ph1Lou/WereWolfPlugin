package fr.ph1lou.werewolfplugin.effects;

import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfapi.events.werewolf.RequestResistanceRateEvent;
import fr.ph1lou.werewolfapi.events.werewolf.RequestStrengthRateEvent;
import fr.ph1lou.werewolfapi.game.IConfiguration;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfplugin.game.Configuration;
import fr.ph1lou.werewolfplugin.game.PlayerWW;
import org.bukkit.Bukkit;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Applique le taux de chaque effet, réglé par l'hôte pour toute la partie.
 */
public final class PlayerEffects {

    private static final float DEFAULT_WALK_SPEED = 0.2f;
    private static final float SPEED_LEVEL_BONUS = 0.2f;
    private static final String DRINK_IDENTIFIER = "potion_drink";
    private static final String SPLASH_IDENTIFIER = "splash_potion";
    private static final Map<WereWolfAPI, PlayerEffects> BY_GAME = new HashMap<>();

    private final WereWolfAPI game;

    public PlayerEffects(WereWolfAPI game) {
        this.game = game;
        // GameManager construit ses listeners avant d'initialiser gameUUID.
        BY_GAME.put(game, this);
    }

    /**
     * @return les taux de cette partie, ou null si elle est terminée
     */
    public static PlayerEffects of(WereWolfAPI game) {
        return BY_GAME.get(game);
    }

    /**
     * Pourcentage dont le joueur profite en ce moment, avec ce que son rôle, son Honneur ou sa meute y changent.
     *
     * @return 0 si le joueur n'a pas cet effet
     */
    public static int activeRate(WereWolfAPI game, IPlayerWW playerWW, PlayerEffectType type) {
        Integer amplifier = amplifier(playerWW, type.getPotionEffectType(), modifier -> true);

        if (type == PlayerEffectType.SPEED) {
            if (!(playerWW instanceof PlayerWW)) {
                return 0;
            }
            float walk = walkSpeed(game, playerWW, ((PlayerWW) playerWW).getWalkSpeed()) / DEFAULT_WALK_SPEED;
            float potion = amplifier == null ? 0 : potionBonus(amplifier);
            return Math.max(0, Math.round((walk * (1 + potion) - 1) * 100));
        }

        if (amplifier == null) {
            return 0;
        }
        if (type == PlayerEffectType.STRENGTH) {
            RequestStrengthRateEvent event = new RequestStrengthRateEvent(playerWW, game.getConfig().getStrengthRate());
            Bukkit.getPluginManager().callEvent(event);
            return event.getStrengthRate();
        }
        RequestResistanceRateEvent event = new RequestResistanceRateEvent(playerWW, game.getConfig().getResistanceRate());
        Bukkit.getPluginManager().callEvent(event);
        return event.getResistanceRate();
    }

    /**
     * Vitesse de marche à donner au joueur pour que les bonus de son rôle suivent le taux de Vitesse.
     * La potion de Vitesse reste en place : la vitesse de marche compense l'écart avec les 20 % par niveau du jeu.
     *
     * @param roleSpeed vitesse de marche voulue par le rôle, sans tenir compte du taux
     */
    public static float walkSpeed(WereWolfAPI game, IPlayerWW playerWW, float roleSpeed) {
        if (of(game) == null) {
            return roleSpeed;
        }
        IConfiguration config = game.getConfig();
        int rate = config instanceof Configuration
                ? ((Configuration) config).getSpeedRate()
                : Configuration.DEFAULT_SPEED_RATE;
        if (rate == Configuration.DEFAULT_SPEED_RATE) {
            return roleSpeed;
        }
        float scale = rate / (float) Configuration.DEFAULT_SPEED_RATE;

        float walk = roleSpeed;
        if (roleSpeed > DEFAULT_WALK_SPEED) { // un ralentissement n'est pas un bonus : il garde sa valeur
            walk = DEFAULT_WALK_SPEED + (roleSpeed - DEFAULT_WALK_SPEED) * scale;
        }

        Integer roleAmplifier = amplifier(playerWW, UniversalPotionEffectType.SPEED, PlayerEffects::isFromRole);
        if (roleAmplifier != null) {
            Integer otherAmplifier = amplifier(playerWW, UniversalPotionEffectType.SPEED, modifier -> !isFromRole(modifier));
            float role = potionBonus(roleAmplifier);
            float other = otherAmplifier == null ? 0 : potionBonus(otherAmplifier);
            // Une potion bue plus forte que l'effet réglé garde toute sa force.
            walk *= (1 + Math.max(role * scale, other)) / (1 + Math.max(role, other));
        }
        return Math.max(0f, Math.min(1f, walk));
    }

    private static float potionBonus(int amplifier) {
        return SPEED_LEVEL_BONUS * (amplifier + 1);
    }

    /**
     * @return le plus haut niveau parmi ces potions, ou null s'il n'y en a pas
     */
    private static Integer amplifier(IPlayerWW playerWW, UniversalPotionEffectType type, Predicate<PotionModifier> filter) {
        return playerWW.getPotionModifiers().stream()
                .filter(PotionModifier::isAdd)
                .filter(modifier -> modifier.getPotionEffectType() == type)
                .filter(filter)
                .map(PotionModifier::getAmplifier)
                .max(Integer::compare)
                .orElse(null);
    }

    private static boolean isFromRole(PotionModifier modifier) {
        String identifier = modifier.getIdentifier();
        return identifier != null
                && !DRINK_IDENTIFIER.equals(identifier)
                && !SPLASH_IDENTIFIER.equals(identifier);
    }

    public void clear() {
        BY_GAME.remove(this.game);
        this.updateSpeeds(); // sans taux, chacun retrouve la vitesse de son rôle
    }

    /**
     * À appeler quand le taux global de Vitesse change.
     */
    public void updateSpeeds() {
        this.game.getPlayersWW().forEach(PlayerEffects::updateSpeed);
    }

    public static void updateSpeed(IPlayerWW playerWW) {
        if (playerWW instanceof PlayerWW) {
            ((PlayerWW) playerWW).updateWalkSpeed();
        }
    }
}
