package fr.ph1lou.werewolfplugin.effects;

import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;

public enum PlayerEffectType {

    STRENGTH("werewolf.menus.effect_settings.strength", UniversalPotionEffectType.STRENGTH, PlayerEffectType.MAX_RATE),
    RESISTANCE("werewolf.menus.effect_settings.resistance", UniversalPotionEffectType.RESISTANCE, 80),
    SPEED("werewolf.menus.effect_settings.speed", UniversalPotionEffectType.SPEED, PlayerEffectType.MAX_RATE);

    private static final int MAX_RATE = 500;

    private final String key;
    private final UniversalPotionEffectType potionEffectType;
    private final int max;

    PlayerEffectType(String key, UniversalPotionEffectType potionEffectType, int max) {
        this.key = key;
        this.potionEffectType = potionEffectType;
        this.max = max;
    }

    public String getKey() {
        return this.key;
    }

    public UniversalPotionEffectType getPotionEffectType() {
        return this.potionEffectType;
    }

    /**
     * Borne un taux. La Résistance s'arrête avant 100 %, qui rendrait le joueur invincible.
     */
    public int clamp(int rate) {
        return Math.max(0, Math.min(this.max, rate));
    }
}
