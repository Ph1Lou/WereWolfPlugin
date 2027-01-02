package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfplugin.Main;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Furnace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.FurnaceBurnEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashSet;
import java.util.Set;

@Scenario(key = ScenarioBase.FAST_SMELTING, defaultValue = true)
public class FastSmelting extends ListenerWerewolf {

    private static final int COOK_TIME = 200;
    private final Set<Location> activeFurnaces = new HashSet<>();

    public FastSmelting(WereWolfAPI main) {
        super(main);
    }


    @EventHandler
    public void onFurnacePlace(BlockPlaceEvent event) {

        if(event.getBlockPlaced().getType() == UniversalMaterial.FURNACE.getType()){
            try {
                event.getBlockPlaced().setType(Material.valueOf("BLAST_FURNACE"));
            }
            catch (Exception ignored){
            }
        }
    }

    @EventHandler
    public void onBurn(FurnaceBurnEvent event) {

        Block block = event.getBlock();

        if (block.getType().name().contains("BLAST_FURNACE")) {
            return;
        }

        // Une seule tâche par four, sinon l'accélération se cumule à chaque nouveau combustible.
        if (!this.activeFurnaces.add(block.getLocation())) {
            return;
        }

        // Liée à la partie : sinon un four encore allumé à la fin garde en mémoire la partie et son monde supprimé.
        this.getGame().addScheduleId(new BukkitRunnable() {
            public void run() {
                // Lire l'état du four chargerait son chunk à chaque tick ; déchargé, il ne cuit pas.
                if (!block.getWorld().isChunkLoaded(block.getX() >> 4, block.getZ() >> 4)) {
                    return;
                }
                // L'état est une copie figée depuis la 1.12 : le relire à chaque tick, sinon update()
                // remet en place l'ancien contenu du four.
                BlockState state = block.getState();
                if (!(state instanceof Furnace)) {
                    this.stop();
                    return;
                }
                Furnace furnace = (Furnace) state;
                if (furnace.getCookTime() > 0) {
                    // Rester sous la fin de cuisson : c'est le serveur qui termine et produit l'item.
                    furnace.setCookTime((short) Math.min(COOK_TIME - 1, furnace.getCookTime() + 8));
                    furnace.update();
                } else if (furnace.getBurnTime() <= 0) {
                    this.stop();
                }
            }

            private void stop() {
                activeFurnaces.remove(block.getLocation());
                this.cancel();
            }
        }.runTaskTimer(JavaPlugin.getPlugin(Main.class), 1L, 1L).getTaskId());
    }
}
