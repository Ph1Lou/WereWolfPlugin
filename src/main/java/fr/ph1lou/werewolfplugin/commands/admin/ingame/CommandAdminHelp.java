package fr.ph1lou.werewolfplugin.commands.admin.ingame;

import fr.ph1lou.werewolfapi.annotations.AdminCommand;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.commands.ICommand;
import fr.ph1lou.werewolfapi.commands.IPlayerCommand;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.ChatMessage;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.registers.IRegisterManager;
import fr.ph1lou.werewolfapi.utils.Wrapper;
import fr.ph1lou.werewolfplugin.Register;

@AdminCommand(key = "werewolf.commands.admin.help.command",
        descriptionKey = "",
        moderatorAccess = true)
public class CommandAdminHelp implements IPlayerCommand {

    @Override
    public void execute(WereWolfAPI game, OnlinePlayer player, String[] args) {

        IRegisterManager registerManager = Register.get();

        ChatMessage textComponent1 = ChatMessage.text(game.translate(Prefix.GREEN, "werewolf.commands.admin.help.help"));

        for (Wrapper<ICommand, AdminCommand> adminCommand : registerManager.getAdminCommandsRegister()) {
            if (!adminCommand.getMetaDatas().descriptionKey().isEmpty()) {

                ChatMessage textComponent = ChatMessage.suggestCommand(
                        String.format("/a §b%s ",
                                game.translate(adminCommand.getMetaDatas().key())),
                        String.format("/a %s ",
                                game.translate(adminCommand.getMetaDatas().key())),
                        game.translate(adminCommand.getMetaDatas().descriptionKey()));

                textComponent1.append(textComponent);
            }

        }

        player.sendMessage(textComponent1);
    }
}
