package fr.ph1lou.werewolfplugin.roles.villagers;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfplugin.game.GameManager;
import fr.ph1lou.werewolfapi.annotations.Configuration;
import fr.ph1lou.werewolfapi.annotations.ConfigurationBasic;
import fr.ph1lou.werewolfapi.annotations.IntValue;
import fr.ph1lou.werewolfapi.annotations.RequireAlive;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.events.roles.druid.DruidUsePowerEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.impl.RoleImpl;
import fr.ph1lou.werewolfapi.role.interfaces.IPower;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import fr.ph1lou.werewolfplugin.utils.EveryOtherDay;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.stream.Collectors;


@Role(key = RoleBase.DRUID,
        defaultAura = Aura.DARK,
        category = Category.VILLAGER,
        attribute = RoleAttribute.MINOR_INFORMATION,
        configValues = { @IntValue(key = IntValueBase.DRUID_DISTANCE,
                defaultValue = 50, meetUpValue = 50, step = 5, item = UniversalMaterial.CYAN_WOOL) },
        configurations = @Configuration(config = @ConfigurationBasic(key = ConfigBase.DRUID_EVERY_OTHER_DAY, defaultValue = true)))
public class Druid extends RoleImpl implements IPower {

    private final EveryOtherDay everyOtherDay = new EveryOtherDay(ConfigBase.DRUID_EVERY_OTHER_DAY);

    private boolean power = true;

    public Druid(WereWolfAPI game, IPlayerWW playerWW) {
        super(game, playerWW);
    }

    @Override
    public @NotNull String getDescription() {
        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.druid.description",
                        Formatter.number(game.getConfig().getValue(IntValueBase.DRUID_DISTANCE))))
                .build();
    }

    @Override
    public void recoverPower() {

    }

    /** Spec : à partir de l'épisode 3. */
    private int getFirstDay() {
        return game.getConfig().isMeetUp() ? 2 : 5;
    }

    @GameEventHandler
    @RequireAlive
    public void onDay(DayEvent event) {

        if (event.getNumber() < this.getFirstDay()) return;

        if (this.everyOtherDay.skip(game, event.getNumber())) return;

        this.setPower(true);

        this.getPlayerWW().sendMessageWithKey(Prefix.GREEN, "werewolf.roles.druid.day");
    }

    @GameEventHandler(priority = HandlerPriority.LOWEST)
    public void onAppleEat(PlayerItemConsumeEvent event) {

        Player player = event.getPlayer();
        IPlayerWW playerWW = game.getPlayerWW(player.getUniqueId()).orElse(null);

        if (!this.getPlayerWW().isState(StatePlayer.ALIVE)) {
            return;
        }

        if (!this.getPlayerWW().equals(playerWW)) return;

        if (((GameManager) game).getDayNumber() < this.getFirstDay()) {
            return;
        }

        if (!event.getItem().getType().equals(Material.GOLDEN_APPLE)) {
            return;
        }

        if (!player.isSneaking()) {
            return;
        }

        if (!this.hasPower()) {
            return;
        }

        this.setPower(false);

        List<IPlayerWW> playerWWS = game.getAlivePlayersWW()
                .stream()
                .filter(playerWW1 -> !playerWW1.equals(this.getPlayerWW()))
                .filter(playerWW1 -> playerWW1.distance(this.getPlayerWW()) < game.getConfig().getValue(IntValueBase.DRUID_DISTANCE))
                .filter(playerWW1 -> playerWW1.getRole().getAura() == Aura.DARK)
                .collect(Collectors.toList());

        DruidUsePowerEvent druidUsePowerEvent = new DruidUsePowerEvent(this.getPlayerWW(), playerWWS.size(), playerWWS);

        GameEvents.call(druidUsePowerEvent);

        if (druidUsePowerEvent.isCancelled()) {
            this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
            return;
        }

        this.getPlayerWW().sendMessageWithKey(Prefix.BLUE, "werewolf.roles.druid.perform",
                Formatter.number(druidUsePowerEvent.getDarkAura()),
                Formatter.format("&blocks&", game.getConfig().getValue(IntValueBase.DRUID_DISTANCE)));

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
