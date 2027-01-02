package fr.ph1lou.werewolfplugin.guis;


import fr.ph1lou.werewolfapi.annotations.Author;
import fr.ph1lou.werewolfapi.annotations.ModuleWerewolf;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.menu.Menu;
import fr.ph1lou.werewolfapi.platform.menu.MenuContents;
import fr.ph1lou.werewolfapi.platform.menu.MenuItem;
import fr.ph1lou.werewolfapi.platform.menu.MenuProvider;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfapi.utils.Wrapper;
import fr.ph1lou.werewolfplugin.Main;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class AddonsGUI implements MenuProvider {


    public static Menu getInventory() {
        return Menu.builder("addonMenu", new AddonsGUI())
                .rows(4)
                .title(Main.get()
                        .getWereWolfAPI().translate("werewolf.menus.addon.name"))
                .build();
    }


    @Override
    public void init(OnlinePlayer player, MenuContents contents) {
        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();
        int i = 1;


        for (Wrapper<JavaPlugin, ModuleWerewolf> addon : main.getRegisterManager().getModulesRegister()) {

            List<String> lore = Arrays.stream(addon.getMetaDatas().loreKeys())
                    .map(game::translate).collect(Collectors.toList());
            lore.add(game.translate("werewolf.utils.author"));
            lore.add(Arrays.stream(addon.getMetaDatas().authors())
                    .map(Author::name).collect(Collectors.joining(", ")));

            contents.set(i / 9, i % 9, MenuItem.display(new ItemBuilder(addon.getMetaDatas().item().getStack())
                    .setDisplayName(game.translate(addon.getMetaDatas().key())).setLore(lore).build()));
            i++;
        }
        contents.set(0, 0, MenuItem.of((new ItemBuilder(
                UniversalMaterial.COMPASS.getType())
                .setDisplayName(game.translate("werewolf.menus.return"))
                .build()), e -> MainGUI.getInventory().open(player)));
    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {


    }


}

