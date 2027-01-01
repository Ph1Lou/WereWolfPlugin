package fr.ph1lou.werewolfplugin.guis;


import fr.minuskube.inv.ClickableItem;
import fr.minuskube.inv.SmartInventory;
import fr.minuskube.inv.content.InventoryContents;
import fr.minuskube.inv.content.InventoryProvider;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.IConfiguration;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfplugin.Main;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.Collections;

public class AdvancedSettingsGUI implements InventoryProvider {


    public static SmartInventory getInventory() {
        return SmartInventory.builder()
                .id("advancedConfig")
                .manager(JavaPlugin.getPlugin(Main.class).getInvManager())
                .provider(new AdvancedSettingsGUI())
                .size(1, 9)
                .title(JavaPlugin.getPlugin(Main.class)
                        .getWereWolfAPI().translate("werewolf.menus.advanced_tool.name"))
                .closeable(true)
                .build();
    }


    @Override
    public void init(Player player, InventoryContents contents) {
        Main main = JavaPlugin.getPlugin(Main.class);
        WereWolfAPI game = main.getWereWolfAPI();

        contents.set(0, 0, ClickableItem.of((new ItemBuilder(
                UniversalMaterial.COMPASS.getType())
                .setDisplayName(game.translate("werewolf.menus.return"))
                .build()), e -> MainGUI.getInventory().open(player)));
    }

    @Override
    public void update(Player player, InventoryContents contents) {

        Main main = JavaPlugin.getPlugin(Main.class);
        WereWolfAPI game = main.getWereWolfAPI();
        IConfiguration config = game.getConfig();

        contents.set(0, 4, ClickableItem.of((
                new ItemBuilder(Material.POTION)
                        .setDisplayName(game.translate("werewolf.menus.effect_settings.name"))
                        .build()), e -> EffectSettingsGUI.getInventory().open(player)));

        contents.set(0, 6, ClickableItem.of((
                new ItemBuilder(Material.BREAD)
                        .setDisplayName(game.translate("werewolf.menus.troll.name"))
                        .setLore(game.translate("werewolf.menus.troll.current", Formatter.role(game.translate(config.getTrollKey()))))
                        .build()), e -> TrollChoiceGUI.getInventory(player, Category.WEREWOLF).open(player)));

        contents.set(0, 8, ClickableItem.of((
                new ItemBuilder(Material.GOLD_NUGGET)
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
