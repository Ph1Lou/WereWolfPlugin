package fr.ph1lou.werewolfplugin.roles.villagers;


import fr.ph1lou.werewolfapi.enums.Camp;
import java.util.stream.Stream;
import fr.ph1lou.werewolfapi.annotations.Configuration;
import fr.ph1lou.werewolfapi.annotations.ConfigurationBasic;
import fr.ph1lou.werewolfapi.annotations.IntValue;
import fr.ph1lou.werewolfapi.annotations.RequireAbility;
import fr.ph1lou.werewolfapi.annotations.RequireAlive;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.annotations.Timer;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.FinalDeathEvent;
import fr.ph1lou.werewolfapi.events.roles.twin.AutoTwinEvent;
import fr.ph1lou.werewolfapi.events.roles.twin.TwinCampEvent;
import fr.ph1lou.werewolfapi.events.roles.twin.TwinRevealEvent;
import fr.ph1lou.werewolfapi.events.roles.twin.TwinRoleEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.impl.RoleImpl;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import fr.ph1lou.werewolfplugin.Main;
import fr.ph1lou.werewolfplugin.effects.PlayerEffectType;
import fr.ph1lou.werewolfplugin.effects.PlayerEffects;
import fr.ph1lou.werewolfplugin.utils.EveryOtherDay;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Role(key = RoleBase.TWIN,
        category = Category.VILLAGER,
        attribute = RoleAttribute.VILLAGER,
        defaultAura = Aura.LIGHT,
        requireDouble = true,
        timers = { @Timer(key = TimerBase.TWIN_DURATION,
                defaultValue = 25 * 60, meetUpValue = 300,
                decrementAfterRole = true,
                onZero = AutoTwinEvent.class) },
        configValues = { @IntValue(key = IntValueBase.TWIN_DISTANCE,
                defaultValue = 50,
                meetUpValue = 50, step = 5, item = UniversalMaterial.GREEN_WOOL) },
        configurations = @Configuration(config = @ConfigurationBasic(key = ConfigBase.TWIN_EVERY_OTHER_DAY, defaultValue = true)))
public class Twin extends RoleImpl {

    private final EveryOtherDay everyOtherDay = new EveryOtherDay(ConfigBase.TWIN_EVERY_OTHER_DAY);

    @Nullable
    private List<IPlayerWW> twinList;

    private static final float DEFAULT_WALK_SPEED = 0.2f;
    private int informationNumber = 0;
    private boolean rageActive = false;

    public Twin(WereWolfAPI api, IPlayerWW playerWW) {
        super(api, playerWW);
    }


