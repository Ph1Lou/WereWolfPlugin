package fr.ph1lou.werewolfplugin.save;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import fr.ph1lou.werewolfapi.game.IConfiguration;
import fr.ph1lou.werewolfapi.statistics.impl.GameReview;
import fr.ph1lou.werewolfplugin.game.Configuration;
import fr.ph1lou.werewolfplugin.game.StorageConfiguration;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.Nullable;

import java.util.logging.Level;

public class Serializer {


    public static Gson gson() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .disableHtmlEscaping()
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

    public static Configuration deserialize(String json) {
        Configuration configuration = parse(json, Configuration.class);
        return configuration == null ? new Configuration() : configuration;
    }

    public static StorageConfiguration deserializeConfiguration(String json) {
        StorageConfiguration configuration = parse(json, StorageConfiguration.class);
        return configuration == null ? new StorageConfiguration() : configuration;
    }

    /**
     * Un fichier vide ou abîmé (arrêt pendant l'écriture) ne doit pas empêcher le plugin de démarrer.
     */
    @Nullable
    private static <T> T parse(String json, Class<T> type) {
        try {
            return gson().fromJson(json, type);
        } catch (JsonParseException e) {
            Bukkit.getLogger().log(Level.WARNING, "[WereWolfPlugin] Unreadable configuration file, default values are used", e);
            return null;
        }
    }

}
