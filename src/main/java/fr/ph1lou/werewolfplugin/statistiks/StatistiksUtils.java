package fr.ph1lou.werewolfplugin.statistiks;

import fr.ph1lou.werewolfapi.statistics.impl.GameReview;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.save.FileUtils_;
import fr.ph1lou.werewolfplugin.save.Serializer;
import fr.ph1lou.werewolfplugin.utils.Contributor;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class StatistiksUtils {

    private static final List<Contributor> contributors = Collections.singletonList(new Contributor(UUID.fromString("056be797-2a0b-4807-9af5-37faf5384396"), 0));

    public static List<? extends Contributor> getContributors() {
        return contributors;
    }

    /**
     * Enregistre le récapitulatif de la partie en local, dans plugins/WereWolfPlugin/statistics,
     * puis le publie si la publication est configurée.
     */
    public static void saveGame(Main main, @NotNull GameReview gameReview) {
        String json = Serializer.serialize(gameReview);
        File file = new File(main.getDataFolder() + File.separator + "statistics", gameReview.getGameUUID() + ".json");
        FileUtils_.save(file, json);
        GamePublisher.publish(main, gameReview, json);
    }
}
