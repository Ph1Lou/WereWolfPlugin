package fr.ph1lou.werewolfplugin.save;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import fr.ph1lou.werewolfapi.game.IConfiguration;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.statistics.impl.GameReview;
import fr.ph1lou.werewolfplugin.game.Configuration;
import fr.ph1lou.werewolfplugin.game.StorageConfiguration;
import org.apache.commons.io.FileUtils;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;

public class Serializer {

    private static final String UNREADABLE_FOLDER = "unreadable";

    public static Gson gson() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .disableHtmlEscaping()
                // Format ISO avec fuseau : le format par défaut change selon la version de Java.
                .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
                .create();
    }

    public static String serialize(IConfiguration config) {
        return gson().toJson(config);
    }

    public static String serialize(StorageConfiguration config) {
        return gson().toJson(config);
    }


    public static String serialize(GameReview game) {
        return gson().toJson(game);
    }

    public static Configuration deserialize(File file) {
        Configuration configuration = parse(file, Configuration.class);
        return configuration == null ? new Configuration() : configuration;
    }

    public static StorageConfiguration deserializeConfiguration(File file) {
        StorageConfiguration configuration = parse(file, StorageConfiguration.class);
        return configuration == null ? new StorageConfiguration() : configuration;
    }

    /**
     * Un fichier vide ou abîmé (arrêt pendant l'écriture, erreur de saisie) ne doit pas empêcher le plugin de démarrer.
     */
    @Nullable
    private static <T> T parse(File file, Class<T> type) {
        try {
            return gson().fromJson(FileUtils_.loadContent(file), type);
        } catch (JsonParseException e) {
            GameServer.getLogger().log(Level.WARNING, "[WereWolfPlugin] Unreadable configuration file " + file
                    + ", default values are used", e);
            keepUnreadableFile(file);
            return null;
        }
    }

    /**
     * Le fichier sera réécrit au lancement de la partie : en garder une copie, hors du dossier des sauvegardes
     * pour qu'elle n'apparaisse pas dans le menu. La date du fichier évite de le copier à chaque démarrage.
     */
    private static void keepUnreadableFile(File file) {
        File copy = new File(file.getAbsoluteFile().getParentFile().getParentFile(), UNREADABLE_FOLDER
                + File.separator + file.lastModified() + "-" + file.getName());
        try {
            FileUtils.copyFile(file, copy);
            GameServer.getLogger().warning("[WereWolfPlugin] The unreadable file is kept in " + copy);
        } catch (IOException e) {
            GameServer.getLogger().log(Level.WARNING, "[WereWolfPlugin] Failed to keep a copy of " + file, e);
        }
    }

}
