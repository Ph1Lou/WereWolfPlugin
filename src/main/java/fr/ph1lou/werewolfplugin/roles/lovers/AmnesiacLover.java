package fr.ph1lou.werewolfplugin.roles.lovers;

import com.google.common.collect.Sets;
import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.IntValue;
import fr.ph1lou.werewolfapi.annotations.Lover;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.LoverBase;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.Sound;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.events.ActionBarEvent;
import fr.ph1lou.werewolfapi.events.UpdateNameTagEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.FinalDeathEvent;
import fr.ph1lou.werewolfapi.events.game.utils.EndPlayerMessageEvent;
import fr.ph1lou.werewolfapi.events.lovers.AmnesiacLoverDeathEvent;
import fr.ph1lou.werewolfapi.events.lovers.AnnouncementLoverDeathEvent;
import fr.ph1lou.werewolfapi.events.lovers.AroundLoverEvent;
import fr.ph1lou.werewolfapi.events.lovers.RevealAmnesiacLoversEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.lovers.ILover;
import fr.ph1lou.werewolfapi.lovers.impl.LoverBaseImpl;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.Utils;
import org.bukkit.event.Listener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

//todo configurer la distance dans le gui
@Lover(
        key = LoverBase.AMNESIAC_LOVER, color = AmnesiacLover.COLOR, configValues = @IntValue(key = IntValueBase.AMNESIAC_LOVER_DISTANCE,
        defaultValue = 40,
        meetUpValue = 40,
        step = 2,
        item = UniversalMaterial.PINK_WOOL
))
public class AmnesiacLover extends LoverBaseImpl implements ILover, Listener {

    public static final String COLOR = "werewolf.lovers.amnesiac_lover.color";

    private final WereWolfAPI game;
    private IPlayerWW amnesiacLover1;
    private IPlayerWW amnesiacLover2;
    private boolean find = false;
    private boolean death = false;

    public AmnesiacLover(WereWolfAPI game, IPlayerWW amnesiacLover1, IPlayerWW amnesiacLover2) {
        this.game = game;
        this.amnesiacLover1 = amnesiacLover1;
        this.amnesiacLover2 = amnesiacLover2;
        getLovers().forEach(playerWW -> playerWW.addLover(this));
    }

    public List<? extends IPlayerWW> getLovers() {
        return new ArrayList<>(Arrays.asList(this.amnesiacLover1, this.amnesiacLover2));
    }

    public IPlayerWW getOtherLover(IPlayerWW playerWW) {
        return playerWW.equals(this.amnesiacLover1) ? this.amnesiacLover2 : this.amnesiacLover1;
    }

    @GameEventHandler(priority = HandlerPriority.HIGH)
    public void onFinalDeath(FinalDeathEvent event) {

        if (this.death) return;

        if (!getLovers().contains(event.getPlayerWW())) return;

        this.death = true;

        GameEvents.unregister(this);

        if (!this.find) return;

        IPlayerWW playerWW1 = getOtherLover(event.getPlayerWW());

        game.getPlayersWW().forEach(playerWW -> {
            AnnouncementLoverDeathEvent event1 = new AnnouncementLoverDeathEvent(this, event.getPlayerWW(), playerWW, "werewolf.lovers.lover.lover_death");
            GameEvents.call(event1);

            if (!event1.isCancelled()) {
                playerWW.sendMessageWithKey("werewolf.lovers.lover.lover_death", Formatter.player(playerWW1.getName()));
            }

        });

        game.getModerationManager().getModerators().stream()
                .filter(uuid -> !game.getPlayerWW(uuid).isPresent())
                .map(GameServer::getPlayer)
                .filter(Objects::nonNull)
                .forEach(player1 -> player1.sendMessage(game.translate("werewolf.lovers.lover.lover_death", Formatter.player(playerWW1.getName()))));

        GameServer.sendConsoleMessage(game.translate("werewolf.lovers.lover.lover_death", Formatter.player(playerWW1.getName())));

        GameEvents.call(
                new AmnesiacLoverDeathEvent(event.getPlayerWW(), playerWW1));
        game.death(playerWW1);
        game.getConfig().removeOneLover(LoverBase.AMNESIAC_LOVER);
    }


