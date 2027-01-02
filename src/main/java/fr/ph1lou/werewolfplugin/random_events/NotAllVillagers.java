package fr.ph1lou.werewolfplugin.random_events;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.RandomEvent;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Camp;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UpdateCompositionReason;
import fr.ph1lou.werewolfapi.events.UpdatePlayerNameTagEvent;
import fr.ph1lou.werewolfapi.events.game.game_cycle.UpdateCompositionEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.AnnouncementDeathEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.FinalDeathEvent;
import fr.ph1lou.werewolfapi.events.game.timers.RepartitionEvent;
import fr.ph1lou.werewolfapi.events.random_events.NotAllVillagersEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolfapi.utils.EventUtils;
import fr.ph1lou.werewolfplugin.Register;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Spec « Not All Villagers » : à la mort d'un joueur du camp des Villageois (hors Hybrides),
 * le rôle affiché se limite à « Simple Villageois ». Miroir de NotAllWereWolfs.
 */
@RandomEvent(key = NotAllVillagers.KEY, loreKey = "werewolf.random_events.not_all_villagers.description")
public class NotAllVillagers extends ListenerWerewolf {

    public static final String KEY = "werewolf.random_events.not_all_villagers.name";

    public NotAllVillagers(WereWolfAPI game) {
        super(game);
    }

    @GameEventHandler(priority = HandlerPriority.HIGHEST, ignoreCancelled = true)
    public void onRoles(RepartitionEvent event) {

        if (!EventUtils.callCancellable(new NotAllVillagersEvent())) {
            this.register(false);
            return;
        }

        List<IRole> defaultVillagers = this.getGame().getPlayersWW().stream()
                .filter(this::isDefaultVillager)
                .map(IPlayerWW::getRole)
                .collect(Collectors.toList());

        defaultVillagers.forEach(r -> this.getGame().getConfig().removeOneRole(r.getKey()));
        defaultVillagers.forEach(r -> this.getGame().getConfig().addOneRole(RoleBase.VILLAGER));
    }

    @GameEventHandler(priority = HandlerPriority.HIGH)
    public void onDeathAnnounce(AnnouncementDeathEvent event) {
        if (!this.isDefaultVillager(event.getRole())) return;

        event.setRole(RoleBase.VILLAGER);
    }

    @GameEventHandler(priority = HandlerPriority.LOWEST)
    public void onAnnounceDeath(FinalDeathEvent event) {
        if (!this.isDefaultVillager(event.getPlayerWW())) return;
        this.getGame().getConfig().removeOneRole(RoleBase.VILLAGER);
    }

    @GameEventHandler(priority = HandlerPriority.HIGHEST)
    public void onCompositionUpdate(UpdateCompositionEvent event) {
        if (!this.isDefaultVillager(event.getKey())) return;
        if (event.getReason() != UpdateCompositionReason.DEATH) return;
        event.setCancelled(true);
    }

    @GameEventHandler(priority = HandlerPriority.HIGH)
    public void onUpdatePlayerNameTag(UpdatePlayerNameTagEvent event) {
        IPlayerWW playerWW = this.getGame().getPlayerWW(event.getPlayerUUID()).orElse(null);

        if (playerWW == null) return;

        if (!playerWW.isState(StatePlayer.DEATH)) return;

        if (!this.isDefaultVillager(playerWW)) return;

        if (this.getGame().getConfig().isConfigActive(ConfigBase.SHOW_ROLE_TO_DEATH)) {
            event.setSuffix(event.getSuffix()
                    .replace(this.getGame().translate(playerWW.getRole().getKey()),
                            "")
                    + this.getGame().translate(RoleBase.VILLAGER));
        } else if (this.getGame().getConfig().isConfigActive(ConfigBase.SHOW_ROLE_CATEGORY_TO_DEATH)) {
            event.setSuffix(event.getSuffix()
                    .replace(this.getGame().translate(playerWW.getRole().getCamp().getKey()),
                            "")
                    + this.getGame().translate(Camp.VILLAGER.getKey()));
        }
    }

    private boolean isDefaultVillager(IPlayerWW playerWW) {
        return this.isDefaultVillager(playerWW.getRole());
    }

    private boolean isDefaultVillager(IRole role) {
        return this.isDefaultVillager(role.getKey());
    }

    private boolean isDefaultVillager(String key) {
        return Register.get().getRolesRegister().stream().filter(r -> r.getMetaDatas().key().equalsIgnoreCase(key))
                .anyMatch(r -> r.getMetaDatas().category() == Category.VILLAGER
                               && r.getMetaDatas().attribute() != RoleAttribute.HYBRID
                               && !Objects.equals(r.getMetaDatas().key(), RoleBase.VILLAGER));
    }
}
