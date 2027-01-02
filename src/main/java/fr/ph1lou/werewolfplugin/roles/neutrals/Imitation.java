package fr.ph1lou.werewolfplugin.roles.neutrals;

import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.events.UpdateNameTagEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.FirstDeathEvent;
import fr.ph1lou.werewolfapi.events.roles.StealEvent;
import fr.ph1lou.werewolfapi.events.werewolf.NewWereWolfEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import fr.ph1lou.werewolfplugin.game.GameManager;
import fr.ph1lou.werewolfplugin.utils.DeathTimings;
import net.md_5.bungee.api.chat.ClickEvent;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

import java.util.Map;

/**
 * Le pouvoir de l'Imitateur. Il survit à ses changements de rôle : à chaque meurtre,
 * l'Imitateur peut abandonner le rôle qu'il imite pour celui de sa victime.
 */
public class Imitation extends ListenerWerewolf {

    /** Le rôle joué en ce moment : l'Imitateur lui-même, puis les rôles imités. */
    private IRole role;
    private boolean imitating = false;
    /** Cœurs permanents donnés par le rôle imité, rendus quand il en change. */
    private double bonusHealth = 0;

    Imitation(WereWolfAPI game, IRole imitator) {
        super(game);
        this.role = imitator;
        ((GameManager) game).getImitations().put(imitator, this);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onFirstDeathEvent(FirstDeathEvent event) {

        IPlayerWW victimWW = event.getPlayerWW();
        IPlayerWW playerWW = this.role.getPlayerWW();

        if (!this.canImitate(victimWW) || !playerWW.isState(StatePlayer.ALIVE) || !this.role.isAbilityEnabled()) return;

        playerWW.sendMessage(VersionUtils.getVersionUtils().createClickableText(
                this.getGame().translate(Prefix.YELLOW, "werewolf.roles.imitator.offer",
                        Formatter.player(victimWW.getName()),
                        Formatter.number(DeathTimings.FINAL)),
                String.format("/ww %s %s",
                        this.getGame().translate("werewolf.roles.imitator.command"),
                        victimWW.getUUID()),
                ClickEvent.Action.RUN_COMMAND));
    }

    /**
     * Spec : il choisit dans les 10 secondes qui suivent la mort de sa victime.
     */
    public boolean canImitate(IPlayerWW victimWW) {

        IPlayerWW playerWW = this.role.getPlayerWW();

        return playerWW.getRole().equals(this.role)
                && !victimWW.equals(playerWW)
                && !victimWW.isState(StatePlayer.ALIVE)
                && !victimWW.getRole().isKey(RoleBase.IMITATOR)
                && victimWW.getLastKiller().filter(playerWW::equals).isPresent()
                && this.getGame().getTimer() - victimWW.getDeathTime() <= DeathTimings.FINAL;
    }

    public void imitate(IPlayerWW victimWW) {

        IPlayerWW playerWW = this.role.getPlayerWW();
        IRole oldRole = this.role;
        IRole newRole = victimWW.getRole().publicClone();

        if (newRole == null) {
            return;
        }

        this.leave(oldRole);

        this.role = newRole;
        Map<IRole, Imitation> imitations = ((GameManager) this.getGame()).getImitations();
        imitations.remove(oldRole);
        imitations.put(newRole, this);
        playerWW.setRole(newRole);
        BukkitUtils.registerListener(newRole);

        if (!this.imitating) {
            this.imitating = true;
            playerWW.addDeathRole(oldRole.getKey());
            // L'Imitateur ne reçoit plus les événements : le pouvoir les écoute à sa place.
            this.register(true);
        }

        if (oldRole.isInfected()) {
            newRole.setInfected();
        } else if (newRole.isWereWolf()) {
            Bukkit.getPluginManager().callEvent(new NewWereWolfEvent(playerWW));
        }

        // Il garde sa condition de victoire.
        newRole.setTransformedToNeutral(true);

        playerWW.sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.thief.realized_theft",
                Formatter.role(this.getGame().translate(newRole.getKey())));
        playerWW.sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.thief.details");

        Bukkit.getPluginManager().callEvent(new StealEvent(playerWW, victimWW, newRole.getKey()));

        newRole.removeTemporaryAuras();

        double healthBefore = playerWW.getMaxHealth();

        newRole.recoverPower();
        newRole.recoverPotionEffects();

        if (oldRole.isSolitary()) {
            newRole.setSolitary(true);
        } else if (newRole.isSolitary() && playerWW.getMaxHealth() < 30) {
            playerWW.addPlayerMaxHealth(Math.min(8, 30 - playerWW.getMaxHealth()));
        }

        this.bonusHealth = Math.max(0, playerWW.getMaxHealth() - healthBefore);

        Bukkit.getPluginManager().callEvent(new UpdateNameTagEvent(playerWW));

        if (!victimWW.isState(StatePlayer.DEATH)) {
            this.getGame().death(victimWW);
        }
        this.getGame().checkVictory();
    }

    /**
     * Retire tout ce que donnait l'ancien rôle : on n'imite qu'un rôle à la fois.
     */
    private void leave(IRole oldRole) {

        IPlayerWW playerWW = oldRole.getPlayerWW();

        HandlerList.unregisterAll((Listener) oldRole);
        oldRole.disableAbilities();
        playerWW.clearPotionEffects(oldRole.getKey());
        playerWW.clearPotionEffects(RoleBase.WEREWOLF);

        if (this.bonusHealth > 0) {
            playerWW.removePlayerMaxHealth(this.bonusHealth);
            this.bonusHealth = 0;
        }
    }
}
