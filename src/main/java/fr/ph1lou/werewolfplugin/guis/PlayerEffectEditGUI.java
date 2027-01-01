package fr.ph1lou.werewolfplugin.guis;

import fr.minuskube.inv.ClickableItem;
import fr.minuskube.inv.SmartInventory;
import fr.minuskube.inv.content.InventoryContents;
import fr.minuskube.inv.content.InventoryProvider;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.effects.PlayerEffectType;
import fr.ph1lou.werewolfplugin.effects.PlayerEffects;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class PlayerEffectEditGUI implements InventoryProvider {

    private final UUID targetUUID;

    public PlayerEffectEditGUI(UUID targetUUID) {
        this.targetUUID = targetUUID;
    }

    public static SmartInventory getInventory(UUID targetUUID) {
        WereWolfAPI game = JavaPlugin.getPlugin(Main.class).getWereWolfAPI();
        IPlayerWW targetWW = game.getPlayerWW(targetUUID).orElse(null);
        String name = targetWW == null ? "" : targetWW.getName();
        return SmartInventory.builder()
                .id("playerEffectEdit")
                .manager(JavaPlugin.getPlugin(Main.class).getInvManager())
                .provider(new PlayerEffectEditGUI(targetUUID))
                .size(1, 9)
                .title(VersionUtils.getVersionUtils().limitInventoryTitle(game.translate("werewolf.menus.player_effects.player", Formatter.player(name))))
                .closeable(true)
                .build();
    }

    @Override
    public void init(Player player, InventoryContents contents) {
        WereWolfAPI game = JavaPlugin.getPlugin(Main.class).getWereWolfAPI();
        contents.set(0, 0, ClickableItem.of(new ItemBuilder(UniversalMaterial.COMPASS.getType())
                .setDisplayName(game.translate("werewolf.menus.return"))
                .build(), e -> PlayerEffectsGUI.getInventory().open(player)));
    }

    @Override
    public void update(Player player, InventoryContents contents) {
        WereWolfAPI game = JavaPlugin.getPlugin(Main.class).getWereWolfAPI();
        PlayerEffects effects = PlayerEffects.of(game);
        IPlayerWW targetWW = game.getPlayerWW(this.targetUUID).orElse(null);
        if (effects == null || targetWW == null) {
            return;
        }

        List<String> lore = Arrays.asList(game.translate("werewolf.menus.lore.left"),
                game.translate("werewolf.menus.lore.right"),
                game.translate("werewolf.menus.player_effects.role_only"));

        contents.set(0, 2, this.effectItem(game, effects, targetWW, PlayerEffectType.STRENGTH, lore));
        contents.set(0, 4, this.effectItem(game, effects, targetWW, PlayerEffectType.SPEED, lore));
        contents.set(0, 6, this.effectItem(game, effects, targetWW, PlayerEffectType.RESISTANCE, lore));
    }

    private ClickableItem effectItem(WereWolfAPI game, PlayerEffects effects, IPlayerWW targetWW,
                                     PlayerEffectType type, List<String> lore) {
        int rate = effects.getRate(targetWW.getUUID(), type);
        return ClickableItem.of(new ItemBuilder(Material.POTION)
                .setDisplayName(game.translate(type.getKey(), Formatter.number(rate)))
                .setLore(lore)
                .build(), e -> {
            int current = effects.getRate(targetWW.getUUID(), type);
            if (e.isLeftClick()) {
                effects.setRate(targetWW, type, current + type.getStep());
            } else if (e.isRightClick()) {
                effects.setRate(targetWW, type, current - type.getStep());
            }
            e.setCurrentItem(new ItemBuilder(e.getCurrentItem())
                    .setLore(lore)
                    .setDisplayName(game.translate(type.getKey(),
                            Formatter.number(effects.getRate(targetWW.getUUID(), type))))
                    .build());
        });
    }
}
