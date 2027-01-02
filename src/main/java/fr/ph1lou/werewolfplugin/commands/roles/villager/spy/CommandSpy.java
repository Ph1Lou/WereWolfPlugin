package fr.ph1lou.werewolfplugin.commands.roles.villager.spy;

import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;
import fr.ph1lou.werewolfapi.annotations.Params;
import fr.ph1lou.werewolfapi.annotations.PlayerArg;
import fr.ph1lou.werewolfapi.annotations.RoleCommand;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.commands.CommandContext;
import fr.ph1lou.werewolfapi.commands.IParameterizedCommandRole;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.events.roles.spy.SpyChoseEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfplugin.roles.villagers.Spy;

@RoleCommand(key = "werewolf.roles.spy.command",
        roleKeys = RoleBase.SPY,
        argNumbers = { 1, 2 },
        requiredPower = true,
        args = @Params(players = {
                @PlayerArg(index = 0, states = { StatePlayer.ALIVE }),
                @PlayerArg(index = 1, states = { StatePlayer.ALIVE }, required = false)
        }))
public class CommandSpy implements IParameterizedCommandRole {

    @Override
    public void execute(WereWolfAPI game, IPlayerWW playerWW, CommandContext ctx) {

        Spy spy = (Spy) playerWW.getRole();

        Set<IPlayerWW> targets = new LinkedHashSet<>();
        targets.add(ctx.player(0));

        if (ctx.has(1) && !targets.add(ctx.player(1))) {
            playerWW.sendMessageWithKey(Prefix.RED, "werewolf.check.two_distinct_player");
            return;
        }

        if (targets.stream().anyMatch(spy::isLastSpied)) {
            playerWW.sendMessageWithKey(Prefix.RED, "werewolf.roles.spy.not_consecutive");
            return;
        }

        spy.setPower(false);

        for (IPlayerWW target : new ArrayList<>(targets)) {

            SpyChoseEvent spyChoseEvent = new SpyChoseEvent(playerWW, target);
            GameEvents.call(spyChoseEvent);

            if (spyChoseEvent.isCancelled()) {
                playerWW.sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
                targets.remove(target);
            }
        }

        if (targets.isEmpty()) {
            return;
        }

        spy.startSpying(targets);

        playerWW.sendMessageWithKey(Prefix.ORANGE, "werewolf.roles.spy.perform",
                Formatter.player(targets.stream().map(IPlayerWW::getName).collect(Collectors.joining(", "))));
    }
}
