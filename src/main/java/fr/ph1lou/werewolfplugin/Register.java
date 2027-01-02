package fr.ph1lou.werewolfplugin;

import fr.ph1lou.werewolfapi.annotations.AdminCommand;
import fr.ph1lou.werewolfapi.annotations.Configuration;
import fr.ph1lou.werewolfapi.annotations.DisableAutoLoad;
import fr.ph1lou.werewolfapi.annotations.Lover;
import fr.ph1lou.werewolfapi.annotations.ModuleWerewolf;
import fr.ph1lou.werewolfapi.annotations.PlayerCommand;
import fr.ph1lou.werewolfapi.annotations.RandomEvent;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.annotations.RoleCommand;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.annotations.Timer;
import fr.ph1lou.werewolfapi.annotations.statistics.StatisticsEvent;
import fr.ph1lou.werewolfapi.commands.ICommand;
import fr.ph1lou.werewolfapi.commands.ICommandRole;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.lovers.ILover;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.registers.IRegisterManager;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolfapi.utils.Wrapper;
import fr.ph1lou.werewolfplugin.addons.AddonGuard;
import fr.ph1lou.werewolfplugin.addons.AddonValidator;
import fr.ph1lou.werewolfplugin.utils.ReflectionUtils;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

@SuppressWarnings({ "unchecked" })
public class Register implements IRegisterManager {

    private static Register INSTANCE;
    private final Set<Wrapper<JavaPlugin, ModuleWerewolf>> modules = new HashSet<>();
    private final Set<Wrapper<IRole, Role>> roles = new HashSet<>();
    private final Set<Wrapper<ListenerWerewolf, Scenario>> scenarios = new HashSet<>();
    private final Set<Wrapper<ListenerWerewolf, RandomEvent>> randomEvents = new HashSet<>();
    private final Set<Wrapper<ICommand, PlayerCommand>> commands = new HashSet<>();
    private final Set<Wrapper<ICommandRole, RoleCommand>> roleCommands = new HashSet<>();
    private final Set<Wrapper<ICommand, AdminCommand>> adminCommands = new HashSet<>();
    private final Set<Wrapper<?, Configuration>> configurations = new HashSet<>();
    private final Set<Wrapper<?, Timer>> timers = new HashSet<>();
    private final Set<Wrapper<ILover, Lover>> lovers = new HashSet<>();
    private final Set<Wrapper<Event, StatisticsEvent>> statisticsEvents = new HashSet<>();
    private final Map<String, JavaPlugin> addons = new HashMap<>();
    // Module de chaque clé déjà cherchée. ConcurrentHashMap : le chat lit aussi la configuration, hors du fil du serveur.
    private final Map<String, String> moduleKeys = new ConcurrentHashMap<>();
    private final AddonValidator validator = new AddonValidator();

    public Register(Main main) {
        INSTANCE = this;
        this.scanPlugins(main);
    }

    private void scanPlugins(Main main) {

        // Le plugin principal est scanné en premier : son préfixe "werewolf" ne peut pas être pris par un addon.
        List<Plugin> plugins = new ArrayList<>();
        plugins.add(main);
        Arrays.stream(Bukkit.getPluginManager().getPlugins())
                .filter(plugin -> !plugin.equals(main))
                .forEach(plugins::add);

        String mainPrefix = Main.KEY.split("\\.")[0];

        // Un module illisible ne doit pas empêcher l'enregistrement des autres.
        plugins.forEach(plugin -> AddonGuard.get().run(plugin.getClass(), "scan", () -> {

            ModuleWerewolf moduleWerewolf = plugin.getClass().getAnnotation(ModuleWerewolf.class);

            if (moduleWerewolf != null) {

                String prefix = moduleWerewolf.key().split("\\.")[0];

                if (!plugin.equals(main) && prefix.equals(mainPrefix)) {
                    GameServer.getLogger().severe(String.format("Addon keys %s can't start with '%s'", moduleWerewolf.key(), mainPrefix));
                    return;
                }

                if (this.modules.stream().anyMatch(javaPluginModuleWerewolfWrapper -> javaPluginModuleWerewolfWrapper.getAddonKey().split("\\.")[0]
                        .equals(prefix))) {
                    GameServer.getLogger().warning(String.format("An addon key already starts with %s", prefix));
                    return;
                }

                AddonGuard.get().setAddonName(plugin.getClass(), plugin.getName());
                this.addons.put(moduleWerewolf.key(), (JavaPlugin) plugin);
                this.modules.add(new Wrapper<>(JavaPlugin.class,
                        moduleWerewolf,
                        moduleWerewolf.key()));
                this.register(plugin.getClass().getPackage().getName(),
                        moduleWerewolf,
                        plugin,
                        prefix);

                if (plugin.equals(main)) { //register api too
                    this.register("fr.ph1lou.werewolfapi",
                            moduleWerewolf,
                            plugin,
                            prefix);
                }
            }
        }));

        this.modules.stream()
                .filter(module -> !module.getAddonKey().equals(Main.KEY))
                .forEach(module -> this.warnAuthor(this.addons.get(module.getAddonKey()), module.getMetaDatas()));
    }

