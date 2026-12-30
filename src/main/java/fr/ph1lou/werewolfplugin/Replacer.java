package fr.ph1lou.werewolfplugin;

import com.pieterdebot.biomemapping.Biome;
import com.pieterdebot.biomemapping.BiomeMappingAPI;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfplugin.worldloader.TerrainDatapack;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;

public class Replacer {
    private static final String OUTDATED_MAP = "outdated_map";

    private static boolean mapOutdated = false;

    /**
     * À appeler une fois le monde principal chargé (1.18 et plus).
     */
    public static void installTerrain(Main main) {
        int version = BukkitUtils.loadServerVersion();
        if (version < TerrainDatapack.FIRST_VERSION) {
            return;
        }
        // Un datapack refusé empêche le serveur de démarrer : pas d'installation d'office sur une version non essayée.
        if (version > TerrainDatapack.LAST_TESTED_VERSION && !main.getConfig().getBoolean("force_terrain")) {
            Bukkit.getLogger().info("[WereWolfPlugin] Biome replacement is untested on this version, see force_terrain in config.yml");
            return;
        }
        if (new TerrainDatapack().install(Bukkit.getWorlds().get(0))) {
            Bukkit.getLogger().warning("[WereWolfPlugin] Oceans and mountains will be replaced by forests after a server restart");
            try {
                FileUtils.touch(new File(main.getDataFolder(), OUTDATED_MAP));
            } catch (IOException e) {
                Bukkit.getLogger().log(Level.WARNING, "[WereWolfPlugin] The current map will keep its old terrain", e);
            }
            return;
        }
        // Le serveur a redémarré avec le nouveau relief : la carte existante, faite avec l'ancien, est à recréer.
        File marker = new File(main.getDataFolder(), OUTDATED_MAP);
        mapOutdated = marker.exists();
        FileUtils.deleteQuietly(marker);
    }

    public static boolean isMapOutdated() {
        return mapOutdated;
    }

    public static void replaceBiomes() {
        if (BukkitUtils.loadServerVersion() >= TerrainDatapack.FIRST_VERSION) {
            return;
        }
        BiomeMappingAPI biome;
        try {
            biome = new BiomeMappingAPI();
        } catch (RuntimeException | LinkageError e) {
            Bukkit.getLogger().info("[WereWolfPlugin] Biome replacement is not available on this server version");
            return;
        }
        replaceBiome(biome, Biome.BEACH, Biome.FOREST);
        replaceBiome(biome, Biome.WOODED_HILLS, Biome.PLAINS);
        replaceBiome(biome, Biome.BAMBOO_JUNGLE, Biome.FOREST);
        replaceBiome(biome, Biome.BAMBOO_JUNGLE_HILLS, Biome.FOREST);
        replaceBiome(biome, Biome.JUNGLE, Biome.FOREST);
        replaceBiome(biome, Biome.JUNGLE_HILLS, Biome.FOREST);
        replaceBiome(biome, Biome.JUNGLE_EDGE, Biome.FOREST);
        replaceBiome(biome, Biome.MODIFIED_JUNGLE, Biome.FOREST);
        replaceBiome(biome, Biome.MODIFIED_JUNGLE_EDGE, Biome.FOREST);
        replaceBiome(biome, Biome.TAIGA_MOUNTAINS, Biome.FOREST);
        replaceBiome(biome, Biome.MOUNTAINS, Biome.FOREST);
        replaceBiome(biome, Biome.TAIGA_HILLS, Biome.FOREST);
        replaceBiome(biome, Biome.ERODED_BADLANDS, Biome.FOREST);
        replaceBiome(biome, Biome.BADLANDS, Biome.FOREST);
        replaceBiome(biome, Biome.SNOWY_TAIGA_MOUNTAINS, Biome.FOREST);
        replaceBiome(biome, Biome.SNOWY_TAIGA_HILLS, Biome.FOREST);
        replaceBiome(biome, Biome.GRAVELLY_MOUNTAINS, Biome.FOREST);
        replaceBiome(biome, Biome.WOODED_MOUNTAINS, Biome.FOREST);
        replaceBiome(biome, Biome.DESERT, Biome.FOREST);
        replaceBiome(biome, Biome.DESERT_HILLS, Biome.FOREST);
        replaceBiome(biome, Biome.DESERT_LAKES, Biome.FOREST);
        replaceBiome(biome, Biome.COLD_OCEAN, Biome.FOREST);
        replaceBiome(biome, Biome.OCEAN, Biome.FOREST);
        replaceBiome(biome, Biome.WARM_OCEAN, Biome.FOREST);
        replaceBiome(biome, Biome.LUKEWARM_OCEAN, Biome.FOREST);
        replaceBiome(biome, Biome.FROZEN_OCEAN, Biome.FOREST);
        replaceBiome(biome, Biome.DEEP_OCEAN, Biome.FOREST);
        replaceBiome(biome, Biome.DEEP_WARM_OCEAN, Biome.FOREST);
        replaceBiome(biome, Biome.DEEP_LUKEWARM_OCEAN, Biome.FOREST);
        replaceBiome(biome, Biome.DEEP_FROZEN_OCEAN, Biome.FOREST);
        replaceBiome(biome, Biome.DEEP_COLD_OCEAN, Biome.FOREST);
        replaceBiome(biome, Biome.RIVER, Biome.FOREST);
    }


    private static void replaceBiome(BiomeMappingAPI biome, Biome initial, Biome finalBiome) {
        try { //beach par forest holder 13474 biomebase 14176 id 36 new biomebase 14876
            if (biome.biomeSupported(initial)) {
                biome.replaceBiomes(initial, finalBiome);
            }

        } catch (Exception | LinkageError e) {
            e.printStackTrace();
        }
    }


}
