package fr.ph1lou.werewolfplugin.guis;


import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.menu.Menu;
import fr.ph1lou.werewolfapi.platform.menu.MenuContents;
import fr.ph1lou.werewolfapi.platform.menu.MenuItem;
import fr.ph1lou.werewolfapi.platform.menu.MenuProvider;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.save.StuffLoader;

public class MeetUpGUI implements MenuProvider {


    public static Menu getInventory() {
        return Menu.builder("stuffs", new MeetUpGUI())
                .rows(1)
                .title(Main.get().getWereWolfAPI().translate("werewolf.menus.meet_up.name"))
                .build();
    }


    @Override
    public void init(OnlinePlayer player, MenuContents contents) {
        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();

        contents.set(0, 0, MenuItem.of((new ItemBuilder(UniversalMaterial.COMPASS)
                .setDisplayName(game.translate("werewolf.menus.return"))
                .build()), e -> MainGUI.getInventory().open(player)));
    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {

        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();

        contents.set(0, 4, MenuItem.of((new ItemBuilder(game.getConfig().isMeetUp() ?
                UniversalMaterial.BARRIER : UniversalMaterial.GOLDEN_SWORD)
                .setDisplayName(game.translate(game.getConfig().isMeetUp() ?
                        "werewolf.menus.meet_up.disable" :
                        "werewolf.menus.meet_up.enable"))
                .setLore(game.translate("werewolf.menus.meet_up.warning"))
                .build()), e -> {
            game.getConfig().setMeetUp(!game.getConfig().isMeetUp());
            game.getConfig().resetSwitchMeetUp();
            game.getListenersManager().updateListeners();

            if (game.getConfig().isMeetUp()) {
                StuffLoader.loadAllStuffMeetUP(game);
                game.getConfig().setBorderMax(1000);
                game.getConfig().setBorderMin(300);
                game.getMapManager().changeBorder(game.getConfig().getBorderMax() / 2);
            } else {
                StuffLoader.loadAllStuffDefault(game);
                game.getConfig().setBorderMax(2000);
                game.getConfig().setBorderMin(500);
                game.getMapManager().changeBorder(game.getConfig().getBorderMax() / 2);
                game.getStuffs().clearStartLoot();
                game.getStuffs().clearDeathLoot();
            }
            e.setCurrentItem(new ItemBuilder(game.getConfig().isMeetUp() ?
                    UniversalMaterial.BARRIER : UniversalMaterial.GOLDEN_SWORD)
                    .setDisplayName(game.translate(game.getConfig().isMeetUp() ?
                            "werewolf.menus.meet_up.disable" :
                            "werewolf.menus.meet_up.enable"))
                    .setLore(game.translate("werewolf.menus.meet_up.warning"))
                    .build());
        }));

    }

}

