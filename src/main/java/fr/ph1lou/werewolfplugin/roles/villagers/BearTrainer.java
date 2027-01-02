package fr.ph1lou.werewolfplugin.roles.villagers;

import fr.ph1lou.werewolfapi.annotations.Configuration;
import fr.ph1lou.werewolfapi.annotations.ConfigurationBasic;
import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.IntValue;
import fr.ph1lou.werewolfapi.annotations.RequireOwner;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Camp;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.Sound;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.events.roles.bear_trainer.GrowlEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.Position;
import fr.ph1lou.werewolfapi.player.impl.AuraModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.impl.RoleImpl;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.stream.Collectors;


@Role(key = RoleBase.BEAR_TRAINER,
        auraDescriptionSpecialUseCase = "werewolf.roles.bear_trainer.aura",
        category = Category.VILLAGER,
        attribute = RoleAttribute.INFORMATION,
        configurations = @Configuration(config = @ConfigurationBasic(key = ConfigBase.BEAR_TRAINER_EVERY_OTHER_DAY, defaultValue = true)),
        configValues = { @IntValue(key = IntValueBase.BEAR_TRAINER_DISTANCE,
                defaultValue = 50,
                meetUpValue = 50,
                step = 5,
                item = UniversalMaterial.BROWN_WOOL) })
public class BearTrainer extends RoleImpl {

    private int dayNumber = -8;

    public BearTrainer(WereWolfAPI api, IPlayerWW playerWW) {
        super(api, playerWW);
    }

    @GameEventHandler
    public void onDay(DayEvent event) {

        OnlinePlayer player = GameServer.getPlayer(getPlayerUUID());

        if (!this.getPlayerWW().isState(StatePlayer.ALIVE)) {
            return;
        }

        if (game.getConfig().isConfigActive(ConfigBase.BEAR_TRAINER_EVERY_OTHER_DAY) &&
            event.getNumber() == dayNumber + 1) {
            return;
        }

        dayNumber = event.getNumber();

        if (player == null) return;

        if (!isAbilityEnabled()) return;

        Position oursLocation = player.getPosition();
        Set<IPlayerWW> growled = game.getAlivePlayersWW()
                .stream()
                .filter(playerWW -> playerWW.distance(getPlayerWW()) < game.getConfig().getValue(IntValueBase.BEAR_TRAINER_DISTANCE))
                .map(IPlayerWW::getRole)
                .filter(roles -> roles.isDisplayCamp(Camp.WEREWOLF.getKey()) || (roles.getDisplayCamp().equals(roles.getCamp().getKey()) && roles.isWereWolf()))
                .map(IRole::getPlayerWW)
                .collect(Collectors.toSet());

        GrowlEvent growlEvent = new GrowlEvent(this.getPlayerWW(), growled);
        GameEvents.call(growlEvent);
    }

    @GameEventHandler(priority = HandlerPriority.HIGHEST)
    @RequireOwner
    public void onGrowl(GrowlEvent event) {

        if (event.getPlayerWWS().isEmpty()) {
            this.removeAuraModifier(this.getKey());
            event.setCancelled(true);
            getPlayerWW().sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.bear_trainer.no_growl");
            return;
        }

        OnlinePlayer player = GameServer.getPlayer(getPlayerUUID());

        if (player == null) return;

        if (event.isCancelled()) {
            player.sendMessage(game.translate(Prefix.RED, "werewolf.check.cancel"));
            return;
        }

        String builder = event.getPlayerWWS().stream().map(ignored ->
                        game.translate("werewolf.roles.bear_trainer.growling"))
                .collect(Collectors.joining());

        GameServer.getOnlinePlayers()
                .forEach(Sound.WOLF_GROWL::play);

        GameServer.broadcast(game.translate(Prefix.YELLOW, "werewolf.roles.bear_trainer.growling_message",
                Formatter.format("&growling&", builder)));

        int growl = event.getPlayerWWS().size();

        this.removeAuraModifier(this.getKey());

        if (growl == 1) {
            this.addAuraModifier(new AuraModifier(this.getKey(), Aura.NEUTRAL, 1, true));
        } else {
            this.addAuraModifier(new AuraModifier(this.getKey(), Aura.DARK, 1, true));
        }

    }

    @Override
    public @NotNull String getDescription() {

        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.bear_trainer.description",
                        Formatter.number(game.getConfig().getValue(IntValueBase.BEAR_TRAINER_DISTANCE))))
                .build();
    }


    @Override
    public void recoverPower() {

    }
}
