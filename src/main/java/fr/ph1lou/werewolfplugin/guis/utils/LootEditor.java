package fr.ph1lou.werewolfplugin.guis.utils;

import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.IStuffManager;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.PlayerMode;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.UUID;

/**
 * Modification d'un équipement (départ, mort ou rôle) directement dans l'inventaire de l'hôte, en créatif.
 */
public final class LootEditor {

    private static final int INVENTORY_SIZE = 40;
    private static final int FIRST_ARMOR_SLOT = 36;

    private LootEditor() {
    }

    /**
     * Met de côté l'inventaire de l'hôte, rendu par la commande de validation, et le remplace par l'équipement à modifier.
     */
    public static void open(OnlinePlayer player, IStuffManager stuffManager, List<? extends ItemStack> loot) {

        UUID uuid = player.getUniqueId();
        player.setMode(PlayerMode.CREATIVE);

        if (!stuffManager.isInTempStuff(uuid)) {
            ItemStack[] items = new ItemStack[INVENTORY_SIZE];
            for (int i = 0; i < INVENTORY_SIZE; i++) {
                items[i] = player.getItem(i);
            }
            stuffManager.putTempStuff(uuid, items);
        }

        player.clearInventory();
        // L'armure ne fait pas partie de l'équipement : ses emplacements sont bloqués.
        for (int i = FIRST_ARMOR_SLOT; i < INVENTORY_SIZE; i++) {
            player.setItem(i, UniversalMaterial.BARRIER.getStack());
        }
        loot.forEach(player::giveItem);
    }
}
