package fr.ph1lou.werewolfplugin.worldloader;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;

/**
 * Depuis la 1.18, le relief ne dépend plus du biome : remplacer « océan » par « forêt » laisserait l'eau en place.
 * On agit donc sur les bruits qui décident à la fois du relief et du biome, avec un datapack installé dans le monde
 * principal. Ces données ne sont lues qu'au démarrage du serveur : un redémarrage est nécessaire après l'installation.
 */
public class TerrainDatapack {

    public static final int FIRST_VERSION = 18;
    public static final int LAST_TESTED_VERSION = 21;

    private static final String PACK_NAME = "werewolf-terrain";
    private static final String WORLDGEN = "data/minecraft/worldgen/";
    private static final String OVERLAY = "terrain";
    private static final int FIRST_FORMAT = 8; // 1.18
    private static final int FIRST_FORMAT_WITH_OVERLAYS = 18; // 1.20.2
    private static final int LAST_FORMAT = 9999;
    private static final double RIVER_WIDTH = 0.1;

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * @return true si le datapack vient d'être écrit et que le serveur doit redémarrer pour l'appliquer
     */
    public boolean install(World mainWorld) {
        try {
            JsonObject continentalness = readVanilla("noise/continentalness",
                    noise(-9, 1, 1, 2, 2, 2, 1, 1, 1, 1));
            JsonObject erosion = readVanilla("noise/erosion", noise(-9, 1, 1, 0, 1, 1));
            JsonObject temperature = readVanilla("noise/temperature", noise(-10, 1.5, 0, 1, 0, 0, 0));
            JsonObject ridges = readVanilla("density_function/overworld/ridges", vanillaRidges());

            if (continentalness == null || erosion == null || temperature == null || ridges == null) {
                Bukkit.getLogger().warning("[WereWolfPlugin] Biome replacement is not available on this server version");
                return false;
            }

            File pack = new File(getLevelFolder(mainWorld), "datapacks" + File.separator + PACK_NAME);
            int format = getServerFormat();
            boolean overlay = format >= FIRST_FORMAT_WITH_OVERLAYS;
            String root = (overlay ? OVERLAY + "/" : "") + WORLDGEN;

            Map<String, JsonObject> files = new LinkedHashMap<>();
            files.put("pack.mcmeta", packMeta(overlay, format));
            // Presque nul partout : intérieur des terres, donc ni océan ni plage. Zéro pile casserait la normalisation.
            files.put(root + "noise/continentalness.json", scale(continentalness, 0.0001));
            // Érosion moyenne : pas de montagnes.
            files.put(root + "noise/erosion.json", scale(erosion, 0.3));
            // Climat tempéré : ni désert, ni jungle, ni neige.
            files.put(root + "noise/temperature.json", scale(temperature, 0.25));
            files.put(root + "density_function/overworld/ridges.json", withoutRivers(ridges));

            if (isUpToDate(pack, files)) {
                return false;
            }
            FileUtils.deleteDirectory(pack);
            for (Map.Entry<String, JsonObject> file : files.entrySet()) {
                FileUtils.writeByteArrayToFile(new File(pack, file.getKey()), toBytes(file.getValue()));
            }
            return true;
        } catch (IOException | RuntimeException e) {
            Bukkit.getLogger().log(Level.WARNING, "[WereWolfPlugin] Biome replacement failed", e);
            return false;
        }
    }

