package fr.ph1lou.werewolfplugin.utils;

/**
 * Conversion entre les cycles jour/nuit du plugin et les épisodes de la spec UHC World.
 * <p>
 * Un cycle (DayEvent/NightEvent n) dure 2 x DAY_DURATION (10 min par défaut) ; un épisode
 * de la spec dure 20 min, soit deux cycles. L'épisode k commence donc au jour 2k-1 et
 * sa première nuit est la nuit 2k-1.
 */
public final class Episodes {

    private Episodes() {
    }

    /**
     * @param cycleNumber numéro porté par DayEvent / NightEvent (commence à 1)
     * @return numéro d'épisode correspondant (commence à 1)
     */
    public static int episodeOf(int cycleNumber) {
        return (cycleNumber + 1) / 2;
    }

    /**
     * @param episode numéro d'épisode (commence à 1)
     * @return numéro du premier cycle (jour ou nuit) de cet épisode
     */
    public static int firstCycleOf(int episode) {
        return 2 * episode - 1;
    }

    /**
     * @return vrai si ce cycle est le premier de son épisode
     */
    public static boolean isFirstCycleOfEpisode(int cycleNumber) {
        return cycleNumber % 2 == 1;
    }
}
