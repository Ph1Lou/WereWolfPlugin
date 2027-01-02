package fr.ph1lou.werewolfplugin.statistiks;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.statistics.impl.GameReview;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.save.FileUtils_;
import fr.ph1lou.werewolfplugin.save.Serializer;
import fr.ph1lou.werewolfplugin.utils.Contributor;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class StatistiksUtils {

    /**
     * Fichiers modifiables sans mettre à jour le plugin : messages, contributeurs et adresse du relais.
     */
    static final String ONLINE_FOLDER = "https://raw.githubusercontent.com/Ph1Lou/werewolf-parties/main/plugin/";

    private static final UUID AUTHOR = UUID.fromString("056be797-2a0b-4807-9af5-37faf5384396");

    // Lue depuis le thread du chat (asynchrone) : liste thread-safe, complétée quand le fichier en ligne est lu.
    private static final List<Contributor> contributors = new CopyOnWriteArrayList<>(Collections.singletonList(new Contributor(AUTHOR, 0)));
    private static List<String> messages = Collections.emptyList();
    private static int index = 0;

    public static List<? extends Contributor> getContributors() {
        return contributors;
    }

    /**
     * @return le message suivant, ou une chaîne vide s'il n'y en a pas
     */
    public static String getMessage() {
        return messages.isEmpty() ? "" : messages.get(index++ % messages.size());
    }

    public static void loadMessages() {

        Main main = JavaPlugin.getPlugin(Main.class);
        String language = main.getConfig().getString("lang", "");
        // Traduction calculée sur le thread principal, avant de partir en asynchrone.
        String prefix = main.getWereWolfAPI().translate(Prefix.LIGHT_BLUE);
        Type type = new TypeToken<Map<String, List<String>>>() {
        }.getType();

        StatistiksUtils.<Map<String, List<String>>>load(main, "messages.json", type,
                result -> messages = result.getOrDefault(language, Collections.emptyList())
                        .stream()
                        .filter(Objects::nonNull)
                        .map(message -> prefix + message)
                        .collect(Collectors.toList()));
    }

    public static void loadContributors() {
        StatistiksUtils.<Contributor[]>load(JavaPlugin.getPlugin(Main.class), "contributeurs.json", Contributor[].class,
                result -> contributors.addAll(Arrays.stream(result)
                        .filter(contributor -> contributor != null && contributor.getUuid() != null)
                        .filter(contributor -> !contributor.getUuid().equals(AUTHOR))
                        .collect(Collectors.toList())));
    }

    /**
     * Lit un fichier en ligne hors du thread principal, puis passe le résultat au thread principal.
     */
    private static <T> void load(Main main, String file, Type type, Consumer<T> onMainThread) {
        Bukkit.getScheduler().runTaskAsynchronously(main, () -> {
            T result;
            try {
                result = new Gson().fromJson(WebClient.get(ONLINE_FOLDER + file), type);
            } catch (IOException | JsonParseException exception) {
                GameServer.getLogger().warning("[WereWolfPlugin] Unable to read " + file + " online: " + exception);
                return;
            }
            if (result != null && main.isEnabled()) {
                Bukkit.getScheduler().runTask(main, () -> onMainThread.accept(result));
            }
        });
    }

    /**
     * Enregistre le récapitulatif de la partie en local, dans plugins/WereWolfPlugin/statistics,
     * puis le publie si la publication est active.
     */
    public static void saveGame(Main main, @NotNull GameReview gameReview) {
        String json = Serializer.serialize(gameReview);
        File file = new File(main.getDataFolder() + File.separator + "statistics", gameReview.getGameUUID() + ".json");
        FileUtils_.save(file, json);
        GamePublisher.publish(main, gameReview, json);
    }
}
