package fr.ph1lou.werewolfplugin.guis;


import fr.ph1lou.werewolfapi.annotations.ConfigurationBasic;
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
import fr.ph1lou.werewolfplugin.game.GameManager;
import fr.ph1lou.werewolfplugin.utils.InventoryUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class ScenariosGUI implements MenuProvider {


    public static Menu getInventory() {
        return Menu.builder("scenarios", new ScenariosGUI())
                .rows(InventoryUtils.getRowNumbers(Main.get()
                        .getRegisterManager()
                        .getScenariosRegister()
                        .size(), false))
                .title(Main.get().getWereWolfAPI().translate("werewolf.menus.scenarios.name"))
                .build();
    }


    @Override
    public void init(OnlinePlayer player, MenuContents contents) {
        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();

        contents.set(0, 0, MenuItem.of((new ItemBuilder(UniversalMaterial.COMPASS)
                .setDisplayName(game.translate("werewolf.menus.return")).build()), e -> MainGUI.getInventory().open(player)));
    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {

        Main main = Main.get();
        GameManager game = (GameManager) main.getWereWolfAPI();
        IConfiguration config = game.getConfig();
        List<MenuItem> items = new ArrayList<>();

        main.getRegisterManager()
                .getScenariosRegister()
                .stream()
                .sorted((o1, o2) -> game.translate(o1.getMetaDatas().key())
                        .compareToIgnoreCase(game.translate(o2.getMetaDatas().key())))
                .forEach(scenarioRegister -> {
                    List<String> lore = new ArrayList<>();
                    UniversalMaterial material;

                    if (config.isScenarioActive(scenarioRegister.getMetaDatas().key())) {
                        lore.addAll(AdvancedConfigurationUtils.getLore(game,
                                scenarioRegister.getMetaDatas().loreKey(),
                                scenarioRegister.getMetaDatas().configurations(),
                                scenarioRegister.getMetaDatas().timers(),
                                scenarioRegister.getMetaDatas().configValues(),
                                new ConfigurationBasic[]{}));
                        if (!lore.isEmpty()) {
                            lore.add(game.translate("werewolf.menus.lore.shift"));
                        }
                        lore.add(0, game.translate("werewolf.utils.enable"));
                        material = UniversalMaterial.GREEN_TERRACOTTA;
                    } else {
                        lore.add(0, game.translate("werewolf.utils.disable"));
                        material = UniversalMaterial.RED_TERRACOTTA;
                    }

                    Optional<String> incompatible = Arrays.stream(scenarioRegister
                                    .getMetaDatas().incompatibleScenarios())
                            .filter(s -> game.getConfig().isScenarioActive(s))
                            .map(game::translate)
                            .findFirst();

                    incompatible
                            .ifPresent(scenario -> lore.add(game.translate("werewolf.menus.scenarios.incompatible",
                                    Formatter.format("&scenario&", scenario))));


                    items.add(MenuItem.of((new ItemBuilder(material.getStack())
                            .setDisplayName(game.translate(scenarioRegister.getMetaDatas().key()))
                            .setLore(lore).build()), e -> {


                        if (e.isShiftClick()) {
                            AdvancedScenariosGUI.getInventory(scenarioRegister.getMetaDatas(),
                                    contents.getPage()).open(player);
                        } else if (!incompatible.isPresent() || config.isScenarioActive(scenarioRegister.getMetaDatas().key())) {
                            config.switchScenarioValue(scenarioRegister.getMetaDatas().key());
                        }
                    }));
                });

        InventoryUtils.fillInventory(game, items, contents, ScenariosGUI::getInventory, 45);
    }
}

