package fr.ph1lou.werewolfplugin.guis;


import fr.ph1lou.werewolfapi.annotations.RandomEvent;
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

public class AdvancedEventsGUI implements MenuProvider {

    private final RandomEvent event;
    private final int page;

    public AdvancedEventsGUI(RandomEvent event, int page) {
        this.event = event;
        this.page = page;
    }

    public static Menu getInventory(RandomEvent register, int page) {

        Main api = Main.get();

        WereWolfAPI game = api.getWereWolfAPI();
        return Menu.builder("advanced" + register.key(), new AdvancedEventsGUI(register, page))
                .rows(InventoryUtils.getRowNumbers((register.configurations().length
                                + register.timers().length +
                                register.configValues().length) * 2, true))
                .title(game.translate("werewolf.menus.advanced_tool_role.menu",
                        Formatter.role(game.translate(register.key()))))
                .build();
    }


    @Override
    public void init(OnlinePlayer player, MenuContents contents) {
        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();

        contents.set(0, 0, MenuItem.of(new ItemBuilder(UniversalMaterial.COMPASS)
                        .setDisplayName(game.translate("werewolf.menus.return")).build(),
                e -> RandomEventsGUI.getInventory().open(player, page)));

    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {

        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();

        AtomicInteger i = new AtomicInteger(2);

        AdvancedConfigurationUtils.getIntConfigs(game, this.event.configValues()).forEach(clickableItem -> {
            contents.set(i.get() / 9, i.get() % 9, clickableItem);
            i.set(i.get() + 2);
        });

        AdvancedConfigurationUtils.getTimers(game, this.event.timers()).forEach(clickableItem -> {
            contents.set(i.get() / 9, i.get() % 9, clickableItem);
            i.set(i.get() + 2);
        });

        AdvancedConfigurationUtils.getConfigs(game, this.event.configurations(), () -> getInventory(this.event, this.page)).forEach(clickableItem -> {
            contents.set(i.get() / 9, i.get() % 9, clickableItem);
            i.set(i.get() + 2);
        });
    }

}

