package fr.ph1lou.werewolfplugin.worldloader;

import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;

/**
 * Crée un monde sans océan ni montagne à partir de la 1.18.
 * <p>
 * Depuis cette version, le relief ne dépend plus du biome mais de bruits que le serveur lit une seule fois, à la
 * création du monde. On les remplace en mémoire le temps de cette création, puis on remet les valeurs d'origine : les
 * autres mondes ne sont pas touchés et aucun redémarrage n'est nécessaire.
 * <p>
 * Les noms internes changent à chaque version : les classes et méthodes sont donc reconnues à leur forme (types des
 * paramètres et du résultat). En cas d'échec, le monde est créé avec le relief normal.
 */
public class ForestTerrain {

    private static final int FIRST_VERSION = 18;
    private static final double RIVER_WIDTH = 0.1;

    private final List<Runnable> restorations = new ArrayList<>();

    public static World createWorld(WorldCreator creator) {
        if (BukkitUtils.loadServerVersion() < FIRST_VERSION) {
            return creator.createWorld(); // biomes déjà remplacés par Replacer
        }
        ForestTerrain terrain = new ForestTerrain();
        try {
            terrain.apply();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            terrain.restore();
            GameServer.getLogger().log(Level.WARNING, "[WereWolfPlugin] Oceans and mountains can't be removed on this server version", e);
        }
        try {
            return creator.createWorld();
        } finally {
            terrain.restore();
        }
    }

    private void apply() throws ReflectiveOperationException {
        Object registries = getRegistries();
        Object noises = getRegistry(registries, "worldgen/noise");

        // Presque nul partout : intérieur des terres, donc ni océan ni plage. Zéro pile casserait la normalisation.
        scaleNoise(noises, "continentalness", 0.0001);
        // Érosion moyenne : pas de montagnes.
        scaleNoise(noises, "erosion", 0.3);
        // Climat tempéré : ni désert, ni jungle, ni neige.
        scaleNoise(noises, "temperature", 0.25);

        String version = Bukkit.getBukkitVersion();
        if (version.startsWith("1.18-") || version.startsWith("1.18.1-")) {
            return; // le registre des fonctions de densité n'existe pas encore : les rivières restent
        }
        try {
            removeRivers(getRegistry(registries, "worldgen/density_function"));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            // Sans gravité : océans et montagnes sont déjà retirés.
            GameServer.getLogger().log(Level.WARNING, "[WereWolfPlugin] Rivers can't be removed on this server version", e);
        }
    }

    private void restore() {
        Collections.reverse(this.restorations);
        this.restorations.forEach(Runnable::run);
        this.restorations.clear();
    }

    private void scaleNoise(Object registry, String name, double factor) throws ReflectiveOperationException {
        Object noise = getValue(registry, name);
        Constructor<?> constructor;
        try {
            constructor = noise.getClass().getConstructor(int.class, List.class);
        } catch (NoSuchMethodException e) {
            replaceValue(registry, name, scaleBaseAmplitude(noise, factor));
            return;
        }
        int firstOctave = 0;
        List<?> amplitudes = Collections.emptyList();
        for (Field field : getInstanceFields(noise.getClass())) {
            if (field.getType() == int.class) {
                firstOctave = field.getInt(noise);
            } else if (List.class.isAssignableFrom(field.getType())) {
                amplitudes = (List<?>) field.get(noise);
            }
        }
        List<Double> scaled = new ArrayList<>();
        amplitudes.forEach(amplitude -> scaled.add(((Number) amplitude).doubleValue() * factor));
        replaceValue(registry, name, constructor.newInstance(firstOctave, scaled));
    }

