package fr.ph1lou.werewolfplugin.utils;

import fr.ph1lou.werewolfapi.platform.GameServer;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.logging.Level;

public class ReflectionUtils {

    private static final String CLASS_SUFFIX = ".class";

    public static Set<Class<?>> findAllClasses(Plugin plugin, String packageName) throws IOException {
        // Dans l'ordre du jar : si deux classes ont la même clé, c'est toujours la même qui est gardée.
        Set<Class<?>> classes = new LinkedHashSet<>();
        // "/" final : le paquet "fr.x.foo" ne doit pas capter "fr.x.foobar".
        String path = packageName.replace('.', '/') + "/";

        File jar;
        try {
            jar = new File(plugin.getClass().getProtectionDomain().getCodeSource().getLocation().toURI());
        } catch (URISyntaxException e) {
            throw new IOException("Invalid jar location for " + plugin.getName(), e);
        }

        // JarFile ouvert directement (et non via le cache de JarURLConnection, qu'il ne faut pas fermer).
        try (JarFile jarFile = new JarFile(jar)) {
            for (JarEntry entry : Collections.list(jarFile.entries())) {
                String name = entry.getName();
                if (!name.endsWith(CLASS_SUFFIX) || !name.startsWith(path)) {
                    continue;
                }
                String className = name.substring(0, name.length() - CLASS_SUFFIX.length()).replace('/', '.');
                try {
                    classes.add(Class.forName(className, false, plugin.getClass().getClassLoader()));
                } catch (ClassNotFoundException | LinkageError exception) {
                    GameServer.getLogger().log(Level.WARNING,
                            String.format("[WereWolfPlugin] Can't load class %s from %s", className, plugin.getName()), exception);
                }
            }
        }
        return classes;
    }
}
