package fr.ph1lou.werewolfplugin.game;

import fr.ph1lou.werewolfapi.game.IListenersManager;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.lovers.ILover;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.Register;
import fr.ph1lou.werewolfplugin.addons.AddonGuard;
import fr.ph1lou.werewolfplugin.configs.Honor;
import fr.ph1lou.werewolfplugin.listeners.*;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.RegisteredListener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;


public class ListenersManager implements IListenersManager {

    private final List<Listener> listeners = new ArrayList<>();
    private final Map<String, ListenerWerewolf> listenersScenarios = new HashMap<>();
    private final Map<String, ListenerWerewolf> listenersConfigurations = new HashMap<>();
    private final Map<String, ListenerWerewolf> listenersTimers = new HashMap<>();
    private final Map<String, ListenerWerewolf> listenersRandomEvents = new HashMap<>();

    private final WereWolfAPI game;

    public ListenersManager(WereWolfAPI game) {
        this.game = game;

        this.listeners.add(new PlayerListener(this.game));
        this.listeners.add(new SmallFeaturesListener(this.game));
        this.listeners.add(new EnchantmentListener(this.game));
        this.listeners.add(new ChatListener(this.game));
        this.listeners.add(new PatchPotions(this.game));
        this.listeners.add(new PlayerEffectListener(this.game));
        this.listeners.add(new CycleListener(this.game));
        this.listeners.add(new ActionBarListener(this.game));
        this.listeners.add(new TabManager(this.game));
        this.listeners.add(new WerewolfListener(this.game));
        this.listeners.add(new DeathListener(this.game));
        this.listeners.add(new DamagesListener(this.game));
        this.listeners.add(new InvisibleListener(this.game));
        this.listeners.add(new DebugListener(this.game));
        this.listeners.add(new BuildingListener(this.game));
        this.listeners.add(new UrnVoteListener(this.game));
        this.listeners.add(new Honor(this.game));

        VoteManager voteManager = new VoteManager(this.game);
        this.game.setVoteManager(voteManager);
        this.listeners.add(voteManager);
        this.listeners.forEach(BukkitUtils::registerListener);

        Register registerManager = Register.get();

        registerManager.getTimersRegister()
                .forEach(timerWrapper -> this.instantiate(timerWrapper.getClazz())
                        .ifPresent(listenerWerewolf -> {
                            this.register(listenerWerewolf, true);
                            this.listenersTimers.put(timerWrapper.getMetaDatas().key(), listenerWerewolf);
                        }));

        registerManager.getRandomEventsRegister()
                .forEach(eventWrapper -> this.instantiate(eventWrapper.getClazz())
                        .ifPresent(listenerWerewolf -> this.listenersRandomEvents.put(eventWrapper.getMetaDatas().key(),
                                listenerWerewolf)));

        registerManager.getScenariosRegister().forEach(scenarioRegister -> this.instantiate(scenarioRegister.getClazz())
                .ifPresent(listenerWerewolf -> this.listenersScenarios.put(scenarioRegister.getMetaDatas().key(), listenerWerewolf)));

        registerManager.getConfigsRegister()
                .forEach(configurationWrapper -> this.instantiate(configurationWrapper.getClazz())
                        .ifPresent(listenerWerewolf -> this.listenersConfigurations.put(configurationWrapper.getMetaDatas().config().key(), listenerWerewolf)));
    }

    public void delete() {

        listeners.forEach(HandlerList::unregisterAll);

        // Rôles, couples, scénarios, configurations, minuteurs et événements aléatoires.
        HandlerList.getRegisteredListeners(JavaPlugin.getPlugin(Main.class))
                .stream()
                .map(RegisteredListener::getListener)
                .filter(listener -> listener instanceof IRole
                        || listener instanceof ILover
                        || listener instanceof ListenerWerewolf)
                .forEach(HandlerList::unregisterAll);

        this.deleteAddonListeners();
    }

