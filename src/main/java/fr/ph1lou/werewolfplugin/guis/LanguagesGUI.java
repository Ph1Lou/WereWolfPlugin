package fr.ph1lou.werewolfplugin.guis;


import fr.ph1lou.werewolfapi.enums.BannerColor;
import fr.ph1lou.werewolfapi.enums.BannerPattern;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.menu.Menu;
import fr.ph1lou.werewolfapi.platform.menu.MenuContents;
import fr.ph1lou.werewolfapi.platform.menu.MenuItem;
import fr.ph1lou.werewolfapi.platform.menu.MenuProvider;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfplugin.Main;

import java.util.Collections;

public class LanguagesGUI implements MenuProvider {


    public static Menu getInventory() {
        return Menu.builder("languages", new LanguagesGUI())
                .rows(2)
                .title(Main.get().getWereWolfAPI().translate("werewolf.menus.languages.name"))
                .build();
    }


    @Override
    public void init(OnlinePlayer player, MenuContents contents) {
        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();

        contents.set(0, 0, MenuItem.of((new ItemBuilder(UniversalMaterial.COMPASS)
                        .setDisplayName(game.translate("werewolf.menus.return")).build()),
                e -> MainGUI.getInventory().open(player)));

        addLanguage(contents, 0, 2, "en_EN", "English", "By Jormunth and Havwilla",
                banner()
                        .addPattern(BannerColor.BLUE, BannerPattern.BASE)
                        .addPattern(BannerColor.WHITE, BannerPattern.STRIPE_DOWNLEFT)
                        .addPattern(BannerColor.WHITE, BannerPattern.STRIPE_DOWNRIGHT)
                        .addPattern(BannerColor.WHITE, BannerPattern.STRIPE_DOWNRIGHT)
                        .addPattern(BannerColor.RED, BannerPattern.CROSS)
                        .addPattern(BannerColor.WHITE, BannerPattern.STRIPE_CENTER)
                        .addPattern(BannerColor.WHITE, BannerPattern.STRIPE_MIDDLE)
                        .addPattern(BannerColor.RED, BannerPattern.STRAIGHT_CROSS));

        addLanguage(contents, 0, 4, "fr_FR", "Français", "Par Ph1Lou",
                banner()
                        .addPattern(BannerColor.BLUE, BannerPattern.STRIPE_LEFT)
                        .addPattern(BannerColor.WHITE, BannerPattern.STRIPE_CENTER)
                        .addPattern(BannerColor.RED, BannerPattern.STRIPE_RIGHT));

        addLanguage(contents, 0, 6, "it_IT", "Italiano", "Di MarioMatto22",
                banner()
                        .addPattern(BannerColor.GREEN, BannerPattern.STRIPE_LEFT)
                        .addPattern(BannerColor.WHITE, BannerPattern.STRIPE_CENTER)
                        .addPattern(BannerColor.RED, BannerPattern.STRIPE_RIGHT));

        addLanguage(contents, 1, 1, "es_ES", "Español", "Traducido por IA",
                banner()
                        .addPattern(BannerColor.YELLOW, BannerPattern.BASE)
                        .addPattern(BannerColor.RED, BannerPattern.STRIPE_TOP)
                        .addPattern(BannerColor.RED, BannerPattern.STRIPE_BOTTOM));

        addLanguage(contents, 1, 2, "de_DE", "Deutsch", "Von KI übersetzt",
                banner()
                        .addPattern(BannerColor.RED, BannerPattern.BASE)
                        .addPattern(BannerColor.BLACK, BannerPattern.STRIPE_TOP)
                        .addPattern(BannerColor.YELLOW, BannerPattern.STRIPE_BOTTOM));

        addLanguage(contents, 1, 3, "pt_BR", "Português (Brasil)", "Traduzido por IA",
                banner()
                        .addPattern(BannerColor.YELLOW, BannerPattern.BASE)
                        .addPattern(BannerColor.GREEN, BannerPattern.BORDER));

        addLanguage(contents, 1, 5, "ru_RU", "Русский", "Перевод ИИ",
                banner()
                        .addPattern(BannerColor.BLUE, BannerPattern.BASE)
                        .addPattern(BannerColor.WHITE, BannerPattern.STRIPE_TOP)
                        .addPattern(BannerColor.RED, BannerPattern.STRIPE_BOTTOM));

        addLanguage(contents, 1, 6, "ar_SA", "العربية", "ترجمة بالذكاء الاصطناعي",
                banner()
                        .addPattern(BannerColor.GREEN, BannerPattern.BASE)
                        .addPattern(BannerColor.WHITE, BannerPattern.STRIPE_MIDDLE));

        addLanguage(contents, 1, 7, "zh_CN", "简体中文", "由 AI 翻译",
                banner()
                        .addPattern(BannerColor.RED, BannerPattern.BASE)
                        .addPattern(BannerColor.YELLOW, BannerPattern.SQUARE_TOP_LEFT));
    }

    private static ItemBuilder banner() {
        return new ItemBuilder(UniversalMaterial.WHITE_BANNER.getStack());
    }

    private void addLanguage(MenuContents contents, int row, int column, String language, String name, String lore, ItemBuilder banner) {
        WereWolfAPI game = Main.get().getWereWolfAPI();
        banner.setDisplayName(name);
        banner.setLore(Collections.singletonList(lore));

        contents.set(row, column, MenuItem.of(banner.build(), e -> {
            game.setLangage(language);
            LanguagesGUI.getInventory().open(e.getPlayer());
        }));
    }


}

