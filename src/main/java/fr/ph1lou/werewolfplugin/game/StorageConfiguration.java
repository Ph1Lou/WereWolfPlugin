package fr.ph1lou.werewolfplugin.game;

import fr.ph1lou.werewolfapi.annotations.Configuration;
import fr.ph1lou.werewolfapi.game.IStorageConfiguration;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.utils.Wrapper;
import fr.ph1lou.werewolfplugin.Register;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Stream;

public class StorageConfiguration implements IStorageConfiguration {

    private final Map<String, Integer> timerValues;
    private final Map<String, Boolean> configValues;
    private final Map<String, Integer> loverCount;
    private final Map<String, Integer> roleCount;
    private final Map<String, Integer> values;
    private final Map<String, Boolean> scenarioValues;
    private final Map<String, Integer> randomEventsValues;
    private final transient Defaults<Integer> timerDefaults = new Defaults<>();
    private final transient Defaults<Boolean> configDefaults = new Defaults<>();
    private final transient Defaults<Integer> valueDefaults = new Defaults<>();
    private final transient Defaults<Boolean> scenarioDefaults = new Defaults<>();
    private final transient Defaults<Integer> probabilityDefaults = new Defaults<>();
    private transient String addonKey;
    private transient WereWolfAPI game;

    public StorageConfiguration() {
        this.timerValues = new HashMap<>();
        this.configValues = new HashMap<>();
        this.loverCount = new HashMap<>();
        this.roleCount = new HashMap<>();
        this.scenarioValues = new HashMap<>();
        this.randomEventsValues = new HashMap<>();
        this.values = new HashMap<>();
    }

    public StorageConfiguration setAddonKey(String addonKey, WereWolfAPI game) {
        this.addonKey = addonKey;
        this.game = game;
        return this;
    }

    @Override
    public void switchConfigValue(String key) {
        configValues.put(key, !isConfigActive(key));
    }

    @Override
    public void switchScenarioValue(String key) {
        scenarioValues.put(key, !isScenarioActive(key));
    }

    @Override
    public void removeOneRole(String key) {
        if (getRoleCount(key) > 0) {
            roleCount.put(key, getRoleCount(key) - 1);
        }
    }

    @Override
    public void addOneRole(String key) {
        roleCount.put(key, getRoleCount(key) + 1);
    }

    @Override
    public void setRole(String key, int i) {
        roleCount.put(key, i);
    }

    public void decreaseTimer(String key) {
        timerValues.put(key, getTimerValue(key) - 1);
    }

    @Override
    public void moveTimer(String key, int i) {
        if (getTimerValue(key) + i >= 0) {
            timerValues.put(key, getTimerValue(key) + i);
        }
    }

    @Override
    public void setConfig(String key, boolean value) {
        configValues.put(key, value);
    }

    @Override
    public void setScenario(String key, boolean value) {
        scenarioValues.put(key, value);
    }

    @Override
    public void setValue(String key, int value) {
        this.values.put(key, value);
    }

    @Override
    public void setProbability(String key, int probability) {
        randomEventsValues.put(key, probability);
    }

    @Override
    public void setTimerValue(String key, int value) {
        timerValues.put(key, value);
    }

    @Override
    public int getRoleCount(String key) {
        return roleCount.getOrDefault(key, 0);
    }

    @Override
    public int getLoverCount(String key) {
        return this.loverCount.getOrDefault(key, 0);
    }

    @Override
    public void setLoverCount(String key, int i) {
        this.loverCount.put(key, i);
    }

    @Override
    public void addOneLover(String key) {
        this.loverCount.put(key, this.loverCount.getOrDefault(key, 0) + 1);
    }

    @Override
    public void removeOneLover(String key) {
        this.loverCount.put(key, this.loverCount.getOrDefault(key, 0) - 1);
    }

    @Override
    public void resetSwitchMeetUp() {
        this.timerValues.clear();
        this.configValues.clear();
        this.scenarioValues.clear();
        this.values.clear();
    }

    @Override
    public boolean isScenarioActive(String key) {
        return getOrSearch(this.scenarioValues, this.scenarioDefaults, key, this::searchScenarioDefault);
    }

