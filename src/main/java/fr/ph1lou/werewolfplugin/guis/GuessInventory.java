package fr.ph1lou.werewolfplugin.guis;

import fr.ph1lou.werewolfapi.enums.Camp;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.events.game.guess.GuessEvent;
import fr.ph1lou.werewolfapi.game.IConfiguration;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.menu.Menu;
import fr.ph1lou.werewolfapi.platform.menu.MenuContents;
import fr.ph1lou.werewolfapi.platform.menu.MenuItem;
import fr.ph1lou.werewolfapi.platform.menu.MenuProvider;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.interfaces.IGuesser;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.utils.InventoryUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class GuessInventory implements MenuProvider {

    private Category category;
    private final Set<Category> categories;
    private final IPlayerWW targetWW;

    public GuessInventory(IPlayerWW targetWW, Set<Category> categories) {
        this.targetWW = targetWW;
        this.categories = categories;
        if (categories.contains(Category.VILLAGER)) {
            category = Category.VILLAGER;
        }
        else if (categories.contains(Category.WEREWOLF)) {
            category = Category.WEREWOLF;
        } else if (categories.contains(Category.NEUTRAL)) {
            category = Category.NEUTRAL;
        }
    }

    public static Menu getInventory(IPlayerWW targetWW, Set<Category> categories) {
        return Menu.builder("guess", new GuessInventory(targetWW, categories))
                .rows(6)
                .title(Main.get().getWereWolfAPI().translate("werewolf.commands.player.guess.title",
                        Formatter.format("&player&", targetWW.getName())))
                .build();
    }

    @Override
    public void init(OnlinePlayer player, MenuContents contents) {
    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {
        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();
        IConfiguration config = game.getConfig();

        if (categories.contains(Category.WEREWOLF)) {
            contents.set(5, 1, MenuItem.of(
                    new ItemBuilder(
                            Category.WEREWOLF == this.category ?
                                    UniversalMaterial.EMERALD_BLOCK : UniversalMaterial.REDSTONE_BLOCK)
                            .setDisplayName(game.translate(Camp.WEREWOLF.getKey()))
                            .build(), e -> this.category = Category.WEREWOLF));
        }

        if (categories.contains(Category.VILLAGER)) {
            contents.set(5, 3, MenuItem.of((
                    new ItemBuilder(
                            Category.VILLAGER == this.category ?
                                    UniversalMaterial.EMERALD_BLOCK : UniversalMaterial.REDSTONE_BLOCK)
                            .setDisplayName(game.translate(Camp.VILLAGER.getKey()))
                            .build()), e -> this.category = Category.VILLAGER));
        }

        if (categories.contains(Category.NEUTRAL)) {
            contents.set(5, 5, MenuItem.of((
                    new ItemBuilder(
                            Category.NEUTRAL == this.category ?
                                    UniversalMaterial.EMERALD_BLOCK : UniversalMaterial.REDSTONE_BLOCK)
                            .setDisplayName(game.translate(Camp.NEUTRAL.getKey()))
                            .build()), e -> this.category = Category.NEUTRAL));
        }


        List<MenuItem> items = new ArrayList<>();

        main.getRegisterManager().getRolesRegister()
                .stream()
                .sorted((o1, o2) -> game.translate(o1.getMetaDatas().key())
                        .compareToIgnoreCase(game.translate(o2.getMetaDatas().key())))
                .forEach(roleRegister -> {

                    String key = roleRegister.getMetaDatas().key();

                    if (roleRegister.getMetaDatas().category() == this.category) {


                        List<String> lore = Arrays.stream(roleRegister.getMetaDatas().loreKey())
                                .map(game::translate)
                                .collect(Collectors.toList());

                        if (config.getTrollKey().equals(key)) {
                            items.add(MenuItem.display(new ItemBuilder(UniversalMaterial.GREEN_TERRACOTTA.getStack()).setLore(lore)
                                    .setDisplayName(game.translate(key)).build()));
                        } else {
                            items.add(MenuItem.of((new ItemBuilder(UniversalMaterial.RED_TERRACOTTA.getStack())
                                    .setLore(lore)
                                    .setDisplayName(game.translate(key)).build()), event -> {

                                UUID uuid = player.getUniqueId();
                                game.getPlayerWW(uuid).ifPresent(iPlayerWW -> {
                                    if ((iPlayerWW.getRole() instanceof IGuesser)) {
                                        IGuesser role = (IGuesser) iPlayerWW.getRole();

                                        role.resolveGuess(key, targetWW);

                                        GameEvents.call(new GuessEvent(iPlayerWW, targetWW, key));
                                    }
                                });
                                player.closeInventory();
                            }));
                        }

                    }
                });
        InventoryUtils.fillInventory(game, items, contents, () -> getInventory(targetWW, this.categories), 36);
    }
}
