package fr.ph1lou.werewolfplugin.roles.neutrals;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.IntValue;
import fr.ph1lou.werewolfapi.annotations.RequireAbility;
import fr.ph1lou.werewolfapi.annotations.RequireAlive;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfapi.events.UpdateNameTagEvent;
import fr.ph1lou.werewolfapi.events.UpdatePlayerNameTagEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.AnnouncementDeathEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.DeathItemsEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.FinalDeathEvent;
import fr.ph1lou.werewolfapi.events.roles.thug.ThugRecoverGoldenAppleEvent;
import fr.ph1lou.werewolfapi.events.roles.thug.ThugRevealEvent;
import fr.ph1lou.werewolfapi.events.werewolf.RequestResistanceRateEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.impl.RoleNeutral;
import fr.ph1lou.werewolfapi.role.interfaces.IAffectedPlayers;
import fr.ph1lou.werewolfapi.role.interfaces.IPower;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfplugin.utils.PartialEffects;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

@Role(key = RoleBase.THUG,
        defaultAura = Aura.NEUTRAL,
        category = Category.NEUTRAL,
        attribute = RoleAttribute.NEUTRAL,
        sharpnessDiamondModifier = 1,
        sharpnessIronModifier = 1,
        configValues = { @IntValue(key = IntValueBase.THUG_DISTANCE,
                defaultValue = 25, meetUpValue = 25, step = 5, item = UniversalMaterial.GRAY_WOOL) })
public class Thug extends RoleNeutral implements IPower, IAffectedPlayers {

    private int probability = 10;
    /** Durée de masquage d'un nametag, en secondes. */
    private static final int MASK_DURATION = 10 * 60;

    private boolean power = true;
    private boolean power2 = false;
    /** Niveau de Résistance en pourcentage, fixé par la première victime. */
    private int resistanceLevel = 100;
    /** Joueurs déjà masqués (une seule fois chacun) et fin de leur masquage. */
    private final Map<IPlayerWW, Integer> maskedPlayers = new HashMap<>();
    @Nullable
    private IPlayerWW deathPlayerWithRoleRevealed;

    public Thug(WereWolfAPI game, IPlayerWW playerWW) {
        super(game, playerWW);
    }

    @Override
    public @NotNull String getDescription() {
        return new DescriptionBuilder(game, this).setDescription(game.translate("werewolf.roles.thug.description",
                        Formatter.number(game.getConfig().getValue(IntValueBase.THUG_DISTANCE))))
                .setEffects(game.translate("werewolf.roles.thug.effect"))
                .setPower(game.translate("werewolf.roles.thug.power", Formatter.number(this.probability)))
                .build();
    }

    @Override
    public void recoverPower() {
        this.getPlayerWW().sendMessageWithKey(Prefix.BLUE, "werewolf.roles.thug.command_message");
    }

    @Override
    public void recoverPotionEffect() {
        if (this.hasPower2()) {
            this.getPlayerWW().addPotionModifier(PotionModifier.add(UniversalPotionEffectType.RESISTANCE, this.getKey()));
        }
    }

    @Override
    public void disableAbilitiesRole() {
        if (this.hasPower2()) {
            this.getPlayerWW().addPotionModifier(PotionModifier.remove(UniversalPotionEffectType.RESISTANCE, this.getKey(), 0));
        }
        this.maskedPlayers.keySet().forEach(masked ->
                GameEvents.call(new UpdateNameTagEvent(masked)));
    }

