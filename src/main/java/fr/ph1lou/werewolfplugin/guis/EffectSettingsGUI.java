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
import fr.ph1lou.werewolfplugin.effects.PlayerEffects;
import fr.ph1lou.werewolfplugin.game.Configuration;

import java.util.Arrays;
import java.util.List;

public class EffectSettingsGUI implements MenuProvider {

    public static Menu getInventory() {
        return Menu.builder("effectSettings", new EffectSettingsGUI())
                .rows(1)
                .title(Main.get()
                        .getWereWolfAPI().translate("werewolf.menus.effect_settings.name"))
                .build();
    }

    @Override
    public void init(OnlinePlayer player, MenuContents contents) {
        WereWolfAPI game = Main.get().getWereWolfAPI();
        contents.set(0, 0, MenuItem.of(new ItemBuilder(UniversalMaterial.COMPASS)
                .setDisplayName(game.translate("werewolf.menus.return"))
                .build(), e -> AdvancedSettingsGUI.getInventory().open(player)));
    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {
        WereWolfAPI game = Main.get().getWereWolfAPI();
        Configuration config = (Configuration) game.getConfig();
        List<String> lore = Arrays.asList(game.translate("werewolf.menus.lore.left"),
                game.translate("werewolf.menus.lore.right"));

        contents.set(0, 2, MenuItem.of(new ItemBuilder(UniversalMaterial.POTION)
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

        contents.set(0, 4, MenuItem.of(new ItemBuilder(UniversalMaterial.POTION)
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

        contents.set(0, 6, MenuItem.of(new ItemBuilder(UniversalMaterial.POTION)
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
    }
}
