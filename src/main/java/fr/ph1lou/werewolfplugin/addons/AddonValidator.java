package fr.ph1lou.werewolfplugin.addons;

import fr.ph1lou.werewolfapi.annotations.AdminCommand;
import fr.ph1lou.werewolfapi.annotations.Configuration;
import fr.ph1lou.werewolfapi.annotations.ConfigurationBasic;
import fr.ph1lou.werewolfapi.annotations.IntValue;
import fr.ph1lou.werewolfapi.annotations.Lover;
import fr.ph1lou.werewolfapi.annotations.ModuleWerewolf;
import fr.ph1lou.werewolfapi.annotations.PlayerCommand;
import fr.ph1lou.werewolfapi.annotations.RandomEvent;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.annotations.RoleCommand;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.annotations.Timer;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.registers.IRegisterManager;
import fr.ph1lou.werewolfapi.utils.Wrapper;
import org.bukkit.event.Event;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Vérifie les déclarations d'un addon au démarrage, pour que son auteur soit prévenu avant la partie.
 */
public final class AddonValidator {

    private final Map<String, Class<?>> keys = new HashMap<>();

    /**
     * Une classe refusée n'aurait de toute façon jamais fonctionné : elle ne peut pas être créée,
     * ou sa clé est déjà prise.
     *
     * @return la raison du refus, ou {@code null} si la classe est acceptée
     */
    @Nullable
    public String refuse(Class<?> clazz) {

        String kind;
        String key;
        Class<?>[] parameters = {};
        boolean instantiated = true;

        if (clazz.getAnnotation(Role.class) != null) {
            kind = "role";
            key = clazz.getAnnotation(Role.class).key();
            parameters = new Class<?>[]{WereWolfAPI.class, IPlayerWW.class};
        } else if (clazz.getAnnotation(Scenario.class) != null) {
            kind = "scenario";
            key = clazz.getAnnotation(Scenario.class).key();
            parameters = new Class<?>[]{WereWolfAPI.class};
        } else if (clazz.getAnnotation(RandomEvent.class) != null) {
            kind = "random event";
            key = clazz.getAnnotation(RandomEvent.class).key();
            parameters = new Class<?>[]{WereWolfAPI.class};
        } else if (clazz.getAnnotation(Configuration.class) != null) {
            kind = "configuration";
            key = clazz.getAnnotation(Configuration.class).config().key();
            parameters = new Class<?>[]{WereWolfAPI.class};
            instantiated = ListenerWerewolf.class.isAssignableFrom(clazz);
        } else if (clazz.getAnnotation(Timer.class) != null) {
            kind = "timer";
            key = clazz.getAnnotation(Timer.class).key();
            parameters = new Class<?>[]{WereWolfAPI.class};
            instantiated = ListenerWerewolf.class.isAssignableFrom(clazz);
        } else if (clazz.getAnnotation(PlayerCommand.class) != null) {
            kind = "player command";
            key = clazz.getAnnotation(PlayerCommand.class).key();
        } else if (clazz.getAnnotation(RoleCommand.class) != null) {
            kind = "role command";
            key = clazz.getAnnotation(RoleCommand.class).key();
        } else if (clazz.getAnnotation(AdminCommand.class) != null) {
            kind = "admin command";
            key = clazz.getAnnotation(AdminCommand.class).key();
        } else if (clazz.getAnnotation(Lover.class) != null) {
            kind = "lover";
            key = clazz.getAnnotation(Lover.class).key();
            instantiated = false; // créé par l'addon lui-même
        } else {
            return null;
        }

        if (instantiated) {
            String problem = constructorProblem(clazz, parameters);
            if (problem != null) {
                return String.format("%s %s: %s", kind, key, problem);
            }
        }

        Class<?> other = this.keys.putIfAbsent(kind + " " + key, clazz);
        if (other != null) {
            return String.format("%s %s: this key is already used by %s", kind, key, other.getName());
        }
        return null;
    }

    @Nullable
    private static String constructorProblem(Class<?> clazz, Class<?>... parameters) {

        if (Modifier.isAbstract(clazz.getModifiers())) {
            return "the class is abstract";
        }
        if (Modifier.isPrivate(clazz.getModifiers())
                || !Modifier.isPublic(clazz.getModifiers()) && !Modifier.isProtected(clazz.getModifiers())) {
            return "the class must be public";
        }
        try {
            clazz.getConstructor(parameters);
            return null;
        } catch (NoSuchMethodException e) {
            return String.format("a public constructor (%s) is required",
                    Arrays.stream(parameters).map(Class::getSimpleName).collect(Collectors.joining(", ")));
        }
    }

