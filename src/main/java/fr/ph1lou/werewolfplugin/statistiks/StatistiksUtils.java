package fr.ph1lou.werewolfplugin.statistiks;

import com.google.gson.Gson;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.statistics.impl.GameReview;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.game.GameManager;
import fr.ph1lou.werewolfplugin.save.FileUtils_;
import fr.ph1lou.werewolfplugin.save.Serializer;
import fr.ph1lou.werewolfplugin.utils.Contributor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.stream.Collectors;

public class StatistiksUtils {

    private static final int CONNECT_TIMEOUT_MS = 3000;
    private static final int READ_TIMEOUT_MS = 5000;

    // Lue depuis le thread du chat (asynchrone) : liste thread-safe.
    private static final List<Contributor> contributors = new CopyOnWriteArrayList<>(Collections.singleton(new Contributor(UUID.fromString("056be797-2a0b-4807-9af5-37faf5384396"), 0)));
    private static volatile List<String> messages = new ArrayList<>();
    private static int index = 0;

    public static String getMessage() {
        List<String> current = messages;
        return current.size() == 0 ? "" : current.get(index++ % current.size());
    }

    public static List<? extends Contributor> getContributors() {
        return contributors;
    }

    /**
     * Exécute la requête hors du thread principal, puis passe le résultat au thread principal.
     * Si le plugin est en train de s'arrêter (scheduler indisponible), exécute en direct.
     */
    private static <T> void runAsync(Main main, IOSupplier<T> request, Consumer<T> onMainThread) {
        Runnable task = () -> {
            final T result;
            try {
                result = request.get();
            } catch (IOException | RuntimeException exception) {
                Bukkit.getLogger().log(Level.WARNING, "[WereWolfPlugin] Request to api.ph1lou.fr failed: " + exception.getMessage());
                return;
            }
            if (result == null) {
                return;
            }
            if (main.isEnabled()) {
                Bukkit.getScheduler().runTask(main, () -> onMainThread.accept(result));
            } else {
                onMainThread.accept(result);
            }
        };

        if (main.isEnabled()) {
            Bukkit.getScheduler().runTaskAsynchronously(main, task);
        } else {
            task.run();
        }
    }

    private static HttpURLConnection openConnection(String address, String method) throws IOException {
        HttpURLConnection con = (HttpURLConnection) new URL(address).openConnection();
        con.setConnectTimeout(CONNECT_TIMEOUT_MS);
        con.setReadTimeout(READ_TIMEOUT_MS);
        con.setRequestMethod(method);
        con.setRequestProperty("Accept", "application/json");
        return con;
    }

    private static String readBody(HttpURLConnection con) throws IOException {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }
            return response.toString();
        } finally {
            con.disconnect();
        }
    }

    public static void loadMessages() {

        Main main = JavaPlugin.getPlugin(Main.class);
        WereWolfAPI game = main.getWereWolfAPI();
        String language = main.getConfig().getString("lang");
        // Traduction calculée sur le thread principal, avant de partir en asynchrone.
        String prefix = game.translate(Prefix.LIGHT_BLUE);

        StatistiksUtils.<String[]>runAsync(main,
                () -> new Gson().fromJson(readBody(openConnection("https://api.ph1lou.fr/messages/" + language, "GET")), String[].class),
                result -> messages = Arrays.stream(result)
                        .map(s -> prefix + s)
                        .collect(Collectors.toList()));
    }

    public static void loadContributors() {

        Main main = JavaPlugin.getPlugin(Main.class);

        StatistiksUtils.<Contributor[]>runAsync(main,
                () -> new Gson().fromJson(readBody(openConnection("https://api.ph1lou.fr/users/contributor", "GET")), Contributor[].class),
                result -> contributors.addAll(Arrays.asList(result)));
    }

    public static void postGame(Main main, @NotNull GameReview gameReview) {

        String jsonInputString = Serializer.serialize(gameReview);
        File file = new File(main.getDataFolder() + File.separator + "statistics", gameReview.getGameUUID() + ".json");

        FileUtils_.save(file, jsonInputString);

        if (gameReview.getWinnerCampKey() == null || gameReview.getWinnerCampKey().equals(StatisticsEvents.DEBUG)) {
            Bukkit.getLogger().warning("[WereWolfPlugin] Statistics no send because game not ended");
            return;
        }

        if (gameReview.getPlayersCount() < 17) {
            Bukkit.getLogger().warning("[WereWolfPlugin] Statistics no send because player size < 17");
            return;
        }

        if (main.getWereWolfAPI().getTimer() < 3600) {
            Bukkit.getLogger().warning("[WereWolfPlugin] Statistics no send because game duration < 1h");
            return;
        }

        if (((GameManager) main.getWereWolfAPI()).isCrack()) {
            Bukkit.getLogger().warning("[WereWolfPlugin] Statistics no send because Server Crack");
            return;
        }

        // Message préparé sur le thread principal (traduction + création du composant).
        TextComponent msg = VersionUtils.getVersionUtils().createClickableText(main.getWereWolfAPI().translate(Prefix.ORANGE, "werewolf.statistics"),
                String.format("https://werewolf.ph1lou.fr/game-view/%s", gameReview.getGameUUID().toString()),
                ClickEvent.Action.OPEN_URL);

        StatistiksUtils.<Boolean>runAsync(main, () -> {
            HttpURLConnection con = openConnection("https://api.ph1lou.fr/games/create", "POST");
            con.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            con.setDoOutput(true);
            try (OutputStream os = con.getOutputStream()) {
                os.write(jsonInputString.getBytes(StandardCharsets.UTF_8));
            }
            readBody(con);
            return Boolean.TRUE;
        }, sent -> Bukkit.getOnlinePlayers().forEach(player -> player.spigot().sendMessage(msg)));
    }

    @FunctionalInterface
    private interface IOSupplier<T> {
        T get() throws IOException;
    }
}