    private void warnAuthor(JavaPlugin addon, ModuleWerewolf module) {
        AddonGuard.get().run(addon.getClass(), "check", () -> AddonValidator.check(this, module)
                .forEach(problem -> Bukkit.getLogger().warning(String.format("[WereWolfPlugin] Addon %s: %s",
                        addon.getName(), problem))));
    }

    /**
     * Une clé appartient à un module si elle commence par "préfixe." (point inclus) :
     * un addon de préfixe "were" ne doit pas pouvoir déclarer des clés "werewolf.*".
     */
    private static boolean hasPrefix(String key, String prefix) {
        return key.startsWith(prefix + ".");
    }

    public static Register get() {
        return INSTANCE;
    }

    public void register(String packageName, ModuleWerewolf addon, Plugin plugin, String prefix) {

        this.moduleKeys.clear();
        try {
            ReflectionUtils.findAllClasses(plugin, packageName)
                    .forEach(clazz -> {
                        try {

                        if (clazz.getAnnotation(DisableAutoLoad.class) != null) {
                            if (clazz.getAnnotation(DisableAutoLoad.class).isDisable()) {
                                return;
                            }
                        }

                        String refusal = AddonGuard.get().isAddon(clazz) ? this.validator.refuse(clazz) : null;
                        if (refusal != null) {
                            Bukkit.getLogger().severe(String.format("[WereWolfPlugin] Addon %s: %s is ignored. %s",
                                    plugin.getName(), clazz.getName(), refusal));
                            return;
                        }

                        if (clazz.getAnnotation(Role.class) != null) {

                            Role role = clazz.getAnnotation(Role.class);

                            if (IRole.class.isAssignableFrom(clazz)) {

                                if (hasPrefix(role.key(), prefix)) {
                                    this.roles.add(new Wrapper<>((Class<IRole>) clazz,
                                            role,
                                            addon.key()));
                                } else {
                                    GameServer.getLogger().warning(String.format(
                                            "The role key %s does not have the same prefix as the addon key %s",
                                            role.key(), prefix));
                                }

                            } else {
                                GameServer.getLogger().warning(String.format("Role %s doesn't implement IRole", role.key()));
                            }
                        } else if (clazz.getAnnotation(Scenario.class) != null) {

                            Scenario scenario = clazz.getAnnotation(Scenario.class);

                            if (ListenerWerewolf.class.isAssignableFrom(clazz)) {

                                if (hasPrefix(scenario.key(), prefix)) {
                                    this.scenarios.add(new Wrapper<>((Class<ListenerWerewolf>) clazz,
                                            scenario,
                                            addon.key()));
                                } else {
                                    GameServer.getLogger().warning(String.format(
                                            "The scenario key %s does not have the same prefix as the addon key %s",
                                            scenario.key(), prefix));
                                }

                            } else {
                                GameServer.getLogger().warning(String.format("Scenario %s doesn't extend ListenerWerewolf", scenario.key()));
                            }
                        } else if (clazz.getAnnotation(RandomEvent.class) != null) {

                            RandomEvent event = clazz.getAnnotation(RandomEvent.class);

                            if (ListenerWerewolf.class.isAssignableFrom(clazz)) {

                                if (hasPrefix(event.key(), prefix)) {
                                    this.randomEvents.add(new Wrapper<>((Class<ListenerWerewolf>) clazz,
                                            event,
                                            addon.key()));
                                } else {
                                    GameServer.getLogger().warning(String.format(
                                            "The event key %s does not have the same prefix as the addon key %s",
                                            event.key(), prefix));
                                }
                            } else {
                                GameServer.getLogger().warning(String.format("Event %s doesn't extend ListenerWerewolf", event.key()));
                            }
                        } else if (clazz.getAnnotation(Configuration.class) != null) {

                            Configuration configuration = clazz.getAnnotation(Configuration.class);

                            if (hasPrefix(configuration.config().key(), prefix)) {
                                this.configurations.add(new Wrapper<>((Class<ICommand>) clazz,
                                        configuration,
                                        addon.key()));
                            } else {
                                GameServer.getLogger().warning(String.format(
                                        "The configuration key %s does not have the same prefix as the addon key %s",
                                        configuration.config().key(), prefix));
                            }
                        } else if (clazz.getAnnotation(Timer.class) != null) {

                            Timer timer = clazz.getAnnotation(Timer.class);

                            if (hasPrefix(timer.key(), prefix)) {
                                this.timers.add(new Wrapper<>((Class<ICommand>) clazz,
                                        timer,
                                        addon.key()));
                            } else {
                                GameServer.getLogger().warning(String.format(
                                        "The timer key %s does not have the same prefix as the addon key %s",
                                        timer.key(), prefix));
                            }
                        } else if (clazz.getAnnotation(PlayerCommand.class) != null) {

                            PlayerCommand playerCommand = clazz.getAnnotation(PlayerCommand.class);

                            if (ICommand.class.isAssignableFrom(clazz)) {

                                if (hasPrefix(playerCommand.key(), prefix)) {
                                    this.commands.add(new Wrapper<>((Class<ICommand>) clazz,
                                            playerCommand,
                                            addon.key()));
                                } else {
                                    GameServer.getLogger().warning(String.format(
                                            "The playercommand key %s does not have the same prefix as the addon key %s",
                                            playerCommand.key(), prefix));
                                }
                            } else {
                                GameServer.getLogger().warning(String.format("PlayerCommand %s doesn't implement ICommand", playerCommand.key()));
                            }
                        } else if (clazz.getAnnotation(RoleCommand.class) != null) {

                            RoleCommand roleCommand = clazz.getAnnotation(RoleCommand.class);

                            if (ICommandRole.class.isAssignableFrom(clazz)) {

                                if (hasPrefix(roleCommand.key(), prefix)) {
                                    this.roleCommands.add(new Wrapper<>((Class<ICommandRole>) clazz,
                                            roleCommand,
                                            addon.key()));
                                } else {
                                    GameServer.getLogger().warning(String.format(
                                            "The rolecommand key %s does not have the same prefix as the addon key %s",
                                            roleCommand.key(), prefix));
                                }
                            } else {
                                GameServer.getLogger().warning(String.format("RoleCommand %s doesn't implement ICommandRole", roleCommand.key()));
                            }
                        } else if (clazz.getAnnotation(AdminCommand.class) != null) {

                            AdminCommand adminCommand = clazz.getAnnotation(AdminCommand.class);

                            if (ICommand.class.isAssignableFrom(clazz)) {

                                if (hasPrefix(adminCommand.key(), prefix)) {
                                    this.adminCommands.add(new Wrapper<>((Class<ICommand>) clazz,
                                            adminCommand,
                                            addon.key()));
                                } else {
                                    GameServer.getLogger().warning(String.format(
                                            "The admincommand key %s does not have the same prefix as the addon key %s",
                                            adminCommand.key(), prefix));
                                }
                            } else {
                                GameServer.getLogger().warning(String.format("AdminCommand %s doesn't implement ICommand", adminCommand.key()));
                            }
                        } else if (clazz.getAnnotation(Lover.class) != null) {

                            Lover lover = clazz.getAnnotation(Lover.class);

                            if (ILover.class.isAssignableFrom(clazz)) {

                                if (hasPrefix(lover.key(), prefix)) {
                                    this.lovers.add(new Wrapper<>((Class<ILover>) clazz,
                                            lover,
                                            addon.key()));
                                } else {
                                    GameServer.getLogger().warning(String.format(
                                            "The lover key %s does not have the same prefix as the addon key %s",
                                            lover.key(), prefix));
                                }
                            } else {
                                GameServer.getLogger().warning(String.format("Lover %s doesn't implement ILover", lover.key()));
                            }
                        } else if (clazz.getAnnotation(StatisticsEvent.class) != null) {

                            StatisticsEvent statisticsEvent = clazz.getAnnotation(StatisticsEvent.class);

                            if (Event.class.isAssignableFrom(clazz)) {

                                if (hasPrefix(statisticsEvent.key(), prefix)) {
                                    this.statisticsEvents.add(new Wrapper<>((Class<Event>) clazz,
                                            statisticsEvent,
                                            addon.key()));
                                } else {
                                    GameServer.getLogger().warning(String.format(
                                            "The event key %s does not have the same prefix as the addon key %s",
                                            statisticsEvent.key(), prefix));
                                }
                            } else {
                                GameServer.getLogger().warning(String.format(
                                        "The event class %s doesn't extend Event bukkit class",
                                        clazz.getName()));
                            }

                        }
                        } catch (RuntimeException | LinkageError exception) {
                            // Une classe cassée (dépendance absente, annotation illisible…) ne doit pas
                            // empêcher l'enregistrement du reste du module.
                            GameServer.getLogger().log(Level.WARNING, String.format("[WereWolfPlugin] Skipping class %s of %s",
                                    clazz.getName(), addon.key()), exception);
                        }
                    });
        } catch (IOException e) {
            GameServer.getLogger().log(Level.SEVERE, String.format("[WereWolfPlugin] Failed to scan module %s", addon.key()), e);
        }
    }

