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

import java.text.DecimalFormat;

public class BordersGUI implements MenuProvider {

    public static Menu getInventory() {
        return Menu.builder("borders", new BordersGUI())
                .rows(3)
                .title(Main.get()
                        .getWereWolfAPI()
                        .translate("werewolf.menus.border.name"))
                .build();
    }

    @Override
    public void init(OnlinePlayer player, MenuContents contents) {
        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();

        contents.set(0, 0, MenuItem.of(
                (new ItemBuilder(UniversalMaterial.COMPASS)
                        .setDisplayName(game.translate("werewolf.menus.return"))
                        .build()), e -> MainGUI.getInventory().open(player)));
    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {

        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();
        IConfiguration config = game.getConfig();

        contents.set(0, 3, MenuItem.of(
                (new ItemBuilder(UniversalMaterial.STONE_BUTTON)
                        .setDisplayName(game.translate("werewolf.utils.display",
                                Formatter.format("&field&", "-"),
                                Formatter.format("&value&", config.getBorderMax())))
                        .build()), e -> {
                    if (game.getConfig().getBorderMax() >= 100) {
                        game.getConfig().setBorderMax(game.getConfig().getBorderMax() - 100);
                        game.getMapManager().changeBorder(game.getConfig().getBorderMax() / 2);
                        e.setCurrentItem(new ItemBuilder(e.getCurrentItem())
                                .setDisplayName(game.translate("werewolf.utils.display",
                                        Formatter.format("&field&", "-"),
                                        Formatter.format("&value&", config.getBorderMax())))
                                .build());
                    }
                }));
        contents.set(0, 4, MenuItem.display((new ItemBuilder(UniversalMaterial.GLASS)
                .setDisplayName(game.translate("werewolf.menus.border.radius_border_max",
                        Formatter.format("&size&", config.getBorderMax()))).build())));
        contents.set(0, 5, MenuItem.of((new ItemBuilder(UniversalMaterial.STONE_BUTTON)
                .setDisplayName(game.translate("werewolf.utils.display",
                        Formatter.format("&field&", "+"),
                        Formatter.format("&value&", config.getBorderMax())))
                .build()), e -> {
            game.getConfig().setBorderMax(game.getConfig().getBorderMax() + 100);
            game.getMapManager().changeBorder(game.getConfig().getBorderMax() / 2);
            e.setCurrentItem(new ItemBuilder(e.getCurrentItem())
                    .setDisplayName(game.translate("werewolf.utils.display",
                            Formatter.format("&field&", "+"),
                            Formatter.format("&value&", config.getBorderMax())))
                    .build());
        }));
        contents.set(1, 3, MenuItem.of((new ItemBuilder(UniversalMaterial.STONE_BUTTON)
                .setDisplayName(game.translate("werewolf.utils.display",
                        Formatter.format("&field&", "-"),
                        Formatter.format("&value&", config.getBorderMin())))
                .build()), e -> {
            if (game.getConfig().getBorderMin() >= 100) {
                game.getConfig().setBorderMin(game.getConfig().getBorderMin() - 100);
                e.setCurrentItem(new ItemBuilder(e.getCurrentItem())
                        .setDisplayName(game.translate("werewolf.utils.display",
                                Formatter.format("&field&", "-"),
                                Formatter.format("&value&", config.getBorderMin())))
                        .build());
            }
        }));


        contents.set(1, 4, MenuItem.display((new ItemBuilder(UniversalMaterial.GLASS)
                .setDisplayName(game.translate("werewolf.menus.border.radius_border_min",
                        Formatter.format("&size&", config.getBorderMin()))).build())));
        contents.set(1, 5, MenuItem.of((new ItemBuilder(UniversalMaterial.STONE_BUTTON)
                .setDisplayName(game.translate("werewolf.utils.display",
                        Formatter.format("&field&", "+"),
                        Formatter.format("&value&", config.getBorderMin())))
                .build()), e -> {
            game.getConfig().setBorderMin(game.getConfig().getBorderMin() + 100);
            e.setCurrentItem(new ItemBuilder(e.getCurrentItem())
                    .setDisplayName(game.translate("werewolf.utils.display",
                            Formatter.format("&field&", "+"),
                            Formatter.format("&value&", config.getBorderMin())))
                    .build());
        }));

        String borderSpeed = new DecimalFormat("0.0")
                .format(config.getBorderSpeed());

        contents.set(2, 3, MenuItem.of((new ItemBuilder(UniversalMaterial.STONE_BUTTON)
                .setDisplayName(game.translate("werewolf.utils.display",
                        Formatter.format("&field&", "-"),
                        Formatter.format("&value&", borderSpeed)))
                .build()), e -> {
            if (game.getConfig().getBorderSpeed() >= 0.1) {
                game.getConfig().setBorderSpeed(game.getConfig().getBorderSpeed() - 0.1);
                e.setCurrentItem(new ItemBuilder(e.getCurrentItem())
                        .setDisplayName(game.translate("werewolf.utils.display",
                                Formatter.format("&field&", "-"),
                                Formatter.format("&value&", new DecimalFormat("0.0")
                                        .format(config.getBorderSpeed()))))
                        .build());
            }
        }));
        contents.set(2, 4, MenuItem.display((new ItemBuilder(UniversalMaterial.GLASS)
                .setDisplayName(game.translate("werewolf.menus.border.speed",
                        Formatter.format("&speed&", borderSpeed))).build())));
        contents.set(2, 5, MenuItem.of((new ItemBuilder(UniversalMaterial.STONE_BUTTON)
                .setDisplayName(game.translate("werewolf.utils.display",
                        Formatter.format("&field&", "+"),
                        Formatter.format("&value&", borderSpeed)))
                .build()), e -> {
            game.getConfig().setBorderSpeed(game.getConfig().getBorderSpeed() + 0.1);
            e.setCurrentItem(new ItemBuilder(e.getCurrentItem())
                    .setDisplayName(game.translate("werewolf.utils.display",
                            Formatter.format("&field&", "+"),
                            Formatter.format("&value&", new DecimalFormat("0.0")
                                    .format(config.getBorderSpeed()))))
                    .build());
        }));

    }

}

