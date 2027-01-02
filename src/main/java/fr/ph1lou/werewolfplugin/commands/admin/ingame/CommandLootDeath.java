package fr.ph1lou.werewolfplugin.commands.admin.ingame;

import fr.ph1lou.werewolfapi.annotations.AdminCommand;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.commands.IPlayerCommand;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.events.UpdateStuffEvent;
import fr.ph1lou.werewolfapi.game.IStuffManager;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.PlayerMode;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@AdminCommand(key = "werewolf.commands.admin.loot_death.command", descriptionKey = "",
        moderatorAccess = true,
        autoCompletion = false,
        argNumbers = 0)
public class CommandLootDeath implements IPlayerCommand {

    @Override
    public void execute(WereWolfAPI game, OnlinePlayer player, String[] args) {

        IStuffManager stuffManager = game.getStuffs();
        UUID uuid = player.getUniqueId();

        stuffManager.clearDeathLoot();

        List<ItemStack> items = new ArrayList<>();
        for (int i = 0; i < 36; i++) {
            items.add(player.getItem(i));
        }

        items.stream()
                .filter(Objects::nonNull)
                .forEach(stuffManager::addDeathLoot);

        player.sendMessage(game.translate(Prefix.GREEN, "werewolf.commands.admin.loot_death.perform"));
        if(game.isState(StateGame.LOBBY)){
            player.setMode(PlayerMode.ADVENTURE);
        }
        else{
            player.setMode(PlayerMode.SURVIVAL);
        }

        if (!stuffManager.isInTempStuff(uuid)) {
            return;
        }
        ItemStack[] oldItems = stuffManager.recoverTempStuff(uuid);
        for (int i = 0; i < 40; i++) {
            player.setItem(i, oldItems[i]);
        }

        GameEvents.call(new UpdateStuffEvent());
    }
}
