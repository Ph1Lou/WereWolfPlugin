package fr.ph1lou.werewolfplugin.roles.villagers;

import fr.ph1lou.werewolfapi.annotations.Configuration;
import fr.ph1lou.werewolfapi.annotations.ConfigurationBasic;
import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.RequireAlive;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.LoverBase;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.events.game.utils.WinConditionsCheckEvent;
import fr.ph1lou.werewolfapi.events.lovers.AroundLoverEvent;
import fr.ph1lou.werewolfapi.events.roles.rival.RivalLoverEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.impl.RoleImpl;
import fr.ph1lou.werewolfapi.role.interfaces.IAffectedPlayers;
import fr.ph1lou.werewolfapi.role.interfaces.IPower;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Role(key = RoleBase.CUPID, category = Category.VILLAGER,
        attribute = RoleAttribute.HYBRID,
        configurations = {
                @Configuration(config = @ConfigurationBasic(key = ConfigBase.RANDOM_CUPID)),
                @Configuration(config = @ConfigurationBasic(key = ConfigBase.AMNESIAC_LOVERS))
        })
public class Cupid extends RoleImpl implements IAffectedPlayers, IPower {

    private final List<IPlayerWW> affectedPlayer = new ArrayList<>();
    private boolean power = true;
    private boolean brokenByRival = false;

    public Cupid(WereWolfAPI api, IPlayerWW playerWW) {
        super(api, playerWW);
    }

    @Override
    public void setPower(boolean power) {
        this.power = power;
    }

    @Override
    public boolean hasPower() {
        return (this.power);
    }

    @Override
    public void addAffectedPlayer(IPlayerWW playerWW) {
        this.affectedPlayer.add(playerWW);
    }

    @Override
    public void removeAffectedPlayer(IPlayerWW playerWW) {
        this.affectedPlayer.remove(playerWW);
    }

    @Override
    public void clearAffectedPlayer() {
        this.affectedPlayer.clear();
    }

    @Override
    public List<IPlayerWW> getAffectedPlayers() {
        return (this.affectedPlayer);
    }

    @Override
    public @NotNull String getDescription() {

        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.cupid.description"))
                .setItems(game.translate("werewolf.roles.cupid.items"))
                .addExtraLines(game.translate("werewolf.roles.cupid.lover",
                        Formatter.format("&lovers&", this.affectedPlayer.isEmpty() ?
                                this.hasPower() ?
                                        game.getConfig().isConfigActive(ConfigBase.RANDOM_CUPID) ?
                                                game.translate("werewolf.roles.cupid.wait", Formatter.timer(game, TimerBase.LOVER_DURATION)) :
                                                game.translate("werewolf.roles.cupid.lover_designation_message",
                                                        Formatter.timer(game, TimerBase.LOVER_DURATION)) :
                                        game.translate("werewolf.roles.cupid.none") :
                                affectedPlayer.stream().map(IPlayerWW::getName)
                                        .collect(Collectors.joining(" ")))))
                .build();
    }

    @Override
    public void recoverPower() {

    }

    @GameEventHandler
    @RequireAlive
    public void onLoverKilledByRival(RivalLoverEvent event) {
        if (this.affectedPlayer.remove(event.getTargetWW())) {
            this.brokenByRival = true;
        }
    }

    /**
     * Spec : l'amoureux qui survit au Rival gagne toujours avec son Cupidon.
     */
    @GameEventHandler
    @RequireAlive
    public void onDetectVictoryWithSurvivor(WinConditionsCheckEvent event) {

        if (event.isWin() || !this.brokenByRival) return;

        if (this.affectedPlayer.stream().noneMatch(playerWW -> playerWW.isState(StatePlayer.ALIVE))) return;

        AroundLoverEvent winners = new AroundLoverEvent(new HashSet<>(Collections.singleton(this.getPlayerWW())));
        GameEvents.call(winners);

        if (winners.getPlayerWWS().containsAll(game.getAlivePlayersWW())) {
            event.setWin();
            event.setVictoryTeam(LoverBase.LOVER);
        }
    }

    @GameEventHandler
    @RequireAlive
    public void onAroundLoverEvent(AroundLoverEvent event) {

        if (event.getPlayerWWS().contains(getPlayerWW())) {
            for (IPlayerWW playerWW : affectedPlayer) {
                event.addPlayer(playerWW);
            }
            return;
        }

        for (IPlayerWW playerWW : event.getPlayerWWS()) {
            if (affectedPlayer.contains(playerWW)) {
                event.addPlayer(getPlayerWW());
                break;
            }
        }
    }
}
