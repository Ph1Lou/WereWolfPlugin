package fr.ph1lou.werewolfplugin.guis;

import fr.minuskube.inv.ClickableItem;
import fr.minuskube.inv.SmartInventory;
import fr.minuskube.inv.content.InventoryContents;
import fr.minuskube.inv.content.InventoryProvider;
import fr.minuskube.inv.content.Pagination;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.effects.PlayerEffectType;
import fr.ph1lou.werewolfplugin.effects.PlayerEffects;
import fr.ph1lou.werewolfplugin.utils.InventoryUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PlayerEffectsGUI implements InventoryProvider {

    public static SmartInventory getInventory() {
        return SmartInventory.builder()
                .id("playerEffects")
                .manager(JavaPlugin.getPlugin(Main.class).getInvManager())
                .provider(new PlayerEffectsGUI())
                .size(5, 9)
                .title(JavaPlugin.getPlugin(Main.class).getWereWolfAPI().translate("werewolf.menus.player_effects.name"))
                .closeable(true)
                .build();
    }

    @Override
    public void init(Player player, InventoryContents contents) {
        WereWolfAPI game = JavaPlugin.getPlugin(Main.class).getWereWolfAPI();
        contents.set(0, 0, ClickableItem.of(new ItemBuilder(UniversalMaterial.COMPASS.getType())
                .setDisplayName(game.translate("werewolf.menus.return"))
                .build(), e -> EffectSettingsGUI.getInventory().open(player)));
    }

    @Override
    public void update(Player player, InventoryContents contents) {
        WereWolfAPI game = JavaPlugin.getPlugin(Main.class).getWereWolfAPI();
        PlayerEffects effects = PlayerEffects.of(game);
        Pagination pagination = contents.pagination();
        List<ClickableItem> items = new ArrayList<>();

        if (effects == null) {
            return;
        }

        for (IPlayerWW targetWW : game.getPlayersWW()) {
            items.add(ClickableItem.of(new ItemBuilder(UniversalMaterial.PLAYER_HEAD.getStack())
                    .setHead(targetWW.getName(), Bukkit.getOfflinePlayer(targetWW.getReviewUUID()))
                    .setDisplayName(game.translate("werewolf.menus.player_effects.player",
                            Formatter.player(targetWW.getName())))
                    .setLore(Arrays.asList(
                            game.translate(PlayerEffectType.STRENGTH.getKey(),
                                    Formatter.number(effects.getRate(targetWW.getUUID(), PlayerEffectType.STRENGTH))),
                            game.translate(PlayerEffectType.SPEED.getKey(),
                                    Formatter.number(effects.getRate(targetWW.getUUID(), PlayerEffectType.SPEED))),
                            game.translate(PlayerEffectType.RESISTANCE.getKey(),
                                    Formatter.number(effects.getRate(targetWW.getUUID(), PlayerEffectType.RESISTANCE)))))
                    .build(), e -> PlayerEffectEditGUI.getInventory(targetWW.getUUID()).open(player)));
        }

        InventoryUtils.fillInventory(game, items, pagination, contents, PlayerEffectsGUI::getInventory, 36);
    }
}
