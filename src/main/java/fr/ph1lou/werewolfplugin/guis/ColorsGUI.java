package fr.ph1lou.werewolfplugin.guis;

import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.events.UpdateNameTagEvent;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.menu.Menu;
import fr.ph1lou.werewolfapi.platform.menu.MenuContents;
import fr.ph1lou.werewolfapi.platform.menu.MenuItem;
import fr.ph1lou.werewolfapi.platform.menu.MenuProvider;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.utils.ItemBuilder;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.game.GameManager;
import org.bukkit.ChatColor;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class ColorsGUI implements MenuProvider {

    private final List<IPlayerWW> iPlayerWWS;

    private static final Set<UUID> pastilleModePlayers = new HashSet<>();

    private final static Map<UniversalMaterial, ChatColor> COLORS = new HashMap<UniversalMaterial, ChatColor>() {{
        put(UniversalMaterial.WHITE_WOOL, ChatColor.RESET);
        put(UniversalMaterial.GRAY_WOOL, ChatColor.DARK_GRAY);
        put(UniversalMaterial.ORANGE_WOOL, ChatColor.GOLD);
        put(UniversalMaterial.YELLOW_WOOL, ChatColor.YELLOW);
        put(UniversalMaterial.GREEN_WOOL, ChatColor.DARK_GREEN);
        put(UniversalMaterial.LIME_WOOL, ChatColor.GREEN);
        put(UniversalMaterial.CYAN_WOOL, ChatColor.DARK_AQUA);
        put(UniversalMaterial.BLUE_WOOL, ChatColor.DARK_BLUE);
        put(UniversalMaterial.LIGHT_BLUE_WOOL, ChatColor.AQUA);
        put(UniversalMaterial.PINK_WOOL, ChatColor.LIGHT_PURPLE);
        put(UniversalMaterial.PURPLE_WOOL, ChatColor.DARK_PURPLE);
        put(UniversalMaterial.LIGHT_GRAY_WOOL, ChatColor.GRAY);
        put(UniversalMaterial.RED_WOOL, ChatColor.DARK_RED);
        put(UniversalMaterial.BLACK_WOOL, ChatColor.BLACK);
    }};

    public ColorsGUI(List<IPlayerWW> iPlayerWWS) {
        this.iPlayerWWS = iPlayerWWS;
    }

    public static Menu getInventory(List<IPlayerWW> playerWW, OnlinePlayer player) {
        boolean mode = pastilleModePlayers.contains(player.getUniqueId());
        String titleKey = mode ? "werewolf.commands.player.color.pastille_choice" : "werewolf.commands.player.color.color_choice";
        return Menu.builder("color_choice", new ColorsGUI(playerWW))
                .rows(3)
                .title(Main.get().getWereWolfAPI()
                        .translate(titleKey))
                .build();
    }

    @Override
    public void init(OnlinePlayer player, MenuContents contents) {

        GameManager game = (GameManager) Main.get().getWereWolfAPI();

        contents.set(0, 0, MenuItem.of((new ItemBuilder(UniversalMaterial.COMPASS).setDisplayName(game.translate("werewolf.menus.return")).build()), e -> ChoiceGui.getInventory(player).open(player)));

        boolean mode = pastilleModePlayers.contains(player.getUniqueId());

        contents.set(0, 8, MenuItem.of((new ItemBuilder(UniversalMaterial.NAME_TAG.getStack())
                .setDisplayName(game.translate(mode ? "werewolf.commands.player.color.pastille_mode_on" : "werewolf.commands.player.color.pastille_mode_off"))
                .setLore(Arrays.asList(game.translate("werewolf.commands.player.color.pastille_mode_lore")))
                .build()), e -> {
            if (mode) {
                pastilleModePlayers.remove(player.getUniqueId());
            } else {
                pastilleModePlayers.add(player.getUniqueId());
            }
            ColorsGUI.getInventory(iPlayerWWS, player).open(player);
        }));

        if (mode) {
            contents.set(0, 7, MenuItem.of((new ItemBuilder(UniversalMaterial.BARRIER.getStack())
                    .setDisplayName(game.translate("werewolf.commands.player.color.pastille_remove"))
                    .build()), e -> {
                game.getPlayerWW(player.getUniqueId()).ifPresent(playerWW1 -> {
                    iPlayerWWS.forEach(iPlayerWW -> {
                        playerWW1.removePastille(iPlayerWW);
                        GameEvents.call(new UpdateNameTagEvent(player));
                    });
                });
                ChoiceGui.getInventory(player).open(player);
            }));
        }

        AtomicInteger i = new AtomicInteger();

        COLORS.forEach((universalMaterial, chatColor) -> {
            contents.set(i.get() / 9 + 1, i.get() % 9, MenuItem.of((new ItemBuilder(universalMaterial.getStack()).build()),
                    e -> {
                        game.getPlayerWW(player.getUniqueId()).ifPresent(playerWW1 -> {
                            iPlayerWWS.forEach(iPlayerWW -> {
                                if (mode) {
                                    playerWW1.setPastilleColor(iPlayerWW, chatColor);
                                } else {
                                    playerWW1.setColor(iPlayerWW, chatColor);
                                }
                                GameEvents.call(new UpdateNameTagEvent(player));
                            });
                        });
                        ChoiceGui.getInventory(player).open(player);
                    }));
            i.getAndIncrement();
        });
    }
}
