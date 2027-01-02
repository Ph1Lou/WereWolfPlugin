package fr.ph1lou.werewolfplugin.guis;


import fr.ph1lou.werewolfapi.annotations.RandomEvent;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.IConfiguration;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.menu.Menu;
import fr.ph1lou.werewolfapi.platform.menu.MenuContents;
import fr.ph1lou.werewolfapi.platform.menu.MenuItem;
import fr.ph1lou.werewolfapi.platform.menu.MenuProvider;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfapi.utils.Wrapper;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.game.GameManager;
import fr.ph1lou.werewolfplugin.utils.InventoryUtils;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RandomEventsGUI implements MenuProvider {


    public static Menu getInventory() {
        return Menu.builder("random", new RandomEventsGUI())
                .rows(InventoryUtils
                        .getRowNumbers(Main.get()
                                .getRegisterManager()
                                .getRandomEventsRegister()
                                .size(), false))
                .title(Main.get().getWereWolfAPI().translate("werewolf.menus.random_events.name_fix"))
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
        GameManager game = (GameManager) main.getWereWolfAPI();
        IConfiguration config = game.getConfig();
        List<MenuItem> items = new ArrayList<>();

        main.getRegisterManager().getRandomEventsRegister()
                .stream()
                .sorted((o1, o2) -> game.translate(o1.getMetaDatas().key())
                        .compareToIgnoreCase(game.translate(o2.getMetaDatas().key())))
                .forEach(randomEventRegister -> {
                    String key = randomEventRegister.getMetaDatas().key();
                    ItemStack itemStack = getItemStack(game, randomEventRegister);

                    items.add(MenuItem.of((itemStack), e -> {

                        if (e.isShiftClick()) {
                            AdvancedEventsGUI.getInventory(randomEventRegister.getMetaDatas(), contents.getPage()).open(player);
                        } else if (e.isLeftClick()) {
                            int probability = config.getProbability(key);
                            config.setProbability(key, (probability + 1) % 101);
                            game.getListenersManager().getRandomEvent(key).ifPresent(listenerWerewolf -> listenerWerewolf
                                    .register(game.getRandom().nextDouble() * 100 < game.getConfig().getProbability(key)));
                            e.setCurrentItem(getItemStack(game, randomEventRegister));
                        } else if (e.isRightClick()) {
                            int probability = config.getProbability(key);
                            config.setProbability(key, ((probability - 1) + 101) % 101);
                            if (probability == 1) {
                                game.getListenersManager().getRandomEvent(key).ifPresent(listenerWerewolf -> listenerWerewolf.register(false));
                            } else {
                                game.getListenersManager().getRandomEvent(key).ifPresent(listenerWerewolf -> listenerWerewolf
                                        .register(game.getRandom().nextDouble() * 100 < game.getConfig().getProbability(key)));
                            }
                            e.setCurrentItem(getItemStack(game, randomEventRegister));
                        }
                    }));


                });

        InventoryUtils.fillInventory(game, items, contents, RandomEventsGUI::getInventory, 45);
    }

    private ItemStack getItemStack(GameManager game, Wrapper<ListenerWerewolf, RandomEvent> randomEventRegister) {

        String key = randomEventRegister.getMetaDatas().key();
        IConfiguration config = game.getConfig();
        List<String> lore2 = new ArrayList<>(Arrays.asList(game.translate("werewolf.menus.lore.left"),
                game.translate("werewolf.menus.lore.right"),
                game.translate("werewolf.menus.lore.shift")));
        List<String> lore = new ArrayList<>();
        UniversalMaterial material;

        if (config.getProbability(key) > 0) {
            lore.addAll(AdvancedConfigurationUtils.getLoreFormat(game, randomEventRegister.getMetaDatas().loreKey(),
                    randomEventRegister.getMetaDatas().configurations(),
                    randomEventRegister.getMetaDatas().timers(),
                    randomEventRegister.getMetaDatas().configValues()));
            material = UniversalMaterial.GREEN_TERRACOTTA;
        } else {
            lore.add(0, game.translate("werewolf.utils.disable"));
            material = UniversalMaterial.RED_TERRACOTTA;
        }
        lore.add(game.translate("werewolf.menus.random_events.probability",
                Formatter.number(config.getProbability(key))));
        lore.addAll(lore2);

        return new ItemBuilder(material.getStack()).setDisplayName(game.translate(key)).setLore(lore).build();
    }
}

