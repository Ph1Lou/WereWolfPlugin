package fr.ph1lou.werewolfplugin.roles.villagers;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.RequireAbility;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalParticle;
import fr.ph1lou.werewolfapi.events.game.life_cycle.AnnouncementDeathEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.FinalDeathEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Spec Occultiste (https://doc.uhcworld.fr/loup-garou/roles/villageois/occultiste/) :
 * - il voit uniquement les rôles des morts ayant une aura Obscure ou tués par un joueur à aura
 *   Obscure, sans le pourcentage de chances lié à l'Honneur ;
 * - à chaque kill, des particules noires émanent du tueur et se répandent aux joueurs qu'il croise,
 *   qui les répandent à leur tour ; elles sont visibles de 1 min à 5 min après la mort.
 */
@Role(key = RoleBase.OCCULTIST,
        defaultAura = Aura.DARK,
        category = Category.VILLAGER,
        attribute = RoleAttribute.MINOR_INFORMATION)
public class Occultist extends Villager {

    private static final String HIDDEN_ROLE = "werewolf.configurations.hidden_roles.magic";
    private static final int VISIBLE_DELAY = 60;
    private static final int VISIBLE_DURATION = 4 * 60;
    /** Distance à partir de laquelle deux joueurs sont considérés comme s'étant croisés. */
    private static final double CROSS_DISTANCE = 8;

    /** Joueur porteur -> instant (timer de la partie, en s) de la mort à l'origine de ses particules. */
    private final Map<UUID, Integer> marked = new HashMap<>();
    /** Rôle annoncé avant toute modification (Honneur...), par mort, pour l'Occultiste. */
    private final Map<UUID, String> originalRoles = new HashMap<>();

    public Occultist(WereWolfAPI api, IPlayerWW playerWW) {
        super(api, playerWW);
    }

    @GameEventHandler(priority = HandlerPriority.LOWEST)
    public void onAnnouncementOriginal(AnnouncementDeathEvent event) {
        if (!event.getTargetPlayer().equals(this.getPlayerWW())) return;
        if (!this.isAbilityEnabled()) return;
        this.originalRoles.put(event.getPlayerWW().getUUID(), event.getRole());
    }

    @GameEventHandler(priority = HandlerPriority.HIGH, ignoreCancelled = true)
    @RequireAbility
    public void onAnnouncement(AnnouncementDeathEvent event) {

        if (!event.getTargetPlayer().equals(this.getPlayerWW())) return;

        IPlayerWW dead = event.getPlayerWW();
        String original = this.originalRoles.remove(dead.getUUID());

        boolean visible = dead.getRole().getAura() == Aura.DARK
                          || dead.getLastKiller()
                                  .map(killer -> killer.getRole().getAura() == Aura.DARK)
                                  .orElse(false);

        if (!visible) {
            event.setRole(HIDDEN_ROLE);
        } else if (original != null) {
            event.setRole(original);
        }
    }

    @GameEventHandler(priority = HandlerPriority.MONITOR)
    public void onFinalDeath(FinalDeathEvent event) {
        event.getPlayerWW().getLastKiller()
                .filter(killer -> !killer.equals(event.getPlayerWW()))
                .ifPresent(killer -> this.marked.put(killer.getUUID(), game.getTimer()));
    }

    @Override
    public void second() {

        int now = game.getTimer();
        this.marked.values().removeIf(deathTime -> now - deathTime > VISIBLE_DELAY + VISIBLE_DURATION);

        if (this.marked.isEmpty()) return;

        // Propagation : chaque porteur transmet les particules aux joueurs qu'il croise.
        Map<UUID, Integer> spread = new HashMap<>();
        this.marked.forEach((uuid, deathTime) -> game.getPlayerWW(uuid)
                .filter(carrier -> carrier.isState(StatePlayer.ALIVE))
                .ifPresent(carrier -> game.getAlivePlayersWW().stream()
                        .filter(other -> !other.equals(carrier))
                        .filter(other -> carrier.distance(other) <= CROSS_DISTANCE)
                        .forEach(other -> spread.merge(other.getUUID(), deathTime, Math::max))));
        spread.forEach((uuid, deathTime) -> this.marked.merge(uuid, deathTime, Math::max));

        // Affichage : seul l'Occultiste voit les particules.
        if (!this.getPlayerWW().isState(StatePlayer.ALIVE) || !this.isAbilityEnabled()) return;

        Player occultist = Bukkit.getPlayer(this.getPlayerUUID());
        if (occultist == null) return;

        this.marked.forEach((uuid, deathTime) -> {
            if (now - deathTime < VISIBLE_DELAY) return;
            Player carrier = Bukkit.getPlayer(uuid);
            if (carrier == null || carrier.getWorld() != occultist.getWorld()) return;
            if (!game.getPlayerWW(uuid).map(playerWW -> playerWW.isState(StatePlayer.ALIVE)).orElse(false)) return;
            VersionUtils.getVersionUtils().spawnParticle(occultist, UniversalParticle.SQUID_INK,
                    carrier.getLocation().add(0, 1.0, 0), 6, 0.3, 0.5, 0.3, 0.0);
        });
    }

    @Override
    public @NotNull String getDescription() {
        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.occultist.description"))
                .build();
    }
}
