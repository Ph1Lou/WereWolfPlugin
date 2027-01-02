package fr.ph1lou.werewolfplugin.roles.villagers;

import fr.ph1lou.werewolfapi.annotations.Configuration;
import fr.ph1lou.werewolfapi.annotations.ConfigurationBasic;
import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.IntValue;
import fr.ph1lou.werewolfapi.annotations.RequireAbility;
import fr.ph1lou.werewolfapi.annotations.RequireAlive;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.events.roles.wise_elder.WiseElderRevealAuraAmountEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.Position;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.impl.RoleImpl;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import fr.ph1lou.werewolfplugin.utils.EveryOtherDay;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * @author Hephaisto
 */

@Role(key = RoleBase.WISE_ELDER,
        category = Category.VILLAGER,
        attribute = RoleAttribute.MINOR_INFORMATION,
        configValues = { @IntValue(key = IntValueBase.WISE_ELDER_DISTANCE,
                defaultValue = 15,
                meetUpValue = 15,
                step = 3,
                item = UniversalMaterial.BROWN_WOOL),
                @IntValue(key = IntValueBase.WISE_ELDER_BEGIN_DAY,
                        defaultValue = 6,
                        meetUpValue = 3,
                        step = 1,
                        item = UniversalMaterial.BED) },
        configurations = @Configuration(config = @ConfigurationBasic(key = ConfigBase.WISE_ELDER_EVERY_OTHER_DAY, defaultValue = true)))
public class WiseElder extends RoleImpl {

    private final EveryOtherDay everyOtherDay = new EveryOtherDay(ConfigBase.WISE_ELDER_EVERY_OTHER_DAY);

    private int neutralCounter;
    private int darkCounter;
    private int lightCounter;
    private boolean active;

    public WiseElder(WereWolfAPI game, IPlayerWW playerWW) {
        super(game, playerWW);
    }

    @Override
    public @NotNull String getDescription() {
        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.wise_elder.description",
                        Formatter.number(game.getConfig().getValue(IntValueBase.WISE_ELDER_DISTANCE)),
                        Formatter.format("&day&",
                                game.getConfig().getValue(IntValueBase.WISE_ELDER_BEGIN_DAY))))
                .build();
    }

    @Override
    public void recoverPower() {

    }

    @GameEventHandler
    @RequireAbility
    @RequireAlive
    public void onDay(DayEvent event) {

        if (event.getNumber() == game.getConfig().getValue(IntValueBase.WISE_ELDER_BEGIN_DAY)) {
            this.active = true;
        }

        if (this.active && !this.everyOtherDay.skip(game, event.getNumber())) {

            WiseElderRevealAuraAmountEvent wiseElderRevealAuraAmountEvent = new WiseElderRevealAuraAmountEvent(getPlayerWW(), neutralCounter, darkCounter, lightCounter);

            GameEvents.call(wiseElderRevealAuraAmountEvent);

            if (wiseElderRevealAuraAmountEvent.isCancelled()) {
                this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
                resetCounters();
                return;
            }

            getPlayerWW().sendMessageWithKey(Prefix.GREEN, "werewolf.roles.wise_elder.end_of_cycle",
                    Formatter.format("&neutral&", neutralCounter),
                    Formatter.format("&dark&", darkCounter),
                    Formatter.format("&light&", lightCounter));

            resetCounters();
        }
    }

    @Override
    public void second() {

        if (!this.isAbilityEnabled()) {
            return;
        }

        if (!active) return;

        if (!getPlayerWW().isState(StatePlayer.ALIVE)) return;

        Position location = getPlayerWW().getPosition();
        GameServer.getOnlinePlayers().stream()
                .map(OnlinePlayer::getUniqueId)
                .filter(uniqueId -> !getPlayerUUID().equals(uniqueId))
                .map(game::getPlayerWW)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .filter(iPlayerWW -> iPlayerWW.isState(StatePlayer.ALIVE))
                .filter(playerWW -> playerWW.distance(getPlayerWW()) < game.getConfig().getValue(IntValueBase.WISE_ELDER_DISTANCE))
                .map(IPlayerWW::getRole)
                .map(IRole::getAura)
                .forEach(aura -> {
                    switch (aura) {
                        case NEUTRAL:
                            neutralCounter++;
                            break;
                        case DARK:
                            darkCounter++;
                            break;
                        case LIGHT:
                            lightCounter++;
                            break;
                    }
                });
    }

    /**
     * Reset all the aura counters
     */
    private void resetCounters() {
        neutralCounter = 0;
        darkCounter = 0;
        lightCounter = 0;
    }

}
