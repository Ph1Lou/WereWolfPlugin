package fr.ph1lou.werewolfplugin.guis;


import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.enums.StateGame;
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

import java.io.File;

public class MapsGUI implements MenuProvider {


    public static Menu getInventory() {
        return Menu.builder("maps", new MapsGUI())
                .rows(2)
                .title(Main.get().getWereWolfAPI().translate("werewolf.menus.maps.name"))
                .build();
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
        WereWolfAPI game = main.getWereWolfAPI();

        File repertoire = new File(main.getDataFolder() + File.separator + "maps");
        File[] files = repertoire.listFiles();
        if (files == null) return;
        int i = 1;

        for (File file : files) {
            contents.set(0, i, MenuItem.of((
                            new ItemBuilder(UniversalMaterial.MAP)
                                    .setDisplayName(game.translate("werewolf.menus.maps.map",
                                            Formatter.format("&world&", file.getName()))).build()),
                    e -> {
                        if (!game.isState(StateGame.LOBBY)) {
                            player.sendMessage(game.translate(Prefix.RED, "werewolf.check.game_in_progress"));
                            return;
                        }
                        game.getMapManager().loadMap(file);
                    }));
            i++;
        }


        contents.set(1, 1, MenuItem.of((
                        new ItemBuilder(UniversalMaterial.LAVA_BUCKET)
                                .setDisplayName(game.translate("werewolf.menus.maps.new")).build()),
                e -> BukkitUtils.scheduleSyncDelayedTask(game, () -> {
                    if (!game.isState(StateGame.LOBBY)) {
                        player.sendMessage(game.translate(Prefix.RED, "werewolf.check.game_in_progress"));
                        return;
                    }
                    player.closeInventory();
                    game.getMapManager().loadMap(null);
                })));
    }


}

