package fr.ph1lou.werewolfplugin;

import org.bukkit.Bukkit;
import com.pieterdebot.biomemapping.Biome;
import com.pieterdebot.biomemapping.BiomeMappingAPI;

public class Replacer {
    public static void replaceBiomes() {
        BiomeMappingAPI biome;
        try {
            biome = new BiomeMappingAPI();
        } catch (RuntimeException | LinkageError e) {
            // BiomeMapping s'arrête à la 1.19.4 : au-delà, la carte garde ses biomes d'origine (océans compris).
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
