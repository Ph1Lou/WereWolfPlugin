package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.IntValue;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.BlockGroup;
import fr.ph1lou.werewolfapi.platform.GameBlock;
import fr.ph1lou.werewolfapi.platform.events.PlayerBreakBlockEvent;

import java.util.HashMap;
import java.util.Map;

@Scenario(key = ScenarioBase.DIAMOND_LIMIT, defaultValue = true,
        configValues = @IntValue(key = IntValueBase.DIAMOND_LIMIT, defaultValue = 17,
                meetUpValue = 0,
                step = 1,
                item = UniversalMaterial.DIAMOND))
public class DiamondLimit extends ListenerWerewolf {
    
    final Map<String, Integer> diamondPerPlayer = new HashMap<>();

    public DiamondLimit(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler(ignoreCancelled = true)
    private void onBlockBreak(PlayerBreakBlockEvent event) {

        WereWolfAPI game = this.getGame();

        if (game.isState(StateGame.LOBBY)) return;

        String playerName = event.getPlayer().getName();
        GameBlock block = event.getBlock();

        if (!block.isIn(BlockGroup.DIAMOND_ORE)) return;

        if (!event.getPlayer().isHolding(UniversalMaterial.DIAMOND_PICKAXE,
                UniversalMaterial.IRON_PICKAXE,
                UniversalMaterial.NETHERITE_PICKAXE)) {
            return;
        }

        if (diamondPerPlayer.getOrDefault(playerName, 0) >=
            game.getConfig().getValue(IntValueBase.DIAMOND_LIMIT)) {
            block.getWorld().dropItem(block.getCenter(), UniversalMaterial.GOLD_INGOT.getStack());
            block.getWorld().dropExperience(block.getCenter(), event.getExperience());
            block.setType(UniversalMaterial.AIR);
        }

        diamondPerPlayer.put(playerName, diamondPerPlayer.getOrDefault(playerName, 0) + 1);
    }
}
