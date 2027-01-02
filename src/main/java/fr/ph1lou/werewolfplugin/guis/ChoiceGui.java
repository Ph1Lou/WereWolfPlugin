package fr.ph1lou.werewolfplugin.guis;

import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.menu.Menu;
import fr.ph1lou.werewolfapi.platform.menu.MenuContents;
import fr.ph1lou.werewolfapi.platform.menu.MenuItem;
import fr.ph1lou.werewolfapi.platform.menu.MenuProvider;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.game.GameManager;
import fr.ph1lou.werewolfplugin.utils.InventoryUtils;
import org.bukkit.ChatColor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChoiceGui implements MenuProvider {

    public ChoiceGui(OnlinePlayer player) {

    }

    public static Menu getInventory(OnlinePlayer player) {
        return Menu.builder("color-player-choice", new ChoiceGui(player))
                .rows(5)
                .title(Main.get().getWereWolfAPI().translate("werewolf.commands.player.color.player_choice"))
                .build();
    }


    @Override
    public void init(OnlinePlayer player, MenuContents contents) {

        Main main = Main.get();
        GameManager game = (GameManager) main.getWereWolfAPI();


        List<MenuItem> items = new ArrayList<>();


        game.getPlayerWW(player.getUniqueId())
                .ifPresent(playerWW -> game.getAlivePlayersWW()
                        .stream()
                        .sorted((o1, o2) -> o1.getName().compareToIgnoreCase(o2.getName()))
                        .forEach(targetWW -> items.add(MenuItem.of((
                                new ItemBuilder(UniversalMaterial.PLAYER_HEAD.getStack())
                                        .setHead(targetWW.getName(),
                                                targetWW.getReviewUUID())
                                        .setDisplayName(formatName(playerWW, targetWW))
                                        .build()), e -> ColorsGUI.getInventory(Collections.singletonList(targetWW), player).open(player)))));

        InventoryUtils.fillInventory(game, items, contents, () -> getInventory(player), 36);
    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {

    }

    private static String formatName(IPlayerWW playerWW, IPlayerWW targetWW) {
        ChatColor pastille = playerWW.getPastilleColor(targetWW);
        StringBuilder sb = new StringBuilder();
        if (pastille != null) {
            sb.append(pastille).append("● ");
        }
        sb.append(playerWW.getColor(targetWW)).append(targetWW.getName());
        return sb.toString();
    }

}

