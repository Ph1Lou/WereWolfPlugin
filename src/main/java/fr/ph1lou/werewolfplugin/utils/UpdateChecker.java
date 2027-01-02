package fr.ph1lou.werewolfplugin.utils;

import fr.ph1lou.werewolfapi.platform.GameScheduler;
import fr.ph1lou.werewolfapi.platform.GameServer;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.Scanner;
import java.util.function.Consumer;

public class UpdateChecker {

    private final int resourceId;

    public UpdateChecker(int resourceId) {
        this.resourceId = resourceId;
    }

    private InputStream open() throws IOException {
        URLConnection connection = new URL("https://api.spigotmc.org/legacy/update.php?resource=" + this.resourceId).openConnection();
        // Sans limite, une vérification sans réponse garderait un fil, le joueur et sa partie.
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        return connection.getInputStream();
    }

    /**
     * @param consumer reçoit la dernière version publiée, sur le fil principal
     */
    public void getVersion(final Consumer<String> consumer) {
        GameScheduler.supplyAsync(this::fetchVersion, consumer);
    }

    @Nullable
    private String fetchVersion() {
        try (InputStream inputStream = this.open(); Scanner scanner = new Scanner(inputStream)) {
            return scanner.hasNext() ? scanner.next() : null;
        } catch (IOException exception) {
            GameServer.getLogger().info("[WereWolfPlugin] Cannot look for updates: " + exception.getMessage());
            return null;
        }
    }
}
