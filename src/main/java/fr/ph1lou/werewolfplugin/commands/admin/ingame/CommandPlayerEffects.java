package fr.ph1lou.werewolfplugin.commands.admin.ingame;

import fr.ph1lou.werewolfapi.annotations.AdminCommand;
import fr.ph1lou.werewolfapi.annotations.ChoiceArg;
import fr.ph1lou.werewolfapi.annotations.IntArg;
import fr.ph1lou.werewolfapi.annotations.Params;
import fr.ph1lou.werewolfapi.annotations.PlayerArg;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.commands.CommandContext;
import fr.ph1lou.werewolfapi.commands.IParameterizedCommand;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfplugin.effects.PlayerEffectType;
import fr.ph1lou.werewolfplugin.effects.PlayerEffects;
import fr.ph1lou.werewolfplugin.guis.EffectSettingsGUI;
import fr.ph1lou.werewolfplugin.guis.PlayerEffectEditGUI;
import org.bukkit.entity.Player;

@AdminCommand(key = "werewolf.commands.admin.effects.command",
        descriptionKey = "werewolf.commands.admin.effects.description",
        moderatorAccess = true,
        argNumbers = { 0, 1, 3 },
        args = @Params(
                players = @PlayerArg(index = 0, required = false),
                choices = @ChoiceArg(index = 1, required = false, choices = {
                        "force", "strength", "resistance", "vitesse", "speed"
                }),
                integers = @IntArg(index = 2, required = false, min = 0, max = PlayerEffects.MAX_PERCENT)))
public class CommandPlayerEffects implements IParameterizedCommand {

    @Override
    public void execute(WereWolfAPI game, Player player, CommandContext ctx) {
        PlayerEffects effects = PlayerEffects.of(game);
        if (effects == null) {
            return;
        }

        if (!ctx.has(0)) {
            EffectSettingsGUI.INVENTORY.open(player);
            return;
        }

        IPlayerWW targetWW = ctx.player(0);
        if (!ctx.has(1) && !ctx.has(2)) {
            PlayerEffectEditGUI.getInventory(targetWW.getUUID()).open(player);
            return;
        }

        if (!ctx.has(1) || !ctx.has(2)) {
            player.sendMessage(game.translate(Prefix.RED, "werewolf.check.parameters", Formatter.number(3)));
            return;
        }

        PlayerEffectType type = PlayerEffectType.fromCommand(ctx.string(1));
        if (type == null) {
            player.sendMessage(game.translate(Prefix.RED, "werewolf.check.parameters", Formatter.number(2)));
            return;
        }

        effects.setPercent(targetWW, type, ctx.intValue(2));
        player.sendMessage(game.translate(Prefix.GREEN, "werewolf.commands.admin.effects.set",
                Formatter.player(targetWW.getName()),
                Formatter.format("&effect&", game.translate(type.getKey(),
                        Formatter.number(effects.getPercent(targetWW.getUUID(), type))))));
    }
}
