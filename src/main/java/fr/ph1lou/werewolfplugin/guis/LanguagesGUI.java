package fr.ph1lou.werewolfplugin.guis;


import fr.minuskube.inv.ClickableItem;
import fr.minuskube.inv.SmartInventory;
import fr.minuskube.inv.content.InventoryContents;
import fr.minuskube.inv.content.InventoryProvider;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfplugin.Main;
import org.bukkit.DyeColor;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collections;

public class LanguagesGUI implements InventoryProvider {


    public static SmartInventory getInventory() {
        return SmartInventory.builder()
                .id("languages")
                .manager(JavaPlugin.getPlugin(Main.class).getInvManager())
                .provider(new LanguagesGUI())
                .size(2, 9)
                .title(JavaPlugin.getPlugin(Main.class).getWereWolfAPI().translate("werewolf.menus.languages.name"))
                .closeable(true)
                .build();
    }


    @Override
    public void init(Player player, InventoryContents contents) {
        Main main = JavaPlugin.getPlugin(Main.class);
        WereWolfAPI game = main.getWereWolfAPI();

        contents.set(0, 0, ClickableItem.of((new ItemBuilder(UniversalMaterial.COMPASS.getType())
                        .setDisplayName(game.translate("werewolf.menus.return")).build()),
                e -> MainGUI.getInventory().open(player)));

        addLanguage(contents, 0, 2, "en_EN", "English", "By Jormunth and Havwilla",
                new Pattern(DyeColor.BLUE, PatternType.BASE),
                new Pattern(DyeColor.WHITE, PatternType.STRIPE_DOWNLEFT),
                new Pattern(DyeColor.WHITE, PatternType.STRIPE_DOWNRIGHT),
                new Pattern(DyeColor.WHITE, PatternType.STRIPE_DOWNRIGHT),
                new Pattern(DyeColor.RED, PatternType.CROSS),
                new Pattern(DyeColor.WHITE, PatternType.STRIPE_CENTER),
                new Pattern(DyeColor.WHITE, PatternType.STRIPE_MIDDLE),
                new Pattern(DyeColor.RED, PatternType.STRAIGHT_CROSS));

        addLanguage(contents, 0, 4, "fr_FR", "Français", "Par Ph1Lou",
                new Pattern(DyeColor.BLUE, PatternType.STRIPE_LEFT),
                new Pattern(DyeColor.WHITE, PatternType.STRIPE_CENTER),
                new Pattern(DyeColor.RED, PatternType.STRIPE_RIGHT));

        addLanguage(contents, 0, 6, "it_IT", "Italiano", "Di MarioMatto22",
                new Pattern(DyeColor.GREEN, PatternType.STRIPE_LEFT),
                new Pattern(DyeColor.WHITE, PatternType.STRIPE_CENTER),
                new Pattern(DyeColor.RED, PatternType.STRIPE_RIGHT));

        addLanguage(contents, 1, 1, "es_ES", "Español", "Traducido por IA",
                new Pattern(DyeColor.YELLOW, PatternType.BASE),
                new Pattern(DyeColor.RED, PatternType.STRIPE_TOP),
                new Pattern(DyeColor.RED, PatternType.STRIPE_BOTTOM));

        addLanguage(contents, 1, 2, "de_DE", "Deutsch", "Von KI übersetzt",
                new Pattern(DyeColor.RED, PatternType.BASE),
                new Pattern(DyeColor.BLACK, PatternType.STRIPE_TOP),
                new Pattern(DyeColor.YELLOW, PatternType.STRIPE_BOTTOM));

        addLanguage(contents, 1, 3, "pt_BR", "Português (Brasil)", "Traduzido por IA",
                new Pattern(DyeColor.YELLOW, PatternType.BASE),
                new Pattern(DyeColor.GREEN, PatternType.BORDER));

        addLanguage(contents, 1, 5, "ru_RU", "Русский", "Перевод ИИ",
                new Pattern(DyeColor.BLUE, PatternType.BASE),
                new Pattern(DyeColor.WHITE, PatternType.STRIPE_TOP),
                new Pattern(DyeColor.RED, PatternType.STRIPE_BOTTOM));

        addLanguage(contents, 1, 6, "ar_SA", "العربية", "ترجمة بالذكاء الاصطناعي",
                new Pattern(DyeColor.GREEN, PatternType.BASE),
                new Pattern(DyeColor.WHITE, PatternType.STRIPE_MIDDLE));

        addLanguage(contents, 1, 7, "zh_CN", "简体中文", "由 AI 翻译",
                new Pattern(DyeColor.RED, PatternType.BASE),
                new Pattern(DyeColor.YELLOW, PatternType.SQUARE_TOP_LEFT));
    }

    private void addLanguage(InventoryContents contents, int row, int column, String language, String name, String lore, Pattern... patterns) {
        WereWolfAPI game = JavaPlugin.getPlugin(Main.class).getWereWolfAPI();
        ItemBuilder banner = new ItemBuilder(UniversalMaterial.WHITE_BANNER.getStack());
        for (Pattern pattern : patterns) {
            banner.addPattern(pattern);
        }
        banner.setDisplayName(name);
        banner.setLore(Collections.singletonList(lore));

        contents.set(row, column, ClickableItem.of(banner.build(), e -> {
            game.setLangage(language);
            LanguagesGUI.getInventory().open((Player) e.getWhoClicked());
        }));
    }


}

