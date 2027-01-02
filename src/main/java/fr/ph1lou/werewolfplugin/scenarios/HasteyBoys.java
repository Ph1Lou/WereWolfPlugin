package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.enums.UniversalEnchantment;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import org.bukkit.Material;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;

@Scenario(key = ScenarioBase.HASTEY_BOYS, defaultValue = true,
        incompatibleScenarios = ScenarioBase.HASTEY_BABIES)
public class HasteyBoys extends ListenerWerewolf {

    public HasteyBoys(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler
    public void onCraft(PrepareItemCraftEvent event) {

        if (event.getInventory().getResult() == null) return;

        Material itemType = event.getInventory().getResult().getType();

        if (itemType != Material.DIAMOND_HOE &&
                itemType != UniversalMaterial.WOODEN_AXE.getType() &&
                itemType != UniversalMaterial.WOODEN_PICKAXE.getType() &&
                itemType != UniversalMaterial.WOODEN_SHOVEL.getType() &&
                itemType != UniversalMaterial.GOLDEN_AXE.getType() &&
                itemType != UniversalMaterial.GOLDEN_PICKAXE.getType() &&
                itemType != UniversalMaterial.GOLDEN_SHOVEL.getType() &&
                itemType != Material.STONE_AXE &&
                itemType != Material.STONE_PICKAXE &&
                itemType != UniversalMaterial.STONE_SHOVEL.getType() &&
                itemType != Material.IRON_AXE &&
                itemType != Material.IRON_PICKAXE &&
                itemType != UniversalMaterial.IRON_SHOVEL.getType() &&
                itemType != Material.DIAMOND_AXE &&
                itemType != Material.DIAMOND_PICKAXE &&
                itemType != UniversalMaterial.DIAMOND_SHOVEL.getType()) {
            return;
        }
        ItemStack item = new ItemStack(itemType);
        item.addUnsafeEnchantment(UniversalEnchantment.EFFICIENCY.getEnchantment(), 3);
        item.addUnsafeEnchantment(UniversalEnchantment.UNBREAKING.getEnchantment(), 2);
        event.getInventory().setResult(item);
    }
}
