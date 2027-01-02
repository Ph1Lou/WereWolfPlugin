package fr.ph1lou.werewolfplugin.roles.werewolfs;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.RequireOwner;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.Day;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.events.werewolf.RequestStrengthRateEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.role.impl.RoleWereWolf;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfplugin.utils.HalfSpeed;
import fr.ph1lou.werewolfplugin.utils.PartialEffects;
import org.jetbrains.annotations.NotNull;

@Role(key = RoleBase.NAUGHTY_LITTLE_WOLF,
        defaultAura = Aura.DARK,
        category = Category.WEREWOLF,
        attribute = RoleAttribute.WEREWOLF)
public class NaughtyLittleWolf extends RoleWereWolf {

    private final HalfSpeed halfSpeed = new HalfSpeed();

    public NaughtyLittleWolf(WereWolfAPI api, IPlayerWW playerWW) {
        super(api, playerWW);
    }

    @Override
    public @NotNull String getDescription() {
        return new DescriptionBuilder(game, this)
                .setEffects(game.translate("werewolf.roles.naughty_little_wolf.effect"))
                .build();
    }

    @Override
    public void recoverPower() {

    }

    @Override
    public void second() {
        this.halfSpeed.update(this.getPlayerWW(), isAbilityEnabled()
                && this.getPlayerWW().isState(StatePlayer.ALIVE)
                && game.isDay(Day.NIGHT));
    }

    @Override
    public void disableAbilitiesRole() {
        this.halfSpeed.update(this.getPlayerWW(), false);
    }

    /** Spec : Strength 0.5 la nuit, après la réduction due à l'Honneur et à la meute. */
    @GameEventHandler(priority = HandlerPriority.HIGHEST)
    @RequireOwner
    public void onRequestStrengthRate(RequestStrengthRateEvent event) {
        if (!PartialEffects.isOnlySource(this.getPlayerWW(), UniversalPotionEffectType.STRENGTH, RoleBase.WEREWOLF)) return;
        event.setStrengthRate(event.getStrengthRate() / 2);
    }
}
