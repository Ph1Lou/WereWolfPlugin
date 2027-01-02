package fr.ph1lou.werewolfplugin.roles.neutrals;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.role.impl.RoleNeutral;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import fr.ph1lou.werewolfplugin.game.GameManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Role(key = RoleBase.IMITATOR,
        auraDescriptionSpecialUseCase = "werewolf.roles.imitator.aura",
        defaultAura = Aura.NEUTRAL,
        category = Category.NEUTRAL,
        sharpnessIronModifier = 1,
        sharpnessDiamondModifier = 1,
        attribute = RoleAttribute.NEUTRAL)
public class Imitator extends RoleNeutral {

    @Nullable
    private Imitation imitation;

    public Imitator(WereWolfAPI api, IPlayerWW playerWW) {
        super(api, playerWW);
    }

    @Override
    public @NotNull String getDescription() {

        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.imitator.description"))
                .setEffects(game.translate("werewolf.roles.imitator.effect"))
                .build();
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
        // Le pouvoir écoute à part : il reste inscrit quand l'Imitateur change de rôle.
        if (this.imitation != null) {
            this.imitation.register(false);
        }
        this.imitation = new Imitation(game, this);
        this.imitation.register(true);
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
