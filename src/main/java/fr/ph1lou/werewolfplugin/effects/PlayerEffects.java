package fr.ph1lou.werewolfplugin.effects;

import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfapi.game.IConfiguration;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfplugin.game.Configuration;
import fr.ph1lou.werewolfplugin.game.PlayerWW;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * Taux hôte sur un effet déjà donné par le rôle.
 * Sans réglage joueur, le taux global s'applique. Sans cet effet, rien n'est appliqué.
 */
public final class PlayerEffects {

    private static final float DEFAULT_WALK_SPEED = 0.2f;
    private static final float SPEED_LEVEL_BONUS = 0.2f;
    private static final String DRINK_IDENTIFIER = "potion_drink";
    private static final String SPLASH_IDENTIFIER = "splash_potion";
    private static final Map<WereWolfAPI, PlayerEffects> BY_GAME = new HashMap<>();

    private final WereWolfAPI game;
    private final Map<UUID, Map<PlayerEffectType, Integer>> rates = new HashMap<>();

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
     * Taux d'un bonus que le rôle calcule lui-même, sans potion.
     */
    public static int rate(WereWolfAPI game, IPlayerWW playerWW, PlayerEffectType type) {
        PlayerEffects effects = of(game);
        return effects == null ? globalRate(game, type) : effects.getRate(playerWW.getUUID(), type);
    }

    /**
     * Taux d'une potion : celui du joueur si elle vient de son rôle, sinon le taux global.
     */
    public static int potionRate(WereWolfAPI game, IPlayerWW playerWW, PlayerEffectType type) {
        return amplifier(playerWW, type.getPotionEffectType(), PlayerEffects::isFromRole) == null
                ? globalRate(game, type)
                : rate(game, playerWW, type);
    }

    /**
     * Vitesse de marche à donner au joueur pour que les bonus de son rôle suivent son taux.
     * La potion de Vitesse reste en place : la vitesse de marche compense l'écart avec les 20 % par niveau du jeu.
     *
     * @param roleSpeed vitesse de marche voulue par le rôle, sans tenir compte du taux
     */
    public static float walkSpeed(WereWolfAPI game, IPlayerWW playerWW, float roleSpeed) {
        if (of(game) == null) {
            return roleSpeed;
        }
        int rate = rate(game, playerWW, PlayerEffectType.SPEED);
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

    private static int globalRate(WereWolfAPI game, PlayerEffectType type) {
        IConfiguration config = game.getConfig();
        switch (type) {
            case STRENGTH:
                return config.getStrengthRate();
            case RESISTANCE:
                return config.getResistanceRate();
            default:
                return config instanceof Configuration
                        ? ((Configuration) config).getSpeedRate()
                        : Configuration.DEFAULT_SPEED_RATE;
        }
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
        this.rates.clear();
        BY_GAME.remove(this.game);
        this.updateSpeeds(); // sans taux, chacun retrouve la vitesse de son rôle
    }

    public int getRate(UUID uuid, PlayerEffectType type) {
        Map<PlayerEffectType, Integer> values = this.rates.get(uuid);
        Integer value = values == null ? null : values.get(type);
        return value == null ? globalRate(this.game, type) : value;
    }

    public void setRate(IPlayerWW playerWW, PlayerEffectType type, int rate) {
        int clamped = type.clamp(rate);
        Map<PlayerEffectType, Integer> values = this.rates.computeIfAbsent(playerWW.getUUID(), uuid -> new HashMap<>());
        if (clamped == globalRate(this.game, type)) {
            values.remove(type);
        } else {
            values.put(type, clamped);
        }
        if (type == PlayerEffectType.SPEED) {
            updateSpeed(playerWW);
        }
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
