package fr.ph1lou.werewolfplugin.configs;

import fr.ph1lou.werewolfapi.annotations.Configuration;
import fr.ph1lou.werewolfapi.annotations.ConfigurationBasic;
import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.events.UpdateNameTagEvent;
import fr.ph1lou.werewolfapi.events.UpdatePlayerNameTagEvent;
import fr.ph1lou.werewolfapi.events.game.game_cycle.UpdateCompositionEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.AnnouncementDeathEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;

@Configuration(config = @ConfigurationBasic(key = ConfigBase.SHOW_ROLE_TO_DEATH, defaultValue = true,
        meetUpValue = true,
        incompatibleConfigs = {ConfigBase.SHOW_ROLE_CATEGORY_TO_DEATH}))
public class ShowDeathRole extends ListenerWerewolf {

    public ShowDeathRole(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler(priority = HandlerPriority.LOW)
    public void onAnnounceDeath(AnnouncementDeathEvent event) {
        event.setFormat("werewolf.announcement.death_message_with_role");
    }

    @GameEventHandler(priority = HandlerPriority.LOWEST)
    public void onCompositionUpdate(UpdateCompositionEvent event) {
        event.setCancelled(false);
    }

    @GameEventHandler(priority = HandlerPriority.LOW)
    public void onUpdate(UpdatePlayerNameTagEvent event) {

        WereWolfAPI game = this.getGame();

        IPlayerWW playerWW = game.getPlayerWW(event.getPlayerUUID()).orElse(null);

        if (playerWW == null) {
            return;
        }

        if (!playerWW.isState(StatePlayer.DEATH)) return;

        event.setSuffix(event.getSuffix()
                .replace(game.translate("werewolf.score_board.death"),
                        "")
                + game.translate(playerWW.getDeathRole()));
    }


    @Override
    public void register(boolean isActive) {
        super.register(isActive);
        GameServer.getOnlinePlayers().forEach(player -> GameEvents.call(
                new UpdateNameTagEvent(player)));
    }


}
