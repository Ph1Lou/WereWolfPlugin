package fr.ph1lou.werewolfplugin.utils;

import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.Position;
import fr.ph1lou.werewolfapi.platform.bukkit.BukkitAdapter;
import io.papermc.lib.PaperLib;

/**
 * Téléportation qui charge la destination sans bloquer le serveur, quand il sait le faire (Paper).
 */
public final class AsyncTeleport {

    private AsyncTeleport() {
    }

    public static void teleport(OnlinePlayer player, Position destination) {
        PaperLib.teleportAsync(BukkitAdapter.player(player), BukkitAdapter.location(destination));
    }
}
