package fr.ph1lou.werewolfplugin.guis;


import fr.ph1lou.werewolfapi.annotations.Configuration;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.menu.Menu;
import fr.ph1lou.werewolfapi.platform.menu.MenuContents;
import fr.ph1lou.werewolfapi.platform.menu.MenuItem;
import fr.ph1lou.werewolfapi.platform.menu.MenuProvider;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.utils.InventoryUtils;

import java.util.concurrent.atomic.AtomicInteger;

public class AdvancedConfigurationsGUI implements MenuProvider {

    private final Configuration configuration;
    private final int page;

    public AdvancedConfigurationsGUI(Configuration configuration, int page) {
        this.configuration = configuration;
        this.page = page;
    }

    public static Menu getInventory(Configuration configuration, int page) {

        Main api = Main.get();

        WereWolfAPI game = api.getWereWolfAPI();
        return Menu.builder("advanced" + configuration.config().key(), new AdvancedConfigurationsGUI(configuration, page))
                .rows(InventoryUtils.getRowNumbers((configuration.timers().length +
                                configuration.configValues().length + configuration.configurations().length) * 2, true))
                .title(game.translate("werewolf.menus.advanced_tool_role.menu",
                        Formatter.role(game.translate(configuration.config().key()))))
                .build();
    }


    @Override
    public void init(OnlinePlayer player, MenuContents contents) {
        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();

        contents.set(0, 0, MenuItem.of(new ItemBuilder(UniversalMaterial.COMPASS)
                        .setDisplayName(game.translate("werewolf.menus.return")).build(),
                e -> ConfigurationsGUI.getInventory().open(player, this.page)));

    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {

        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();
        AtomicInteger i = new AtomicInteger(2);

        AdvancedConfigurationUtils.getIntConfigs(game, this.configuration.configValues()).forEach(clickableItem -> {
            contents.set(i.get() / 9, i.get() % 9, clickableItem);
            i.set(i.get() + 2);
        });

        AdvancedConfigurationUtils.getTimers(game, this.configuration.timers()).forEach(clickableItem -> {
            contents.set(i.get() / 9, i.get() % 9, clickableItem);
            i.set(i.get() + 2);
        });

        AdvancedConfigurationUtils.getConfigBasic(game, this.configuration.configurations()).forEach(clickableItem -> {
            contents.set(i.get() / 9, i.get() % 9, clickableItem);
            i.set(i.get() + 2);
        });
    }


}