    @Override
    public Optional<String> getModuleKey(String key) {
        // Appelé à chaque lecture de la configuration : ne parcourir toutes les annotations que la première fois.
        String knownKey = key == null ? null : this.moduleKeys.get(key);
        if (knownKey != null) {
            return Optional.of(knownKey);
        }
        String addonKey = this.checkRoles(key)
                .orElseGet(() -> this.checkConfigurations(key)
                        .orElseGet(() -> this.checkTimers(key)
                                .orElseGet(() -> this.checkScenarios(key)
                                        .orElseGet(() -> this.checkEvents(key)
                                                .orElseGet(() -> this.checkRoleCommands(key)
                                                        .orElseGet(() -> this.checkCommands(key)
                                                                .orElseGet(() -> this.checkAdminCommands(key)
                                                                        .orElseGet(() -> this.checkLovers(key)
                                                                                .orElse("")))))))));

        if (addonKey.isEmpty()) {
            return Optional.empty();
        }
        this.moduleKeys.put(key, addonKey);
        return Optional.of(addonKey);
    }

    private Optional<String> checkLovers(String key) {
        return this.lovers.stream()
                .filter(configurationWrapper -> configurationWrapper.getMetaDatas().key().equals(key) ||
                                                Arrays.stream(configurationWrapper.getMetaDatas().configurations()).anyMatch(configuration -> configuration.config().key().equals(key)) ||
                                                Arrays.stream(configurationWrapper.getMetaDatas().timers()).anyMatch(timer -> timer.key().equals(key)) ||
                                                Arrays.stream(configurationWrapper.getMetaDatas().configValues()).anyMatch(intValue -> intValue.key().equals(key)))
                .map(Wrapper::getAddonKey)
                .findFirst();
    }

