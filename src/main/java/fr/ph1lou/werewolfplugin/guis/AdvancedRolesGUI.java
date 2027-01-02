package fr.ph1lou.werewolfplugin.guis;


import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.ChatMessage;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.menu.Menu;
import fr.ph1lou.werewolfapi.platform.menu.MenuContents;
import fr.ph1lou.werewolfapi.platform.menu.MenuItem;
import fr.ph1lou.werewolfapi.platform.menu.MenuProvider;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.guis.utils.Filter;
import fr.ph1lou.werewolfplugin.guis.utils.LootEditor;
import fr.ph1lou.werewolfplugin.utils.InventoryUtils;

import java.util.concurrent.atomic.AtomicInteger;

public class AdvancedRolesGUI implements MenuProvider {

    private final Role register;
    private final int page;

    public AdvancedRolesGUI(Role register, int page) {
        this.register = register;
        this.page = page;
    }

    public static Menu getInventory(Role register, int page) {

        Main api = Main.get();

        WereWolfAPI game = api.getWereWolfAPI();
        return Menu.builder("advanced" + register.key(), new AdvancedRolesGUI(register, page))
                .rows(InventoryUtils.getRowNumbers(
                        (register.configurations().length
                                + register.timers().length +
                                register.configValues().length + 1) * 2, true))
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
                e -> RolesGUI.getInventory(player, Filter.getCategoryFilter(register.category())).open(player, page)));

        contents.set(0, 2, MenuItem.of(new ItemBuilder(UniversalMaterial.CHEST).setDisplayName(game.translate("werewolf.menus.advanced_tool_role.config",
                        Formatter.role(game.translate(register.key())))).build(),
                event -> manageStuff(player)));
    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {

        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();


        AtomicInteger i = new AtomicInteger(4);

        AdvancedConfigurationUtils.getIntConfigs(game, this.register.configValues()).forEach(clickableItem -> {
            contents.set(i.get() / 9, i.get() % 9, clickableItem);
            i.set(i.get() + 2);
        });

        AdvancedConfigurationUtils.getTimers(game, this.register.timers()).forEach(clickableItem -> {
            contents.set(i.get() / 9, i.get() % 9, clickableItem);
            i.set(i.get() + 2);
        });

        AdvancedConfigurationUtils.getConfigs(game, this.register.configurations(), () -> getInventory(this.register, this.page)).forEach(clickableItem -> {
            contents.set(i.get() / 9, i.get() % 9, clickableItem);
            i.set(i.get() + 2);
        });
    }


    private void manageStuff(OnlinePlayer player) {

        Main api = Main.get();

        WereWolfAPI game = api.getWereWolfAPI();

        if (!game.getModerationManager()
                .checkAccessAdminCommand("werewolf.commands.admin.loot_role.command",
                        player)) {
            return;
        }

        LootEditor.open(player, game.getStuffs(), game.getStuffs().getStuffRole(this.register.key()));
        ChatMessage msg = ChatMessage.runCommand(game.translate(Prefix.YELLOW, "werewolf.commands.admin.loot_role.valid",
                        Formatter.role(game.translate(register.key()))),
                String.format("/a %s %s",
                        game.translate("werewolf.commands.admin.loot_role.command"), this.register.key())
        );
        player.sendMessage(msg);
        player.closeInventory();
    }
}