    /**
     * Écouteurs qu'un addon a enregistrés lui-même et qui portent une référence vers cette partie
     * (rôle remplacé, couple, {@link ListenerWerewolf}). Les autres peuvent servir à tout l'addon : on n'y touche pas.
     */
    private void deleteAddonListeners() {

        AddonGuard guard = AddonGuard.get();

        Set<Listener> addonListeners = Register.get().getModulesRegister().stream()
                .map(module -> Register.get().getAddon(module.getAddonKey()))
                .filter(Optional::isPresent)
                .flatMap(plugin -> HandlerList.getRegisteredListeners(plugin.get()).stream())
                .map(RegisteredListener::getListener)
                .filter(listener -> guard.isAddon(listener.getClass()))
                .collect(Collectors.toCollection(() -> Collections.newSetFromMap(new IdentityHashMap<>())));

        addonListeners.forEach(listener -> guard.run(listener.getClass(), "delete", () -> {
            if (this.belongsToGame(listener)) {
                HandlerList.unregisterAll(listener);
            }
        }));
    }

    private boolean belongsToGame(Listener listener) {
        if (listener instanceof ListenerWerewolf) {
            return ((ListenerWerewolf) listener).getGame() == this.game;
        }
        if (listener instanceof IRole) {
            return this.game.getPlayersWW().contains(((IRole) listener).getPlayerWW());
        }
        if (listener instanceof ILover) {
            return ((ILover) listener).getLovers().stream().anyMatch(this.game.getPlayersWW()::contains);
        }
        return false;
    }

    /**
     * Un addon peut redéfinir {@code register} : son échec ne doit pas empêcher les autres de s'activer.
     */
    private void register(ListenerWerewolf listener, boolean isActive) {
        AddonGuard.get().run(listener.getClass(), "register", () -> listener.register(isActive));
    }


    private Optional<ListenerWerewolf> instantiate(Class<?> clazz) {
        if (ListenerWerewolf.class.isAssignableFrom(clazz)) {
            AtomicReference<ListenerWerewolf> listener = new AtomicReference<>();
            AddonGuard.get().run(clazz, "constructor", () -> listener.set((ListenerWerewolf) clazz
                    .getConstructor(WereWolfAPI.class).newInstance(game)));
            return Optional.ofNullable(listener.get());
        }
        return Optional.empty();
    }

    @Override
    public Optional<ListenerWerewolf> getRandomEvent(String key) {
        return Optional.ofNullable(this.listenersRandomEvents.get(key));
    }

    @Override
    public Optional<ListenerWerewolf> getScenario(String key) {
        return Optional.ofNullable(this.listenersScenarios.get(key));
    }

    @Override
    public Optional<ListenerWerewolf> getConfiguration(String key) {
        return Optional.ofNullable(this.listenersConfigurations.get(key));
    }

    @Override
    public Optional<ListenerWerewolf> getTimer(String key) {
        return Optional.ofNullable(this.listenersTimers.get(key));
    }

    @Override
    public void updateListeners() {

        Register registerManager = Register.get();

        registerManager.getScenariosRegister()
                .forEach(scenarioRegister -> this.getScenario(scenarioRegister.getMetaDatas().key())
                        .ifPresent(listenerWerewolf -> this.register(listenerWerewolf,
                                game.getConfig().isScenarioActive(scenarioRegister.getMetaDatas().key())))
                );

        registerManager.getConfigsRegister()
                .forEach(configurationWrapper -> this.getConfiguration(configurationWrapper.getMetaDatas().config().key())
                        .ifPresent(listenerWerewolf -> this.register(listenerWerewolf, game.getConfig()
                                .isConfigActive(configurationWrapper.getMetaDatas().config().key()))));

        registerManager.getRandomEventsRegister()
                .forEach(listenerWerewolfEventWrapper -> this.getRandomEvent(listenerWerewolfEventWrapper.getMetaDatas().key())
                        .ifPresent(listenerWerewolf -> this.register(listenerWerewolf,
                                game.getRandom().nextDouble() * 100 < game.getConfig().getProbability(listenerWerewolfEventWrapper.getMetaDatas().key()))));

    }
}
