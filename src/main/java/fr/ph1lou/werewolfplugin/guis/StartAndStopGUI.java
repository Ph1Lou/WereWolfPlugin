package fr.ph1lou.werewolfplugin.guis;

import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.menu.Menu;
import fr.ph1lou.werewolfapi.platform.menu.MenuContents;
import fr.ph1lou.werewolfapi.platform.menu.MenuItem;
import fr.ph1lou.werewolfapi.platform.menu.MenuProvider;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.game.GameManager;

public class StartAndStopGUI implements MenuProvider {


    public static Menu getInventory() {
        return Menu.builder("startGame", new StartAndStopGUI())
                .rows(3)
                .title(Main.get().getWereWolfAPI()
                        .translate("werewolf.menus.start_stop.launch"))
                .build();
    }

    @Override
    public void init(OnlinePlayer player, MenuContents contents) {

        GameManager game = (GameManager) Main.get().getWereWolfAPI();

        contents.fillBorders(MenuItem.display(UniversalMaterial.ORANGE_STAINED_GLASS_PANE.getStack()));

        contents.set(0, 0, MenuItem.of((new ItemBuilder(UniversalMaterial.COMPASS).setDisplayName(game.translate("werewolf.menus.return")).build()), e -> MainGUI.getInventory().open(player)));

    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {

        GameManager game = (GameManager) Main.get().getWereWolfAPI();

        if (game.isState(StateGame.LOBBY)) {
            contents.set(1, 4, MenuItem.of((
                    new ItemBuilder(UniversalMaterial.LIME_WOOL
                            .getStack())
                            .setDisplayName(game.translate("werewolf.menus.start_stop.launch"))
                            .build()), e -> player.performCommand(
                    String.format("a %s",
                            game.translate(
                                    "werewolf.commands.admin.start.command")))));
        } else {

            contents.set(1, 4, MenuItem.of((
                    new ItemBuilder(UniversalMaterial.RED_WOOL
                            .getStack())
                            .setDisplayName(game.translate("werewolf.menus.start_stop.stop"))
                            .build()), e -> player.performCommand(String.format("a %s", game.translate("werewolf.commands.admin.stop.command")))));
        }
    }
}
