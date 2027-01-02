package fr.ph1lou.werewolfplugin.commands.utilities;

import fr.ph1lou.werewolfapi.annotations.PlayerCommand;
import fr.ph1lou.werewolfapi.commands.IPlayerCommand;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;

import java.util.UUID;

@PlayerCommand(key = "werewolf.commands.player.role.command",
        descriptionKey = "werewolf.commands.player.role.description",
        statesGame = { StateGame.GAME, StateGame.END },
        argNumbers = 0)
public class CommandRole implements IPlayerCommand {

    @Override
    public void execute(WereWolfAPI game, OnlinePlayer player, String[] args) {

        UUID uuid = player.getUniqueId();
        IPlayerWW playerWW = game.getPlayerWW(uuid).orElse(null);

        if (playerWW == null) return;

        player.sendMessage(playerWW.getRole().getDescription());

    }
}