    @Override
    public void second() {

        if (this.find) return;

        if (this.death) return;

        if (amnesiacLover1.distance(amnesiacLover2) <
            this.game.getConfig().getValue(IntValueBase.AMNESIAC_LOVER_DISTANCE)) {

            GameEvents.call(new RevealAmnesiacLoversEvent(
                    Sets.newHashSet(this.amnesiacLover1, this.amnesiacLover2)));
            GameEvents.call(new UpdateNameTagEvent(this.amnesiacLover1));
            GameEvents.call(new UpdateNameTagEvent(this.amnesiacLover2));

            this.find = true;
            announceAmnesiacLoversOnJoin(this.amnesiacLover1);
            announceAmnesiacLoversOnJoin(this.amnesiacLover2);
            game.checkVictory();

        }
    }

    public void announceAmnesiacLoversOnJoin(IPlayerWW playerWW) {

        if (!this.find) return;

        if (this.amnesiacLover1.equals(playerWW)) {
            playerWW.sendMessageWithKey("werewolf.lovers.lover.description",
                    Formatter.player(this.amnesiacLover2.getName()));
            playerWW.sendSound(Sound.PORTAL_TRAVEL);
        } else if (this.amnesiacLover2.equals(playerWW)) {
            playerWW.sendMessageWithKey("werewolf.lovers.lover.description",
                    Formatter.player(this.amnesiacLover1.getName()));
            playerWW.sendSound(Sound.PORTAL_TRAVEL);
        }
    }


    private void buildActionbarLover(OnlinePlayer player, StringBuilder sb, List<IPlayerWW> list) {

        list
                .stream()
                .filter(playerWW -> playerWW.isState(StatePlayer.ALIVE))
                .filter(playerWW -> !playerWW.getUUID().equals(player.getUniqueId()))
                .peek(playerWW -> sb.append(" §d♥ ")
                        .append(playerWW.getName())
                        .append(" "))
                .forEach(playerWW -> sb
                        .append(Utils.updateArrow(player,
                                playerWW.getPosition())));
    }

    @GameEventHandler
    public void onActionBarGameLoverEvent(ActionBarEvent event) {

        if (!this.find) return;

        if (this.death) return;

        if (!this.game.isState(StateGame.GAME)) return;

        UUID uuid = event.getPlayerUUID();
        IPlayerWW playerWW = this.game.getPlayerWW(uuid).orElse(null);

        if (!getLovers().contains(playerWW)) return;

        StringBuilder sb = event.getActionBar();
        OnlinePlayer player = GameServer.getPlayer(uuid);

        if (player == null) return;

        if (playerWW == null) return;

        if (!playerWW.isState(StatePlayer.ALIVE)) return;

        if (!this.find) {
            return;
        }

        buildActionbarLover(player,
                sb,
                new ArrayList<>(Arrays.asList(this.amnesiacLover1, this.amnesiacLover2)));
    }

    @GameEventHandler
    public void onEndPlayerMessage(EndPlayerMessageEvent event) {

        IPlayerWW playerWW = event.getPlayerWW();

        if (!getLovers().contains(playerWW)) return;

        IPlayerWW playerWW1 = getOtherLover(playerWW);

        StringBuilder sb = event.getEndMessage();

        sb.append(this.game.translate("werewolf.end.lover",
                Formatter.player(playerWW1.getName() + " ")));
    }

    @Override
    public boolean isAlive() {
        return !death;
    }

    @Override
    public void dissolve() {
        if (this.death) return;
        this.death = true;
        getLovers().forEach(playerWW -> playerWW.removeLover(this));
        GameEvents.unregister(this);
        this.game.getLoversManager().removeLover(this);
    }


    public boolean isRevealed() {
        return find;
    }

    @Override
    public boolean swap(IPlayerWW playerWW, IPlayerWW playerWW1) {

        if (playerWW.equals(playerWW1)) return false;

        if (this.getLovers().contains(playerWW1)) return false;

        if (this.death) return false;

        if (this.amnesiacLover1.equals(playerWW)) {
            this.amnesiacLover1 = playerWW1;
        } else {
            this.amnesiacLover2 = playerWW1;
        }


        for (IPlayerWW playerWW2 : getLovers()) {
            announceAmnesiacLoversOnJoin(playerWW2);
        }
        return true;
    }

    @GameEventHandler
    public void onAroundLoverEvent(AroundLoverEvent event) {

        if (this.death) return;

        for (IPlayerWW playerWW : event.getPlayerWWS()) {
            if (getLovers().contains(playerWW)) {
                event.addPlayer(getOtherLover(playerWW));
                break;
            }
        }
    }
}
