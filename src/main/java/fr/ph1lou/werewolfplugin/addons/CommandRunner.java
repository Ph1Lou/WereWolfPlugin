package fr.ph1lou.werewolfplugin.addons;

import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import org.bukkit.entity.Player;

import java.util.Map;

/**
 * Crée et exécute les commandes du registre. Une commande qui n'a pas pu être créée est absente.
 */
public final class CommandRunner {

    private CommandRunner() {
    }

    public static <T> void instantiate(Class<T> clazz, String key, Map<String, T> commands) {
        AddonGuard.get().run(clazz, "constructor", () -> commands.put(key, clazz.getConstructor().newInstance()));
    }

    /**
     * Prévient le joueur si la commande a échoué, comme le ferait Bukkit.
     */
    public static void execute(WereWolfAPI game, Player player, Object command, AddonGuard.Action action) {
        if (!AddonGuard.get().run(command.getClass(), "execute", action)) {
            player.sendMessage(game.translate(Prefix.RED, "werewolf.addons.command_error"));
        }
    }
}