    private boolean searchScenarioDefault(String key) {
        return Register.get().getScenariosRegister()
                        .stream()
                        .filter(timerWrapper -> timerWrapper.getAddonKey().equals(this.addonKey))
                        .filter(scenarioRegister -> scenarioRegister.getMetaDatas().key().equals(key))
                        .findFirst()
                        .map(ListenerWerewolfScenarioWrapper -> this.getDefaultValue(ListenerWerewolfScenarioWrapper.getMetaDatas().defaultValue(),
                                ListenerWerewolfScenarioWrapper.getMetaDatas().meetUpValue()))
                        .orElse(false);
    }

    @Override
    public int getTimerValue(String key) {
        return getOrSearch(this.timerValues, this.timerDefaults, key, this::searchTimerDefault);
    }

    private int searchTimerDefault(String key) {
        return Register.get().getTimersRegister()
                .stream()
                .filter(timerWrapper -> timerWrapper.getAddonKey().equals(this.addonKey))
                .filter(timerRegister -> timerRegister.getMetaDatas().key().equals(key))
                .map(timerWrapper -> this.getDefaultValue(timerWrapper.getMetaDatas().defaultValue(), timerWrapper.getMetaDatas().meetUpValue()))
                .findFirst()
                .orElseGet(() -> Register.get().getRolesRegister()
                        .stream()
                        .filter(roleRoleWrapper -> roleRoleWrapper.getAddonKey().equals(this.addonKey))
                        .flatMap(iRoleRoleWrapper -> Stream.of(iRoleRoleWrapper.getMetaDatas().timers()))
                        .filter(timer -> timer.key().equals(key))
                        .map(timer -> this.getDefaultValue(timer.defaultValue(), timer.meetUpValue()))
                        .findFirst()
                        .orElseGet(() -> Register.get().getRandomEventsRegister()
                                .stream()
                                .filter(roleRoleWrapper -> roleRoleWrapper.getAddonKey().equals(this.addonKey))
                                .flatMap(eventWrapper -> Stream.of(eventWrapper.getMetaDatas().timers()))
                                .filter(timer -> timer.key().equals(key))
                                .map(timer -> this.getDefaultValue(timer.defaultValue(), timer.meetUpValue()))
                                .findFirst()
                                .orElseGet(() -> Register.get().getLoversRegister()
                                        .stream()
                                        .filter(loverLoverWrapper -> loverLoverWrapper.getAddonKey().equals(this.addonKey))
                                        .flatMap(loverLoverWrapper -> Stream.of(loverLoverWrapper.getMetaDatas().timers()))
                                        .filter(timer -> timer.key().equals(key))
                                        .map(timer -> this.getDefaultValue(timer.defaultValue(), timer.meetUpValue()))
                                        .findFirst()
                                        .orElseGet(() -> Register.get().getConfigsRegister()
                                                .stream()
                                                .filter(configurationWrapper -> configurationWrapper.getAddonKey().equals(this.addonKey))
                                                .flatMap(configurationWrapper -> Stream.of(configurationWrapper.getMetaDatas().timers()))
                                                .filter(timer -> timer.key().equals(key))
                                                .map(timer -> this.getDefaultValue(timer.defaultValue(), timer.meetUpValue()))
                                                .findFirst()
                                                .orElseGet(() -> Register.get().getScenariosRegister()
                                                        .stream()
                                                        .filter(managerScenarioWrapper -> managerScenarioWrapper.getAddonKey().equals(this.addonKey))
                                                        .flatMap(managerScenarioWrapper -> Stream.of(managerScenarioWrapper.getMetaDatas().timers()))
                                                        .filter(timer -> timer.key().equals(key))
                                                        .map(timer -> this.getDefaultValue(timer.defaultValue(), timer.meetUpValue()))
                                                        .findFirst()
                                                        .orElse(0))))));
    }

    @Override
    public boolean isConfigActive(String key) {
        return getOrSearch(this.configValues, this.configDefaults, key, this::searchConfigDefault);
    }

