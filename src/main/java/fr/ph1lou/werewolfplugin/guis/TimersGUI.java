package fr.ph1lou.werewolfplugin.guis;


import fr.ph1lou.werewolfapi.basekeys.TimerBase;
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
import fr.ph1lou.werewolfapi.utils.Utils;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.game.GameManager;
import fr.ph1lou.werewolfplugin.utils.InventoryUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TimersGUI implements MenuProvider {

    private String key = TimerBase.INVULNERABILITY;

    public TimersGUI(OnlinePlayer player) {
    }

    public static Menu getInventory(OnlinePlayer player) {
        Main main = Main.get();

        return Menu.builder("timers", new TimersGUI(player))
                .rows(InventoryUtils.getRowNumbers(main.getRegisterManager().getTimersRegister().size(), false))
                .title(main.getWereWolfAPI().translate("werewolf.menus.timers.name"))
                .build();
    }

    @Override
    public void init(OnlinePlayer player, MenuContents contents) {
        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();
        contents.set(0, 0, MenuItem.of((
                new ItemBuilder(UniversalMaterial.COMPASS)
                        .setDisplayName(
                                game.translate("werewolf.menus.return"))
                        .build()), e -> MainGUI.getInventory().open(player)));
    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {

        Main main = Main.get();
        GameManager game = (GameManager) main.getWereWolfAPI();
        IConfiguration config = game.getConfig();
        List<MenuItem> items = new ArrayList<>();

        String c = getConversion(game, key);

        contents.set(0, 1, MenuItem.of((
                new ItemBuilder(UniversalMaterial.STONE_BUTTON)

                        .setDisplayName(game.translate("werewolf.utils.display",
                                Formatter.format("&field&", "-10m"),
                                Formatter.format("&value&", c)))
                        .build()), e -> {

            config.moveTimer(key, -600);

            e.setCurrentItem(new ItemBuilder(e.getCurrentItem())
                    .setDisplayName(game.translate("werewolf.utils.display",
                            Formatter.format("&field&", "-10m"),
                            Formatter.format("&value&", getConversion(game, key))))
                    .build());

        }));
        contents.set(0, 2, MenuItem.of((
                new ItemBuilder(UniversalMaterial.STONE_BUTTON)
                        .setDisplayName(game.translate("werewolf.utils.display",
                                Formatter.format("&field&", "-1m"),
                                Formatter.format("&value&", c)))
                        .build()), e -> {

            config.moveTimer(key, -60);

            e.setCurrentItem(new ItemBuilder(e.getCurrentItem())
                    .setDisplayName(game.translate("werewolf.utils.display",
                            Formatter.format("&field&", "-1m"),
                            Formatter.format("&value&", getConversion(game, key))))
                    .build());

        }));
        contents.set(0, 3, MenuItem.of((
                new ItemBuilder(UniversalMaterial.STONE_BUTTON)
                        .setDisplayName(game.translate("werewolf.utils.display",
                                Formatter.format("&field&", "-10s"),
                                Formatter.format("&value&", c)))
                        .build()), e -> {

            config.moveTimer(key, -10);

            e.setCurrentItem(new ItemBuilder(e.getCurrentItem())
                    .setDisplayName(game.translate("werewolf.utils.display",
                            Formatter.format("&field&", "-10s"),
                            Formatter.format("&value&", getConversion(game, key))))
                    .build());

        }));
        contents.set(0, 5, MenuItem.of((
                new ItemBuilder(UniversalMaterial.STONE_BUTTON)
                        .setDisplayName(
                                game.translate("werewolf.utils.display",
                                        Formatter.format("&field&", "+10s"),
                                        Formatter.format("&value&", c)))
                        .build()), e -> {

            config.moveTimer(key, 10);

            e.setCurrentItem(new ItemBuilder(e.getCurrentItem())
                    .setDisplayName(
                            game.translate("werewolf.utils.display",
                                    Formatter.format("&field&", "+10s"),
                                    Formatter.format("&value&", getConversion(game, key))))
                    .build());

        }));
        contents.set(0, 6, MenuItem.of((
                new ItemBuilder(UniversalMaterial.STONE_BUTTON)
                        .setDisplayName(game.translate("werewolf.utils.display",
                                Formatter.format("&field&", "+1m"),
                                Formatter.format("&value&", c)))
                        .build()), e -> {

            config.moveTimer(key, 60);

            e.setCurrentItem(new ItemBuilder(e.getCurrentItem())
                    .setDisplayName(game.translate("werewolf.utils.display",
                            Formatter.format("&field&", "+1m"),
                            Formatter.format("&value&", getConversion(game, key))))
                    .build());

        }));
        contents.set(0, 7, MenuItem.of((
                new ItemBuilder(UniversalMaterial.STONE_BUTTON)
                        .setDisplayName(game.translate("werewolf.utils.display",
                                Formatter.format("&field&", "+10m"),
                                Formatter.format("&value&", c)))

                        .build()), e -> {
            config.moveTimer(key, 600);

            e.setCurrentItem(new ItemBuilder(e.getCurrentItem())
                    .setDisplayName(game.translate("werewolf.utils.display",
                            Formatter.format("&field&", "+10m"),
                            Formatter.format("&value&", getConversion(game, key))))
                    .build());
        }));


        main.getRegisterManager().getTimersRegister()
                .stream()
                .sorted(Comparator.comparingInt(o -> game.getConfig().getTimerValue(o.getMetaDatas().key())))
                .sorted((o1, o2) -> {
                    if (o1.getMetaDatas().decrement() && o2.getMetaDatas().decrement()) {
                        return 0;
                    }
                    if (o1.getMetaDatas().decrement()) {
                        return -1;
                    }
                    if (o2.getMetaDatas().decrement()) {
                        return 1;
                    }
                    if (o1.getMetaDatas().decrementAfterRole() && o2.getMetaDatas().decrementAfterRole()) {
                        return 0;
                    }
                    if (o1.getMetaDatas().decrementAfterRole()) {
                        return -1;
                    }
                    if (o2.getMetaDatas().decrementAfterRole()) {
                        return 1;
                    }
                    return 0;
                })
                .forEach(timerRegister -> {

                    List<String> lore = new ArrayList<>();
                    Arrays.stream(timerRegister.getMetaDatas().loreKey())
                            .map(game::translate)
                            .map(s -> Arrays.stream(s.split("\\n"))
                                    .collect(Collectors.toList()))
                            .forEach(lore::addAll);

                    if (game.getConfig().getTimerValue(timerRegister.getMetaDatas().key()) >= 0 || game.isDebug()) {

                        items.add(MenuItem.of((new ItemBuilder(timerRegister.getMetaDatas().key().equals(key) ?
                                        UniversalMaterial.FEATHER :
                                        UniversalMaterial.CLOCK)
                                        .setLore(lore)
                                        .setDisplayName(game.translate(timerRegister.getMetaDatas().key(),
                                                Formatter.timer(game, timerRegister.getMetaDatas().key())))
                                        .build()),
                                e -> this.key = timerRegister.getMetaDatas().key()));
                    }
                });

        InventoryUtils.fillInventory(game, items, contents, () -> getInventory(player), 45);

    }

    public String getConversion(WereWolfAPI game, String key) {
        return Utils.conversion(game
                .getConfig()
                .getTimerValue(key));
    }
}

