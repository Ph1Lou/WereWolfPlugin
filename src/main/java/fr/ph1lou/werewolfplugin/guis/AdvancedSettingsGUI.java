package fr.ph1lou.werewolfplugin.guis;


import fr.ph1lou.werewolfapi.enums.Category;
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

public class AdvancedSettingsGUI implements MenuProvider {


    public static Menu getInventory() {
        return Menu.builder("advancedConfig", new AdvancedSettingsGUI())
                .rows(1)
                .title(Main.get()
                        .getWereWolfAPI().translate("werewolf.menus.advanced_tool.name"))
                .build();
    }


    @Override
    public void init(OnlinePlayer player, MenuContents contents) {
        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();

        contents.set(0, 0, MenuItem.of((new ItemBuilder(
                UniversalMaterial.COMPASS.getType())
                .setDisplayName(game.translate("werewolf.menus.return"))
                .build()), e -> MainGUI.getInventory().open(player)));
    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {

        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();
        IConfiguration config = game.getConfig();

        contents.set(0, 4, MenuItem.of((
                new ItemBuilder(UniversalMaterial.POTION)
                        .setDisplayName(game.translate("werewolf.menus.effect_settings.name"))
                        .build()), e -> EffectSettingsGUI.getInventory().open(player)));

        contents.set(0, 6, MenuItem.of((
                new ItemBuilder(UniversalMaterial.BREAD)
                        .setDisplayName(game.translate("werewolf.menus.troll.name"))
                        .setLore(game.translate("werewolf.menus.troll.current", Formatter.role(game.translate(config.getTrollKey()))))
                        .build()), e -> TrollChoiceGUI.getInventory(player, Category.WEREWOLF).open(player)));

        contents.set(0, 8, MenuItem.of((
                new ItemBuilder(UniversalMaterial.GOLD_NUGGET)
                        .setDisplayName(game.translate("werewolf.menus.advanced_tool.particles"))
                        .setLore(Collections.singletonList(
                                Arrays.asList(
                                                game.translate("werewolf.menus.advanced_tool.particles_off"),
                                                game.translate("werewolf.menus.advanced_tool.exception"),
                                                game.translate("werewolf.menus.advanced_tool.particles_on"))
                                        .get(config.getGoldenAppleParticles()))).build()), e -> {

            if (e.isLeftClick()) {
                config.setGoldenAppleParticles((config.getGoldenAppleParticles() + 1) % 3);
            } else {
                config.setGoldenAppleParticles((config.getGoldenAppleParticles() + 2) % 3);
            }


            e.setCurrentItem(new ItemBuilder(e.getCurrentItem())
                    .setDisplayName(game.translate("werewolf.menus.advanced_tool.particles"))
                    .setLore(Collections.singletonList(
                            Arrays.asList(
                                            game.translate("werewolf.menus.advanced_tool.particles_off"),
                                            game.translate("werewolf.menus.advanced_tool.exception"),
                                            game.translate("werewolf.menus.advanced_tool.particles_on"))
                                    .get(config.getGoldenAppleParticles())))
                    .build());

        }));
    }

}
