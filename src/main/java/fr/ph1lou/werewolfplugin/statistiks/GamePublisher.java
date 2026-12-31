package fr.ph1lou.werewolfplugin.statistiks;

import com.google.gson.JsonObject;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.statistics.impl.GameReview;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import fr.ph1lou.werewolfplugin.Main;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.logging.Level;
import java.util.regex.Pattern;

/**
 * Dépose le récapitulatif d'une partie terminée dans un dépôt GitHub, lu par le site des parties.
 * Inactif tant que publication.github_token et publication.github_repository sont vides.
 */
public class GamePublisher {

    private static final Pattern REPOSITORY = Pattern.compile("[A-Za-z0-9-]+/[A-Za-z0-9._-]+");
    private static final int CONNECT_TIMEOUT_MS = 5000;
    private static final int READ_TIMEOUT_MS = 15000;
    private static final int MAX_ATTEMPTS = 3;
    private static final long RETRY_DELAY_MS = 5000;

    private GamePublisher() {
    }

    /**
     * À appeler depuis le thread principal ; l'envoi se fait en arrière-plan.
     */
    public static void publish(Main main, @NotNull GameReview gameReview, String json) {

        FileConfiguration config = main.getConfig();
        String token = config.getString("publication.github_token", "").trim();
        String repository = config.getString("publication.github_repository", "").trim();

        if (token.isEmpty() || repository.isEmpty()) {
            return;
        }

        String winner = gameReview.getWinnerCampKey();
        if (winner == null || winner.equals(StatisticsEvents.DEBUG)) {
            info("Game not published: it was stopped before the end");
            return;
        }

        int minimumPlayers = config.getInt("publication.minimum_players");
        if (gameReview.getPlayersCount() < minimumPlayers) {
            info("Game not published: less than " + minimumPlayers + " players");
            return;
        }

        int minimumDuration = config.getInt("publication.minimum_duration");
        if (gameReview.getDuration() < minimumDuration) {
            info("Game not published: shorter than " + minimumDuration + " seconds");
            return;
        }

        if (!REPOSITORY.matcher(repository).matches()) {
            warning("Game not published: publication.github_repository must look like account/repository");
            return;
        }

        String id = gameReview.getGameUUID().toString();
        String siteUrl = config.getString("publication.site_url", "").trim().replaceAll("/+$", "");
        // Message préparé sur le thread principal (traduction + création du composant).
        TextComponent message = siteUrl.isEmpty() ? null : VersionUtils.getVersionUtils().createClickableText(
                main.getWereWolfAPI().translate(Prefix.ORANGE, "werewolf.statistics.message"),
                siteUrl + "/game-view/" + id,
                ClickEvent.Action.OPEN_URL);

        Bukkit.getScheduler().runTaskAsynchronously(main, () -> {
            if (send(token, repository, id, json) && message != null && main.isEnabled()) {
                Bukkit.getScheduler().runTask(main, () -> Bukkit.getOnlinePlayers()
                        .forEach(player -> player.spigot().sendMessage(message)));
            }
        });
    }

    private static boolean send(String token, String repository, String id, String json) {

        JsonObject body = new JsonObject();
        body.addProperty("message", "Partie " + id);
        body.addProperty("content", Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8)));
        byte[] content = body.toString().getBytes(StandardCharsets.UTF_8);

        String problem = "";
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                int status = put("https://api.github.com/repos/" + repository + "/contents/parties/" + id + ".json", token, content);
                if (status == HttpURLConnection.HTTP_CREATED || status == HttpURLConnection.HTTP_OK) {
                    info("Game " + id + " published on " + repository);
                    return true;
                }
                problem = explain(status);
                // 409 : une autre partie a été déposée au même instant.
                if (status != HttpURLConnection.HTTP_CONFLICT && status < 500) {
                    break;
                }
            } catch (IOException | RuntimeException exception) {
                problem = exception.toString();
            }
            if (attempt < MAX_ATTEMPTS) {
                try {
                    Thread.sleep(RETRY_DELAY_MS);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        warning("Game " + id + " not published: " + problem
                + ". It is kept in statistics/" + id + ".json and can be added by hand to the parties folder of " + repository);
        return false;
    }

    private static int put(String address, String token, byte[] content) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        try {
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            // La clé ne doit pas suivre une redirection.
            connection.setInstanceFollowRedirects(false);
            connection.setRequestMethod("PUT");
            connection.setRequestProperty("Authorization", "Bearer " + token);
            connection.setRequestProperty("Accept", "application/vnd.github+json");
            connection.setRequestProperty("User-Agent", "WereWolfPlugin");
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setDoOutput(true);
            connection.setFixedLengthStreamingMode(content.length);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(content);
            }
            return connection.getResponseCode();
        } finally {
            connection.disconnect();
        }
    }

    private static String explain(int status) {
        switch (status) {
            case 401:
                return "GitHub refused the token, it is wrong or expired (401)";
            case 403:
                return "the token cannot write in this repository, or GitHub is limiting requests (403)";
            case 404:
                return "repository not found, or the token has no access to it (404)";
            case 422:
                return "this game is already in the repository (422)";
            default:
                return "GitHub answered " + status;
        }
    }

    private static void info(String message) {
        Bukkit.getLogger().info("[WereWolfPlugin] " + message);
    }

    private static void warning(String message) {
        Bukkit.getLogger().log(Level.WARNING, "[WereWolfPlugin] " + message);
    }
}
