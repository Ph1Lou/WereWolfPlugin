package fr.ph1lou.werewolfplugin.guis;


import fr.ph1lou.werewolfapi.enums.Camp;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.IConfiguration;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.menu.Menu;
import fr.ph1lou.werewolfapi.platform.menu.MenuContents;
import fr.ph1lou.werewolfapi.platform.menu.MenuItem;
import fr.ph1lou.werewolfapi.platform.menu.MenuProvider;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.utils.InventoryUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class TrollChoiceGUI implements MenuProvider {

    private Category category;

    public TrollChoiceGUI(OnlinePlayer player, Category category) {
        this.category = category;
    }

    public static Menu getInventory(OnlinePlayer player, Category category) {
        return Menu.builder("troll", new TrollChoiceGUI(player, category))
                .rows(6)
                .title(Main.get().getWereWolfAPI().translate("werewolf.menus.troll.name"))
                .build();
    }


    @Override
    public void init(OnlinePlayer player, MenuContents contents) {
        WereWolfAPI game = Main.get().getWereWolfAPI();
        contents.set(0, 0, MenuItem.of((new ItemBuilder(UniversalMaterial.COMPASS)
                .setDisplayName(game.translate("werewolf.menus.return")).build()),
                e -> AdvancedSettingsGUI.getInventory().open(player)));
    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {
        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();
        IConfiguration config = game.getConfig();

        contents.set(5, 1, MenuItem.of(
                new ItemBuilder(
                        Category.WEREWOLF == this.category ?
                                UniversalMaterial.EMERALD_BLOCK : UniversalMaterial.REDSTONE_BLOCK)
                        .setDisplayName(game.translate(Camp.WEREWOLF.getKey()))
                        .build(), e -> this.category = Category.WEREWOLF));
        contents.set(5, 3, MenuItem.of((
                new ItemBuilder(
                        Category.VILLAGER == this.category ?
                                UniversalMaterial.EMERALD_BLOCK : UniversalMaterial.REDSTONE_BLOCK)
                        .setDisplayName(game.translate(Camp.VILLAGER.getKey()))
                        .build()), e -> this.category = Category.VILLAGER));
        contents.set(5, 5, MenuItem.of((
                new ItemBuilder(
                        Category.NEUTRAL == this.category ?
                                UniversalMaterial.EMERALD_BLOCK : UniversalMaterial.REDSTONE_BLOCK)
                        .setDisplayName(game.translate(Camp.NEUTRAL.getKey()))
                        .build()), e -> this.category = Category.NEUTRAL));


        List<MenuItem> items = new ArrayList<>();


        main.getRegisterManager().getRolesRegister()
                .stream()
                .sorted((o1, o2) -> game.translate(o1.getMetaDatas().key())
                        .compareToIgnoreCase(game.translate(o2.getMetaDatas().key())))
                .forEach(roleRegister -> {

                    String key = roleRegister.getMetaDatas().key();

                    if (roleRegister.getMetaDatas().category() == this.category) {

                        List<String> lore = Arrays.stream(roleRegister.getMetaDatas().loreKey())
                                .map(game::translate)
                                .collect(Collectors.toList());

                        if (config.getTrollKey().equals(key)) {
                            items.add(MenuItem.display(new ItemBuilder(UniversalMaterial.GREEN_TERRACOTTA.getStack()).setLore(lore)
                                    .setDisplayName(game.translate(key)).build()));
                        } else {
                            items.add(MenuItem.of((new ItemBuilder(UniversalMaterial.RED_TERRACOTTA.getStack())
                                    .setLore(lore)
                                    .setDisplayName(game.translate(key)).build()), event ->
                                    config.setTrollKey(roleRegister.getMetaDatas().key())));
                        }

                    }
                });

        InventoryUtils.fillInventory(game, items, contents, () -> getInventory(player, this.category), 36);

    }
}

