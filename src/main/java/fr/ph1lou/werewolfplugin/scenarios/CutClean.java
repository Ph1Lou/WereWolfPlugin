package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

@Scenario(key = ScenarioBase.CUT_CLEAN, defaultValue = true, meetUpValue = true)
public class CutClean extends ListenerWerewolf {

    public CutClean(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler
    private void onBlockBreak(BlockBreakEvent event) {

        WereWolfAPI game = this.getGame();
        Block block = event.getBlock();
        Location loc = new Location(block.getWorld(), block.getLocation().getBlockX() + 0.5, block.getLocation().getBlockY() + 0.5, block.getLocation().getBlockZ() + 0.5);


        Material currentItemType = VersionUtils.getVersionUtils().getItemInHand(event.getPlayer()).getType();

        Material blockType = block.getType();

        if (!UniversalMaterial.isCorrectTool(blockType, currentItemType)) {
            return;
        }

        if(UniversalMaterial.isCoalOre(blockType)){
            block.getWorld().spawn(loc, ExperienceOrb.class).setExperience(event.getExpToDrop());
            block.setType(Material.AIR);
            block.getWorld().dropItem(loc, new ItemStack(Material.TORCH, 4));
        }
        else if(UniversalMaterial.isIronOre(blockType)){
            block.getWorld().spawn(loc, ExperienceOrb.class).setExperience(game.getConfig().isScenarioActive(ScenarioBase.XP_BOOST) ? (int) (game.getConfig().getValue(IntValueBase.XP_BOOST) / 100f) : 1);
            block.setType(Material.AIR);
            block.getWorld().dropItem(loc, new ItemStack(Material.IRON_INGOT, 1));
        }
        else if (UniversalMaterial.isGoldOre(blockType)){
            block.getWorld().spawn(loc, ExperienceOrb.class).setExperience(game.getConfig().isScenarioActive(ScenarioBase.XP_BOOST) ? (int) (game.getConfig().getValue(IntValueBase.XP_BOOST) / 100f) : 1);
            block.setType(Material.AIR);
            block.getWorld().dropItem(loc, new ItemStack(Material.GOLD_INGOT, 1));
        }
    }

    @GameEventHandler
    public void onEntityDeath(EntityDeathEvent event) {

        List<ItemStack> loots = event.getDrops();

        for (int i = loots.size() - 1; i >= 0; --i) {
            ItemStack is = loots.get(i);
            if (is == null) {
                continue;
            }
            UniversalMaterial material = UniversalMaterial.ofType(is.getType());
            if (material == null) continue;

            switch (material) {
                case RAW_BEEF:
                    loots.remove(i);
                    loots.add(UniversalMaterial.COOKED_BEEF.getStack(is.getAmount()));
                    break;

                case RAW_PORK:
                    loots.remove(i);
                    loots.add(UniversalMaterial.COOKED_PORKCHOP.getStack(is.getAmount()));
                    break;

                case RAW_CHICKEN:
                    loots.remove(i);
                    loots.add(UniversalMaterial.COOKED_CHICKEN.getStack(is.getAmount()));
                    break;

                case RAW_MUTTON:
                    loots.remove(i);
                    loots.add(UniversalMaterial.COOKED_MUTTON.getStack(is.getAmount()));
                    break;

                case RAW_RABBIT:
                    loots.remove(i);
                    loots.add(UniversalMaterial.COOKED_RABBIT.getStack(is.getAmount()));
                    break;
                default:

            }
        }
    }
}


