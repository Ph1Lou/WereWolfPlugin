package fr.ph1lou.werewolfplugin.guis;


import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.menu.Menu;
import fr.ph1lou.werewolfapi.platform.menu.MenuContents;
import fr.ph1lou.werewolfapi.platform.menu.MenuItem;
import fr.ph1lou.werewolfapi.platform.menu.MenuProvider;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.game.GameManager;
import fr.ph1lou.werewolfplugin.save.ConfigurationLoader;
import fr.ph1lou.werewolfplugin.save.StuffLoader;
import fr.ph1lou.werewolfplugin.utils.TextPrompt;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SaveGUI implements MenuProvider {


    private static final int SAVE_MAX = 17;
    private static int j = 0;

    public static Menu getInventory() {
        return Menu.builder("save", new SaveGUI())
                .rows(3)
                .title(Main.get().getWereWolfAPI().translate("werewolf.menus.save.name"))
                .build();
    }


    @Override
    public void init(OnlinePlayer player, MenuContents contents) {
        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();
        contents.set(0, 0, MenuItem.of((new ItemBuilder(UniversalMaterial.COMPASS).setDisplayName(game.translate("werewolf.menus.return")).build()),
                e -> MainGUI.getInventory().open(player)));
    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {

        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();

        File repertoire = new File(main.getDataFolder() + File.separator + "configs");
        File[] files = repertoire.listFiles();

        contents.set(2, 0, MenuItem.of(
                (new ItemBuilder(UniversalMaterial.EMERALD_BLOCK).setDisplayName(game.translate("werewolf.menus.save.new")).build())
                , e -> askSaveName(main, game, player)));

        if (files == null) return;

        if (j >= files.length) {
            j = Math.max(0, Math.min(SAVE_MAX, files.length) - 1);
        }

        for (int i = 0; i < SAVE_MAX; i++) {

            int column = (i + 1) / 9;
            int row = (i + 1) % 9;

            if (i >= Math.min(files.length, SAVE_MAX)) {
                contents.set(column, row, null);
            } else if (i == j) {
                contents.set(column, row,
                        MenuItem.display((new ItemBuilder(UniversalMaterial.FEATHER)
                                .setDisplayName(game.translate("werewolf.menus.save.configuration",
                                        Formatter.format("&save&", files[i].getName()))).build())));
            } else {
                int finalI = i;
                contents.set(column, row, MenuItem.of((new ItemBuilder(UniversalMaterial.PAPER)
                        .setDisplayName(game.translate("werewolf.menus.save.configuration",
                                Formatter.format("&save&", files[i].getName())))
                        .build()), e -> j = finalI));
            }
        }

        if (files.length != 0) {
            contents.set(2, 3,
                    MenuItem.of((new ItemBuilder(
                            UniversalMaterial.BED.getType())
                            .setDisplayName(game.translate("werewolf.menus.save.load",
                                    Formatter.format("&save&", files[j].getName())))
                            .build()), e -> {
                        load(main);
                        player.sendMessage(game.translate(Prefix.GREEN, "werewolf.menus.save.load_message",
                                Formatter.format("&save&", files[j].getName())));
                    }));
            contents.set(2, 5, MenuItem.of((
                    new ItemBuilder(UniversalMaterial.BARRIER)
                            .setDisplayName(game.translate("werewolf.menus.save.delete",
                                    Formatter.format("&save&", files[j].getName())))
                            .build()), e -> {
                player.sendMessage(game.translate(Prefix.RED, "werewolf.menus.save.delete_message",
                        Formatter.format("&save&", files[j].getName())));
                erase(main);
                update(player, contents);
            }));
        } else {
            contents.set(2, 3, null);
            contents.set(2, 5, null);
        }
    }


    private void askSaveName(Main main, WereWolfAPI game, OnlinePlayer player) {
        boolean opened = TextPrompt.open(player,
                game.translate("werewolf.menus.save.save_menu"),
                game.translate("werewolf.menus.save.save_name"),
                text -> save(main, cleanSaveName(game, text), player),
                closer -> BukkitUtils.scheduleSyncDelayedTask(game, () -> SaveGUI.getInventory().open(closer)));
        if (!opened) {
            // Sans enclume, le nom est généré.
            save(main, cleanSaveName(game, "") + new SimpleDateFormat("-yyyy-MM-dd_HH-mm-ss").format(new Date()), player);
        }
    }

    /**
     * Le nom devient un nom de fichier : ni séparateur de dossier, ni caractère interdit sous Windows.
     */
    private static String cleanSaveName(WereWolfAPI game, String text) {
        String name = text == null ? "" : text.replaceAll("[^\\p{L}\\p{N} _.-]", "-").replaceAll("^[ .]+|[ .]+$", "");
        return name.isEmpty() ? game.translate("werewolf.menus.save.save_name") : name;
    }

    public void load(Main main) {
        WereWolfAPI game = main.getWereWolfAPI();
        File repertoire = new File(main.getDataFolder() + File.separator + "configs");
        File[] files = repertoire.listFiles();

        if (files == null || files.length <= j) return;
        String saveName = files[j].getName().replace(".json", "");

        ConfigurationLoader.loadConfig((GameManager) game, saveName);
        StuffLoader.loadStuff(game, saveName);
    }

    public void save(Main main, String saveName, OnlinePlayer player) {
        WereWolfAPI game = main.getWereWolfAPI();
        File repertoire = new File(main.getDataFolder() + File.separator + "configs");
        File[] files = repertoire.listFiles();
        if (files == null || files.length < SAVE_MAX) {
            ConfigurationLoader.saveConfig(game, saveName);
            StuffLoader.saveStuff(game, saveName);
            player.sendMessage(game.translate(Prefix.GREEN, "werewolf.menus.save.success"));
        } else {
            player.sendMessage(game.translate(Prefix.RED, "werewolf.menus.save.failure"));
        }
    }

    public void erase(Main main) {

        File repertoire = new File(main.getDataFolder() + File.separator + "configs");
        File[] files = repertoire.listFiles();
        if (files == null || files.length <= j) return;
        String saveName = files[j].getName().replace(".json", "");

        ConfigurationLoader.deleteConfig(saveName);
        StuffLoader.deleteStuff(saveName);
    }
}