    /**
     * 26.3+ : le bruit est construit à partir d'un record de paramètres, dont le seul double est l'amplitude de base.
     */
    private Object scaleBaseAmplitude(Object noise, double factor) throws ReflectiveOperationException {
        for (Field field : getInstanceFields(noise.getClass())) {
            Class<?> parametersClass = field.getType();
            if (parametersClass.getEnclosingClass() != noise.getClass()) {
                continue;
            }
            Object parameters = field.get(noise);
            List<Object> values = new ArrayList<>();
            List<Class<?>> types = new ArrayList<>();
            for (Field component : getInstanceFields(parametersClass)) {
                Object value = component.get(parameters);
                types.add(component.getType());
                values.add(component.getType() == double.class ? (Object) ((double) value * factor) : value);
            }
            Constructor<?> parametersConstructor = parametersClass.getDeclaredConstructor(types.toArray(new Class<?>[0]));
            parametersConstructor.setAccessible(true);
            Constructor<?> constructor = noise.getClass().getDeclaredConstructor(parametersClass);
            constructor.setAccessible(true);
            return constructor.newInstance(parametersConstructor.newInstance(values.toArray()));
        }
        throw new NoSuchElementInServerException("noise parameters");
    }

    private List<Field> getInstanceFields(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        for (Field field : type.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())) {
                field.setAccessible(true);
                fields.add(field);
            }
        }
        return fields;
    }

    /**
     * Les rivières se forment là où ce bruit passe par zéro : on saute cet intervalle.
     */
    private void removeRivers(Object registry) throws ReflectiveOperationException {
        String name = "overworld/ridges";
        Object ridges = getValue(registry, name);
        Class<?> functions = ridges.getClass().getEnclosingClass();
        if (functions == null) { // 26.3+
            functions = Class.forName("net.minecraft.world.level.levelgen.densityfunction.DensityFunctions");
        }
        Method constant = null;
        Method rangeChoice = null;

        for (Method method : functions.getDeclaredMethods()) {
            Class<?>[] types = method.getParameterTypes();
            Class<?> function = method.getReturnType();
            if (!Modifier.isStatic(method.getModifiers()) || !function.isInterface() || !function.isInstance(ridges)) {
                continue;
            }
            if (types.length == 1 && isDecimal(types[0])) {
                constant = method;
            } else if (types.length == 5 && types[0] == function && isDecimal(types[1]) && isDecimal(types[2])
                       && types[3] == function && types[4] == function) {
                rangeChoice = method;
            }
        }
        if (constant == null || rangeChoice == null) {
            throw new NoSuchElementInServerException("density functions");
        }
        constant.setAccessible(true);
        rangeChoice.setAccessible(true);
        Class<?> decimal = constant.getParameterTypes()[0];
        Object min = toDecimal(-RIVER_WIDTH, decimal);
        Object max = toDecimal(RIVER_WIDTH, decimal);
        replaceValue(registry, name, rangeChoice.invoke(null, ridges, min, max, constant.invoke(null, max), ridges));
    }

    private boolean isDecimal(Class<?> type) {
        return type == double.class || type == float.class; // float à partir de la 26.3
    }

    private Object toDecimal(double value, Class<?> type) {
        if (type == float.class) {
            return (float) value;
        }
        return value;
    }

    private Object getRegistries() throws ReflectiveOperationException {
        Object server = Bukkit.getServer().getClass().getMethod("getServer").invoke(Bukkit.getServer());
        for (Method method : server.getClass().getMethods()) {
            String type = method.getReturnType().getName();
            if (method.getParameterCount() == 0 && !Modifier.isStatic(method.getModifiers())
                && (type.contains(".IRegistryCustom") || type.contains(".RegistryAccess"))) {
                return method.invoke(server);
            }
        }
        throw new NoSuchElementInServerException("registries");
    }

    private Object getRegistry(Object registries, String name) throws ReflectiveOperationException {
        for (Method method : registries.getClass().getMethods()) {
            if (method.getParameterCount() != 1 || method.getReturnType() != Optional.class
                || Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            Object key = createRegistryKey(method.getParameterTypes()[0], name);
            if (key == null) {
                continue;
            }
            method.setAccessible(true);
            Object registry = ((Optional<?>) method.invoke(registries, key)).orElse(null);
            if (registry != null && !getEntries(registry).isEmpty()) {
                return registry;
            }
        }
        throw new NoSuchElementInServerException("registry " + name);
    }

    /**
     * ResourceKey.createRegistryKey(new ResourceLocation(name))
     */
    private Object createRegistryKey(Class<?> keyClass, String name) throws ReflectiveOperationException {
        for (Method method : keyClass.getMethods()) {
            if (!Modifier.isStatic(method.getModifiers()) || method.getReturnType() != keyClass || method.getParameterCount() != 1) {
                continue;
            }
            Class<?> locationClass = method.getParameterTypes()[0];
            for (Constructor<?> constructor : locationClass.getConstructors()) {
                if (constructor.getParameterCount() == 1 && constructor.getParameterTypes()[0] == String.class) {
                    return method.invoke(null, constructor.newInstance(name));
                }
            }
            for (Method parser : locationClass.getMethods()) { // 1.21+
                if (Modifier.isStatic(parser.getModifiers()) && parser.getReturnType() == locationClass
                    && parser.getParameterCount() == 1 && parser.getParameterTypes()[0] == String.class) {
                    Object location = parser.invoke(null, name);
                    if (location != null && location.toString().equals("minecraft:" + name)) {
                        return method.invoke(null, location);
                    }
                }
            }
        }
        return null;
    }

    /**
     * Contenu du registre indexé par ResourceKey : des Holder (1.18.2+) ou directement les valeurs.
     */
    @SuppressWarnings("unchecked")
    private List<Map<Object, Object>> getEntries(Object registry) throws ReflectiveOperationException {
        List<Map<Object, Object>> result = new ArrayList<>();
        for (Class<?> type = registry.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !Map.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                field.setAccessible(true);
                Map<Object, Object> map = (Map<Object, Object>) field.get(registry);
                if (map != null && !map.isEmpty()
                    && map.keySet().iterator().next().toString().startsWith("ResourceKey[")) {
                    result.add(map);
                }
            }
        }
        return result;
    }

    private Map.Entry<Object, Object> getEntry(Object registry, String name) throws ReflectiveOperationException {
        for (Map<Object, Object> map : getEntries(registry)) {
            for (Map.Entry<Object, Object> entry : map.entrySet()) {
                if (entry.getKey().toString().endsWith(" minecraft:" + name + "]")) {
                    return entry;
                }
            }
        }
        throw new NoSuchElementInServerException(name);
    }

    private Object getValue(Object registry, String name) throws ReflectiveOperationException {
        Object content = getEntry(registry, name).getValue();
        Field field = getHolderField(content);
        return field == null ? content : field.get(content);
    }

    private void replaceValue(Object registry, String name, Object value) throws ReflectiveOperationException {
        Map.Entry<Object, Object> entry = getEntry(registry, name);
        Object content = entry.getValue();
        Field field = getHolderField(content);

        if (field != null) {
            Object previous = field.get(content);
            field.set(content, value);
            this.restorations.add(() -> {
                try {
                    field.set(content, previous);
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException(e);
                }
            });
            return;
        }
        Object key = entry.getKey();
        for (Map<Object, Object> map : getEntries(registry)) {
            if (map.containsKey(key)) {
                map.put(key, value);
                this.restorations.add(() -> map.put(key, content));
            }
        }
    }

    /**
     * Champ « value » d'un Holder.Reference : le seul déclaré comme Object. null si le contenu n'est pas un Holder.
     */
    private Field getHolderField(Object content) {
        if (!content.getClass().getName().contains(".Holder$")) {
            return null;
        }
        for (Field field : content.getClass().getDeclaredFields()) {
            if (field.getType() == Object.class && !Modifier.isStatic(field.getModifiers())) {
                field.setAccessible(true);
                return field;
            }
        }
        return null;
    }

    private static class NoSuchElementInServerException extends ReflectiveOperationException {
        NoSuchElementInServerException(String element) {
            super("Not found in this server version: " + element);
        }
    }
}
