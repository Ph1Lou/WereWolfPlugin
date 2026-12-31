package fr.ph1lou.werewolfplugin.utils;

import fr.ph1lou.werewolfapi.game.WereWolfAPI;

/**
 * Réglage « un jour sur deux » d'un rôle : un jour du plugin dure un cycle jour/nuit,
 * un épisode de la spec en dure deux.
 */
public class EveryOtherDay {

    private final String configKey;
    private int lastDay = -8;

    public EveryOtherDay(String configKey) {
        this.configKey = configKey;
    }

    /**
     * À appeler une fois par jour (ou par nuit). Rappeler la méthode pour le même jour donne le même résultat.
     *
     * @return vrai si le rôle a déjà agi la veille et doit passer son tour
     */
    public boolean skip(WereWolfAPI game, int day) {
        if (game.getConfig().isConfigActive(this.configKey) && day == this.lastDay + 1) {
            return true;
        }
        this.lastDay = day;
        return false;
    }
}