    private boolean searchConfigDefault(String key) {
        return Register.get().getConfigsRegister()
                .stream()
                .filter(timerWrapper -> timerWrapper.getAddonKey().equals(this.addonKey))
                .map(Wrapper::getMetaDatas)
                .map(Configuration::config)
                .filter(configRegister -> configRegister.key().equals(key))
                .findFirst().map(configurationWrapper -> this.getDefaultValue(configurationWrapper.defaultValue(),
                        configurationWrapper.meetUpValue()))
                .orElseGet(() -> Register.get().getRolesRegister()
                        .stream()
                        .filter(roleRoleWrapper -> roleRoleWrapper.getAddonKey().equals(this.addonKey))
                        .map(Wrapper::getMetaDatas)
                        .flatMap(iRoleRoleWrapper -> Stream.of(iRoleRoleWrapper.configurations()))
                        .map(Configuration::config)
                        .filter(configuration -> configuration.key().equals(key))
                        .map(configuration -> this.getDefaultValue(configuration.defaultValue(), configuration.meetUpValue()))
                        .findFirst()
                        .orElseGet(() -> Register.get().getRandomEventsRegister()
                                .stream()
                                .filter(roleRoleWrapper -> roleRoleWrapper.getAddonKey().equals(this.addonKey))
                                .map(Wrapper::getMetaDatas)
                                .flatMap(iRoleRoleWrapper -> Stream.of(iRoleRoleWrapper.configurations()))
                                .map(Configuration::config)
                                .filter(configuration -> configuration.key().equals(key))
                                .map(configuration -> this.getDefaultValue(configuration.defaultValue(), configuration.meetUpValue()))
                                .findFirst()
                                .orElseGet(() -> Register.get().getLoversRegister()
                                        .stream()
                                        .filter(roleRoleWrapper -> roleRoleWrapper.getAddonKey().equals(this.addonKey))
                                        .map(Wrapper::getMetaDatas)
                                        .flatMap(iRoleRoleWrapper -> Stream.of(iRoleRoleWrapper.configurations()))
                                        .map(Configuration::config)
                                        .filter(configuration -> configuration.key().equals(key))
                                        .map(configuration -> this.getDefaultValue(configuration.defaultValue(), configuration.meetUpValue()))
                                        .findFirst()
                                        .orElseGet(() -> Register.get().getScenariosRegister()
                                                .stream()
                                                .filter(managerScenarioWrapper -> managerScenarioWrapper.getAddonKey().equals(this.addonKey))
                                                .map(Wrapper::getMetaDatas)
                                                .flatMap(iRoleRoleWrapper -> Stream.of(iRoleRoleWrapper.configurations()))
                                                .map(Configuration::config)
                                                .filter(configuration -> configuration.key().equals(key))
                                                .map(configuration -> this.getDefaultValue(configuration.defaultValue(), configuration.meetUpValue()))
                                                .findFirst()
                                                .orElseGet(() -> Register.get().getConfigsRegister()
                                                        .stream()
                                                        .filter(managerScenarioWrapper -> managerScenarioWrapper.getAddonKey().equals(this.addonKey))
                                                        .map(Wrapper::getMetaDatas)
                                                        .flatMap(configurationWrapper -> Stream.of(configurationWrapper.configurations()))
                                                        .filter(configuration -> configuration.key().equals(key))
                                                        .map(configuration -> this.getDefaultValue(configuration.defaultValue(), configuration.meetUpValue()))
                                                        .findFirst()
                                                        .orElse(false))))));
    }

    @Override
    public int getProbability(String key) {
        return getOrSearch(this.randomEventsValues, this.probabilityDefaults, key, this::searchProbabilityDefault);
    }

    private int searchProbabilityDefault(String key) {
        return Register.get().getRandomEventsRegister().stream()
                .filter(timerWrapper -> timerWrapper.getAddonKey().equals(this.addonKey))
                .filter(randomEventRegister -> randomEventRegister.getMetaDatas().key().equals(key))
                .findFirst()
                .map(ListenerWerewolfEventWrapper -> this.getDefaultValue(ListenerWerewolfEventWrapper.getMetaDatas().defaultValue(),
                        ListenerWerewolfEventWrapper.getMetaDatas().meetUpValue()))
                .orElse(0);
    }

    @Override
    public int getValue(String key) {
        return getOrSearch(this.values, this.valueDefaults, key, this::searchValueDefault);
    }

