package fr.ph1lou.werewolfplugin.configs;

import fr.ph1lou.werewolfapi.annotations.Configuration;
import fr.ph1lou.werewolfapi.annotations.ConfigurationBasic;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.events.UpdateNameTagEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.GameServer;

@Configuration(config = @ConfigurationBasic(key = ConfigBase.RED_NAME_TAG, defaultValue = true, meetUpValue = true))
public class RedNameTag extends ListenerWerewolf {

    public RedNameTag(WereWolfAPI main) {
        super(main);
    }

    @Override
    public void register(boolean isActive) {
        super.register(isActive);
        GameServer.getOnlinePlayers().forEach(player -> GameEvents.call(
                new UpdateNameTagEvent(player)));
    }
}
