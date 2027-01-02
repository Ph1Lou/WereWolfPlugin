package fr.ph1lou.werewolfplugin.commands.roles.neutral.imitator;

import fr.ph1lou.werewolfapi.annotations.Params;
import fr.ph1lou.werewolfapi.annotations.PlayerArg;
import fr.ph1lou.werewolfapi.annotations.RoleCommand;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.commands.CommandContext;
import fr.ph1lou.werewolfapi.commands.IParameterizedCommandRole;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.roles.neutrals.Imitation;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.RegisteredListener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Optional;

/**
 * Pas de rôle exigé ici : l'Imitateur garde son pouvoir sous le rôle qu'il imite.
 */
@RoleCommand(key = "werewolf.roles.imitator.command",
        roleKeys = {},
        argNumbers = 1,
        autoCompletion = false,
        args = @Params(players = @PlayerArg(index = 0, byUuid = true)))
public class CommandImitator implements IParameterizedCommandRole {

    @Override
    public void execute(WereWolfAPI game, IPlayerWW playerWW, CommandContext ctx) {

        IPlayerWW victimWW = ctx.player(0);

        Optional<Imitation> imitation = HandlerList.getRegisteredListeners(JavaPlugin.getPlugin(Main.class))
                .stream()
                .map(RegisteredListener::getListener)
                .filter(Imitation.class::isInstance)
                .map(Imitation.class::cast)
                .filter(power -> power.isPowerOf(playerWW) && power.canImitate(victimWW))
                .findFirst();

        if (!imitation.isPresent()) {
            playerWW.sendMessageWithKey(Prefix.RED, "werewolf.roles.imitator.cannot_imitate");
            return;
        }

        imitation.get().imitate(victimWW);
    }
}
