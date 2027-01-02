package fr.ph1lou.werewolfplugin.guis;


import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.ChatMessage;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.menu.Menu;
import fr.ph1lou.werewolfapi.platform.menu.MenuContents;
import fr.ph1lou.werewolfapi.platform.menu.MenuItem;
import fr.ph1lou.werewolfapi.platform.menu.MenuProvider;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.guis.utils.LootEditor;
import fr.ph1lou.werewolfplugin.save.StuffLoader;


public class StuffsGUI implements MenuProvider {


    public static Menu getInventory() {
        return Menu.builder("stuffs", new StuffsGUI())
                .rows(2)
                .title(Main.get().getWereWolfAPI().translate("werewolf.menus.stuff.name"))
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

        contents.set(0, 4, MenuItem.of((new ItemBuilder(UniversalMaterial.JUKEBOX).setDisplayName(game.translate("werewolf.menus.stuff.chill"))).build(),
                e -> StuffLoader.loadStuffChill(game)));

        contents.set(0, 2, MenuItem.of((new ItemBuilder(UniversalMaterial.EGG).setDisplayName(game.translate("werewolf.menus.stuff.reset"))).build(),
                e -> StuffLoader.loadAllStuffDefault(game)));

        contents.set(1, 1, MenuItem.of((new ItemBuilder(UniversalMaterial.BARRIER).setDisplayName(game.translate("werewolf.menus.stuff.delete"))).build(), e -> {
            game.getStuffs().clearStartLoot();
            game.getStuffs().clearDeathLoot();
        }));
        contents.set(1, 4, MenuItem.of((new ItemBuilder(UniversalMaterial.CHEST).setDisplayName(game.translate("werewolf.menus.stuff.start"))).build(), e -> {


            if (!game.getModerationManager()
                    .checkAccessAdminCommand(
                            "werewolf.commands.admin.stuff_start.command",
                            player)) {
                return;
            }

            LootEditor.open(player, game.getStuffs(), game.getStuffs().getStartLoot());

            ChatMessage msg = ChatMessage.runCommand(game.translate(Prefix.YELLOW, "werewolf.commands.admin.stuff_start.valid"),
                    String.format("/a %s", game.translate("werewolf.commands.admin.stuff_start.command")));

            player.sendMessage(msg);
            player.closeInventory();
        }));
        contents.set(1, 7, MenuItem.of((new ItemBuilder(UniversalMaterial.ENDER_CHEST).setDisplayName(game.translate("werewolf.menus.stuff.death"))).build(), e -> {

            if (!game.getModerationManager()
                    .checkAccessAdminCommand(
                            "werewolf.commands.admin.loot_death.command",
                            player)) {
                return;
            }

            LootEditor.open(player, game.getStuffs(), game.getStuffs().getDeathLoot());

            ChatMessage msg = ChatMessage.runCommand(game.translate(Prefix.YELLOW, "werewolf.commands.admin.loot_death.valid"),
                    String.format("/a %s", game.translate("werewolf.commands.admin.loot_death.command")));
            player.sendMessage(msg);
            player.closeInventory();
        }));

    }

}

