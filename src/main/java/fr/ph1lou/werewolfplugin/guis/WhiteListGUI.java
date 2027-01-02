package fr.ph1lou.werewolfplugin.guis;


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
import fr.ph1lou.werewolfplugin.Main;

import java.util.Arrays;
import java.util.Collections;

public class WhiteListGUI implements MenuProvider {


    public static Menu getInventory() {
        return Menu.builder("whitelist", new WhiteListGUI())
                .rows(2)
                .title(Main.get().getWereWolfAPI().translate("werewolf.menus.whitelist.name"))
                .build();
    }


    @Override
    public void init(OnlinePlayer player, MenuContents contents) {
        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();

        contents.set(0, 0, MenuItem.of((new ItemBuilder(UniversalMaterial.COMPASS)
                        .setDisplayName(game.translate("werewolf.menus.return")).build()),
                e -> MainGUI.getInventory().open(player)));
    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {

        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();
        IConfiguration config = game.getConfig();

        contents.set(0, 2, MenuItem.of((new ItemBuilder(UniversalMaterial.MAP).setDisplayName(config.isWhiteList() ?
                game.translate("werewolf.menus.whitelist.close") :
                game.translate("werewolf.menus.whitelist.open")).build()), e -> {
            config.setWhiteList(!config.isWhiteList());
            //todo add event in API
            game.getModerationManager().checkQueue();

            e.setCurrentItem(new ItemBuilder(UniversalMaterial.MAP)
                    .setDisplayName(config.isWhiteList() ?
                            game.translate("werewolf.menus.whitelist.close") :
                            game.translate("werewolf.menus.whitelist.open"))
                    .build());

        }));
        contents.set(1, 1, MenuItem.of((new ItemBuilder(UniversalMaterial.SKELETON_SKULL.getStack())
                .setDisplayName(game.translate("werewolf.menus.whitelist.spectator_mode"))
                .setLore(Collections.singletonList(Arrays.asList(game.translate("werewolf.menus.whitelist.disable"),
                        game.translate("werewolf.menus.whitelist.death_only"),
                        game.translate("werewolf.menus.whitelist.enable")).get(config.getSpectatorMode())))
                .build()), e -> {
            if (e.isLeftClick()) {
                config.setSpectatorMode((config.getSpectatorMode() + 1) % 3);
            } else config.setSpectatorMode((config.getSpectatorMode() + 2) % 3);

            e.setCurrentItem(new ItemBuilder(e.getCurrentItem())
                    .setDisplayName(game.translate("werewolf.menus.whitelist.spectator_mode"))
                    .setLore(Collections.singletonList(Arrays.asList(game.translate("werewolf.menus.whitelist.disable"),
                            game.translate("werewolf.menus.whitelist.death_only"),
                            game.translate("werewolf.menus.whitelist.enable")).get(config.getSpectatorMode())))
                    .build());
        }));
        contents.set(1, 3, MenuItem.of((new ItemBuilder(UniversalMaterial.PLAYER_HEAD.getStack())
                .setDisplayName(game.translate("werewolf.menus.whitelist.max",
                        Formatter.number(config.getPlayerMax())))
                .build()), e -> {
            if (e.isLeftClick()) {
                config.setPlayerMax(config.getPlayerMax() + 1);
                game.getModerationManager().checkQueue();
            } else if (config.getPlayerMax() - 1 > 0) {
                config.setPlayerMax(config.getPlayerMax() - 1);
            }

            e.setCurrentItem(new ItemBuilder(e.getCurrentItem())
                    .setDisplayName(game.translate("werewolf.menus.whitelist.max",
                            Formatter.number(config.getPlayerMax())))
                    .build());
        }));

    }
}

