package fr.ph1lou.werewolfplugin.commands.admin.ingame;

import fr.ph1lou.werewolfapi.annotations.AdminCommand;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.commands.IPlayerCommand;
import fr.ph1lou.werewolfapi.enums.Sound;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;

@AdminCommand(key = "werewolf.commands.admin.final_heal.command",
        descriptionKey = "werewolf.commands.admin.final_heal.description",
        argNumbers = 0,
        statesGame = {StateGame.START, StateGame.GAME})
public class CommandFinalHeal implements IPlayerCommand {

    @Override
    public void execute(WereWolfAPI game, OnlinePlayer player, String[] args) {

        GameServer.getOnlinePlayers().forEach(player1 -> {
            player1.setHealth(player1.getMaxHealth());
            Sound.NOTE_STICKS.play(player1);
            player1.sendMessage(game.translate(Prefix.ORANGE, "werewolf.commands.admin.final_heal.send"));
        });
    }
}
