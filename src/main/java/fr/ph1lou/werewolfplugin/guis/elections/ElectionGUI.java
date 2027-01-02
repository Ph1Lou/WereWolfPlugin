package fr.ph1lou.werewolfplugin.guis.elections;

import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.enums.ElectionState;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.menu.Menu;
import fr.ph1lou.werewolfapi.platform.menu.MenuContents;
import fr.ph1lou.werewolfapi.platform.menu.MenuItem;
import fr.ph1lou.werewolfapi.platform.menu.MenuProvider;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.configs.Elections;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import org.bukkit.inventory.ItemStack;

public class ElectionGUI implements MenuProvider {

    public ElectionGUI(OnlinePlayer player) {

    }

    public static Menu getInventory(OnlinePlayer player) {
        return Menu.builder("election", new ElectionGUI(player))
                .rows(6)
                .title(Main.get().getWereWolfAPI().translate("werewolf.elections.election.menu_title"))
                .build();
    }


    @Override
    public void init(OnlinePlayer player, MenuContents contents) {

        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();

        IPlayerWW playerWW = game.getPlayerWW(player.getUniqueId()).orElse(null);


        if (playerWW == null) return;

        contents.fillBorders(MenuItem.display(UniversalMaterial.ORANGE_STAINED_GLASS_PANE.getStack()));

        AtomicInteger i = new AtomicInteger(10);

        game.getListenersManager().getConfiguration(ConfigBase.ELECTIONS)
                .ifPresent(electionManager1 -> {
                    Elections electionManager = (Elections) electionManager1;
                    electionManager.getCandidates().forEach(candidateWW -> {

                        if (!electionManager.isState(ElectionState.ELECTION)) return;

                        contents.set(i.get() / 9, i.get() % 9,
                                MenuItem.of(new ItemBuilder(UniversalMaterial.PLAYER_HEAD.getStack())
                                        .setHead(candidateWW.getName(),
                                                candidateWW.getReviewUUID())
                                        .setLore(electionManager.getPlayerMessage(candidateWW).orElse(""))
                                        .build(), event -> {
                                    if (electionManager.isState(ElectionState.ELECTION)) {
                                        electionManager.addVote(playerWW, candidateWW);
                                    }
                                }));
                        i.set(i.get() + 2);
                    });
                });

    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {

        Main main = Main.get();
        WereWolfAPI game = main.getWereWolfAPI();

        IPlayerWW playerWW = game.getPlayerWW(player.getUniqueId()).orElse(null);

        AtomicInteger i = new AtomicInteger(10);

        if (playerWW == null) return;


        game.getListenersManager().getConfiguration(ConfigBase.ELECTIONS)
                .ifPresent(electionManager1 -> {

                    Elections electionManager = (Elections) electionManager1;

                    electionManager.getCandidates().forEach(candidateWW -> {

                        if (!electionManager.isState(ElectionState.ELECTION)) return;


                        List<String> lore = electionManager.getVoters(candidateWW)
                                .stream()
                                .map(IPlayerWW::getName)
                                .collect(Collectors.toList());

                        lore.add(0, game.translate("werewolf.elections.election.application",
                                Formatter.format("&application&", electionManager.getPlayerMessage(candidateWW).orElse(""))));


                        ItemStack head = contents.getItem(i.get() / 9, i.get() % 9);
                        if (head != null) {
                            contents.set(i.get() / 9, i.get() % 9, MenuItem.of(new ItemBuilder(head).setLore(lore).build(), event -> {
                                if (electionManager.isState(ElectionState.ELECTION)) {
                                    electionManager.addVote(playerWW, candidateWW);
                                }
                            }));
                        }
                        i.set(i.get() + 2);
                    });
                });


    }

}

