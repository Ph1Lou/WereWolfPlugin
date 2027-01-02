package fr.ph1lou.werewolfplugin.guis;


import fr.ph1lou.werewolfapi.annotations.Configuration;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.IConfiguration;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.menu.Menu;
import fr.ph1lou.werewolfapi.platform.menu.MenuContents;
import fr.ph1lou.werewolfapi.platform.menu.MenuItem;
import fr.ph1lou.werewolfapi.platform.menu.MenuProvider;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfapi.utils.Wrapper;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.game.GameManager;
import fr.ph1lou.werewolfplugin.utils.InventoryUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public class ConfigurationsGUI implements MenuProvider {


    public static Menu getInventory() {
        return Menu.builder("global", new ConfigurationsGUI())
                .rows(InventoryUtils
                                .getRowNumbers(Main.get()
                                        .getRegisterManager()
                                        .getConfigsRegister()
                                        .stream()
                                        .mapToInt(value -> 1)
                                        .sum(), false))
                .title(Main.get().getWereWolfAPI().translate("werewolf.menus.configurations.name"))
                .build();
    }

    public static MenuItem getClickableItem(WereWolfAPI game, Configuration configuration, Supplier<Menu> inventory) {
        IConfiguration config = game.getConfig();
        List<String> lore = new ArrayList<>();
        String key = configuration.config().key();
        UniversalMaterial material;

        if (game.getConfig().isConfigActive(key)) {
            lore.addAll(AdvancedConfigurationUtils.getLore(game,
                    configuration.config().loreKey(),
                    new Configuration[0],
                    configuration.timers(),
                    configuration.configValues(),
                    configuration.configurations()));
            if (!lore.isEmpty()) {
                lore.add(game.translate("werewolf.menus.lore.shift"));
            }
            lore.add(0, game.translate("werewolf.utils.enable"));
            material = UniversalMaterial.GREEN_TERRACOTTA;
        } else {
            lore.add(0, game.translate("werewolf.utils.disable"));
            material = UniversalMaterial.RED_TERRACOTTA;
        }

        Optional<String> incompatible = Arrays.stream(configuration
                        .config()
                        .incompatibleConfigs())
                .filter(s -> game.getConfig().isConfigActive(s))
                .map(game::translate).findFirst();

        incompatible
                .ifPresent(configuration1 -> lore.add(game.translate("werewolf.menus.configurations.incompatible",
                        Formatter.format("&configuration&", configuration1))));

        return MenuItem.of(new ItemBuilder(material.getStack())
                .setDisplayName(game.translate(key))
                .setLore(lore)
                .build(), e -> {

            if (e.isShiftClick()) {
                inventory.get().open(e.getPlayer());
            } else if (!incompatible.isPresent() || config.isConfigActive(key)) {
                config.switchConfigValue(key);
            }


        });
    }

    @Override
    public void init(OnlinePlayer player, MenuContents contents) {
        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();

        contents.set(0, 0, MenuItem.of((new ItemBuilder(UniversalMaterial.COMPASS).setDisplayName(game.translate("werewolf.menus.return")).build()), e -> MainGUI.getInventory().open(player)));
    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {

        Main main = Main.get();
        GameManager game = (GameManager) main.getWereWolfAPI();
        List<MenuItem> items = new ArrayList<>();

        main.getRegisterManager().getConfigsRegister()
                .stream()
                .map(Wrapper::getMetaDatas)
                .sorted((o1, o2) -> game.translate(o1.config().key())
                        .compareToIgnoreCase(game.translate(o2.config().key())))
                .filter(config1 -> (config1.config().appearInMenu())
                        || game.isDebug())
                .forEach(configRegister -> items.add(getClickableItem(game, configRegister,
                        () -> AdvancedConfigurationsGUI.getInventory(configRegister,
                                contents.getPage()))));

        InventoryUtils.fillInventory(game, items, contents, ConfigurationsGUI::getInventory, 45);
    }
}

