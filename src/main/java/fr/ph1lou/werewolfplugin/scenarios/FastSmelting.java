package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Furnace;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.FurnaceBurnEvent;

import java.util.HashMap;
import java.util.Map;

@Scenario(key = ScenarioBase.FAST_SMELTING, defaultValue = true)
public class FastSmelting extends ListenerWerewolf {

    private static final int COOK_TIME = 200;
    /** La tâche de chaque four allumé. */
    private final Map<Location, Integer> activeFurnaces = new HashMap<>();

    public FastSmelting(WereWolfAPI main) {
        super(main);
    }


    @GameEventHandler
    public void onFurnacePlace(BlockPlaceEvent event) {

        if(event.getBlockPlaced().getType() == UniversalMaterial.FURNACE.getType()){
            try {
                event.getBlockPlaced().setType(Material.valueOf("BLAST_FURNACE"));
            }
            catch (Exception ignored){
            }
        }
    }

    @GameEventHandler
    public void onBurn(FurnaceBurnEvent event) {

        Block block = event.getBlock();

        if (block.getType().name().contains("BLAST_FURNACE")) {
            return;
        }

        // Une seule tâche par four, sinon l'accélération se cumule à chaque nouveau combustible.
        if (this.activeFurnaces.containsKey(block.getLocation())) {
            return;
        }

        // Liée à la partie : sinon un four encore allumé à la fin garde en mémoire la partie et son monde supprimé.
        this.activeFurnaces.put(block.getLocation(),
                BukkitUtils.scheduleSyncRepeatingTask(this.getGame(), () -> this.speedUp(block), 1L, 1L));
    }

    private void speedUp(Block block) {

        // Lire l'état du four chargerait son chunk à chaque tick ; déchargé, il ne cuit pas.
        if (!block.getWorld().isChunkLoaded(block.getX() >> 4, block.getZ() >> 4)) {
            return;
        }
        // L'état est une copie figée depuis la 1.12 : le relire à chaque tick, sinon update()
        // remet en place l'ancien contenu du four.
        BlockState state = block.getState();
        if (!(state instanceof Furnace)) {
            this.stop(block);
            return;
        }
        Furnace furnace = (Furnace) state;
        if (furnace.getCookTime() > 0) {
            // Rester sous la fin de cuisson : c'est le serveur qui termine et produit l'item.
            furnace.setCookTime((short) Math.min(COOK_TIME - 1, furnace.getCookTime() + 8));
            furnace.update();
        } else if (furnace.getBurnTime() <= 0) {
            this.stop(block);
        }
    }

    private void stop(Block block) {
        Bukkit.getScheduler().cancelTask(this.activeFurnaces.remove(block.getLocation()));
    }
}
