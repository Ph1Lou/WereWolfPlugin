package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.IConfiguration;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.BlockGroup;
import fr.ph1lou.werewolfapi.platform.GameBlock;
import fr.ph1lou.werewolfapi.platform.events.EntityDropsEvent;
import fr.ph1lou.werewolfapi.platform.events.PlayerBreakBlockEvent;
import org.bukkit.inventory.ItemStack;


@Scenario(key = ScenarioBase.CUT_CLEAN, defaultValue = true, meetUpValue = true)
public class CutClean extends ListenerWerewolf {

    public CutClean(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler
    private void onBlockBreak(PlayerBreakBlockEvent event) {

        GameBlock block = event.getBlock();

        if (!event.getPlayer().canHarvest(block)) {
            return;
        }

        if (block.isIn(BlockGroup.COAL_ORE)) {
            this.replaceOre(block, event.getExperience(), UniversalMaterial.TORCH.getStack(4));
        } else if (block.isIn(BlockGroup.IRON_ORE)) {
            this.replaceOre(block, this.getSmeltingExperience(), UniversalMaterial.IRON_INGOT.getStack());
        } else if (block.isIn(BlockGroup.GOLD_ORE)) {
            this.replaceOre(block, this.getSmeltingExperience(), UniversalMaterial.GOLD_INGOT.getStack());
        }
    }

    private int getSmeltingExperience() {
        IConfiguration config = this.getGame().getConfig();
        return config.isScenarioActive(ScenarioBase.XP_BOOST) ? (int) (config.getValue(IntValueBase.XP_BOOST) / 100f) : 1;
    }

    private void replaceOre(GameBlock block, int experience, ItemStack drop) {
        block.getWorld().dropExperience(block.getCenter(), experience);
        block.setType(UniversalMaterial.AIR);
        block.getWorld().dropItem(block.getCenter(), drop);
    }

    @GameEventHandler
    public void onEntityDeath(EntityDropsEvent event) {
        event.replaceDrops(UniversalMaterial.RAW_BEEF, UniversalMaterial.COOKED_BEEF);
        event.replaceDrops(UniversalMaterial.RAW_PORK, UniversalMaterial.COOKED_PORKCHOP);
        event.replaceDrops(UniversalMaterial.RAW_CHICKEN, UniversalMaterial.COOKED_CHICKEN);
        event.replaceDrops(UniversalMaterial.RAW_MUTTON, UniversalMaterial.COOKED_MUTTON);
        event.replaceDrops(UniversalMaterial.RAW_RABBIT, UniversalMaterial.COOKED_RABBIT);
    }
}


