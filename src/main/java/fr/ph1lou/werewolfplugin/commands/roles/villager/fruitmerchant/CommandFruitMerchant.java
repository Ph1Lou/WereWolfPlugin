package fr.ph1lou.werewolfplugin.commands.roles.villager.fruitmerchant;

import fr.ph1lou.werewolfapi.annotations.RoleCommand;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.commands.CommandContext;
import fr.ph1lou.werewolfapi.commands.IParameterizedCommandRole;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.events.roles.fruitmerchant.FruitMerchantCommandEvent;
import fr.ph1lou.werewolfapi.events.roles.fruitmerchant.FruitMerchantRecoverInformationEvent;
import fr.ph1lou.werewolfapi.events.roles.fruitmerchant.GoldenCount;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfapi.utils.Utils;
import fr.ph1lou.werewolfplugin.roles.villagers.FruitMerchant;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@RoleCommand(key = "werewolf.roles.fruit_merchant.command",
        roleKeys = RoleBase.FRUIT_MERCHANT,
        requiredPower = true,
        argNumbers = 0)
public class CommandFruitMerchant implements IParameterizedCommandRole {

    @Override
    public void execute(WereWolfAPI game, IPlayerWW playerWW, CommandContext commandContext) {

        FruitMerchant fruitMerchant = (FruitMerchant) playerWW.getRole();

        Set<IPlayerWW> players = GameServer.getOnlinePlayers()
                .stream()
                .map(OnlinePlayer::getUniqueId)
                .filter(uuid1 -> !uuid1.equals(playerWW.getUUID()))
                .map(game::getPlayerWW)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .filter(playerWW1 -> playerWW1.isState(StatePlayer.ALIVE))
                .filter(iPlayerWW -> iPlayerWW.distance(playerWW) < game.getConfig().getValue(IntValueBase.FRUIT_MERCHANT_DISTANCE))
                .collect(Collectors.toSet());

        fruitMerchant.setPower(false);

        FruitMerchantCommandEvent fruitMerchantCommandEvent = new FruitMerchantCommandEvent(playerWW, players);

        GameEvents.call(fruitMerchantCommandEvent);

        if (fruitMerchantCommandEvent.isCancelled()) {
            playerWW.sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
            return;
        }

        fruitMerchant.clearAffectedPlayer();

        fruitMerchantCommandEvent.getPlayerWWS().forEach(fruitMerchant::addAffectedPlayer);

        playerWW.sendMessageWithKey(Prefix.GREEN, "werewolf.roles.fruit_merchant.perform",
                Formatter.format("&players&",
                        fruitMerchantCommandEvent.getPlayerWWS()
                                .stream()
                                .map(IPlayerWW::getName)
                                .collect(Collectors.joining(", "))),
                Formatter.timer(Utils.conversion(game.getConfig()
                        .getTimerValue(TimerBase.FRUIT_MERCHANT_COOL_DOWN) / 2)));

        BukkitUtils.scheduleSyncDelayedTask(game, () -> {
            if (playerWW.isState(StatePlayer.ALIVE)) {
                Map<IPlayerWW, GoldenCount> goldenCountMap = new HashMap<>();
                fruitMerchant.getAffectedPlayers()
                        .forEach(playerWW1 -> goldenCountMap.put(playerWW1, new GoldenCount(fruitMerchant.getGoldenAppleNumber(playerWW1),
                                Utils.countGoldenApple(playerWW1))));

                fruitMerchant.clearAffectedPlayer();
                FruitMerchantRecoverInformationEvent fruitMerchantRecoverInformationEvent = new FruitMerchantRecoverInformationEvent(playerWW, goldenCountMap);

                GameEvents.call(fruitMerchantRecoverInformationEvent);

                if (fruitMerchantRecoverInformationEvent.isCancelled()) {
                    playerWW.sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
                    return;
                }

                playerWW.sendMessageWithKey(Prefix.LIGHT_BLUE, "werewolf.roles.fruit_merchant.announce_info");
                fruitMerchantRecoverInformationEvent.getPlayerWWS().forEach(playerWW1 -> playerWW.sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.fruit_merchant.info",
                        Formatter.player(playerWW1.getName()),
                        Formatter.number(fruitMerchantRecoverInformationEvent.getGoldenAppleCount(playerWW1).getOldCount()),
                        Formatter.format("&number2&", fruitMerchantRecoverInformationEvent.getGoldenAppleCount(playerWW1).getNewCount())));

                BukkitUtils.scheduleSyncDelayedTask(game, () -> {
                    fruitMerchant.setPower(true);
                    playerWW.sendMessageWithKey(Prefix.GREEN, "werewolf.roles.fruit_merchant.recover");
                }, game.getConfig().getTimerValue(TimerBase.FRUIT_MERCHANT_COOL_DOWN) / 2 * 20L);
            }
        }, game.getConfig().getTimerValue(TimerBase.FRUIT_MERCHANT_COOL_DOWN) / 2 * 20L);
    }
}
