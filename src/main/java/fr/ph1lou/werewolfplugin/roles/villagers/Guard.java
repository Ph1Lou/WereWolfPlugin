package fr.ph1lou.werewolfplugin.roles.villagers;


import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.SecondDeathEvent;
import fr.ph1lou.werewolfapi.events.roles.guard.GuardResurrectionEvent;
import fr.ph1lou.werewolfapi.events.werewolf.RequestResistanceRateEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.player.impl.AuraModifier;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.impl.RoleWithLimitedSelectionDuration;
import fr.ph1lou.werewolfapi.role.interfaces.IAffectedPlayers;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import fr.ph1lou.werewolfplugin.utils.PartialEffects;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@Role(key = RoleBase.GUARD, category = Category.VILLAGER,
        defaultAura = Aura.NEUTRAL,
        auraDescriptionSpecialUseCase = "werewolf.roles.guard.aura",
        attribute = RoleAttribute.VILLAGER)
public class Guard extends RoleWithLimitedSelectionDuration implements IAffectedPlayers {

    private final List<IPlayerWW> affectedPlayer = new ArrayList<>();
    private IPlayerWW last;


    private boolean powerFinal = true;


    public Guard(WereWolfAPI api, IPlayerWW playerWW) {
        super(api, playerWW);
    }

    @Override
    public void addAffectedPlayer(IPlayerWW playerWW) {
        this.affectedPlayer.add(playerWW);
        this.last = playerWW;
    }

    @GameEventHandler(priority = HandlerPriority.LOWEST, ignoreCancelled = true)
    public void onSecondDeathEvent(SecondDeathEvent event) {

        if (!this.powerFinal) {
            return;
        }

        if (!event.getPlayerWW().equals(this.last)) {
            return;
        }

        if (!this.last.getLastKiller().isPresent()) return;

        if (!this.last.getLastKiller().get().getRole().isWereWolf()) return;

        GuardResurrectionEvent guardResurrectionEvent = new GuardResurrectionEvent(this.getPlayerWW(), this.last);

        GameEvents.call(guardResurrectionEvent);

        if (guardResurrectionEvent.isCancelled()) {
            this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
            return;
        }

        this.game.resurrection(this.last);

        this.getPlayerWW().addPotionModifier(PotionModifier.add(UniversalPotionEffectType.RESISTANCE,
                20 * 60 * 20,
                0, this.getKey()));

        this.addAuraModifier(new AuraModifier("guard_save", Aura.DARK, 1, false));

        this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.roles.guard.resurrection");

        this.last.sendMessageWithKey(Prefix.GREEN, "werewolf.roles.guard.protect");

        event.setCancelled(true);

        this.powerFinal = false;
    }

    @Override
    public void removeAffectedPlayer(IPlayerWW playerWW) {
        this.affectedPlayer.remove(playerWW);
    }

    @Override
    public void clearAffectedPlayer() {
        this.affectedPlayer.clear();
    }

    @Override
    public List<IPlayerWW> getAffectedPlayers() {
        return (this.affectedPlayer);
    }

    @GameEventHandler(priority = HandlerPriority.LOWEST)
    public void onDay(DayEvent event) {

        if (this.last != null) {
            this.last.getRole().removeAuraModifier(this.getKey());
            this.last = null;
        }


        if (!this.getPlayerWW().isState(StatePlayer.ALIVE)) {
            return;
        }

        if (!this.powerFinal) return;

        this.setPower(true);

        this.getPlayerWW().sendMessageWithKey(
                Prefix.YELLOW, "werewolf.roles.guard.message",
                Formatter.timer(game, TimerBase.POWER_DURATION));
    }

    @Override
    public @NotNull String getDescription() {

        return new DescriptionBuilder(this.game, this)
                .setDescription(this.game.translate("werewolf.roles.guard.description"))
                .build();
    }

    @Override
    public void recoverPower() {

    }

    public boolean isPowerFinal() {
        return powerFinal;
    }

    public IPlayerWW getLast() {
        return this.last;
    }

    public void clearLast() {
        this.last = null;
    }

    /** Spec : Resistance 0.5 après avoir sauvé son protégé. */
    @GameEventHandler
    public void onRequestResistanceRate(RequestResistanceRateEvent event) {
        if (!event.getPlayerWW().equals(this.getPlayerWW())) return;
        if (!PartialEffects.isOnlySource(this.getPlayerWW(), UniversalPotionEffectType.RESISTANCE, this.getKey())) return;
        event.setResistanceRate(event.getResistanceRate() / 2);
    }
}
