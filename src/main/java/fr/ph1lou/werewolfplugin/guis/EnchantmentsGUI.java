package fr.ph1lou.werewolfplugin.guis;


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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class EnchantmentsGUI implements MenuProvider {


    public static Menu getInventory() {
        return Menu.builder("enchantments", new EnchantmentsGUI())
                .rows(2)
                .title(Main.get().getWereWolfAPI().translate("werewolf.menus.enchantments.name"))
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
        List<String> lore = Arrays.asList(game.translate("werewolf.menus.lore.left"), game.translate("werewolf.menus.lore.right"));

        contents.set(0, 2, MenuItem.of((
                        new ItemBuilder(UniversalMaterial.IRON_CHESTPLATE)
                                .setDisplayName(game.translate("werewolf.menus.enchantments.iron_protection",
                                        Formatter.number(game.getConfig().getLimitProtectionIron()))))
                        .setLore(lore).build(),
                e -> {
                    if (e.isLeftClick()) {
                        game.getConfig().setLimitProtectionIron(game.getConfig().getLimitProtectionIron() + 1);
                    } else if (game.getConfig().getLimitProtectionIron() > 0) {
                        game.getConfig().setLimitProtectionIron(game.getConfig().getLimitProtectionIron() - 1);
                    }

                    e.setCurrentItem(new ItemBuilder(UniversalMaterial.IRON_CHESTPLATE)
                            .setDisplayName(game.translate("werewolf.menus.enchantments.iron_protection",
                                    Formatter.number(game.getConfig().getLimitProtectionIron())
                            )).setLore(lore).build());
                }));
        contents.set(0, 4, MenuItem.of((
                        new ItemBuilder(UniversalMaterial.DIAMOND_CHESTPLATE).setDisplayName(
                                game.translate("werewolf.menus.enchantments.diamond_protection",
                                        Formatter.number(game.getConfig().getLimitProtectionDiamond()))))
                        .setLore(lore)
                        .build(),
                e -> {
                    if (e.isLeftClick()) {
                        game.getConfig().setLimitProtectionDiamond(game.getConfig().getLimitProtectionDiamond() + 1);
                    } else if (game.getConfig().getLimitProtectionDiamond() > 0) {
                        game.getConfig().setLimitProtectionDiamond(game.getConfig().getLimitProtectionDiamond() - 1);
                    }

                    e.setCurrentItem(new ItemBuilder(UniversalMaterial.DIAMOND_CHESTPLATE).setDisplayName(
                                    game.translate("werewolf.menus.enchantments.diamond_protection",
                                            Formatter.number(game.getConfig().getLimitProtectionDiamond())))
                            .setLore(lore)
                            .build());
                }));
        contents.set(0, 6, MenuItem.of((
                        new ItemBuilder(UniversalMaterial.BOW)
                                .setDisplayName(
                                        game.translate("werewolf.menus.enchantments.power",
                                                Formatter.number(game.getConfig().getLimitPowerBow()))))
                        .setLore(lore).build(),
                e -> {
                    if (e.isLeftClick()) {
                        game.getConfig().setLimitPowerBow(game.getConfig().getLimitPowerBow() + 1);
                    } else if (game.getConfig().getLimitPowerBow() > 0) {
                        game.getConfig().setLimitPowerBow(game.getConfig().getLimitPowerBow() - 1);
                    }

                    e.setCurrentItem(new ItemBuilder(UniversalMaterial.BOW)
                            .setDisplayName(
                                    game.translate("werewolf.menus.enchantments.power",
                                            Formatter.number(game.getConfig().getLimitPowerBow())))
                            .setLore(lore).build());
                }));

        List<String> lores = new ArrayList<>(Collections.singletonList(
                game.translate("werewolf.menus.lore.shift")));

        lores.addAll(lore);
        if (game.getConfig().isKnockBackForInvisibleRoleOnly()) {
            lores.add(0, game.translate("werewolf.menus.enchantments.knock_back_invisible"));
        }

        contents.set(0, 8, MenuItem.of(
                new ItemBuilder(UniversalMaterial.STICK)
                        .setDisplayName(game.translate("werewolf.menus.enchantments.knock_back",
                                Formatter.number(game.getConfig().getLimitKnockBack())))
                        .setLore(lores)
                        .build(),
                e -> {
                    if (e.isShiftClick()) {
                        game.getConfig().setKnockBackForInvisibleRoleOnly(!game.getConfig().isKnockBackForInvisibleRoleOnly());
                    } else if (e.isLeftClick()) {
                        game.getConfig().setLimitKnockBack(game.getConfig().getLimitKnockBack() + 1);
                    } else if (game.getConfig().getLimitKnockBack() > 0) {
                        game.getConfig().setLimitKnockBack(game.getConfig().getLimitKnockBack() - 1);
                    }
                    List<String> lore1 = new ArrayList<>(Collections.singletonList(
                            game.translate("werewolf.menus.lore.shift")));

                    lore1.addAll(lore);
                    if (game.getConfig().isKnockBackForInvisibleRoleOnly()) {
                        lore1.add(0, game.translate("werewolf.menus.enchantments.knock_back_invisible"));
                    }
                    e.setCurrentItem(new ItemBuilder(UniversalMaterial.STICK)
                            .setDisplayName(game.translate("werewolf.menus.enchantments.knock_back",
                                    Formatter.number(game.getConfig().getLimitKnockBack())))
                            .setLore(lore1)
                            .build());
                }));
        contents.set(1, 2, MenuItem.of((new ItemBuilder(UniversalMaterial.IRON_SWORD)
                        .setDisplayName(game.translate("werewolf.menus.enchantments.sharpness_iron",
                                Formatter.number(game.getConfig().getLimitSharpnessIron()))))
                        .setLore(lore).build(),
                e -> {
                    if (e.isLeftClick()) {
                        game.getConfig().setLimitSharpnessIron(game.getConfig().getLimitSharpnessIron() + 1);
                    } else if (game.getConfig().getLimitSharpnessIron() > 0) {
                        game.getConfig().setLimitSharpnessIron(game.getConfig().getLimitSharpnessIron() - 1);
                    }
                    e.setCurrentItem(new ItemBuilder(UniversalMaterial.IRON_SWORD)
                            .setDisplayName(game.translate("werewolf.menus.enchantments.sharpness_iron",
                                    Formatter.number(game.getConfig().getLimitSharpnessIron())))
                            .setLore(lore).build());
                }));
        contents.set(1, 4, MenuItem.of((
                        new ItemBuilder(UniversalMaterial.DIAMOND_SWORD)
                                .setDisplayName(game.translate("werewolf.menus.enchantments.sharpness_diamond",
                                        Formatter.number(game.getConfig().getLimitSharpnessDiamond()))))
                        .setLore(lore).build(),
                e -> {
                    if (e.isLeftClick()) {
                        game.getConfig().setLimitSharpnessDiamond(game.getConfig().getLimitSharpnessDiamond() + 1);
                    } else if (game.getConfig().getLimitSharpnessDiamond() > 0) {
                        game.getConfig().setLimitSharpnessDiamond(game.getConfig().getLimitSharpnessDiamond() - 1);
                    }
                    e.setCurrentItem(new ItemBuilder(UniversalMaterial.DIAMOND_SWORD)
                            .setDisplayName(game.translate("werewolf.menus.enchantments.sharpness_diamond",
                                    Formatter.number(game.getConfig().getLimitSharpnessDiamond())))
                            .setLore(lore).build());
                }));
        contents.set(1, 6, MenuItem.of((
                        new ItemBuilder(UniversalMaterial.ARROW)
                                .setDisplayName(
                                        game.translate("werewolf.menus.enchantments.punch",
                                                Formatter.number(game.getConfig().getLimitPunch())))
                                .setLore(lore).build()),
                e -> {
                    if (e.isLeftClick()) {
                        game.getConfig().setLimitPunch(game.getConfig().getLimitPunch() + 1);
                    } else if (game.getConfig().getLimitPunch() > 0) {
                        game.getConfig().setLimitPunch(game.getConfig().getLimitPunch() - 1);
                    }
                    e.setCurrentItem(new ItemBuilder(UniversalMaterial.ARROW)
                            .setDisplayName(
                                    game.translate("werewolf.menus.enchantments.punch",
                                            Formatter.number(game.getConfig().getLimitPunch())))
                            .setLore(lore).build());
                }));
        contents.set(1, 8, MenuItem.of((
                        new ItemBuilder(UniversalMaterial.OAK_BOAT)
                                .setDisplayName(game.translate("werewolf.menus.enchantments.depth_strider",
                                        Formatter.number(game.getConfig().getLimitDepthStrider()))))
                        .setLore(lore).build(),
                e -> {
                    if (e.isLeftClick()) {
                        game.getConfig().setLimitDepthStrider(game.getConfig().getLimitDepthStrider() + 1);
                    } else if (game.getConfig().getLimitDepthStrider() > 0) {
                        game.getConfig().setLimitDepthStrider(game.getConfig().getLimitDepthStrider() - 1);
                    }


                    e.setCurrentItem(new ItemBuilder(UniversalMaterial.OAK_BOAT)
                            .setDisplayName(game.translate("werewolf.menus.enchantments.depth_strider",
                                    Formatter.number(game.getConfig().getLimitDepthStrider())))
                            .setLore(lore).build());
                }));

    }

}

