package fr.ph1lou.werewolfplugin.utils;

import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;

public final class GroupUtils {

    private GroupUtils() {
    }

    /**
     * @return vrai si le joueur et ceux qui l'entourent sont plus nombreux que la taille de groupe autorisée
     */
    public static boolean isInOversizedGroup(WereWolfAPI game, IPlayerWW playerWW) {
        int distance = game.getConfig().getValue(IntValueBase.RONIN_GROUP_DISTANCE);
        long nearby = game.getAlivePlayersWW()
                .stream()
                .filter(other -> !other.equals(playerWW))
                .filter(other -> other.distance(playerWW) < distance)
                .count();
        return nearby >= game.getGroup();
    }
}
