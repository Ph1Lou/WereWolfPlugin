package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.GameBlock;
import fr.ph1lou.werewolfapi.platform.events.PlayerBreakBlockEvent;


@Scenario(key = ScenarioBase.NO_EXTRA_STONES, defaultValue = true, meetUpValue = true)
public class NoExtraStones extends ListenerWerewolf {

    public NoExtraStones(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler(priority = HandlerPriority.LOWEST)
    private void onBlockBreak(PlayerBreakBlockEvent event) {

        if (!event.getPlayer().isHolding(UniversalMaterial.DIAMOND_PICKAXE,
                UniversalMaterial.IRON_PICKAXE,
                UniversalMaterial.STONE_PICKAXE,
                UniversalMaterial.GOLDEN_PICKAXE,
                UniversalMaterial.WOODEN_PICKAXE)) {
            return;
        }

        GameBlock block = event.getBlock();

        boolean extraStone = block.getDrops().stream()
                .anyMatch(drop -> UniversalMaterial.ANDESITE.getStack().isSimilar(drop)
                                  || UniversalMaterial.DIORITE.getStack().isSimilar(drop)
                                  || UniversalMaterial.GRANITE.getStack().isSimilar(drop));

        if (extraStone) {
            block.setType(UniversalMaterial.AIR);
            block.getWorld().dropItem(block.getCenter(), UniversalMaterial.COBBLESTONE.getStack());
        }
    }

}
