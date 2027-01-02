package fr.ph1lou.werewolfplugin.worldloader;

/**
 * Nombre de chunks à demander à chaque passage de la prégénération.
 *
 * <p>Sur Spigot, un chunk demandé est généré aussitôt : rien n'est jamais en attente et la règle d'origine suffit. Sur
 * Paper, la génération se fait hors du fil du serveur : on laisse plus de chunks en attente tant que le serveur tient
 * ses 20 ticks par seconde, et moins dès qu'il ralentit.
 */
class FillRate {

    /**
     * Chaque chunk à générer en demande trois : lui-même et deux voisins.
     */
    private static final int REQUESTS_PER_CHUNK = 3;
    private static final int MIN_WAITING = 3;
    private static final int MAX_WAITING = 16;
    private static final long NORMAL_TICK_MILLIS = 55;
    private static final long SLOW_TICK_MILLIS = 65;

    private final int chunksPerRun;
    private int maxWaiting = MIN_WAITING;

    FillRate(int chunksPerRun) {
        this.chunksPerRun = chunksPerRun;
    }

    /**
     * @param finished        demandes terminées depuis le passage précédent
     * @param waiting         demandes encore en attente
     * @param millisSinceLast durée écoulée depuis le passage précédent
     */
    int chunksToRequest(int finished, int waiting, long millisSinceLast) {
        if (finished == 0 && waiting == 0) {
            return this.chunksPerRun;
        }
        int chunks = (finished - waiting) / REQUESTS_PER_CHUNK + MIN_WAITING;

        if (waiting > 0) {
            if (millisSinceLast > SLOW_TICK_MILLIS) {
                this.maxWaiting = Math.max(MIN_WAITING, this.maxWaiting / 2);
            } else if (millisSinceLast <= NORMAL_TICK_MILLIS) {
                this.maxWaiting = Math.min(MAX_WAITING, this.maxWaiting + 1);
            }
            chunks = Math.max(chunks, this.maxWaiting - waiting / REQUESTS_PER_CHUNK);
        }
        return Math.min(this.chunksPerRun, chunks);
    }
}
