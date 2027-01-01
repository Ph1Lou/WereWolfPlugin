package fr.ph1lou.werewolfplugin.effects;

import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;

public enum PlayerEffectType {

    STRENGTH("werewolf.menus.player_effects.strength", UniversalPotionEffectType.STRENGTH, 10),
    RESISTANCE("werewolf.menus.player_effects.resistance", UniversalPotionEffectType.RESISTANCE, 2),
    SPEED("werewolf.menus.player_effects.speed", UniversalPotionEffectType.SPEED, 2);

    private final String key;
    private final UniversalPotionEffectType potionEffectType;
    private final int step;

    PlayerEffectType(String key, UniversalPotionEffectType potionEffectType, int step) {
        this.key = key;
        this.potionEffectType = potionEffectType;
        this.step = step;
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
