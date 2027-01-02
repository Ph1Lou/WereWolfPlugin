package fr.ph1lou.werewolfplugin.roles.werewolfs;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfplugin.roles.neutrals.Ronin;
import fr.ph1lou.werewolfapi.annotations.Configuration;
import fr.ph1lou.werewolfapi.annotations.ConfigurationBasic;
import fr.ph1lou.werewolfapi.annotations.IntValue;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Camp;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.events.ActionBarEvent;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.events.roles.silencer_werewolf.SilencerMuzzleEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.impl.RoleWereWolf;
import fr.ph1lou.werewolfapi.role.interfaces.IAffectedPlayers;
import fr.ph1lou.werewolfapi.role.interfaces.IPower;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import fr.ph1lou.werewolfplugin.buildings.UrnVoteManager;
import fr.ph1lou.werewolfplugin.utils.EveryOtherDay;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

@Role(key = RoleBase.SILENCER_WEREWOLF,
        defaultAura = Aura.DARK,
        category = Category.WEREWOLF,
        attribute = RoleAttribute.WEREWOLF,
        configValues = @IntValue(key = IntValueBase.SILENCER_WEREWOLF_DISTANCE,
                defaultValue = 20, meetUpValue = 20, step = 5, item = UniversalMaterial.COMPASS),
        configurations = @Configuration(config = @ConfigurationBasic(key = ConfigBase.SILENCER_WEREWOLF_EVERY_OTHER_DAY, defaultValue = true)))
public class SilencerWerewolf extends RoleWereWolf implements IPower, IAffectedPlayers {

    /** Temps à passer près de la cible, en secondes. */
    private static final int REQUIRED_TIME = 5 * 60;
    /** Accélération par autre Loup-Garou proche de la cible (la spec ne la chiffre pas). */
    private static final float ALLY_BONUS = 0.5f;

    private final EveryOtherDay everyOtherDay = new EveryOtherDay(ConfigBase.SILENCER_WEREWOLF_EVERY_OTHER_DAY);

    private boolean power = false;
    @Nullable
    private IPlayerWW target;
    private float progress = 0;
    /** Cible muselée, qui sera réduite au silence au prochain épisode. */
    @Nullable
    private IPlayerWW muzzled;
    @Nullable
    private IPlayerWW silenced;
    @Nullable
    private IRole silencedRole;

    public SilencerWerewolf(WereWolfAPI game, IPlayerWW playerWW) {
        super(game, playerWW);
    }

    @Override
    public @NotNull String getDescription() {
        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.silencer_werewolf.description",
                        Formatter.number(game.getConfig().getValue(IntValueBase.SILENCER_WEREWOLF_DISTANCE))))
                .setCommand(game.translate("werewolf.roles.silencer_werewolf.desc_command"))
                .setPower(game.translate("werewolf.description.werewolf"))
                .build();
    }

    @Override
    public void recoverPower() {

    }

    /** Pas de condition « vivant » : un joueur muselé doit retrouver la parole même si le Museleur est mort. */
    @GameEventHandler
    public void onDay(DayEvent event) {

        if (this.everyOtherDay.skip(game, event.getNumber())) return;

        this.restoreSpeech();
        this.applySilence();
        this.clearAffectedPlayer();

        if (!isAbilityEnabled() || !this.getPlayerWW().isState(StatePlayer.ALIVE)) {
            this.power = false;
            return;
        }

        this.power = true;
        this.getPlayerWW().sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.silencer_werewolf.power");
    }

    private void restoreSpeech() {

        IPlayerWW player = this.silenced;
        IRole role = this.silencedRole;
        this.silenced = null;
        this.silencedRole = null;

        if (player == null || role == null) return;
        if (!player.isState(StatePlayer.ALIVE) || role.isAbilityEnabled()) return;

        // Le silence du troisième vote est permanent
        if (((UrnVoteManager) game.getBuildingsManager().getUrnVoteManager()).isSilencedByVote(role)) return;

        role.enableAbilities();
        player.sendMessageWithKey(Prefix.GREEN, "werewolf.roles.silencer_werewolf.silence_end");
    }

    private void applySilence() {

        IPlayerWW player = this.muzzled;
        this.muzzled = null;

        if (player == null || !player.isState(StatePlayer.ALIVE)) return;

        IRole role = player.getRole();

        if (Ronin.isImmuneToSilence(role)) return;

        // Déjà réduit au silence par autre chose : ce n'est pas au Museleur de lui rendre la parole
        if (role.isAbilityEnabled()) {
            role.disableAbilities();
            this.silenced = player;
            this.silencedRole = role;
        }

        player.sendMessageWithKey(Prefix.RED, "werewolf.roles.silencer_werewolf.disable_target");

        if (!role.isCamp(Camp.VILLAGER)) {
            player.sendMessageWithKey(Prefix.RED, "werewolf.roles.silencer_werewolf.reveal_identity",
                    Formatter.player(this.getPlayerWW().getName()));
        }
    }

    @Override
    public void second() {

        if (this.target == null || !isAbilityEnabled()) return;
        if (!this.getPlayerWW().isState(StatePlayer.ALIVE)) return;

        if (!this.target.isState(StatePlayer.ALIVE)) {
            this.clearAffectedPlayer();
            return;
        }

        int distance = game.getConfig().getValue(IntValueBase.SILENCER_WEREWOLF_DISTANCE);

        if (this.target.distance(this.getPlayerWW()) > distance) return;

        long allies = game.getAlivePlayersWW().stream()
                .filter(playerWW -> !playerWW.equals(this.getPlayerWW()) && !playerWW.equals(this.target))
                .filter(playerWW -> playerWW.getRole().isWereWolf())
                .filter(playerWW -> playerWW.distance(this.target) <= distance)
                .count();

        this.progress += 1 + allies * ALLY_BONUS;

        if (this.progress < REQUIRED_TIME) return;

        IPlayerWW player = this.target;
        this.clearAffectedPlayer();

        SilencerMuzzleEvent event = new SilencerMuzzleEvent(this.getPlayerWW(), player);
        GameEvents.call(event);

        if (event.isCancelled()) {
            this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
            return;
        }

        this.muzzled = player;
        this.getPlayerWW().sendMessageWithKey(Prefix.GREEN, "werewolf.roles.silencer_werewolf.success",
                Formatter.player(player.getName()));
    }

    @GameEventHandler
    public void onActionBar(ActionBarEvent event) {

        if (this.target == null || !event.getPlayerUUID().equals(this.getPlayerUUID())) return;

        event.getActionBar().append(" ").append(game.translate("werewolf.roles.silencer_werewolf.progress",
                Formatter.player(this.target.getName()),
                Formatter.number((int) Math.min(100, this.progress * 100 / REQUIRED_TIME))));
    }

    @Override
    public void addAffectedPlayer(IPlayerWW iPlayerWW) {
        this.target = iPlayerWW;
        this.progress = 0;
    }

    @Override
    public void removeAffectedPlayer(IPlayerWW iPlayerWW) {
        if (iPlayerWW.equals(this.target)) {
            this.clearAffectedPlayer();
        }
    }

    @Override
    public void clearAffectedPlayer() {
        this.target = null;
        this.progress = 0;
    }

    @Override
    public List<? extends IPlayerWW> getAffectedPlayers() {
        return this.target == null ? Collections.emptyList() : Collections.singletonList(this.target);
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
