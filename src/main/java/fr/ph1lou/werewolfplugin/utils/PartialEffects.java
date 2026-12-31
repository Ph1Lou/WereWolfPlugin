package fr.ph1lou.werewolfplugin.utils;

import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;

/**
 * Effets partiels de la spec (« Resistance 0.5 »...). Le joueur a bien la potion de niveau I ;
 * le rôle réduit ensuite son taux, sauf si une autre source lui donne l'effet complet.
 */
public final class PartialEffects {

    private PartialEffects() {
    }

    /**
     * @return vrai si toutes les potions de ce type portées par le joueur viennent de cette source
     */
    public static boolean isOnlySource(IPlayerWW playerWW, UniversalPotionEffectType type, String identifier) {
        return playerWW.getPotionModifiers().stream()
                .filter(PotionModifier::isAdd)
                .filter(potionModifier -> potionModifier.getPotionEffectType() == type)
                .allMatch(potionModifier -> potionModifier.getIdentifier().equals(identifier));
    }
}
