package fr.ph1lou.werewolfplugin.effects;

import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;

public enum PlayerEffectType {

    STRENGTH("werewolf.menus.player_effects.strength", UniversalPotionEffectType.STRENGTH, 10, PlayerEffectType.MAX_RATE),
    RESISTANCE("werewolf.menus.player_effects.resistance", UniversalPotionEffectType.RESISTANCE, 2, 80),
    SPEED("werewolf.menus.player_effects.speed", UniversalPotionEffectType.SPEED, 2, PlayerEffectType.MAX_RATE);

    public static final int MAX_RATE = 500;

    private final String key;
    private final UniversalPotionEffectType potionEffectType;
    private final int step;
    private final int max;

    PlayerEffectType(String key, UniversalPotionEffectType potionEffectType, int step, int max) {
        this.key = key;
        this.potionEffectType = potionEffectType;
        this.step = step;
        this.max = max;
    }

    public String getKey() {
        return this.key;
    }

    public UniversalPotionEffectType getPotionEffectType() {
        return this.potionEffectType;
    }

    public int getStep() {
        return this.step;
    }

    /**
     * Borne un taux. La Résistance s'arrête avant 100 %, qui rendrait le joueur invincible.
     */
    public int clamp(int rate) {
        return Math.max(0, Math.min(this.max, rate));
    }

    public static PlayerEffectType fromCommand(String raw) {
        if (raw == null) {
            return null;
        }
        if (raw.equalsIgnoreCase("force") || raw.equalsIgnoreCase("strength")) {
            return STRENGTH;
        }
        if (raw.equalsIgnoreCase("resistance")) {
            return RESISTANCE;
        }
        if (raw.equalsIgnoreCase("vitesse") || raw.equalsIgnoreCase("speed")) {
            return SPEED;
        }
        return null;
    }
}
