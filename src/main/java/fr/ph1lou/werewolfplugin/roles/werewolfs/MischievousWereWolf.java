package fr.ph1lou.werewolfplugin.roles.werewolfs;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.RequireAlive;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.Day;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfapi.events.UpdateNameTagEvent;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayWillComeEvent;
import fr.ph1lou.werewolfapi.events.game.day_cycle.NightEvent;
import fr.ph1lou.werewolfapi.events.roles.InvisibleEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.events.PlayerCloseInventoryEvent;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.role.impl.RoleWereWolf;
import fr.ph1lou.werewolfapi.role.interfaces.IInvisible;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import org.javatuples.Pair;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Role(key = RoleBase.MISCHIEVOUS_WEREWOLF,
        defaultAura = Aura.NEUTRAL,
        category = Category.WEREWOLF,
        attribute = RoleAttribute.WEREWOLF)
public class MischievousWereWolf extends RoleWereWolf implements IInvisible {

    private boolean invisible = false;

    public MischievousWereWolf(WereWolfAPI api, IPlayerWW playerWW) {
        super(api, playerWW);
    }

    @GameEventHandler(priority = HandlerPriority.HIGHEST)
    @RequireAlive
    public void onNight(NightEvent event) {
        this.getPlayerWW().addPotionModifier(PotionModifier.remove(UniversalPotionEffectType.STRENGTH, RoleBase.WEREWOLF, 0));

        this.getPlayerWW().sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.little_girl.remove_armor");
    }

    @Override
    public void second() {

        OnlinePlayer player = GameServer.getPlayer(getPlayerUUID());

        if (player == null) {
            return;
        }

        if (!game.isDay(Day.NIGHT)) {
            return;
        }

        if (!this.getPlayerWW().isState(StatePlayer.ALIVE)) {
            return;
        }

        if (!isInvisible()) {
            return;
        }

        game.getAlivePlayersWW()
                .stream()
                .map(IPlayerWW::getRole)
                .filter(roles -> !roles.equals(this))
                .filter(roles -> roles instanceof IInvisible)
                .map(roles -> (IInvisible) roles)
                .filter(IInvisible::isInvisible)
                .map(invisibleState -> {
                    if (((IRole) invisibleState).isWereWolf()) {
                        return new Pair<>(UniversalMaterial.REDSTONE_BLOCK,
                                ((IRole) invisibleState).getPlayerUUID());
                    } else return new Pair<>(UniversalMaterial.LAPIS_BLOCK,
                            ((IRole) invisibleState).getPlayerUUID());
                })
                .map(objects -> new Pair<>(objects.getValue0(),
                        GameServer.getPlayer(objects.getValue1())))
                .filter(objects -> objects.getValue1() != null)
                .map(objects -> new Pair<>(objects.getValue0(),
                        objects.getValue1().getPosition()))
                .forEach(objects -> player.showBlockBreak(objects.getValue1(), objects.getValue0()));
    }

    @GameEventHandler
    @RequireAlive
    public void onDay(DayEvent event) {

        if (isInvisible()) {
            this.getPlayerWW().addPotionModifier(PotionModifier.remove(UniversalPotionEffectType.INVISIBILITY, this.getKey(), 0));
            this.getPlayerWW().addPotionModifier(PotionModifier.remove(UniversalPotionEffectType.STRENGTH, this.getKey()));
            setInvisible(false);
            GameEvents.call(new InvisibleEvent(
                    this.getPlayerWW(),
                    false));
            GameEvents.call(new UpdateNameTagEvent(this.getPlayerWW()));
            this.getPlayerWW().sendMessageWithKey(
                    Prefix.YELLOW, "werewolf.roles.little_girl.visible");
        }
    }

    @GameEventHandler
    @RequireAlive
    public void onDayWillCome(DayWillComeEvent event) {

        this.getPlayerWW().sendMessageWithKey(
                Prefix.ORANGE, "werewolf.roles.little_girl.soon_to_be_day");
    }

    @Override
    public @NotNull String getDescription() {

        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.mischievous_werewolf.description"))
                .setEffects(game.translate("werewolf.roles.mischievous_werewolf.effect"))
                .build();
    }

    @Override
    public void recoverPower() {

    }

    @Override
    public boolean isInvisible() {
        return this.invisible;
    }

    @Override
    public void setInvisible(boolean invisible) {
        this.invisible = invisible;
    }

    @GameEventHandler
    private void onCloseInvent(PlayerCloseInventoryEvent event) {

        OnlinePlayer player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        if (!uuid.equals(getPlayerUUID())) return;

        if (!game.isState(StateGame.GAME)) return;

        if (!game.isDay(Day.NIGHT)) return;

        if (!this.getPlayerWW().isState(StatePlayer.ALIVE)) return;

        if (!player.isWearingArmor()) {
            if (!isInvisible()) {
                if (!isAbilityEnabled()) {
                    getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.ability_disabled");
                    return;
                }
                player.sendMessage(game.translate(
                        Prefix.GREEN, "werewolf.roles.little_girl.remove_armor_perform"));
                this.getPlayerWW().addPotionModifier(PotionModifier.add(UniversalPotionEffectType.INVISIBILITY, this.getKey()));
                this.getPlayerWW().addPotionModifier(PotionModifier.add(UniversalPotionEffectType.STRENGTH, this.getKey()));

                setInvisible(true);
                GameEvents.call(
                        new InvisibleEvent(this.getPlayerWW(), true));
                GameEvents.call(new UpdateNameTagEvent(this.getPlayerWW()));
            }
        } else if (isInvisible()) {
            player.sendMessage(game.translate(Prefix.YELLOW, "werewolf.roles.little_girl.visible"));
            this.getPlayerWW().addPotionModifier(PotionModifier.remove(UniversalPotionEffectType.INVISIBILITY, this.getKey(), 0));
            this.getPlayerWW().addPotionModifier(PotionModifier.remove(UniversalPotionEffectType.STRENGTH, this.getKey()));

            setInvisible(false);
            GameEvents.call(
                    new InvisibleEvent(this.getPlayerWW(), false));
            GameEvents.call(new UpdateNameTagEvent(this.getPlayerWW()));
        }
    }

    @Override
    public void disableAbilitiesRole() {

        if (!this.getPlayerWW().isState(StatePlayer.ALIVE)) {
            return;
        }

        if (isInvisible()) {
            getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.roles.little_girl.ability_disabled");
            this.getPlayerWW().addPotionModifier(PotionModifier.remove(UniversalPotionEffectType.INVISIBILITY, this.getKey(), 0));
            this.getPlayerWW().addPotionModifier(PotionModifier.remove(UniversalPotionEffectType.STRENGTH, this.getKey()));

            setInvisible(false);
            GameEvents.call(
                    new InvisibleEvent(this.getPlayerWW(), false));
            GameEvents.call(new UpdateNameTagEvent(this.getPlayerWW()));
        }
    }
}
