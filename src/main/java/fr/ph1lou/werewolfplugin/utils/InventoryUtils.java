package fr.ph1lou.werewolfplugin.utils;

import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.menu.Menu;
import fr.ph1lou.werewolfapi.platform.menu.MenuContents;
import fr.ph1lou.werewolfapi.platform.menu.MenuItem;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;

import java.util.List;
import java.util.function.Supplier;

public class InventoryUtils {

    public static int getRowNumbers(int elements, boolean onFirstLine) {
        if (onFirstLine) {
            elements -= 8;
        }
        if (elements <= 0) {
            return 1;
        }
        return 1 + Math.min(5, (elements - 1) / 9 + 1);
    }

    public static void fillInventory(WereWolfAPI game, List<MenuItem> items, MenuContents contents, Supplier<Menu> currentInventory, int maxSize) {

        if (items.size() > maxSize) {

            int itemsPerPage = maxSize - 9;
            int currentPage = contents.getPage();
            int firstItem = currentPage * itemsPerPage;

            for (int i = 0; i < itemsPerPage; i++) {
                int index = firstItem + i;
                contents.set(i / 9 + 1, i % 9, index < items.size() ? items.get(index) : null);
            }

            int page = currentPage + 1;
            contents.set(4, 0, null);
            contents.set(4, 1, null);
            contents.set(4, 3, null);
            contents.set(4, 5, null);
            contents.set(4, 7, null);
            contents.set(4, 8, null);

            if (currentPage > 0) {
                contents.set(4, 2, MenuItem.of(new ItemBuilder(UniversalMaterial.ARROW)
                                .setDisplayName(game.translate("werewolf.menus.pagination.previous",
                                        Formatter.format("&current&", page),
                                        Formatter.format("&previous&", page - 1)))
                                .build(),
                        e -> currentInventory.get().open(e.getPlayer(), currentPage - 1)));
            }

            if (firstItem + itemsPerPage < items.size()) {
                contents.set(4, 6, MenuItem.of(new ItemBuilder(UniversalMaterial.ARROW)
                                .setDisplayName(game.translate("werewolf.menus.pagination.next",
                                        Formatter.format("&current&", page),
                                        Formatter.format("&next&", page + 1)))
                                .build(),
                        e -> currentInventory.get().open(e.getPlayer(), currentPage + 1)));
            }

            contents.set(4, 4, MenuItem.display(new ItemBuilder(UniversalMaterial.SIGN)
                    .setDisplayName(game.translate("werewolf.menus.pagination.current",
                            Formatter.format("&current&", page),
                            Formatter.format("&sum&", items.size() / (maxSize - 9) + 1)))
                    .build()));
        } else {
            int i = 0;
            for (MenuItem clickableItem : items) {
                contents.set(i / 9 + 1, i % 9, clickableItem);
                i++;
            }
            for (int k = i; k < maxSize; k++) {
                contents.set(k / 9 + 1, k % 9, null);
            }
        }
    }
}
