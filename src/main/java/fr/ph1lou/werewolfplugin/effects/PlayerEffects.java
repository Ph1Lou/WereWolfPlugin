package fr.ph1lou.werewolfplugin.effects;

import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import fr.ph1lou.werewolfplugin.game.Configuration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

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
    private final Map<UUID, SpeedState> speedStates = new HashMap<>();

    public PlayerEffects(WereWolfAPI game) {
        this.game = game;
        // GameManager construit ses listeners avant d'initialiser gameUUID.
        BY_GAME.put(game, this);
    }

    public static PlayerEffects of(WereWolfAPI game) {
        return BY_GAME.get(game);
    }

    public void clear() {
        for (IPlayerWW playerWW : this.game.getPlayersWW()) {
            this.restoreSpeed(playerWW);
        }
        this.rates.clear();
        this.speedStates.clear();
        BY_GAME.remove(this.game);
    }

    public int getRate(UUID uuid, PlayerEffectType type) {
        Map<PlayerEffectType, Integer> values = this.rates.get(uuid);
        if (values == null) {
            return this.globalRate(type);
        }
        Integer value = values.get(type);
        return value == null ? this.globalRate(type) : value;
    }

    public void setRate(IPlayerWW playerWW, PlayerEffectType type, int rate) {
        int clamped = Math.max(0, rate);
        Map<PlayerEffectType, Integer> values = this.rates.get(playerWW.getUUID());
        if (values == null) {
            values = new HashMap<>();
            this.rates.put(playerWW.getUUID(), values);
        }
        if (clamped == this.globalRate(type)) {
            values.remove(type);
            if (values.isEmpty()) {
                this.rates.remove(playerWW.getUUID());
            }
        } else {
            values.put(type, clamped);
        }
        if (type == PlayerEffectType.SPEED) {
            this.applySpeed(playerWW);
        }
    }

    public void applyAll() {
        for (IPlayerWW playerWW : this.game.getPlayersWW()) {
            this.applySpeed(playerWW);
        }
    }

    public int strengthRate(IPlayerWW playerWW, int currentRate) {
        return this.scaledRate(playerWW, PlayerEffectType.STRENGTH, currentRate);
    }

    public int resistanceRate(IPlayerWW playerWW, int currentRate) {
        return this.scaledRate(playerWW, PlayerEffectType.RESISTANCE, currentRate);
    }

    public void applySpeed(IPlayerWW playerWW) {
        Player player = Bukkit.getPlayer(playerWW.getUUID());
        if (player == null) {
            return;
        }

        SpeedState state = this.speedStates.get(playerWW.getUUID());
        if (state == null) {
            state = new SpeedState();
            this.speedStates.put(playerWW.getUUID(), state);
        }

        if (!state.overriding || Math.abs(player.getWalkSpeed() - state.appliedWalk) > 0.0001f) {
            state.roleWalk = player.getWalkSpeed();
        }

        int rate = this.getRate(playerWW.getUUID(), PlayerEffectType.SPEED);
        int amplifier = this.roleSpeedAmplifier(playerWW);
        boolean rolePotion = amplifier >= 0;
        boolean roleWalk = state.roleWalk > DEFAULT_WALK_SPEED + 0.0001f;

        if (rate == Configuration.DEFAULT_SPEED_RATE || (!rolePotion && !roleWalk)) {
            this.restoreSpeed(playerWW);
            return;
        }

        float potionBonus = rolePotion ? SPEED_LEVEL_BONUS * (amplifier + 1) : 0f;
        float walkBonus = roleWalk ? state.roleWalk / DEFAULT_WALK_SPEED - 1f : 0f;
        float bonus = Math.max(potionBonus, walkBonus);
        float scale = rate / (float) Configuration.DEFAULT_SPEED_RATE;
        float scaled = DEFAULT_WALK_SPEED * (1f + bonus * scale);
        scaled = Math.max(0f, Math.min(1f, scaled));

        if (rolePotion) {
            player.removePotionEffect(UniversalPotionEffectType.SPEED.getPotionEffectType());
            state.strippedPotion = true;
        }
        playerWW.setWalkSpeed(scaled);
        state.overriding = true;
        state.appliedWalk = scaled;
    }

    private int globalRate(PlayerEffectType type) {
        if (type == PlayerEffectType.STRENGTH) {
            return this.game.getConfig().getStrengthRate();
        }
        if (type == PlayerEffectType.RESISTANCE) {
            return this.game.getConfig().getResistanceRate();
        }
        if (this.game.getConfig() instanceof Configuration) {
            return ((Configuration) this.game.getConfig()).getSpeedRate();
        }
        return Configuration.DEFAULT_SPEED_RATE;
    }

    private int scaledRate(IPlayerWW playerWW, PlayerEffectType type, int currentRate) {
        int playerRate = this.getRate(playerWW.getUUID(), type);
        int globalRate = this.globalRate(type);
        if (playerRate == globalRate || !this.hasRoleEffect(playerWW, type.getPotionEffectType())) {
            return currentRate;
        }
        if (globalRate <= 0) {
            return playerRate;
        }
        return currentRate * playerRate / globalRate;
    }

    private boolean hasRoleEffect(IPlayerWW playerWW, UniversalPotionEffectType type) {
        return playerWW.getPotionModifiers().stream()
                .filter(PotionModifier::isAdd)
                .filter(modifier -> modifier.getPotionEffectType() == type)
                .anyMatch(modifier -> this.isRoleIdentifier(modifier.getIdentifier()));
    }

    private int roleSpeedAmplifier(IPlayerWW playerWW) {
        return playerWW.getPotionModifiers().stream()
                .filter(PotionModifier::isAdd)
                .filter(modifier -> modifier.getPotionEffectType() == UniversalPotionEffectType.SPEED)
                .filter(modifier -> this.isRoleIdentifier(modifier.getIdentifier()))
                .map(PotionModifier::getAmplifier)
                .max(Comparator.naturalOrder())
                .orElse(-1);
    }

    private boolean isRoleIdentifier(String identifier) {
        return identifier != null
                && !DRINK_IDENTIFIER.equals(identifier)
                && !SPLASH_IDENTIFIER.equals(identifier);
    }

    private void restoreSpeed(IPlayerWW playerWW) {
        SpeedState state = this.speedStates.get(playerWW.getUUID());
        if (state == null || (!state.overriding && !state.strippedPotion)) {
            return;
        }

        Player player = Bukkit.getPlayer(playerWW.getUUID());
        if (player != null) {
            if (state.strippedPotion) {
                this.restoreSpeedPotion(playerWW, player);
            }
            if (state.overriding) {
                playerWW.setWalkSpeed(state.roleWalk);
            }
        }
        state.overriding = false;
        state.strippedPotion = false;
        state.appliedWalk = DEFAULT_WALK_SPEED;
    }

    private void restoreSpeedPotion(IPlayerWW playerWW, Player player) {
        PotionModifier modifier = playerWW.getPotionModifiers().stream()
                .filter(PotionModifier::isAdd)
                .filter(candidate -> candidate.getPotionEffectType() == UniversalPotionEffectType.SPEED)
                .max(Comparator.comparingInt(PotionModifier::getAmplifier))
                .orElse(null);
        if (modifier == null) {
            return;
        }

        int duration = modifier.getDuration();
        if (duration < 1000000000) {
            duration -= (this.game.getTimer() - modifier.getTimer()) * 20;
        }
        if (duration <= 0) {
            return;
        }

        PotionEffectType type = UniversalPotionEffectType.SPEED.getPotionEffectType();
        VersionUtils.getVersionUtils().addPotionEffect(player, type, duration, modifier.getAmplifier(),
                false, false, false);
    }

    private static final class SpeedState {
        private float roleWalk = DEFAULT_WALK_SPEED;
        private float appliedWalk = DEFAULT_WALK_SPEED;
        private boolean overriding;
        private boolean strippedPotion;
    }
}
