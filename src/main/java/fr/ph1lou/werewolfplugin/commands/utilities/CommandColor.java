package fr.ph1lou.werewolfplugin.commands.utilities;

import fr.ph1lou.werewolfapi.annotations.PlayerCommand;
import fr.ph1lou.werewolfapi.commands.IPlayerCommand;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.bukkit.BukkitAdapter;
import fr.ph1lou.werewolfplugin.guis.ChoiceGui;
import fr.ph1lou.werewolfplugin.guis.ColorsGUI;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@PlayerCommand(key = "werewolf.commands.player.color.command",
        descriptionKey = "werewolf.commands.player.color.description",
        statesPlayer = StatePlayer.ALIVE,
        statesGame = StateGame.GAME)
public class CommandColor implements IPlayerCommand {

    @Override
    public void execute(WereWolfAPI game, OnlinePlayer player, String[] args) {

        if (args.length > 0) {
            ColorsGUI.getInventory(Arrays.stream(args).map(GameServer::getPlayer)
                    .filter(Objects::nonNull)
                    .map(OnlinePlayer::getUniqueId)
                    .map(game::getPlayerWW)
                    .filter(Optional::isPresent)
                    .map(Optional::get).collect(Collectors.toList()), BukkitAdapter.player(player)).open(BukkitAdapter.player(player));
            return;
        }
        ChoiceGui.getInventory(BukkitAdapter.player(player)).open(BukkitAdapter.player(player));
    }
}
