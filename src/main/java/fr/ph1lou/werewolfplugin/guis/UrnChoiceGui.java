package fr.ph1lou.werewolfplugin.guis;

import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.buildings.IVoteOffice;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.menu.Menu;
import fr.ph1lou.werewolfapi.platform.menu.MenuContents;
import fr.ph1lou.werewolfapi.platform.menu.MenuItem;
import fr.ph1lou.werewolfapi.platform.menu.MenuProvider;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.buildings.UrnVoteManager;
import fr.ph1lou.werewolfplugin.game.GameManager;
import fr.ph1lou.werewolfplugin.roles.neutrals.Ronin;
import fr.ph1lou.werewolfplugin.roles.werewolfs.MesquinWereWolf;

import java.util.Optional;
import java.util.UUID;

public class UrnChoiceGui implements MenuProvider {

    private final IVoteOffice office;

    public UrnChoiceGui(IVoteOffice office) {
        this.office = office;
    }

    public static Menu getInventory(IVoteOffice office) {
        return Menu.builder("urn-choice", new UrnChoiceGui(office))
                .rows(3)
                .title(Main.get().getWereWolfAPI().translate("werewolf.configurations.buildings.urn_menu"))
                .build();
    }

    @Override
    public void init(OnlinePlayer player, MenuContents contents) {
        GameManager game = (GameManager) Main.get().getWereWolfAPI();
        UrnVoteManager urn = game.getBuildingsManager().getUrnVoteManager();
        UUID uuid = player.getUniqueId();

        Optional<IPlayerWW> playerWW = game.getPlayerWW(uuid);

        if (!playerWW.isPresent()) {
            return;
        }

        if (playerWW.get().getRole() instanceof MesquinWereWolf) {
            MesquinWereWolf mesquin = (MesquinWereWolf) playerWW.get().getRole();
            if (mesquin.canRig(office.getUrnPosition())) {
                contents.set(2, 4, MenuItem.of(new ItemBuilder(UniversalMaterial.REDSTONE.getStack())
                                .setDisplayName(game.translate("werewolf.roles.mesquin_werewolf.rig"))
                                .build(),
                        e -> {
                            if (mesquin.canRig(office.getUrnPosition()) && mesquin.rigUrn(office.getUrnPosition())) {
                                playerWW.get().sendMessageWithKey(Prefix.GREEN, "werewolf.roles.mesquin_werewolf.rig_perform");
                            } else {
                                playerWW.get().sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.mesquin_werewolf.rig_already");
                            }
                            player.closeInventory();
                        }));
            }
        }
        if (!urn.isActive()) {
            return;
        }

        if (office.isFull()) {
            contents.set(1, 4, MenuItem.display(new ItemBuilder(UniversalMaterial.BARRIER.getStack())
                    .setDisplayName(game.translate("werewolf.configurations.buildings.urn_full"))
                    .build()));
            return;
        }

        if (urn.hasVotedAgainst(playerWW.get())) {
            contents.set(1, 4, MenuItem.display(new ItemBuilder(UniversalMaterial.BARRIER.getStack())
                    .setDisplayName(game.translate("werewolf.configurations.buildings.urn_already_voted_against"))
                    .build()));
            return;
        }

        if (urn.hasVotedBlankOnce(playerWW.get())) {
            contents.set(1, 2, MenuItem.of(new ItemBuilder(UniversalMaterial.BARRIER.getStack())
                            .setDisplayName(game.translate("werewolf.configurations.buildings.urn_nothing"))
                            .build(),
                    e -> player.closeInventory()));

            if (!urn.hasBlankVotedUrn(playerWW.get(), office.getUrnLocation())) {
                contents.set(1, 6, MenuItem.of(new ItemBuilder(UniversalMaterial.WHITE_WOOL.getStack())
                                .setDisplayName(game.translate("werewolf.configurations.buildings.urn_vote_blank_again"))
                                .build(),
                        e -> {
                            recordBlank(game, playerWW.get(), office, true);
                            player.closeInventory();
                        }));
            }
            return;
        }

        if (urn.canVoteAgainst(playerWW.get())) {
            contents.set(1, 2, MenuItem.of(new ItemBuilder(UniversalMaterial.PLAYER_HEAD.getStack())
                            .setDisplayName(game.translate("werewolf.configurations.buildings.urn_vote_against"))
                            .build(),
                    e -> UrnTargetGui.getInventory(office).open(player)));
        } else {
            contents.set(1, 2, MenuItem.display(new ItemBuilder(UniversalMaterial.BARRIER.getStack())
                    .setDisplayName(game.translate("werewolf.configurations.buildings.urn_blank_only"))
                    .build()));
        }

        contents.set(1, 6, MenuItem.of(new ItemBuilder(UniversalMaterial.WHITE_WOOL.getStack())
                        .setDisplayName(game.translate("werewolf.configurations.buildings.urn_vote_blank"))
                        .build(),
                e -> {
                    recordBlank(game, playerWW.get(), office, false);
                    player.closeInventory();
                }));
    }

    @Override
    public void update(OnlinePlayer player, MenuContents contents) {
    }

    private void recordBlank(GameManager game, IPlayerWW playerWW, IVoteOffice office, boolean additional) {
        UrnVoteManager urn = game.getBuildingsManager().getUrnVoteManager();

        if (!urn.isActive()) {
            return;
        }
        if (office.isFull()) {
            return;
        }
        if (additional && urn.hasBlankVotedUrn(playerWW, office.getUrnLocation())) {
            return;
        }

        office.recordBlank(playerWW);
        urn.markBlankVotedUrn(playerWW, office.getUrnLocation());
        if (!additional) {
            urn.markVotedBlankOnce(playerWW);
        }

        if (additional) {
            Ronin.changeHonor(playerWW, -1);
        }

        urn.fireCastEvent(playerWW, null, true, office);

        playerWW.sendMessageWithKey(Prefix.YELLOW, "werewolf.configurations.buildings.urn_voted_blank");
    }
}
