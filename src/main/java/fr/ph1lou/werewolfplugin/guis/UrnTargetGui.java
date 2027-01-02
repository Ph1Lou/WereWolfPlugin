package fr.ph1lou.werewolfplugin.guis;

import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.buildings.IVoteOffice;
import fr.ph1lou.werewolfapi.enums.Camp;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.menu.Menu;
import fr.ph1lou.werewolfapi.platform.menu.MenuContents;
import fr.ph1lou.werewolfapi.platform.menu.MenuItem;
import fr.ph1lou.werewolfapi.platform.menu.MenuProvider;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.buildings.UrnVoteManager;
import fr.ph1lou.werewolfplugin.game.GameManager;
import fr.ph1lou.werewolfplugin.roles.neutrals.Ronin;
import fr.ph1lou.werewolfplugin.roles.werewolfs.MesquinWereWolf;
import fr.ph1lou.werewolfplugin.utils.InventoryUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UrnTargetGui implements MenuProvider {

    private final IVoteOffice office;

    public UrnTargetGui(IVoteOffice office) {
        this.office = office;
    }

    public static Menu getInventory(IVoteOffice office) {
        return Menu.builder("urn-target", new UrnTargetGui(office))
                .rows(5)
                .title(Main.get().getWereWolfAPI().translate("werewolf.configurations.buildings.urn_target_menu"))
                .build();
    }

    @Override
    public void init(OnlinePlayer player, MenuContents contents) {
        GameManager game = (GameManager) Main.get().getWereWolfAPI();

        Optional<IPlayerWW> voterWW = game.getPlayerWW(player.getUniqueId());

        if (!voterWW.isPresent()) {
            return;
        }

        List<MenuItem> items = new ArrayList<>();

        game.getAlivePlayersWW().forEach(targetWW -> {
            if (targetWW.getUUID().equals(player.getUniqueId())) {
                return;
            }
            if (!targetWW.isState(StatePlayer.ALIVE) && !targetWW.isState(StatePlayer.JUDGEMENT)) {
                return;
            }
            if (!voterWW.get().getRole().getPlayersMet().contains(targetWW)) {
                return;
            }
            if (game.getBuildingsManager().getUrnVoteManager().isElected(targetWW)) {
                return;
            }
            items.add(MenuItem.of(new ItemBuilder(UniversalMaterial.PLAYER_HEAD.getStack())
                            .setHead(targetWW.getName(), targetWW.getReviewUUID())
                            .setDisplayName(game.translate("werewolf.configurations.buildings.urn_target",
                                    fr.ph1lou.werewolfapi.player.utils.Formatter.player(targetWW.getName())))
                            .build(),
                    e -> {
                        recordVoteAgainst(game, voterWW.get(), office, targetWW);
                        player.closeInventory();
                    }));
        });

        InventoryUtils.fillInventory(game, items, contents, () -> getInventory(office), 36);
    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {
    }

    private void recordVoteAgainst(GameManager game, IPlayerWW playerWW, IVoteOffice office, IPlayerWW target) {
        UrnVoteManager urn = game.getBuildingsManager().getUrnVoteManager();

        UrnVoteManager.CastResult result = urn.castVoteAgainst(playerWW, target, office);

        if (result == UrnVoteManager.CastResult.REJECTED) {
            return;
        }

        if (result == UrnVoteManager.CastResult.COUNTED
                && !(playerWW.getRole().isCamp(Camp.VILLAGER)
                && MesquinWereWolf.isAnyUrnRiggedAt(game, office.getUrnPosition()))) {
            Ronin.changeHonor(playerWW, 1);
        }

        if (result == UrnVoteManager.CastResult.DISCARDED) {
            playerWW.sendMessageWithKey(Prefix.YELLOW, "werewolf.configurations.buildings.urn_ballot_discarded");
        } else {
            playerWW.sendMessageWithKey(Prefix.YELLOW, "werewolf.configurations.buildings.urn_voted_against",
                    Formatter.player(target.getName()));
        }
    }
}
