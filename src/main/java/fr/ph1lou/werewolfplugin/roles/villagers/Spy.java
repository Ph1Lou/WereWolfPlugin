package fr.ph1lou.werewolfplugin.roles.villagers;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.utils.Utils;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.annotations.RequireAlive;
import fr.ph1lou.werewolfapi.annotations.Timer;
import java.util.stream.Collectors;
import java.util.Set;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Collection;
import java.util.ArrayList;
import fr.ph1lou.werewolfapi.annotations.IntValue;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.events.game.actionablestory.ActionableStoryEvent;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.events.roles.spy.SpyResultEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.impl.RoleImpl;
import fr.ph1lou.werewolfapi.role.interfaces.IAffectedPlayers;
import fr.ph1lou.werewolfapi.role.interfaces.IPower;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;

@Role(key = RoleBase.SPY,
        category = Category.VILLAGER,
        attribute = RoleAttribute.MINOR_INFORMATION,
        defaultAura = Aura.NEUTRAL,
        timers = @Timer(key = TimerBase.SPY_DURATION, defaultValue = 10 * 60, meetUpValue = 5 * 60),
        configValues = @IntValue(key = IntValueBase.SPY_DAY, defaultValue = 5, meetUpValue = 2, step = 1, item = UniversalMaterial.ANVIL))
public class Spy extends RoleImpl implements IAffectedPlayers, IPower {

    /** Joueurs espionnés en ce moment, et le nombre d'actions racontables de chacun. */
    private final Map<IPlayerWW, Integer> spied = new LinkedHashMap<>();
    private Set<IPlayerWW> lastSpied = Collections.emptySet();
    private int endTimer = 0;
    private boolean power = false;

    public Spy(WereWolfAPI game, IPlayerWW playerWW) {
        super(game, playerWW);
    }

    /**
     * Spec : un ou deux joueurs, espionnés pendant 10 minutes.
     */
    public void startSpying(Collection<IPlayerWW> targets) {
        this.spied.clear();
        targets.forEach(this::addAffectedPlayer);
        this.endTimer = game.getTimer() + game.getConfig().getTimerValue(TimerBase.SPY_DURATION);
    }

    public boolean isLastSpied(IPlayerWW playerWW) {
        return this.lastSpied.contains(playerWW);
    }

    @Override
    public void addAffectedPlayer(IPlayerWW iPlayerWW) {
        this.spied.put(iPlayerWW, 0);
    }

    @Override
    public void removeAffectedPlayer(IPlayerWW iPlayerWW) {
        this.spied.remove(iPlayerWW);
    }

    @Override
    public void clearAffectedPlayer() {
        this.spied.clear();
    }

    @Override
    public List<? extends IPlayerWW> getAffectedPlayers() {
        return new ArrayList<>(this.spied.keySet());
    }

    @Override
    public @NotNull String getDescription() {
        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.spy.description",
                        Formatter.number(game.getConfig().getValue(IntValueBase.SPY_DAY)),
                        Formatter.timer(Utils.conversion(game.getConfig().getTimerValue(TimerBase.SPY_DURATION)))))
                .build();
    }

    @Override
    public void recoverPower() {

    }

    @GameEventHandler
    public void onActionableStory(ActionableStoryEvent event) {
        this.spied.computeIfPresent(event.getPlayer(), (playerWW, count) -> count + 1);
    }

    @GameEventHandler
    @RequireAlive
    public void onDay(DayEvent event) {

        if (event.getNumber() < game.getConfig().getValue(IntValueBase.SPY_DAY)) return;

        if (this.power || !this.spied.isEmpty()) return;

        this.allowSpying();
    }

    private void allowSpying() {
        this.power = true;
        this.getPlayerWW().sendMessageWithKey(Prefix.GREEN, "werewolf.roles.spy.use_power");
    }

    @Override
    public void second() {

        if (this.spied.isEmpty() || game.getTimer() < this.endTimer) return;

        Map<IPlayerWW, Integer> results = new LinkedHashMap<>(this.spied);
        this.lastSpied = results.keySet();
        this.spied.clear();

        if (!this.getPlayerWW().isState(StatePlayer.ALIVE)) return;

        if (this.isAbilityEnabled()) {
            this.sendResult(results);
        }

        this.allowSpying();
    }

    private void sendResult(Map<IPlayerWW, Integer> results) {

        boolean action = false;
        boolean cancelled = false;

        for (Map.Entry<IPlayerWW, Integer> result : results.entrySet()) {

            SpyResultEvent spyResultEvent = new SpyResultEvent(this.getPlayerWW(), result.getKey(), result.getValue());
            GameEvents.call(spyResultEvent);

            cancelled |= spyResultEvent.isCancelled();
            action |= spyResultEvent.getActionsNumber() > 0;
        }

        if (cancelled) {
            this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
            return;
        }

        this.getPlayerWW().sendMessageWithKey(Prefix.GREEN,
                action ? "werewolf.roles.spy.result_action" : "werewolf.roles.spy.result_no_action",
                Formatter.format("&players&", results.keySet().stream()
                        .map(IPlayerWW::getName)
                        .collect(Collectors.joining(", "))));
    }

    @Override
    public void setPower(boolean power) {
        this.power = power;
    }

    @Override
    public boolean hasPower() {
        return this.power;
    }
}
