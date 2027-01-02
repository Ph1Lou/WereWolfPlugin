package fr.ph1lou.werewolfplugin.utils;

import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.bukkit.BukkitAdapter;
import fr.ph1lou.werewolfplugin.Main;
import net.wesjd.anvilgui.AnvilGUI;

import java.util.Collections;
import java.util.function.Consumer;
import java.util.logging.Level;

/**
 * Saisie d'un texte par un joueur, dans une enclume.
 */
public final class TextPrompt {

    private TextPrompt() {
    }

    /**
     * @param text     le texte proposé au départ
     * @param onSubmit reçoit le texte validé
     * @param onClose  reçoit le joueur quand l'enclume se ferme, que le texte soit validé ou non
     * @return false si cette version du serveur ne permet pas d'ouvrir l'enclume : rien n'est alors affiché
     */
    public static boolean open(OnlinePlayer player, String title, String text, Consumer<String> onSubmit, Consumer<OnlinePlayer> onClose) {
        Main main = Main.get();
        try {
            new AnvilGUI.Builder()
                    .text(text)
                    .onClick((integer, stateSnapshot) -> {
                        onSubmit.accept(stateSnapshot.getText());
                        return Collections.singletonList(AnvilGUI.ResponseAction.close());
                    })
                    .itemLeft(UniversalMaterial.FEATHER.getStack())
                    .onClose(snapshot -> onClose.accept(BukkitAdapter.player(snapshot.getPlayer())))
                    .title(title)
                    .plugin(main)
                    .open(BukkitAdapter.player(player));
            return true;
        } catch (RuntimeException | LinkageError exception) {
            // L'enclume dépend du code interne du serveur : elle peut manquer sur une version trop récente.
            main.getLogger().log(Level.WARNING, "Anvil input is not available on this server version", exception);
            return false;
        }
    }
}