    private int searchValueDefault(String key) {
        return Register.get().getRolesRegister()
                .stream()
                .filter(timerWrapper -> timerWrapper.getAddonKey().equals(this.addonKey))
                .flatMap(timerWrapper -> Stream.of(timerWrapper.getMetaDatas().configValues()))
                .filter(intValue -> intValue.key().equals(key))
                .map(intValue -> this.getDefaultValue(intValue.defaultValue(), intValue.meetUpValue()))
                .findFirst()
                .orElseGet(() -> Register.get().getConfigsRegister()
                        .stream()
                        .filter(roleRoleWrapper -> roleRoleWrapper.getAddonKey().equals(this.addonKey))
                        .flatMap(iRoleRoleWrapper -> Stream.of(iRoleRoleWrapper.getMetaDatas().configValues()))
                        .filter(intValue -> intValue.key().equals(key))
                        .map(intValue -> this.getDefaultValue(intValue.defaultValue(), intValue.meetUpValue()))
                        .findFirst()
                        .orElseGet(() -> Register.get().getRandomEventsRegister()
                                .stream()
                                .filter(roleRoleWrapper -> roleRoleWrapper.getAddonKey().equals(this.addonKey))
                                .flatMap(eventWrapper -> Stream.of(eventWrapper.getMetaDatas().configValues()))
                                .filter(intValue -> intValue.key().equals(key))
                                .map(intValue -> this.getDefaultValue(intValue.defaultValue(), intValue.meetUpValue()))
                                .findFirst()
                                .orElseGet(() -> Register.get().getLoversRegister()
                                        .stream()
                                        .filter(roleRoleWrapper -> roleRoleWrapper.getAddonKey().equals(this.addonKey))
                                        .flatMap(eventWrapper -> Stream.of(eventWrapper.getMetaDatas().configValues()))
                                        .filter(intValue -> intValue.key().equals(key))
                                        .map(intValue -> this.getDefaultValue(intValue.defaultValue(), intValue.meetUpValue()))
                                        .findFirst()
                                        .orElseGet(() -> Register.get().getScenariosRegister()
                                                .stream()
                                                .filter(roleRoleWrapper -> roleRoleWrapper.getAddonKey().equals(this.addonKey))
                                                .flatMap(eventWrapper -> Stream.of(eventWrapper.getMetaDatas().configValues()))
                                                .filter(intValue -> intValue.key().equals(key))
                                                .map(intValue -> this.getDefaultValue(intValue.defaultValue(), intValue.meetUpValue()))
                                                .findFirst()
                                                .orElseGet(() -> Register.get().getModulesRegister()
                                                        .stream()
                                                        .filter(roleRoleWrapper -> roleRoleWrapper.getMetaDatas().key().equals(this.addonKey))
                                                        .flatMap(eventWrapper -> Stream.of(eventWrapper.getMetaDatas().configValues()))
                                                        .filter(intValue -> intValue.key().equals(key))
                                                        .map(intValue -> this.getDefaultValue(intValue.defaultValue(), intValue.meetUpValue()))
                                                        .findFirst()
                                                        .orElse(0))))));
    }

    /**
     * Valeur choisie dans la configuration, sinon valeur par défaut. Ces lectures ont lieu des centaines de fois par
     * seconde : la valeur par défaut, qui demande de parcourir les annotations, n'est cherchée qu'une fois.
     */
    private <T> T getOrSearch(Map<String, T> values, Defaults<T> defaults, String key, Function<String, T> search) {
        T value = values.get(key);
        return value != null ? value : defaults.get(key, game.getConfig().isMeetUp(), search);
    }

    public String getAddonKey() {
        return addonKey;
    }

    private <T> T getDefaultValue(T value, T meetupValue) {
        if (game.getConfig().isMeetUp()) {
            return meetupValue;
        }
        return value;
    }

    /**
     * Valeurs par défaut déjà cherchées ; elles ne changent pas en cours d'exécution, mais diffèrent en mode MeetUp.
     * ConcurrentHashMap : le chat lit aussi la configuration, hors du fil du serveur.
     */
    private static class Defaults<T> {
        private final Map<String, T> normal = new ConcurrentHashMap<>();
        private final Map<String, T> meetUp = new ConcurrentHashMap<>();

        private T get(String key, boolean isMeetUp, Function<String, T> search) {
            Map<String, T> known = isMeetUp ? this.meetUp : this.normal;
            T value = known.get(key);
            if (value == null) {
                value = search.apply(key);
                known.put(key, value);
            }
            return value;
        }
    }
}
