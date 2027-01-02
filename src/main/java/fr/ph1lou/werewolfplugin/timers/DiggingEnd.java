package fr.ph1lou.werewolfplugin.timers;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Timer;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.Sound;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.events.game.timers.DiggingEndEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.BlockGroup;
import fr.ph1lou.werewolfapi.platform.GameBlock;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.events.PlayerBreakBlockEvent;

@Timer(key = TimerBase.DIGGING,
        defaultValue = 70 * 60,
        meetUpValue = 0,
        decrement = true,
        onZero = DiggingEndEvent.class)
public class DiggingEnd extends ListenerWerewolf {

    public DiggingEnd(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler
    public void onDiggingEnd(DiggingEndEvent event) {
        GameServer.getOnlinePlayers()
                .forEach(player -> {
                    player.sendMessage(this.getGame().translate(Prefix.ORANGE, "werewolf.announcement.mining"));
                    Sound.ANVIL_BREAK.play(player);
                });
    }

    @GameEventHandler(priority = HandlerPriority.LOWEST)
    private void onBlockBreak(PlayerBreakBlockEvent event) {

        if (this.getGame().getConfig().getTimerValue(TimerBase.DIGGING) >= 0) {
            return;
        }

        GameBlock block = event.getBlock();

        if (block.isIn(BlockGroup.DIAMOND_ORE) ||
            block.isIn(BlockGroup.GOLD_ORE) ||
            block.isIn(BlockGroup.IRON_ORE) ||
            block.isIn(BlockGroup.REDSTONE_ORE) ||
            block.isIn(BlockGroup.EMERALD_ORE) ||
            block.isIn(BlockGroup.LAPIS_ORE) ||
            block.isIn(BlockGroup.COAL_ORE)) {

            block.getWorld().dropExperience(block.getCenter(), event.getExperience());
            block.setType(UniversalMaterial.AIR);
        }
    }
}
