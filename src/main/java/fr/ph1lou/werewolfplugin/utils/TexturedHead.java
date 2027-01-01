package fr.ph1lou.werewolfplugin.utils;

import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.UUID;

/**
 * Tête custom issue de la commande 1.8 :
 * SKULL_ITEM 1 3 avec SkullOwner textures.
 * Le profil Mojang n'est pas sur le classpath de compilation, d'où la réflexion.
 */
public final class TexturedHead {

    private static final UUID PROFILE_ID = UUID.fromString("e0c5bd02-a16f-5f9f-84d8-43fc86b774a7");
    private static final String TEXTURE =
            "e3RleHR1cmVzOntTS0lOOnt1cmw6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTZjZGYzNDgwYWM4N2IyNjJhNjMwYTQ5OGQ0YjZlNmYxOGQ3ZTA2NWUxZGVlNzg4MTk4MmNhZjYxY2UxYmM4ZCJ9fX0=";
    private static final String SKIN_URL =
            "http://textures.minecraft.net/texture/e6cdf3480ac87b262a630a498d4b6e6f18d7e065e1dee7881982caf61ce1bc8d";

    private TexturedHead() {
    }

    private static ItemStack effects;

    /**
     * Les menus redessinent leurs objets à chaque tick : la tête n'est fabriquée qu'une fois.
     */
    public static ItemStack effects() {
        if (effects == null) {
            effects = create();
        }
        return effects.clone();
    }

    private static ItemStack create() {
        ItemStack stack = UniversalMaterial.PLAYER_HEAD.getStack();
        ItemMeta meta = stack.getItemMeta();
        if (meta instanceof SkullMeta) {
            apply((SkullMeta) meta);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private static void apply(SkullMeta meta) {
        if (applyModern(meta)) {
            return;
        }
        applyLegacy(meta);
    }

    private static boolean applyModern(SkullMeta meta) {
        try {
            Class<?> profileType = Class.forName("org.bukkit.profile.PlayerProfile");
            Class<?> texturesType = Class.forName("org.bukkit.profile.PlayerTextures");
            Object profile = createProfile();
            if (profile == null) {
                return false;
            }
            Object textures = profileType.getMethod("getTextures").invoke(profile);
            setSkin(texturesType, textures);
            profileType.getMethod("setTextures", texturesType).invoke(profile, textures);
            // Par l'interface : la classe de CraftBukkit n'est pas publique.
            SkullMeta.class.getMethod("setOwnerProfile", profileType).invoke(meta, profile);
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return false;
        }
    }

    private static Object createProfile() throws ReflectiveOperationException {
        try {
            return Bukkit.class.getMethod("createProfile", UUID.class, String.class)
                    .invoke(null, PROFILE_ID, "effects");
        } catch (NoSuchMethodException ignored) {
            return Bukkit.class.getMethod("createPlayerProfile", UUID.class, String.class)
                    .invoke(null, PROFILE_ID, "effects");
        }
    }

    private static void setSkin(Class<?> texturesType, Object textures) throws ReflectiveOperationException {
        URL url;
        try {
            url = new URL(SKIN_URL);
        } catch (Exception exception) {
            throw new ReflectiveOperationException(exception);
        }
        try {
            texturesType.getMethod("setSkin", URL.class).invoke(textures, url);
            return;
        } catch (NoSuchMethodException ignored) {
            // Paper récent : setSkin(URL, SkinModel)
        }
        for (Method method : texturesType.getMethods()) {
            if (method.getName().equals("setSkin") && method.getParameterCount() == 2
                    && method.getParameterTypes()[0] == URL.class) {
                method.invoke(textures, url, null);
                return;
            }
        }
        throw new NoSuchMethodException("setSkin");
    }

    private static void applyLegacy(SkullMeta meta) {
        try {
            Class<?> profileClass = Class.forName("com.mojang.authlib.GameProfile");
            Class<?> propertyClass = Class.forName("com.mojang.authlib.properties.Property");
            Object profile = profileClass.getConstructor(UUID.class, String.class)
                    .newInstance(PROFILE_ID, "effects");
            Object property = createProperty(propertyClass);
            Object properties = profileClass.getMethod("getProperties").invoke(profile);
            properties.getClass().getMethod("put", Object.class, Object.class)
                    .invoke(properties, "textures", property);

            Field field = profileField(meta.getClass());
            if (field == null) {
                return;
            }
            field.setAccessible(true);
            field.set(meta, profile);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            // La tête reste une tête de joueur sans texture custom.
        }
    }

    private static Object createProperty(Class<?> propertyClass) throws ReflectiveOperationException {
        try {
            return propertyClass.getConstructor(String.class, String.class)
                    .newInstance("textures", TEXTURE);
        } catch (NoSuchMethodException ignored) {
            return propertyClass.getConstructor(String.class, String.class, String.class)
                    .newInstance("textures", TEXTURE, null);
        }
    }

    private static Field profileField(Class<?> type) {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField("profile");
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
