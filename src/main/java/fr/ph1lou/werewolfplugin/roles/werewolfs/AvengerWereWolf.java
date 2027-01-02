package fr.ph1lou.werewolfplugin.roles.werewolfs;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.RequireAbility;
import fr.ph1lou.werewolfapi.annotations.RequireAlive;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.events.game.life_cycle.FinalDeathEvent;
import fr.ph1lou.werewolfapi.events.roles.avenger_werewolf.DeathAvengerListEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.player.impl.AuraModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.impl.RoleWereWolf;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import org.jetbrains.annotations.NotNull;


@Role(key = RoleBase.AVENGER_WEREWOLF,
        defaultAura = Aura.LIGHT,
        auraDescriptionSpecialUseCase = "werewolf.roles.avenger_werewolf.aura",
        category = Category.WEREWOLF,
        attribute = RoleAttribute.WEREWOLF)
public class AvengerWereWolf extends RoleWereWolf {

    public AvengerWereWolf(WereWolfAPI api, IPlayerWW playerWW) {
        super(api, playerWW);
    }

    @Override
    public @NotNull String getDescription() {

        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.avenger_werewolf.description"))
                .setPower(game.translate("werewolf.roles.avenger_werewolf.power"))
                .setEffects(game.translate("werewolf.description.werewolf"))
                .build();
    }

    @GameEventHandler
    @RequireAbility
    @RequireAlive
    public void onFinalDeath(FinalDeathEvent event) {

        if (event.getPlayerWW().equals(this.getPlayerWW()) || !event.getPlayerWW().getRole().isWereWolf()) {
            return;
        }

        DeathAvengerListEvent event1 = new DeathAvengerListEvent(this.getPlayerWW(), event.getPlayerWW());

        GameEvents.call(event1);

        if (event1.isCancelled()) {
            this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
            return;
        }

        this.getPlayerWW().sendMessageWithKey(Prefix.GREEN, "werewolf.roles.avenger_werewolf.remove",
                Formatter.player(event.getPlayerWW().getName()));

        if (this.getPlayerWW().getMaxHealth() >= 24) {
            this.getPlayerWW().addPlayerMaxHealth(1);
        } else {
            this.getPlayerWW().addPlayerMaxHealth(2);
        }

        if (this.getPlayerWW().getMaxHealth() > 20) {
            this.addAuraModifier(new AuraModifier(this.getKey(), Aura.DARK, 1, false));
        }

    }

    @Override
    public void recoverPower() {
        this.getPlayerWW().removePlayerMaxHealth(6);
    }

}