    private Optional<String> checkAdminCommands(String key) {
        return this.adminCommands.stream()
                .filter(configurationWrapper -> configurationWrapper.getMetaDatas().key().equals(key))
                .map(Wrapper::getAddonKey)
                .findFirst();
    }

    private Optional<String> checkCommands(String key) {
        return this.commands.stream()
                .filter(configurationWrapper -> configurationWrapper.getMetaDatas().key().equals(key))
                .map(Wrapper::getAddonKey)
                .findFirst();
    }

    private Optional<String> checkRoleCommands(String key) {
        return this.roleCommands.stream()
                .filter(configurationWrapper -> configurationWrapper.getMetaDatas().key().equals(key))
                .map(Wrapper::getAddonKey)
                .findFirst();
    }

    private Optional<String> checkEvents(String key) {
        return this.randomEvents.stream()
                .filter(configurationWrapper -> configurationWrapper.getMetaDatas().key().equals(key) ||
                                                Arrays.stream(configurationWrapper.getMetaDatas().configValues()).anyMatch(intValue -> intValue.key().equals(key)) ||
                                                Arrays.stream(configurationWrapper.getMetaDatas().configurations()).anyMatch(configuration -> configuration.config().key().equals(key)) ||
                                                Arrays.stream(configurationWrapper.getMetaDatas().timers()).anyMatch(timer -> timer.key().equals(key)))
                .map(Wrapper::getAddonKey)
                .findFirst();
    }

