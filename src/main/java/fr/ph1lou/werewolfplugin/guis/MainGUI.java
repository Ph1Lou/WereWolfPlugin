package fr.ph1lou.werewolfplugin.guis;


import fr.ph1lou.werewolfapi.enums.BannerColor;
import fr.ph1lou.werewolfapi.enums.BannerPattern;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.Sound;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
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
import fr.ph1lou.werewolfplugin.guis.utils.Filter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MainGUI implements MenuProvider {

    private static int surprise = 0;

    public static Menu getInventory() {
        return Menu.builder("config", new MainGUI())
                .rows(6)
                .title(Main.get().getWereWolfAPI().translate("werewolf.menus.main.name"))
                .build();
    }

    @Override
    public void init(OnlinePlayer player, MenuContents contents) {
        GameManager game = (GameManager) Main.get().getWereWolfAPI();

        contents.set(0, 0, MenuItem.of((new ItemBuilder(UniversalMaterial.PLAYER_HEAD.getStack())
                .setDisplayName(game.translate("werewolf.menus.whitelist.name"))
                .build()), e -> WhiteListGUI.getInventory().open(player)));

        contents.set(0, 8, MenuItem.of((new ItemBuilder(UniversalMaterial.ARROW.getStack())
                .setDisplayName(game.translate("werewolf.menus.addon.name")))
                .build(), e -> AddonsGUI.getInventory().open(player)));

        contents.set(1, 4, MenuItem.of((new ItemBuilder(UniversalMaterial.BEACON)
                .setDisplayName(game.translate("werewolf.menus.roles.name"))
                .build()), e -> RolesGUI.getInventory(player, Filter.getCategoryFilter(Category.WEREWOLF)).open(player)));

        contents.set(2, 4, MenuItem.of((new ItemBuilder(UniversalMaterial.CLOCK)
                .setDisplayName(game.translate("werewolf.menus.timers.name"))
                .build()), e -> TimersGUI.getInventory(player).open(player)));

        contents.set(3, 2, MenuItem.of((new ItemBuilder(UniversalMaterial.PUMPKIN)
                .setDisplayName(game.translate("werewolf.menus.scenarios.name"))
                .build()), e -> ScenariosGUI.getInventory().open(player)));

        contents.set(3, 3, MenuItem.of((new ItemBuilder(UniversalMaterial.NAME_TAG)
                .setDisplayName(game.translate("werewolf.menus.configurations.name"))
                .build()), e -> ConfigurationsGUI.getInventory().open(player)));

        contents.set(3, 4, MenuItem.of((new ItemBuilder(UniversalMaterial.CHEST)
                .setDisplayName(game.translate("werewolf.menus.stuff.name"))
                .build()), e -> StuffsGUI.getInventory().open(player)));

        contents.set(3, 5, MenuItem.of((new ItemBuilder(UniversalMaterial.GLASS)
                .setDisplayName(game.translate("werewolf.menus.border.name"))
                .build()), e -> BordersGUI.getInventory().open(player)));

        contents.set(3, 6, MenuItem.of((new ItemBuilder(UniversalMaterial.ENCHANTING_TABLE)
                .setDisplayName(game.translate("werewolf.menus.enchantments.name"))
                .build()), e -> EnchantmentsGUI.getInventory().open(player)));

        contents.set(4, 4, MenuItem.of((new ItemBuilder(UniversalMaterial.MAP)
                .setDisplayName(game.translate("werewolf.menus.maps.name"))
                .build()), e -> MapsGUI.getInventory().open(player)));

        contents.set(5, 0, MenuItem.of((new ItemBuilder(UniversalMaterial.WHITE_BANNER.getStack())
                .setDisplayName(game.translate("werewolf.menus.languages.name"))
                .addPattern(BannerColor.WHITE, BannerPattern.BASE)
                .addPattern(BannerColor.CYAN, BannerPattern.STRAIGHT_CROSS)
                .build()), e -> LanguagesGUI.getInventory().open(player)));

        contents.set(5, 3, MenuItem.of((new ItemBuilder(UniversalMaterial.ARMOR_STAND)
                .setDisplayName(game.translate("werewolf.menus.save.name"))
                .build()), e -> SaveGUI.getInventory().open(player)));

        contents.set(5, 4, MenuItem.of((new ItemBuilder(UniversalMaterial.EGG)
                .setDisplayName(game.translate("werewolf.menus.random_events.name_fix"))
                .build()), e -> RandomEventsGUI.getInventory().open(player)));

        contents.set(5, 5, MenuItem.of((new ItemBuilder(UniversalMaterial.CRAFTING_TABLE)
                .setDisplayName(game.translate("werewolf.menus.advanced_tool.name"))
                .build()), e -> AdvancedSettingsGUI.getInventory().open(player)));

        List<String> lore = new ArrayList<>();
        if (game.isDebug()) {
            lore.add(game.translate("werewolf.utils.debug"));
        }

        contents.set(5, 8, MenuItem.of((new ItemBuilder(UniversalMaterial.PLAYER_HEAD.getStack())
                .setDisplayName("Dev §bPh1Lou")
                .setLore(lore)
                .setHead("Ph1Lou",
                        UUID.fromString("056be797-2a0b-4807-9af5-37faf5384396"))
                .build()), e -> {
            if (e.isShiftClick()) {
                Sound.NOTE_BASS.play(player);
                surprise++;
                if (surprise == 10) {
                    game.setDebug(true);
                    Sound.SUCCESSFUL_HIT.play(player);
                } else if (surprise >= 20) {
                    game.setDebug(false);
                    Sound.ANVIL_BREAK.play(player);
                    surprise = 0;
                }
                List<String> lore1 = new ArrayList<>();
                if (game.isDebug()) {
                    lore1.add(game.translate("werewolf.utils.debug"));
                }
                e.setCurrentItem(new ItemBuilder(UniversalMaterial.PLAYER_HEAD.getStack())
                        .setDisplayName("Dev §bPh1Lou")
                        .setLore(lore1)
                        .setHead("Ph1Lou",
                                UUID.fromString("056be797-2a0b-4807-9af5-37faf5384396"))
                        .build());
            }
        }));


        int[] SlotRedGlass = { 1, 2, 6, 7, 9, 10, 16, 17, 18, 26, 27, 35, 36, 37, 43, 44, 46, 47, 51, 52 };
        int[] SlotBlackGlass = { 5, 11, 12, 14, 15, 19, 20, 21, 23, 24, 25, 28, 34, 38, 39, 41, 42 };
        for (int slotRedGlass : SlotRedGlass) {
            contents.set(slotRedGlass / 9, slotRedGlass % 9, MenuItem.display((new ItemBuilder(UniversalMaterial.RED_STAINED_GLASS_PANE.getStack()).build())));

        }
        for (int slotBlackGlass : SlotBlackGlass) {
            contents.set(slotBlackGlass / 9, slotBlackGlass % 9, MenuItem.display((new ItemBuilder(UniversalMaterial.BLACK_STAINED_GLASS_PANE.getStack()).build())));
        }

    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {

        WereWolfAPI game = Main.get().getWereWolfAPI();

        contents.set(0, 3, MenuItem.of((new ItemBuilder(UniversalMaterial.GOLDEN_SWORD.getStack())
                .setDisplayName(game.translate("werewolf.menus.meet_up.button",
                        Formatter.format("&on&", game.translate(game.getConfig().isMeetUp() ?
                                "werewolf.utils.on" :
                                "werewolf.utils.off"))))
                .build()), e -> MeetUpGUI.getInventory().open(player)));

        if (game.isState(StateGame.LOBBY)) {
            contents.set(0, 4, MenuItem.of((new ItemBuilder(UniversalMaterial.LIME_WOOL
                            .getStack())
                            .setDisplayName(game.translate("werewolf.menus.start_stop.launch"))
                            .build()),
                    e -> StartAndStopGUI.getInventory().open(player)));
        } else {
            contents.set(0, 4, MenuItem.of((new ItemBuilder(UniversalMaterial.RED_WOOL
                    .getStack())
                    .setDisplayName(game.translate("werewolf.menus.start_stop.stop"))
                    .build()), e -> StartAndStopGUI.getInventory().open(player)));
        }

    }
}