    /**
     * Déclarations acceptées mais sans doute fausses. À appeler quand tous les modules sont enregistrés,
     * car un addon peut citer les rôles d'un autre.
     */
    public static List<String> check(IRegisterManager register, ModuleWerewolf module) {
        return new Check(register, module).run();
    }

    private static final class Check {

        private final List<String> problems = new ArrayList<>();
        private final Set<String> nestedKeys = new HashSet<>();
        private final IRegisterManager register;
        private final ModuleWerewolf module;
        private final Set<String> prefixes;
        private final Set<String> roles;
        private final Set<String> scenarios;
        private final Set<String> configurations;
        private final Set<String> timers = new HashSet<>();

        private Check(IRegisterManager register, ModuleWerewolf module) {
            this.register = register;
            this.module = module;
            this.prefixes = register.getModulesRegister().stream()
                    .map(w -> prefix(w.getAddonKey())).collect(Collectors.toSet());
            this.roles = register.getRolesRegister().stream()
                    .map(w -> w.getMetaDatas().key()).collect(Collectors.toSet());
            this.scenarios = register.getScenariosRegister().stream()
                    .map(w -> w.getMetaDatas().key()).collect(Collectors.toSet());
            this.configurations = register.getConfigsRegister().stream()
                    .map(w -> w.getMetaDatas().config().key()).collect(Collectors.toSet());
            register.getConfigsRegister().forEach(w -> Arrays.stream(w.getMetaDatas().configurations())
                    .map(ConfigurationBasic::key).forEach(this.configurations::add));
            register.getTimersRegister().forEach(w -> this.timers.add(w.getMetaDatas().key()));
            register.getRolesRegister().forEach(w -> this.addTimers(w.getMetaDatas().timers()));
            register.getScenariosRegister().forEach(w -> this.addTimers(w.getMetaDatas().timers()));
            register.getConfigsRegister().forEach(w -> this.addTimers(w.getMetaDatas().timers()));
            register.getRandomEventsRegister().forEach(w -> this.addTimers(w.getMetaDatas().timers()));
            register.getLoversRegister().forEach(w -> this.addTimers(w.getMetaDatas().timers()));
        }

        private void addTimers(Timer[] declared) {
            Arrays.stream(declared).map(Timer::key).forEach(this.timers::add);
        }

        private boolean isMine(Wrapper<?, ?> wrapper) {
            return wrapper.getAddonKey().equals(this.module.key());
        }

        private List<String> run() {

            this.key(this.module.key());
            this.values(this.module.key(), this.module.configValues());

            this.register.getRolesRegister().stream().filter(this::isMine).forEach(w -> {
                Role role = w.getMetaDatas();
                this.key(role.key());
                this.nested(role.key(), role.timers(), role.configValues(), role.configurations());
                this.required(role.key(), role.requireRoles(), role.incompatibleRoles());
            });
            this.register.getLoversRegister().stream().filter(this::isMine).forEach(w -> {
                Lover lover = w.getMetaDatas();
                this.key(lover.key());
                this.nested(lover.key(), lover.timers(), lover.configValues(), lover.configurations());
                this.required(lover.key(), lover.requireRoles(), lover.incompatibleRoles());
            });
            this.register.getScenariosRegister().stream().filter(this::isMine).forEach(w -> {
                Scenario scenario = w.getMetaDatas();
                this.key(scenario.key());
                this.nested(scenario.key(), scenario.timers(), scenario.configValues(), scenario.configurations());
                this.incompatible(scenario.key(), "scenario", scenario.incompatibleScenarios(), this.scenarios);
            });
            this.register.getRandomEventsRegister().stream().filter(this::isMine).forEach(w -> {
                RandomEvent event = w.getMetaDatas();
                this.key(event.key());
                this.nested(event.key(), event.timers(), event.configValues(), event.configurations());
                if (!isPercentage(event.defaultValue()) || !isPercentage(event.meetUpValue())) {
                    this.add("%s: defaultValue and meetUpValue are percentages, between 0 and 100", event.key());
                }
            });
            this.register.getConfigsRegister().stream().filter(this::isMine).forEach(w -> {
                Configuration configuration = w.getMetaDatas();
                String key = configuration.config().key();
                this.key(key);
                this.nested(key, configuration.timers(), configuration.configValues(), new Configuration[0]);
                Arrays.stream(configuration.configurations()).forEach(c -> this.nestedKey(key, "configuration", c.key()));
                this.incompatible(key, "configuration", configuration.config().incompatibleConfigs(), this.configurations);
            });
            this.register.getTimersRegister().stream().filter(this::isMine)
                    .forEach(w -> this.nested(w.getMetaDatas().key(), new Timer[]{w.getMetaDatas()}, new IntValue[0], new Configuration[0]));
            this.register.getPlayerCommandsRegister().stream().filter(this::isMine).forEach(w -> this.key(w.getMetaDatas().key()));
            this.register.getAdminCommandsRegister().stream().filter(this::isMine).forEach(w -> this.key(w.getMetaDatas().key()));
            this.register.getRoleCommandsRegister().stream().filter(this::isMine).forEach(w -> {
                String key = w.getMetaDatas().key();
                this.key(key);
                Arrays.stream(w.getMetaDatas().roleKeys())
                        .filter(role -> this.isMissing(role, this.roles))
                        .forEach(role -> this.add("%s: no role has the key %s, given in roleKeys", key, role));
            });
            return this.problems;
        }

