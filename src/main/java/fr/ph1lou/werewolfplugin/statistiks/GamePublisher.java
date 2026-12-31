package fr.ph1lou.werewolfplugin.statistiks;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.statistics.impl.GameReview;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import fr.ph1lou.werewolfplugin.Main;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;

/**
 * Envoie le récapitulatif d'une partie terminée au relais, qui le contrôle puis le publie sur le site.
 * Le serveur n'a aucune clé. Désactivable avec publication.enabled.
 */
public class GamePublisher {

    private static final int MAX_ATTEMPTS = 3;
    private static final long RETRY_DELAY_TICKS = 20 * 30;

    private GamePublisher() {
    }

    public static boolean isEnabled(Main main) {
        return main.getConfig().getBoolean("publication.enabled");
    }

    /**
     * Prévient l'administrateur au démarrage : les pseudos des joueurs deviennent publics.
     */
    public static void announce(Main main) {
        if (isEnabled(main)) {
            info("Finished games are published on the WereWolf website (player names, roles and events)."
                    + " To disable it, set publication.enabled to false in config.yml");
        }
    }

    /**
     * À appeler depuis le thread principal ; l'envoi se fait en arrière-plan.
     */
    public static void publish(Main main, @NotNull GameReview gameReview, String json) {

        if (!isEnabled(main) || !main.isEnabled()) {
            return;
        }

        String winner = gameReview.getWinnerCampKey();
        if (winner == null || winner.equals(StatisticsEvents.DEBUG)) {
            info("Game not published: it was stopped before the end");
            return;
        }

        if (hasUnauthenticatedPlayer(main)) {
            info("Game not published: at least one player is not authenticated by Mojang."
                    + " Behind a proxy, enable the forwarding of player UUIDs (ip_forward on BungeeCord, player-info-forwarding on Velocity)");
            return;
        }

        Bukkit.getScheduler().runTaskAsynchronously(main, () -> send(main, gameReview, json, 1));
    }

    /**
     * Mojang donne des UUID de version 4. Un serveur hors ligne en fabrique un de version 3 à partir du pseudo,
     * que n'importe qui peut choisir : la partie fausserait la fiche du vrai joueur.
     */
    private static boolean hasUnauthenticatedPlayer(Main main) {
        return main.getWereWolfAPI().getPlayersWW()
                .stream()
                .anyMatch(playerWW -> playerWW.getUUID().version() != 4);
    }

    /**
     * Hors du thread principal. Après une panne passagère, un nouvel essai est programmé un peu plus tard.
     */
    private static void send(Main main, GameReview gameReview, String json, int attempt) {

        String problem;
        try {
            // Relu à chaque partie : l'adresse du relais peut changer sans mettre à jour le plugin.
            Settings settings = new Gson().fromJson(WebClient.get(StatistiksUtils.ONLINE_FOLDER + "publication.json"), Settings.class);

            if (settings == null || settings.relais == null || settings.relais.isEmpty()) {
                info("Game not published: publication is closed for now");
                return;
            }
            if (gameReview.getPlayersCount() < settings.joueurs_minimum) {
                info("Game not published: less than " + settings.joueurs_minimum + " players");
                return;
            }
            if (gameReview.getDuration() < settings.duree_minimum) {
                info("Game not published: shorter than " + settings.duree_minimum + " seconds");
                return;
            }

            WebClient.Response response = WebClient.post(settings.relais + "/parties", json);
            Answer answer = new Gson().fromJson(response.body, Answer.class);

            if (response.status == 201 && answer != null && answer.url != null && answer.url.startsWith("https://")) {
                info("Game published: " + answer.url);
                sendLink(main, answer.url);
                return;
            }

            problem = answer != null && answer.message != null ? answer.message : "the relay answered " + response.status;
            if (response.status < 500) {
                notPublished(gameReview, problem);
                return;
            }
        } catch (IOException | JsonParseException exception) {
            problem = exception.toString();
        }

        if (attempt >= MAX_ATTEMPTS || !main.isEnabled()) {
            notPublished(gameReview, problem);
            return;
        }
        Bukkit.getScheduler().runTaskLaterAsynchronously(main,
                () -> send(main, gameReview, json, attempt + 1),
                RETRY_DELAY_TICKS);
    }

    private static void sendLink(Main main, String url) {
        if (!main.isEnabled()) {
            return;
        }
        Bukkit.getScheduler().runTask(main, () -> {
            TextComponent message = VersionUtils.getVersionUtils().createClickableText(
                    main.getWereWolfAPI().translate(Prefix.ORANGE, "werewolf.statistics.message"),
                    url,
                    ClickEvent.Action.OPEN_URL);
            Bukkit.getOnlinePlayers().forEach(player -> player.spigot().sendMessage(message));
        });
    }

    private static void notPublished(GameReview gameReview, String problem) {
        Bukkit.getLogger().warning("[WereWolfPlugin] Game not published: " + problem
                + ". It is kept in statistics/" + gameReview.getGameUUID() + ".json");
    }

    private static void info(String message) {
        Bukkit.getLogger().info("[WereWolfPlugin] " + message);
    }

    // Noms des champs de plugin/publication.json, dans le dépôt du site.
    @SuppressWarnings("unused")
    private static class Settings {
        private String relais;
        private int joueurs_minimum;
        private int duree_minimum;
    }

    @SuppressWarnings("unused")
    private static class Answer {
        private String url;
        private String message;
    }
}
