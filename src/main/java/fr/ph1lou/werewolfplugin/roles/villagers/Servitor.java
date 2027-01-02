package fr.ph1lou.werewolfplugin.roles.villagers;

import fr.ph1lou.werewolfapi.annotations.Configuration;
import fr.ph1lou.werewolfapi.annotations.ConfigurationBasic;
import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.IntValue;
import fr.ph1lou.werewolfapi.annotations.RequireAbility;
import fr.ph1lou.werewolfapi.annotations.RequireAlive;
import fr.ph1lou.werewolfapi.annotations.RequirePower;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.SecondDeathEvent;
import fr.ph1lou.werewolfapi.events.roles.servitor.ServitorDefinitiveMasterEvent;
import fr.ph1lou.werewolfapi.events.roles.servitor.ServitorMasterChosenEvent;
import fr.ph1lou.werewolfapi.events.werewolf.RequestStrengthRateEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.impl.RoleImpl;
import fr.ph1lou.werewolfapi.role.interfaces.IPower;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import fr.ph1lou.werewolfapi.utils.Utils;
import fr.ph1lou.werewolfplugin.utils.EveryOtherDay;
import fr.ph1lou.werewolfplugin.utils.PartialEffects;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * @author Héphaïsto
 */

@Role(key = RoleBase.SERVITOR,
        category = Category.VILLAGER,
        attribute = RoleAttribute.VILLAGER,
        configValues = { @IntValue(key = IntValueBase.SERVITOR_DISTANCE,
                defaultValue = 25,
                meetUpValue = 25,
                step = 5,
                item = UniversalMaterial.BROWN_WOOL) },
        configurations = @Configuration(config = @ConfigurationBasic(key = ConfigBase.SERVITOR_EVERY_OTHER_DAY, defaultValue = true)))
public class Servitor extends RoleImpl implements IPower {

    private final EveryOtherDay everyOtherDay = new EveryOtherDay(ConfigBase.SERVITOR_EVERY_OTHER_DAY);

    private boolean power = true;
    private IPlayerWW master;

    public Servitor(WereWolfAPI game, IPlayerWW playerWW) {
        super(game, playerWW);
    }

    @Override
    public @NotNull String getDescription() {
        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.servitor.description"))
                .setEffects(game.translate(this.hasPower() ? "werewolf.roles.servitor.effects" : "werewolf.roles.servitor.effects_death",
                        Formatter.number(game.getConfig().getValue(IntValueBase.SERVITOR_DISTANCE))))
                .addExtraLines(() -> game.translate("werewolf.roles.servitor.message",
                        Formatter.player(master.getName())), master != null)
                .build();
    }

    @Override
    public void recoverPower() {

    }

    @GameEventHandler
    @RequireAbility
    @RequireAlive
    @RequirePower
    public void onDay(DayEvent event) {

        // Spec : à partir de l'épisode 3.
        if (event.getNumber() < (game.getConfig().isMeetUp() ? 2 : 5)) return;

        if (this.everyOtherDay.skip(game, event.getNumber())) return;

        ServitorMasterChosenEvent event1 = new ServitorMasterChosenEvent(getPlayerWW(), Utils.autoSelect(game, getPlayerWW()));
        GameEvents.call(event1);

        if (event1.isCancelled()) {
            this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
            return;
        }

        this.master = event1.getTargetWW();

        this.getPlayerWW().sendMessageWithKey(Prefix.ORANGE, "werewolf.roles.servitor.message",
                Formatter.player(master.getName()));
    }

    @GameEventHandler(priority = HandlerPriority.LOW, ignoreCancelled = true)
    @RequireAbility
    @RequirePower
    public void onSecondDeathEvent(SecondDeathEvent event) {

        if (master == null) return;

        IPlayerWW playerWW = event.getPlayerWW();

        Optional<IPlayerWW> lastKiller = event.getPlayerWW().getLastKiller();

        if (!lastKiller.isPresent()) return;

        if (playerWW.equals(getPlayerWW()) && lastKiller.get().equals(master)) {
            event.setCancelled(true);
            this.getPlayerWW().sendMessageWithKey(Prefix.ORANGE, "werewolf.roles.servitor.resurrection",
                    Formatter.player(lastKiller.get().getName()),
                    Formatter.number(game.getConfig().getValue(IntValueBase.SERVITOR_DISTANCE)));
            autoResurrection();
        }
    }

    private void autoResurrection() {
        setPower(false);

        ServitorDefinitiveMasterEvent servitorDefinitiveMasterEvent = new ServitorDefinitiveMasterEvent(getPlayerWW(), master);


        GameEvents.call(servitorDefinitiveMasterEvent);

        if (servitorDefinitiveMasterEvent.isCancelled()) {
            this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
            return;
        }
        game.resurrection(getPlayerWW());
    }

    @Override
    public void second() {

        if (!this.isAbilityEnabled()) {
            return;
        }

        if (master == null) return;

        if (!master.isState(StatePlayer.ALIVE)) {
            getPlayerWW().addPotionModifier(PotionModifier.remove(UniversalPotionEffectType.WEAKNESS, this.getKey(), 0));
            getPlayerWW().addPotionModifier(PotionModifier.remove(UniversalPotionEffectType.STRENGTH, this.getKey(), 0));
            return;
        }

        if (!getPlayerWW().isState(StatePlayer.ALIVE)) {
            return;
        }

        if (master.distance(getPlayerWW()) < game.getConfig().getValue(IntValueBase.SERVITOR_DISTANCE)) {
            if (power) {
                getPlayerWW().addPotionModifier(PotionModifier.add(UniversalPotionEffectType.STRENGTH, this.getKey()));
            } else {
                getPlayerWW().addPotionModifier(PotionModifier.add(UniversalPotionEffectType.WEAKNESS, this.getKey()));
            }
        } else {
            getPlayerWW().addPotionModifier(PotionModifier.remove(UniversalPotionEffectType.WEAKNESS, this.getKey(), 0));
            getPlayerWW().addPotionModifier(PotionModifier.remove(UniversalPotionEffectType.STRENGTH, this.getKey(), 0));
        }
    }

    @Override
    public void setPower(boolean b) {
        power = b;
    }

    @Override
    public boolean hasPower() {
        return power;
    }

    /** Spec : Strength 0.5 près de son maître. */
    @GameEventHandler
    public void onRequestStrengthRate(RequestStrengthRateEvent event) {
        if (!event.getPlayerWW().equals(this.getPlayerWW())) return;
        if (!PartialEffects.isOnlySource(this.getPlayerWW(), UniversalPotionEffectType.STRENGTH, this.getKey())) return;
        event.setStrengthRate(event.getStrengthRate() / 2);
    }

    @Override
    public void disableAbilitiesRole() {
        getPlayerWW().addPotionModifier(PotionModifier.remove(UniversalPotionEffectType.WEAKNESS, this.getKey(), 0));
        getPlayerWW().addPotionModifier(PotionModifier.remove(UniversalPotionEffectType.STRENGTH, this.getKey(), 0));
    }
}