        private void nested(String owner, Timer[] timers, IntValue[] values, Configuration[] configurations) {
            for (Timer timer : timers) {
                this.nestedKey(owner, "timer", timer.key());
                this.timer(timer);
            }
            this.values(owner, values);
            for (Configuration configuration : configurations) {
                this.nestedKey(owner, "configuration", configuration.config().key());
            }
        }

        private void values(String owner, IntValue[] values) {
            for (IntValue value : values) {
                this.nestedKey(owner, "value", value.key());
                if (value.step() <= 0) {
                    this.add("%s: step must be positive, otherwise the value can't be changed in the menu", value.key());
                }
            }
        }

        private void timer(Timer timer) {
            if (timer.defaultValue() < 0 || timer.meetUpValue() < 0) {
                this.add("%s: a timer can't start below 0, it would never fire", timer.key());
            }
            if (timer.step() <= 0) {
                this.add("%s: step must be positive, otherwise the timer can't be changed in the menu", timer.key());
            }
            if (!timer.decrementAfterTimer().isEmpty() && this.isMissing(timer.decrementAfterTimer(), this.timers)) {
                this.add("%s: no timer has the key %s, given in decrementAfterTimer", timer.key(), timer.decrementAfterTimer());
            }
            if (!timer.onZero().equals(Event.class)) {
                String problem = constructorProblem(timer.onZero());
                if (problem != null) {
                    this.add("%s: the event %s can't be fired when the timer ends, %s",
                            timer.key(), timer.onZero().getName(), problem);
                }
            }
        }

        private void required(String key, String[] required, String[] incompatible) {
            for (String role : required) {
                if (!this.roles.contains(role)) {
                    this.add("%s: no role has the key %s, given in requireRoles: it can never be selected", key, role);
                } else if (role.equals(key) || Arrays.asList(incompatible).contains(role)) {
                    this.add("%s: %s can't be required, it can never be selected", key, role);
                }
            }
            this.incompatible(key, "role", incompatible, this.roles);
        }

        private void incompatible(String key, String kind, String[] incompatible, Set<String> known) {
            Arrays.stream(incompatible)
                    .filter(other -> this.isMissing(other, known))
                    .forEach(other -> this.add("%s: incompatible with the %s %s, which doesn't exist", key, kind, other));
        }

        /** Une clé d'un addon qui n'est pas installé est normale. */
        private boolean isMissing(String key, Set<String> known) {
            return !known.contains(key) && this.prefixes.contains(prefix(key));
        }

        private void nestedKey(String owner, String kind, String key) {
            this.key(key);
            if (!prefix(key).equals(prefix(this.module.key()))) {
                this.add("%s: the %s key %s must start with '%s.'", owner, kind, key, prefix(this.module.key()));
            }
            if (!this.nestedKeys.add(kind + " " + key)) {
                this.add("%s: the %s key %s is declared several times", owner, kind, key);
            }
        }

        private void key(String key) {
            if (!key.equals(key.toLowerCase(Locale.ROOT))) {
                this.add("%s: keys must be in lower case, otherwise their text is not found", key);
            }
        }

        private void add(String message, Object... arguments) {
            this.problems.add(String.format(message, arguments));
        }

        private static boolean isPercentage(int value) {
            return value >= 0 && value <= 100;
        }

        private static String prefix(String key) {
            return key.split("\\.")[0];
        }
    }
}
