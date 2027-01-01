package fr.ph1lou.werewolfplugin.utils;

/**
 * Déroulé d'une mort, en secondes depuis le coup fatal. Spec : 10 secondes pour ressusciter.
 */
public final class DeathTimings {

    /** Pouvoirs automatiques, et proposition faite à l'Infect Père des Loups. */
    public static final int FIRST = 1;
    /** Fin de la proposition de l'Infect, et proposition faite à la Sorcière. */
    public static final int THIRD = 5;
    /** Mort définitive. */
    public static final int FINAL = 10;

    private DeathTimings() {
    }
}
