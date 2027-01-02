package fr.ph1lou.werewolfplugin.roles.neutrals;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.RequireAbility;
import fr.ph1lou.werewolfapi.annotations.RequireAlive;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.FirstDeathEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.role.impl.RoleNeutral;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import fr.ph1lou.werewolfplugin.game.GameManager;
import org.jetbrains.annotations.NotNull;

@Role(key = RoleBase.IMITATOR,
        auraDescriptionSpecialUseCase = "werewolf.roles.imitator.aura",
        defaultAura = Aura.NEUTRAL,
        category = Category.NEUTRAL,
        sharpnessIronModifier = 1,
        sharpnessDiamondModifier = 1,
        attribute = RoleAttribute.NEUTRAL)
public class Imitator extends RoleNeutral {

    private final Imitation imitation;

    public Imitator(WereWolfAPI api, IPlayerWW playerWW) {
        super(api, playerWW);
        this.imitation = new Imitation(api, this);
    }

    @Override
    public @NotNull String getDescription() {

        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.imitator.description"))
                .setEffects(game.translate("werewolf.roles.imitator.effect"))
                .build();
    }

    @GameEventHandler(priority = HandlerPriority.LOWEST)
    @RequireAbility
    @RequireAlive
    public void onFirstDeathEvent(FirstDeathEvent event) {
        this.imitation.onFirstDeathEvent(event);
    }

    /** Spec : sa Force dure jusqu'au milieu de l'épisode 6, tant qu'il n'imite personne. */
    private boolean hasStrength() {
        return ((GameManager) game).getDayNumber() < (game.getConfig().isMeetUp() ? 6 : 12);
    }

    @GameEventHandler
    public void onDay(DayEvent event) {
        if (!this.hasStrength()) {
            this.disableAbilitiesRole();
        }
    }

    @Override
    public void recoverPower() {
    }

    @Override
    public void recoverPotionEffect() {

        if (!isAbilityEnabled() || !this.hasStrength()) return;

        this.getPlayerWW().addPotionModifier(PotionModifier.add(UniversalPotionEffectType.STRENGTH, this.getKey()));
    }

    @Override
    public void disableAbilitiesRole() {

        this.getPlayerWW().addPotionModifier(PotionModifier.remove(UniversalPotionEffectType.STRENGTH, this.getKey(), 0));
    }
}
