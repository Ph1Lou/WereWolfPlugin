package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.enums.UniversalEnchantment;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.platform.events.CraftPreviewEvent;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;

import java.util.EnumSet;
import java.util.Set;

/**
 * Outils enchantés dès leur fabrication par {@link HasteyBoys} et {@link HasteyBabies}.
 */
final class HasteyTools {

    private static final Set<UniversalMaterial> TOOLS = EnumSet.of(
            UniversalMaterial.DIAMOND_HOE,
            UniversalMaterial.WOODEN_AXE,
            UniversalMaterial.WOODEN_PICKAXE,
            UniversalMaterial.WOODEN_SHOVEL,
            UniversalMaterial.GOLDEN_AXE,
            UniversalMaterial.GOLDEN_PICKAXE,
            UniversalMaterial.GOLDEN_SHOVEL,
            UniversalMaterial.STONE_AXE,
            UniversalMaterial.STONE_PICKAXE,
            UniversalMaterial.STONE_SHOVEL,
            UniversalMaterial.IRON_AXE,
            UniversalMaterial.IRON_PICKAXE,
            UniversalMaterial.IRON_SHOVEL,
            UniversalMaterial.DIAMOND_AXE,
            UniversalMaterial.DIAMOND_PICKAXE,
            UniversalMaterial.DIAMOND_SHOVEL);

    private HasteyTools() {
    }

    static void enchant(CraftPreviewEvent event, int efficiency, int unbreaking) {

        UniversalMaterial tool = event.getResultType();

        if (tool == null || !TOOLS.contains(tool)) {
            return;
        }

        event.setResult(new ItemBuilder(tool)
                .addEnchant(UniversalEnchantment.EFFICIENCY, efficiency)
                .addEnchant(UniversalEnchantment.UNBREAKING, unbreaking)
                .build());
    }
}