    @Override
    public @NotNull String getDescription() {
        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.twin.description",
                        Formatter.number(game.getConfig().getValue(IntValueBase.TWIN_DISTANCE)),
                        Formatter.format("&number2&", game.getConfig().getValue(IntValueBase.TWIN_DISTANCE) * 2)))
                .setEffects(game.translate("werewolf.roles.twin.effects", Formatter.number(game.getConfig().getValue(IntValueBase.TWIN_DISTANCE))))
                .setPower(this.twinList == null ?
                        game.translate("werewolf.roles.twin.timer", Formatter.timer(game, TimerBase.TWIN_DURATION))
                        : game.translate("werewolf.roles.twin.twin_list", Formatter.format("&list&", this.twinList
                        .stream()
                        .map(IPlayerWW::getName)
                        .collect(Collectors.joining(", "))))
                )
                .build();
    }

    @EventHandler
    public void onTwinReveal(AutoTwinEvent event) {

        this.twinList = game.getPlayersWW()
                .stream()
                .filter(playerWW -> playerWW.getRole().isKey(RoleBase.TWIN))
                .filter(playerWW -> !playerWW.equals(this.getPlayerWW()))
                .collect(Collectors.toList());

        TwinRevealEvent twinRevealEvent = new TwinRevealEvent(this.getPlayerWW(), new HashSet<>(this.twinList));

        Bukkit.getPluginManager().callEvent(twinRevealEvent);

        if (twinRevealEvent.isCancelled()) {
            this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
            return;
        }

        this.getPlayerWW().sendMessageWithKey(Prefix.BLUE, "werewolf.roles.twin.twin_list",
                Formatter.format("&list&", this.twinList
                        .stream()
                        .map(IPlayerWW::getName)
                        .collect(Collectors.joining(", "))));
    }

    @Override
    public void recoverPower() {
    }

    @EventHandler
    @RequireAbility
    @RequireAlive
    public void onTwinDeath(FinalDeathEvent event) {

        if (event.getPlayerWW().equals(this.getPlayerWW())) {
            return;
        }

        if (!event.getPlayerWW().getRole().isKey(RoleBase.TWIN)) {
            return;
        }

        this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.roles.twin.death", Formatter.player(event.getPlayerWW().getName()));

        this.rageActive = true;
        this.getPlayerWW().setWalkSpeed(DEFAULT_WALK_SPEED * 1.1f);

        new BukkitRunnable() {
            @Override
            public void run() {
                Twin.this.rageActive = false;
                Twin.this.getPlayerWW().setWalkSpeed(DEFAULT_WALK_SPEED);
            }
        }.runTaskLater(JavaPlugin.getPlugin(Main.class), 6000);
    }

    @EventHandler
    @RequireAbility
    @RequireAlive
    public void onTwinRageDamage(EntityDamageByEntityEvent event) {

        if (!this.rageActive) return;

        if (!(event.getEntity() instanceof Player)) return;
        if (!(event.getDamager() instanceof Player)) return;

        Player damager = (Player) event.getDamager();
        if (!damager.getUniqueId().equals(this.getPlayerUUID())) return;

        if (damager.hasPotionEffect(UniversalPotionEffectType.STRENGTH.getPotionEffectType())) return;

        event.setDamage(event.getDamage() * (1 + PlayerEffects.rate(game, this.getPlayerWW(), PlayerEffectType.STRENGTH) / 200f));
    }

    /** Spec : au milieu de chaque épisode, à partir de l'épisode 3. */
    private int getFirstDay() {
        return game.getConfig().isMeetUp() ? 2 : 6;
    }

    @EventHandler
    @RequireAbility
    @RequireAlive
    public void onDay(DayEvent event) {

        if (this.twinList == null || event.getNumber() < this.getFirstDay()) {
            return;
        }

        if (this.everyOtherDay.skip(game, event.getNumber())) return;

        this.informationNumber++;

        if (this.getPlayerWW().getPotionModifiers().stream()
                .anyMatch(pm -> pm.getPotionEffectType() == UniversalPotionEffectType.WEAKNESS
                        || pm.getPotionEffectType() == UniversalPotionEffectType.SLOWNESS)) {
            return;
        }

        this.twinList.stream()
                .filter(playerWW -> playerWW.isState(StatePlayer.ALIVE))
                .findFirst()
                .ifPresent(this::giveInformation);
    }

    private void giveInformation(IPlayerWW twinWW) {

        int distance = game.getConfig().getValue(IntValueBase.TWIN_DISTANCE);

        if (twinWW.distance(getPlayerWW()) < distance * 2) {
            this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.roles.twin.too_near");
            return;
        }

        List<IPlayerWW> nearPlayers = game.getAlivePlayersWW()
                .stream()
                .filter(playerWW -> !playerWW.equals(twinWW))
                .filter(playerWW -> !playerWW.equals(this.getPlayerWW()))
                .filter(playerWW -> twinWW.distance(playerWW) < distance)
                .collect(Collectors.toList());

        if (nearPlayers.isEmpty()) {
            return;
        }

        IPlayerWW targetWW = nearPlayers.get(game.getRandom().nextInt(nearPlayers.size()));
        int twinIndex = this.getPlayerUUID().compareTo(twinWW.getUUID()) < 0 ? 0 : 1;

        // Les deux Jumeaux n'ont jamais la même information, et l'échangent à chaque épisode.
        if ((this.informationNumber + twinIndex) % 2 == 0) {
            this.revealExcludedCamp(targetWW, distance);
        } else {
            this.revealRole(targetWW, distance);
        }
    }

    /**
     * Spec : un camp auquel le joueur n'appartient pas, parmi les Loups-Garous et les solitaires.
     */
    private void revealExcludedCamp(IPlayerWW targetWW, int distance) {

        List<Camp> camps = Stream.of(Camp.WEREWOLF, Camp.NEUTRAL)
                .filter(camp -> !targetWW.getRole().isDisplayCamp(camp.getKey()))
                .collect(Collectors.toList());

        TwinCampEvent twinCampEvent = new TwinCampEvent(this.getPlayerWW(), targetWW,
                camps.get(game.getRandom().nextInt(camps.size())));

        Bukkit.getPluginManager().callEvent(twinCampEvent);

        if (twinCampEvent.isCancelled()) {
            this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
            return;
        }

        this.getPlayerWW().sendMessageWithKey(Prefix.ORANGE, "werewolf.roles.twin.not_camp_near",
                Formatter.number(distance),
                Formatter.format("&camp&", game.translate(twinCampEvent.getExcludedCamp().getKey())));
    }

    private void revealRole(IPlayerWW targetWW, int distance) {

        TwinRoleEvent twinRoleEvent = new TwinRoleEvent(this.getPlayerWW(), targetWW);

        Bukkit.getPluginManager().callEvent(twinRoleEvent);

        if (twinRoleEvent.isCancelled()) {
            this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
            return;
        }

        this.getPlayerWW().sendMessageWithKey(Prefix.ORANGE, "werewolf.roles.twin.role_near",
                Formatter.number(distance),
                Formatter.role(game.translate(twinRoleEvent.getTargetWW().getRole().getDisplayRole())));
    }

    @EventHandler
    @RequireAbility
    @RequireAlive
    public void onGoldenAppleEat(PlayerItemConsumeEvent event) {

        if (this.twinList == null) return;

        if (!event.getPlayer().getUniqueId().equals(this.getPlayerUUID())) return;

        ItemStack item = event.getItem();
        if (UniversalMaterial.ENCHANTED_GOLDEN_APPLE.getStack(item.getAmount()).equals(item)) return;
        if (!item.getType().equals(Material.GOLDEN_APPLE)) return;

        this.twinList.stream()
                .filter(twin -> twin.isState(StatePlayer.ALIVE))
                .findFirst()
                .ifPresent(twin -> {
                    if (this.getPlayerWW().distance(twin) > game.getConfig().getValue(IntValueBase.TWIN_DISTANCE)) {
                        twin.addPotionModifier(PotionModifier.add(
                                UniversalPotionEffectType.ABSORPTION, 2400, 0, this.getKey()));
                        twin.sendMessageWithKey(Prefix.BLUE, "werewolf.roles.twin.absorption_shared",
                                Formatter.player(this.getPlayerWW().getName()));
                    }
                });
    }

}