    @GameEventHandler
    @RequireAbility
    @RequireAlive
    public void onPlayerDeath(FinalDeathEvent event) {

        event.getPlayerWW()
                .getLastKiller()
                .ifPresent(playerWW -> {
                    if (!playerWW.equals(this.getPlayerWW())) {
                        return;
                    }

                    if (!this.hasPower2()) {
                        this.setPower2(true);
                        this.resistanceLevel = getResistanceLevel(event.getPlayerWW().getPlayersKills().size());
                        this.getPlayerWW().sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.thug.resistance",
                                Formatter.format("&number&", this.resistanceLevel / 100f));
                        this.getPlayerWW().addPotionModifier(PotionModifier.add(UniversalPotionEffectType.RESISTANCE, this.getKey()));
                    }

                    if (!event.getPlayerWW().getPlayersKills().isEmpty()) {
                        this.getPlayerWW().sendMessageWithKey(Prefix.ORANGE,
                                "werewolf.roles.thug.new_heart",
                                Formatter.player(event.getPlayerWW().getName()));
                        this.getPlayerWW().addPlayerMaxHealth(2);
                    }

                    if (game.getRandom().nextInt(100) < probability) {
                        ThugRevealEvent thugRevealEvent = new ThugRevealEvent(playerWW);

                        GameEvents.call(thugRevealEvent);

                        if (!thugRevealEvent.isCancelled()) {
                            this.deathPlayerWithRoleRevealed = event.getPlayerWW();
                        }
                    }
                });
    }

    @GameEventHandler(priority = HandlerPriority.HIGH)
    public void onAnnouncement(AnnouncementDeathEvent event) {

        if (event.getPlayerWW().equals(this.deathPlayerWithRoleRevealed)) {
            event.setFormat("werewolf.roles.thug.death_message");
        }
    }

    @GameEventHandler
    @RequireAbility
    @RequireAlive
    public void onPlayerDeath(DeathItemsEvent event) {
        if (event.getLocation().getWorld() != this.getPlayerWW().getLocation().getWorld()) {
            return;
        }

        if (event.getLocation().distance(this.getPlayerWW().getLocation()) > 25) {
            return;
        }

        int total = event.getItems()
                .stream()
                .filter(Objects::nonNull)
                .filter(itemStack -> itemStack.getType() == UniversalMaterial.GOLDEN_APPLE.getType())
                .mapToInt(ItemStack::getAmount)
                .sum();

        if (total <= 1) {
            return;
        }

        ThugRecoverGoldenAppleEvent thugRecoverGoldenAppleEvent = new ThugRecoverGoldenAppleEvent(this.getPlayerWW(),
                event.getPlayerWW(),
                total / 2);

        GameEvents.call(thugRecoverGoldenAppleEvent);

        if (thugRecoverGoldenAppleEvent.isCancelled()) {
            return;
        }

        AtomicInteger temp = new AtomicInteger(total / 2);

        event.getItems()
                .stream()
                .filter(Objects::nonNull)
                .filter(itemStack -> itemStack.getType() == UniversalMaterial.GOLDEN_APPLE.getType())
                .forEach(itemStack -> {
                    if (temp.get() > 0) {
                        if (itemStack.getAmount() > temp.get()) {
                            itemStack.setAmount(itemStack.getAmount() - temp.get());
                            temp.set(0);
                        } else {
                            temp.addAndGet(-itemStack.getAmount());
                            itemStack.setType(Material.COBBLESTONE);
                        }
                    }
                });

        probability += 10;

        this.getPlayerWW().sendMessageWithKey(Prefix.BLUE, "werewolf.roles.thug.get_apple",
                Formatter.format("&number1&", this.probability),
                Formatter.number(thugRecoverGoldenAppleEvent.getGoldenApple()),
                Formatter.player(event.getPlayerWW().getName()));
        this.getPlayerWW().addItem(UniversalMaterial.GOLDEN_APPLE.getStack(thugRecoverGoldenAppleEvent.getGoldenApple()));
    }

    @Override
    public void setPower(boolean power) {
        this.power = power;
    }

    @Override
    public boolean hasPower() {
        return this.power;
    }

    public void setPower2(boolean power) {
        this.power2 = power;
    }

    public boolean hasPower2() {
        return this.power2;
    }

    @Override
    public void addAffectedPlayer(IPlayerWW playerWW) {
        this.maskedPlayers.put(playerWW, game.getTimer() + MASK_DURATION);
        BukkitUtils.scheduleSyncDelayedTask(game,
                () -> GameEvents.call(new UpdateNameTagEvent(playerWW)),
                (MASK_DURATION + 1) * 20L);
    }

    @Override
    public void removeAffectedPlayer(IPlayerWW playerWW) {
        this.maskedPlayers.remove(playerWW);
    }

    @Override
    public void clearAffectedPlayer() {
        this.maskedPlayers.clear();
    }

    @Override
    public List<? extends IPlayerWW> getAffectedPlayers() {
        return new ArrayList<>(this.maskedPlayers.keySet());
    }

    @GameEventHandler
    @RequireAbility
    @RequireAlive
    public void onUpdateNameTag(UpdatePlayerNameTagEvent event) {

        IPlayerWW target = game.getPlayerWW(event.getPlayerUUID()).orElse(null);

        if (target == null || this.maskedPlayers.getOrDefault(target, 0) <= game.getTimer()) {
            return;
        }

        event.setVisibility(false);
    }

    /**
     * Spec : Resistance 0.5, 0.75, 1 ou 1.25 selon le nombre de joueurs tués par la première victime.
     */
    private static int getResistanceLevel(int kills) {
        if (kills >= 4) return 125;
        if (kills == 3) return 100;
        if (kills == 2) return 75;
        return 50;
    }

    @GameEventHandler
    public void onRequestResistanceRate(RequestResistanceRateEvent event) {

        if (!event.getPlayerWW().equals(this.getPlayerWW()) || !this.hasPower2()) return;

        // Une autre source donne au moins Résistance I
        if (this.resistanceLevel < 100
                && !PartialEffects.isOnlySource(this.getPlayerWW(), UniversalPotionEffectType.RESISTANCE, this.getKey())) {
            return;
        }

        event.setResistanceRate(event.getResistanceRate() * this.resistanceLevel / 100);
    }
}
