package fr.ph1lou.werewolfplugin.guis;

import fr.minuskube.inv.ClickableItem;
import fr.minuskube.inv.SmartInventory;
import fr.minuskube.inv.content.InventoryContents;
import fr.minuskube.inv.content.InventoryProvider;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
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
import java.util.List;

public class PlayerEffectsGUI implements InventoryProvider {

    public static final SmartInventory INVENTORY = SmartInventory.builder()
            .id("playerEffects")
            .manager(JavaPlugin.getPlugin(Main.class).getInvManager())
            .provider(new PlayerEffectsGUI())
            .size(5, 9)
            .title(JavaPlugin.getPlugin(Main.class).getWereWolfAPI().translate("werewolf.menus.player_effects.name"))
            .closeable(true)
            .build();

    @Override
    public void init(Player player, InventoryContents contents) {
        WereWolfAPI game = JavaPlugin.getPlugin(Main.class).getWereWolfAPI();
        contents.set(0, 0, ClickableItem.of(new ItemBuilder(UniversalMaterial.COMPASS.getType())
                .setDisplayName(game.translate("werewolf.menus.return"))
                .build(), e -> EffectSettingsGUI.INVENTORY.open(player)));

        if (!canSee(game, player)) {
            return;
        }

        List<ClickableItem> items = new ArrayList<>();
        for (IPlayerWW targetWW : game.getAlivePlayersWW()) {
            List<String> lore = new ArrayList<>();
            for (PlayerEffectType type : PlayerEffectType.values()) {
                int rate = PlayerEffects.activeRate(game, targetWW, type);
                if (rate > 0) {
                    lore.add(game.translate(type.getKey(), Formatter.number(rate)));
                }
            }
            items.add(ClickableItem.empty(new ItemBuilder(UniversalMaterial.PLAYER_HEAD.getStack())
                    .setHead(targetWW.getName(), Bukkit.getOfflinePlayer(targetWW.getReviewUUID()))
                    .setDisplayName(game.translate("werewolf.menus.player_effects.player",
                            Formatter.player(targetWW.getName())))
                    .setLore(lore)
                    .build()));
        }

        InventoryUtils.fillInventory(game, items, contents.pagination(), contents, () -> INVENTORY, 36);
    }

    @Override
    public void update(Player player, InventoryContents contents) {
    }

    /**
     * Les effets trahissent les rôles : ceux qui jouent encore n'y ont pas accès.
     */
    public static boolean canSee(WereWolfAPI game, Player player) {
        return game.getPlayerWW(player.getUniqueId())
                .map(playerWW -> !playerWW.isState(StatePlayer.ALIVE))
                .orElse(true);
    }
}
