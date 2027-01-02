package fr.ph1lou.werewolfplugin.commands.admin.ingame;

import fr.ph1lou.werewolfapi.annotations.AdminCommand;
import fr.ph1lou.werewolfapi.commands.IPlayerCommand;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.bukkit.BukkitAdapter;
import fr.ph1lou.werewolfplugin.guis.MainGUI;

@AdminCommand(key = "werewolf.commands.admin.config.command",
        descriptionKey = "werewolf.commands.admin.config.description",
        moderatorAccess = true,
        argNumbers = 0)
public class CommandConfig implements IPlayerCommand {

    @Override
    public void execute(WereWolfAPI game, OnlinePlayer player, String[] args) {
        MainGUI.getInventory().open(BukkitAdapter.player(player));
    }
}