    private Optional<String> checkScenarios(String key) {
        return this.scenarios.stream()
                .filter(configurationWrapper -> configurationWrapper.getMetaDatas().key().equals(key) ||
                                                Arrays.stream(configurationWrapper.getMetaDatas().timers()).anyMatch(timer -> timer.key().equals(key)) ||
                                                Arrays.stream(configurationWrapper.getMetaDatas().configurations()).anyMatch(configuration -> configuration.config().key().equals(key)) ||
                                                Arrays.stream(configurationWrapper.getMetaDatas().configValues()).anyMatch(intValue -> intValue.key().equals(key)))
                .map(Wrapper::getAddonKey)
                .findFirst();
    }

    private Optional<String> checkTimers(String key) {
        return this.timers.stream()
                .filter(configurationWrapper -> configurationWrapper.getMetaDatas().key().equals(key))
                .map(Wrapper::getAddonKey)
                .findFirst();
    }

    private Optional<String> checkConfigurations(String key) {
        return this.configurations.stream()
                .filter(configurationWrapper -> configurationWrapper.getMetaDatas().config().key().equals(key) ||
                                                Arrays.stream(configurationWrapper.getMetaDatas().configValues()).anyMatch(intValue -> intValue.key().equals(key)) ||
                                                Arrays.stream(configurationWrapper.getMetaDatas().timers()).anyMatch(timer -> timer.key().equals(key)) ||
                                                Arrays.stream(configurationWrapper.getMetaDatas().configurations()).anyMatch(configurationBasic -> configurationBasic.key().equals(key)))
                .map(Wrapper::getAddonKey)
                .findFirst();
    }

    private Optional<String> checkRoles(String key) {
        return this.roles.stream()
                .filter(iRoleRoleWrapper -> iRoleRoleWrapper.getMetaDatas().key().equals(key) ||
                                            Arrays.stream(iRoleRoleWrapper.getMetaDatas().timers()).anyMatch(timer -> timer.key().equals(key)) ||
                                            Arrays.stream(iRoleRoleWrapper.getMetaDatas().configurations()).anyMatch(configuration -> configuration.config().key().equals(key)) ||
                                            Arrays.stream(iRoleRoleWrapper.getMetaDatas().configValues()).anyMatch(intValue -> intValue.key().equals(key)))
                .map(Wrapper::getAddonKey)
                .findFirst();
    }

    @Override
    public Set<Wrapper<IRole, Role>> getRolesRegister() {
        return this.roles;
    }

    @Override
    public Set<Wrapper<ILover, Lover>> getLoversRegister() {
        return this.lovers;
    }

    @Override
    public Set<Wrapper<ListenerWerewolf, Scenario>> getScenariosRegister() {
        return this.scenarios;
    }

    @Override
    public Set<Wrapper<?, Configuration>> getConfigsRegister() {
        return this.configurations;
    }

    @Override
    public Set<Wrapper<?, Timer>> getTimersRegister() {
        return this.timers;
    }

    @Override
    public Set<Wrapper<ICommand, PlayerCommand>> getPlayerCommandsRegister() {
        return this.commands;
    }

    @Override
    public Set<Wrapper<ICommandRole, RoleCommand>> getRoleCommandsRegister() {
        return this.roleCommands;
    }

    @Override
    public Set<Wrapper<ICommand, AdminCommand>> getAdminCommandsRegister() {
        return this.adminCommands;
    }

    @Override
    public Set<Wrapper<JavaPlugin, ModuleWerewolf>> getModulesRegister() {
        return this.modules;
    }

    @Override
    public Set<Wrapper<ListenerWerewolf, RandomEvent>> getRandomEventsRegister() {
        return this.randomEvents;
    }

    @Override
    public Optional<JavaPlugin> getAddon(String key) {
        return Optional.ofNullable(this.addons.get(key));
    }

    @Override
    public Optional<Category> getCategory(String key) {

        Optional<Category> category = Category.fromKey(key);

        if (category.isPresent()) {
            return category;
        }

        return this.roles.stream()
                .map(Wrapper::getMetaDatas)
                .filter(role -> role.key().equals(key))
                .findFirst()
                .map(Role::category);
    }

    @Override
    public Set<Wrapper<Event, StatisticsEvent>> getEventsClass() {
        return this.statisticsEvents;
    }
}
