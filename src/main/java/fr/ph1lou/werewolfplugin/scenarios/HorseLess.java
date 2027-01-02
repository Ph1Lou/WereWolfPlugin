package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfplugin.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventException;
import org.bukkit.event.EventPriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;

@Scenario(key = ScenarioBase.HORSE_LESS, defaultValue = true, meetUpValue = true)
public class HorseLess extends ListenerWerewolf {

    public HorseLess(WereWolfAPI main) {
        super(main);
    }


    @Override
    public void register(boolean isActive) {

        if (isActive) {
            if (!this.register) {
                this.registerListener();
                this.register = true;
            }
        } else if (this.register) {
            GameEvents.unregister(this);
            this.register = false;
        }
    }

    private void registerListener() {

        Class<? extends Event> mountEvent = findMountEvent();

        if (mountEvent == null) {
            GameServer.getLogger().warning("[WereWolfPlugin] HorseLess: no mount event on this server version");
            return;
        }

        Bukkit.getPluginManager().registerEvent(mountEvent, this, EventPriority.NORMAL, (ignored, event) -> {

            if (!mountEvent.isInstance(event)) return;

            try {
                if (mountEvent.getMethod("getEntity").invoke(event) instanceof Player
                        && mountEvent.getMethod("getMount").invoke(event) instanceof Horse) {
                    ((Cancellable) event).setCancelled(true);
                }
            } catch (ReflectiveOperationException e) {
                throw new EventException(e);
            }
        }, JavaPlugin.getPlugin(Main.class));
    }

    /**
     * L'événement est passé de Spigot à Bukkit en 1.20.3 : c'est la présence de la classe qui fait foi.
     */
    @Nullable
    private static Class<? extends Event> findMountEvent() {
        for (String className : new String[]{"org.bukkit.event.entity.EntityMountEvent",
                "org.spigotmc.event.entity.EntityMountEvent"}) {
            try {
                return Class.forName(className).asSubclass(Event.class);
            } catch (ClassNotFoundException ignored) {
                // autre version
            }
        }
        return null;
    }
}