    /**
     * Part du fichier fourni par le serveur quand il existe (1.19.4+), pour suivre les changements de format.
     */
    @Nullable
    private JsonObject readVanilla(String path, JsonObject knownContent) throws IOException {
        try (InputStream stream = Bukkit.getServer().getClass().getResourceAsStream("/" + WORLDGEN + path + ".json")) {
            if (stream != null) {
                return new JsonParser().parse(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            }
        }
        return BukkitUtils.loadServerVersion() <= LAST_TESTED_VERSION ? knownContent : null;
    }

    private JsonObject scale(JsonObject noise, double factor) {
        if (noise.has("amplitudes")) {
            JsonArray scaled = new JsonArray();
            for (JsonElement amplitude : noise.getAsJsonArray("amplitudes")) {
                scaled.add(new JsonPrimitive(amplitude.getAsDouble() * factor));
            }
            noise.add("amplitudes", scaled);
        } else { // 26.3+
            double base = noise.has("base_amplitude") ? noise.get("base_amplitude").getAsDouble() : 1;
            noise.addProperty("base_amplitude", base * factor);
        }
        return noise;
    }

    /**
     * Les rivières se forment là où ce bruit passe par zéro : on saute cet intervalle.
     */
    private JsonObject withoutRivers(JsonObject ridges) {
        JsonObject function = new JsonObject();
        function.addProperty("type", "minecraft:range_choice");
        function.add("input", ridges);
        function.addProperty("min_inclusive", -RIVER_WIDTH);
        function.addProperty("max_exclusive", RIVER_WIDTH);
        function.addProperty("when_in_range", RIVER_WIDTH);
        function.add("when_out_of_range", ridges);
        return function;
    }

    private JsonObject noise(int firstOctave, double... amplitudes) {
        JsonObject noise = new JsonObject();
        noise.addProperty("firstOctave", firstOctave);
        JsonArray array = new JsonArray();
        Arrays.stream(amplitudes).forEach(amplitude -> array.add(new JsonPrimitive(amplitude)));
        noise.add("amplitudes", array);
        return noise;
    }

    private JsonObject vanillaRidges() {
        JsonObject noise = new JsonObject();
        noise.addProperty("type", "minecraft:shifted_noise");
        noise.addProperty("noise", "minecraft:ridge");
        noise.addProperty("xz_scale", 0.25);
        noise.addProperty("y_scale", 0.0);
        noise.addProperty("shift_x", "minecraft:shift_x");
        noise.addProperty("shift_y", 0.0);
        noise.addProperty("shift_z", "minecraft:shift_z");
        JsonObject cache = new JsonObject();
        cache.addProperty("type", "minecraft:flat_cache");
        cache.add("argument", noise);
        return cache;
    }

    /**
     * Format de datapack du serveur, 0 s'il est inconnu.
     */
    private int getServerFormat() throws IOException {
        try (InputStream stream = Bukkit.getServer().getClass().getResourceAsStream("/version.json")) {
            if (stream == null) {
                return 0;
            }
            JsonElement versions = new JsonParser().parse(new InputStreamReader(stream, StandardCharsets.UTF_8))
                    .getAsJsonObject().get("pack_version");
            if (versions == null || !versions.isJsonObject()) {
                return 0;
            }
            JsonElement format = versions.getAsJsonObject().get("data");
            if (format == null) { // 1.21.9+
                format = versions.getAsJsonObject().get("data_major");
            }
            return format == null ? 0 : format.getAsInt();
        }
    }

    /**
     * Avec un overlay, les fichiers ne s'appliquent qu'aux versions dont le format est connu : après une mise à jour du
     * serveur, un datapack au mauvais format est ignoré au lieu d'empêcher le démarrage, puis réécrit par le plugin.
     */
    private JsonObject packMeta(boolean overlay, int format) {
        JsonObject pack = formats("supported_formats", LAST_FORMAT);
        pack.addProperty("description", "WereWolfPlugin: no oceans nor mountains");
        pack.addProperty("pack_format", FIRST_FORMAT);
        JsonObject meta = new JsonObject();
        meta.add("pack", pack);
        if (overlay) {
            JsonObject entry = formats("formats", format);
            entry.addProperty("directory", OVERLAY);
            JsonArray entries = new JsonArray();
            entries.add(entry);
            JsonObject overlays = new JsonObject();
            overlays.add("entries", entries);
            meta.add("overlays", overlays);
        }
        return meta;
    }

    private JsonObject formats(String rangeName, int last) {
        JsonObject range = new JsonObject();
        range.addProperty("min_inclusive", FIRST_FORMAT);
        range.addProperty("max_inclusive", last);
        JsonObject object = new JsonObject();
        object.add(rangeName, range); // 1.20.2+
        object.addProperty("min_format", FIRST_FORMAT); // 1.21.9+
        object.addProperty("max_format", last);
        return object;
    }

    /**
     * Depuis la 26.1, le dossier du monde est un sous-dossier de celui qui contient level.dat et les datapacks.
     */
    private File getLevelFolder(World world) {
        File worldFolder = world.getWorldFolder().getAbsoluteFile();
        for (File folder = worldFolder; folder != null; folder = folder.getParentFile()) {
            if (new File(folder, "level.dat").exists()) {
                return folder;
            }
        }
        return worldFolder;
    }

    private boolean isUpToDate(File pack, Map<String, JsonObject> files) throws IOException {
        for (Map.Entry<String, JsonObject> entry : files.entrySet()) {
            File file = new File(pack, entry.getKey());
            if (!file.exists() || !Arrays.equals(FileUtils.readFileToByteArray(file), toBytes(entry.getValue()))) {
                return false;
            }
        }
        return true;
    }

    private byte[] toBytes(JsonObject content) {
        return gson.toJson(content).getBytes(StandardCharsets.UTF_8);
    }
}
