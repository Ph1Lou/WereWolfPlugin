package fr.ph1lou.werewolfplugin.guis;

import fr.minuskube.inv.ClickableItem;
import fr.minuskube.inv.SmartInventory;
import fr.minuskube.inv.content.InventoryContents;
import fr.minuskube.inv.content.InventoryProvider;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.effects.PlayerEffects;
import fr.ph1lou.werewolfplugin.game.Configuration;
import fr.ph1lou.werewolfplugin.utils.TexturedHead;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.List;

public class EffectSettingsGUI implements InventoryProvider {

    public static final SmartInventory INVENTORY = SmartInventory.builder()
            .id("effectSettings")
            .manager(JavaPlugin.getPlugin(Main.class).getInvManager())
            .provider(new EffectSettingsGUI())
            .size(1, 9)
            .title(JavaPlugin.getPlugin(Main.class)
                    .getWereWolfAPI().translate("werewolf.menus.effect_settings.name"))
            .closeable(true)
            .build();

    @Override
    public void init(Player player, InventoryContents contents) {
        WereWolfAPI game = JavaPlugin.getPlugin(Main.class).getWereWolfAPI();
        contents.set(0, 0, ClickableItem.of(new ItemBuilder(UniversalMaterial.COMPASS.getType())
                .setDisplayName(game.translate("werewolf.menus.return"))
                .build(), e -> AdvancedSettingsGUI.INVENTORY.open(player)));
    }

    @Override
    public void update(Player player, InventoryContents contents) {
        WereWolfAPI game = JavaPlugin.getPlugin(Main.class).getWereWolfAPI();
        Configuration config = (Configuration) game.getConfig();
        List<String> lore = Arrays.asList(game.translate("werewolf.menus.lore.left"),
                game.translate("werewolf.menus.lore.right"));

        contents.set(0, 2, ClickableItem.of(new ItemBuilder(Material.POTION)
                .setDisplayName(game.translate("werewolf.menus.effect_settings.strength",
                        Formatter.number(config.getStrengthRate())))
                .setLore(lore)
                .build(), e -> {
            if (e.isLeftClick()) {
                config.setStrengthRate(config.getStrengthRate() + 10);
            } else if (config.getStrengthRate() - 10 >= 0) {
                config.setStrengthRate(config.getStrengthRate() - 10);
            }
            e.setCurrentItem(new ItemBuilder(e.getCurrentItem())
                    .setLore(lore)
                    .setDisplayName(game.translate("werewolf.menus.effect_settings.strength",
                            Formatter.number(config.getStrengthRate())))
                    .build());
        }));

        contents.set(0, 4, ClickableItem.of(new ItemBuilder(Material.POTION)
                .setDisplayName(game.translate("werewolf.menus.effect_settings.speed",
                        Formatter.number(config.getSpeedRate())))
                .setLore(lore)
                .build(), e -> {
            if (e.isLeftClick()) {
                config.setSpeedRate(config.getSpeedRate() + 2);
            } else if (config.getSpeedRate() - 2 >= 0) {
                config.setSpeedRate(config.getSpeedRate() - 2);
            }
            PlayerEffects effects = PlayerEffects.of(game);
            if (effects != null) {
                effects.updateSpeeds();
            }
            e.setCurrentItem(new ItemBuilder(e.getCurrentItem())
                    .setLore(lore)
                    .setDisplayName(game.translate("werewolf.menus.effect_settings.speed",
                            Formatter.number(config.getSpeedRate())))
                    .build());
        }));

        contents.set(0, 6, ClickableItem.of(new ItemBuilder(Material.POTION)
                .setDisplayName(game.translate("werewolf.menus.effect_settings.resistance",
                        Formatter.number(config.getResistanceRate())))
                .setLore(lore)
                .build(), e -> {
            if (e.isLeftClick()) {
                config.setResistanceRate(config.getResistanceRate() + 2);
            } else if (config.getResistanceRate() - 2 >= 0) {
                config.setResistanceRate(config.getResistanceRate() - 2);
            }
            e.setCurrentItem(new ItemBuilder(e.getCurrentItem())
                    .setLore(lore)
                    .setDisplayName(game.translate("werewolf.menus.effect_settings.resistance",
                            Formatter.number(config.getResistanceRate())))
                    .build());
        }));

        // Les effets trahissent les rôles : un hôte qui joue encore ne doit pas les voir.
        contents.set(0, 8, PlayerEffectsGUI.canSee(game, player)
                ? ClickableItem.of(new ItemBuilder(TexturedHead.effects())
                .setDisplayName(game.translate("werewolf.menus.effect_settings.players"))
                .build(), e -> PlayerEffectsGUI.INVENTORY.open(player))
                : null);
    }
}
