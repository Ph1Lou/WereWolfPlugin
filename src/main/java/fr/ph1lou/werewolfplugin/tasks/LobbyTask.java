package fr.ph1lou.werewolfplugin.tasks;

import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.platform.GameScheduler;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfplugin.game.GameManager;
import fr.ph1lou.werewolfplugin.scoreboards.ScoreBoard;


public class LobbyTask {


    private final GameManager game;

    public LobbyTask(GameManager game) {
        this.game = game;
    }

    /**
     * Met à jour le tableau d'affichage chaque seconde, jusqu'au début de la téléportation.
     */
    public void start() {
        GameScheduler.repeat(this::run, 0, 20);
    }

    private void run(GameScheduler.Task task) {

        if (game.isState(StateGame.END)) {
            task.cancel();
            return;
        }

        ((ScoreBoard) game.getScoreboard()).updateBoard();

        if (game.isState(StateGame.TRANSPORTATION)) {
            task.cancel();
            BukkitUtils.registerListener(new TransportationTask(game));
        }
    }
}
