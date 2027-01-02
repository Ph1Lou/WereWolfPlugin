package fr.ph1lou.werewolfplugin;

import fr.minuskube.inv.InventoryManager;
import fr.ph1lou.werewolfapi.GetWereWolfAPI;
import fr.ph1lou.werewolfapi.addons.IAddonGuard;
import fr.ph1lou.werewolfapi.annotations.Author;
import fr.ph1lou.werewolfapi.annotations.ModuleWerewolf;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.events.ActionBarEvent;
import fr.ph1lou.werewolfapi.events.game.game_cycle.StopEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.registers.IRegisterManager;
import fr.ph1lou.werewolfapi.statistics.impl.GameReview;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import fr.ph1lou.werewolfplugin.addons.AddonGuard;
import fr.ph1lou.werewolfplugin.commands.Admin;
import fr.ph1lou.werewolfplugin.commands.Command;
import fr.ph1lou.werewolfplugin.game.GameManager;
import fr.ph1lou.werewolfplugin.game.MapManager;
import fr.ph1lou.werewolfplugin.statistiks.GamePublisher;
import fr.ph1lou.werewolfplugin.statistiks.StatisticsEvents;
import fr.ph1lou.werewolfplugin.statistiks.StatistiksUtils;
import org.bukkit.Bukkit;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@ModuleWerewolf(key = Main.KEY,
        loreKeys = "werewolf.description_plugin",
        item = UniversalMaterial.ANVIL,
        defaultLanguage = "fr_FR",
        authors = @Author(uuid = "056be797-2a0b-4807-9af5-37faf5384396",
                name = "Ph1Lou"))
public class Main extends JavaPlugin implements GetWereWolfAPI {

    public static final String KEY = "werewolf.name";
    private final InventoryManager invManager = new InventoryManager(this);
    private WereWolfAPI currentGame;
    private Register registerManager;
    private StatisticsEvents statisticsEvents;
    private AddonGuard addonGuard;

    public static Main get() {
        return getPlugin(Main.class);
    }

    @Override
    public InventoryManager getInvManager() {
        return invManager;
    }

    @Override
    public List<GameReview> loadPreviousGames() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.addonGuard = this.createAddonGuard();
        // BukkitUtils s'en sert pour isoler les écouteurs et les tâches des addons.
        Bukkit.getServicesManager().register(IAddonGuard.class, this.addonGuard, this, ServicePriority.Normal);
        Bukkit.getServicesManager()
                .register(GetWereWolfAPI.class,
                        this,
                        this,
                        ServicePriority.Normal);
        this.invManager.init();

        Bukkit.getScheduler().scheduleSyncDelayedTask(this, () -> {
            this.registerManager = new Register(this); //to do before all things who need register
            this.statisticsEvents = new StatisticsEvents(this);
            BukkitUtils.registerListener(this.statisticsEvents);
            Objects.requireNonNull(getCommand("a")).setExecutor(new Admin(this));
            Objects.requireNonNull(getCommand("ww")).setExecutor(new Command(this));
            GameManager.createGame(this, wereWolfAPI -> this.currentGame = wereWolfAPI);
            MapManager mapManager = (MapManager) currentGame.getMapManager();
            mapManager.init(); //first game only
            Bukkit.getScheduler().scheduleSyncRepeatingTask(this, () -> Bukkit.getOnlinePlayers()
                    .forEach(player -> {
                        ActionBarEvent actionBarEvent = new ActionBarEvent(player.getUniqueId());
                        GameEvents.call(actionBarEvent);
                        VersionUtils.getVersionUtils().sendActionBar(player, actionBarEvent.getActionBar().toString());
                    }), 0, 4);
        });
        StatistiksUtils.loadContributors();
        GamePublisher.announce(this);
    }

    @Override
    public void onDisable() {
        GameEvents.call(new StopEvent(this.currentGame));
    }

    @Override
    public void onLoad() {
        Replacer.replaceBiomes();
    }

    @Override
    public WereWolfAPI getWereWolfAPI() {
        return currentGame;
    }

    @Override
    public IRegisterManager getRegisterManager() {
        return this.registerManager;
    }

    private AddonGuard createAddonGuard() {
        Set<ClassLoader> trusted = new HashSet<>(Arrays.asList(Main.class.getClassLoader(), Bukkit.class.getClassLoader()));
        return new AddonGuard(Bukkit.getLogger(), trusted,
                getConfig().getInt("addons.errors_before_suspension"),
                getConfig().getInt("addons.suspension_seconds"),
                getConfig().getInt("addons.slow_call_ms"),
                getConfig().getInt("addons.slow_second_ms"),
                // Au tick suivant : un événement peut être asynchrone.
                (addon, element) -> {
                    if (isEnabled()) {
                        Bukkit.getScheduler().scheduleSyncDelayedTask(this, () -> this.alertSuspension(addon, element));
                    }
                });
    }

    private void alertSuspension(String addon, String element) {
        this.currentGame.getModerationManager()
                .alertHostsAndModerators(this.currentGame.translate(Prefix.ORANGE, "werewolf.addons.suspended",
                        Formatter.format("&addon&", addon),
                        Formatter.format("&element&", element)));
    }

    public void createGame() {
        GameManager.createGame(this, wereWolfAPI -> this.currentGame = wereWolfAPI);
    }

    public StatisticsEvents getStatisticsEvents() {
        return this.statisticsEvents;
    }
}

