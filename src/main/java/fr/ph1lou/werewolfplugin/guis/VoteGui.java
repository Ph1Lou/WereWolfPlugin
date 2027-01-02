package fr.ph1lou.werewolfplugin.guis;

import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.menu.Menu;
import fr.ph1lou.werewolfapi.platform.menu.MenuContents;
import fr.ph1lou.werewolfapi.platform.menu.MenuItem;
import fr.ph1lou.werewolfapi.platform.menu.MenuProvider;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.game.GameManager;
import fr.ph1lou.werewolfplugin.utils.InventoryUtils;

import java.util.ArrayList;
import java.util.List;

public class VoteGui implements MenuProvider {

    public VoteGui(OnlinePlayer player) {
    }

    public static Menu getInventory(OnlinePlayer player) {
        return Menu.builder("vote-choice", new VoteGui(player))
                .rows(5)
                .title(Main.get().getWereWolfAPI().translate("werewolf.configurations.vote.name"))
                .build();
    }


    @Override
    public void init(OnlinePlayer player, MenuContents contents) {

        Main main = Main.get();
        GameManager game = (GameManager) main.getWereWolfAPI();

        List<MenuItem> items = new ArrayList<>();

        game.getPlayerWW(player.getUniqueId())
                .ifPresent(playerWW -> playerWW.getRole().getPlayersMet()
                        .stream()
                        .filter(playerWW1 -> !game.getVoteManager().getAlreadyVotedPlayers().contains(playerWW1))
                        .filter(playerWW1 -> !playerWW1.isState(StatePlayer.DEATH))
                        .forEach(targetWW -> items.add(MenuItem.of((
                                new ItemBuilder(UniversalMaterial.PLAYER_HEAD.getStack())
                                        .setHead(targetWW.getName(),
                                                targetWW.getReviewUUID())
                                        .setDisplayName(playerWW.getColor(targetWW)+targetWW.getName())
                                        .build()), e -> {
                            game.getVoteManager().setOneVote(playerWW, targetWW);
                            player.closeInventory();
                        }))));

        InventoryUtils.fillInventory(game, items, contents, () -> getInventory(player), 36);
    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {
    }

}

