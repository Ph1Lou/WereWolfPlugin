package fr.ph1lou.werewolfplugin.commands.utilities;

import fr.ph1lou.werewolfapi.annotations.PlayerCommand;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.commands.ICommand;
import fr.ph1lou.werewolfapi.commands.IPlayerCommand;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.ChatMessage;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.registers.IRegisterManager;
import fr.ph1lou.werewolfapi.utils.Wrapper;
import fr.ph1lou.werewolfplugin.Register;

@PlayerCommand(key = "werewolf.commands.player.help.command",
        descriptionKey = "")
public class CommandHelp implements IPlayerCommand {

    @Override
    public void execute(WereWolfAPI game, OnlinePlayer player, String[] args) {

        IRegisterManager registerManager = Register.get();

        ChatMessage textComponent1 = ChatMessage.text(game.translate(Prefix.GREEN, "werewolf.commands.admin.help.help"));

        for (Wrapper<ICommand, PlayerCommand> command : registerManager.getPlayerCommandsRegister()) {
            if (!command.getMetaDatas().descriptionKey().isEmpty()) {

                ChatMessage textComponent = ChatMessage.suggestCommand(
                        String.format("/ww §b%s ",
                                game.translate(command.getMetaDatas().key())),
                        String.format("/ww %s ",
                                game.translate(command.getMetaDatas().key())),
                        game.translate(command.getMetaDatas().descriptionKey())
                );
                textComponent1.append(textComponent);
            }

        }

        player.sendMessage(textComponent1);
    }
}
