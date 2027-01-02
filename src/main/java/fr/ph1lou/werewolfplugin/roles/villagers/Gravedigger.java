package fr.ph1lou.werewolfplugin.roles.villagers;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.FinalDeathEvent;
import fr.ph1lou.werewolfapi.events.roles.gravedigger.CreateGravediggerClueEvent;
import fr.ph1lou.werewolfapi.events.roles.gravedigger.TriggerGravediggerClueEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.Position;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.impl.RoleImpl;
import fr.ph1lou.werewolfapi.role.interfaces.IAffectedPlayers;
import fr.ph1lou.werewolfapi.role.interfaces.IPower;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import fr.ph1lou.werewolfapi.utils.Utils;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Spec Fossoyeur (https://doc.uhcworld.fr/loup-garou/roles/villageois/fossoyeur/) :
 * - en restant 10 s sur le lieu de mort d'un joueur, il obtient des informations sur les
 *   6 derniers joueurs que le mort a croisés ;
 * - le cadavre change d'état toutes les 7 min : 0 = 2/3 des joueurs + véritable rôle,
 *   1 = 2/3 des joueurs, 2 = 1/3 des joueurs, 3 = rien ;
 * - une fois par épisode, /lg fossoyer : il traque le prochain mort annoncé. La traque est
 *   imprécise au début et se précise à mesure que le cadavre se décompose ; sur place, il obtient
 *   1/3 des joueurs en plus.
 */
@Role(key = RoleBase.GRAVEDIGGER,
        defaultAura = Aura.DARK,
        category = Category.VILLAGER,
        attribute = RoleAttribute.MINOR_INFORMATION)
public class Gravedigger extends RoleImpl implements IAffectedPlayers, IPower {

    private static final int MAX_CROSSED = 6;
    /** Distance à partir de laquelle deux joueurs sont considérés comme s'étant croisés. */
    private static final double CROSS_DISTANCE = 8;
    private static final double INVESTIGATE_DISTANCE = 3;
    private static final int INVESTIGATE_SECONDS = 10;
    private static final int DECOMPOSITION_STEP = 7 * 60;
    private static final int LAST_STATE = 3;
    /** Erreur maximale de la flèche de traque selon l'état du cadavre (en degrés). */
    private static final double[] TRACKING_ERROR = {90, 45, 20, 0};
    private static final int TRACKING_PERIOD = 5;

    private final List<IPlayerWW> affectedPlayers = new ArrayList<>();
    private final List<Corpse> corpses = new ArrayList<>();
    /** Pour chaque joueur, les derniers joueurs croisés (le plus récent en tête). */
    private final Map<UUID, LinkedList<UUID>> crossed = new HashMap<>();
    private boolean power = false;
    private boolean pendingTracking = false;
    private int seconds = 0;

    public Gravedigger(WereWolfAPI game, IPlayerWW playerWW) {
        super(game, playerWW);
    }

    @Override
    public @NotNull String getDescription() {
        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.gravedigger.description"))
                .setCommand(game.translate("werewolf.roles.gravedigger.description_command"))
                .build();
    }

    @Override
    public void recoverPower() {
    }

    @Override
    public void setPower(boolean power) {
        this.power = power;
    }

    @Override
    public boolean hasPower() {
        return this.power;
    }

    @Override
    public void addAffectedPlayer(IPlayerWW iPlayerWW) {
        this.affectedPlayers.add(iPlayerWW);
    }

    @Override
    public void removeAffectedPlayer(IPlayerWW iPlayerWW) {
        this.affectedPlayers.remove(iPlayerWW);
    }

    @Override
    public void clearAffectedPlayer() {
        this.affectedPlayers.clear();
    }

    @Override
    public List<? extends IPlayerWW> getAffectedPlayers() {
        return this.affectedPlayers;
    }

    /**
     * Une traque par épisode (un épisode = deux cycles, il commence aux jours impairs).
     */
    @GameEventHandler
    public void onDay(DayEvent event) {
        if (event.getNumber() % 2 == 1 && this.getPlayerWW().isState(StatePlayer.ALIVE)) {
            this.setPower(true);
        }
    }

    /**
     * Appelée par la commande /lg fossoyer.
     *
     * @return faux si une traque est déjà en attente
     */
    public boolean startTracking() {
        if (this.pendingTracking) {
            return false;
        }
        this.pendingTracking = true;
        this.setPower(false);
        return true;
    }

    @GameEventHandler(priority = HandlerPriority.MONITOR)
    public void onFinalDeathEvent(FinalDeathEvent event) {

        IPlayerWW dead = event.getPlayerWW();

        if (dead.equals(this.getPlayerWW())) return;
        if (!this.getPlayerWW().isState(StatePlayer.ALIVE)) return;

        Position deathLocation = dead.getDeathPosition();
        if (deathLocation == null || deathLocation.getWorld() == null) return;

        List<IPlayerWW> lastCrossed = this.crossed.getOrDefault(dead.getUUID(), new LinkedList<>())
                .stream()
                .map(game::getPlayerWW)
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .collect(Collectors.toList());

        CreateGravediggerClueEvent clueEvent = new CreateGravediggerClueEvent(this.getPlayerWW(), dead,
                deathLocation, new LinkedHashSet<>(lastCrossed), dead.getRole().getKey());
        GameEvents.call(clueEvent);

        if (clueEvent.isCancelled()) return;

        Corpse corpse = new Corpse(clueEvent.getPlayerWW(), clueEvent.getDeathPosition(),
                game.getTimer(), new ArrayList<>(clueEvent.getNearbyPlayers()), clueEvent.getRoleKey());

        if (this.pendingTracking) {
            this.pendingTracking = false;
            corpse.tracked = true;
            this.getPlayerWW().sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.gravedigger.tracking_started",
                    Formatter.player(dead.getName()));
        }

        this.corpses.add(corpse);
    }

    @Override
    public void second() {

        if (!this.getPlayerWW().isState(StatePlayer.ALIVE)) return;

        this.updateCrossed();

        if (!this.isAbilityEnabled()) return;

        this.seconds++;
        Position location = this.getPlayerWW().getPosition();
        int now = game.getTimer();

        for (Corpse corpse : new ArrayList<>(this.corpses)) {

            boolean sameWorld = corpse.location.isSameWorld(location);

            if (corpse.tracked && sameWorld && this.seconds % TRACKING_PERIOD == 0) {
                this.showTracking(corpse, location, now);
            }

            if (sameWorld && corpse.location.distance(location) <= INVESTIGATE_DISTANCE) {
                corpse.stay++;
            } else {
                corpse.stay = 0;
            }

            if (corpse.stay >= INVESTIGATE_SECONDS) {
                this.corpses.remove(corpse);
                this.investigate(corpse, now);
            }
        }
    }

    private void updateCrossed() {
        List<IPlayerWW> alive = new ArrayList<>(game.getAlivePlayersWW());
        for (int i = 0; i < alive.size(); i++) {
            for (int j = i + 1; j < alive.size(); j++) {
                IPlayerWW first = alive.get(i);
                IPlayerWW second = alive.get(j);
                if (first.distance(second) > CROSS_DISTANCE) continue;
                this.remember(first, second);
                this.remember(second, first);
            }
        }
    }

    private void remember(IPlayerWW playerWW, IPlayerWW other) {
        LinkedList<UUID> list = this.crossed.computeIfAbsent(playerWW.getUUID(), uuid -> new LinkedList<>());
        list.remove(other.getUUID());
        list.addFirst(other.getUUID());
        while (list.size() > MAX_CROSSED) {
            list.removeLast();
        }
    }

    private int getState(Corpse corpse, int now) {
        return Math.min(LAST_STATE, Math.max(0, (now - corpse.deathTime) / DECOMPOSITION_STEP));
    }

    private void showTracking(Corpse corpse, Position location, int now) {
        OnlinePlayer player = GameServer.getPlayer(this.getPlayerUUID());
        if (player == null) return;
        double error = Math.toRadians(TRACKING_ERROR[this.getState(corpse, now)]);
        double angle = Utils.getAngle(location, corpse.location)
                       + (game.getRandom().nextDouble() * 2 - 1) * error;
        Utils.sendParticleArrow(player.getPosition(), player, angle, 20);
    }

    private void investigate(Corpse corpse, int now) {

        int state = this.getState(corpse, now);
        // En tiers : état 0 et 1 → 2/3, état 2 → 1/3, état 3 → rien ; +1/3 si le cadavre était traqué.
        int thirds = state <= 1 ? 2 : state == 2 ? 1 : 0;
        if (corpse.tracked) {
            thirds++;
        }
        int count = Math.min(corpse.lastCrossed.size(),
                (int) Math.round(corpse.lastCrossed.size() * thirds / 3.0));

        List<IPlayerWW> shuffled = new ArrayList<>(corpse.lastCrossed);
        Collections.shuffle(shuffled, game.getRandom());
        List<String> names = shuffled.stream()
                .limit(count)
                .map(IPlayerWW::getName)
                .collect(Collectors.toList());

        String roleKey = state == 0 ? corpse.roleKey : null;

        TriggerGravediggerClueEvent clueEvent = new TriggerGravediggerClueEvent(this.getPlayerWW(),
                corpse.dead, state, corpse.location, corpse.lastCrossed.size(), names, roleKey);
        GameEvents.call(clueEvent);

        if (clueEvent.isCancelled()) {
            this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
            return;
        }

        this.affectedPlayers.add(corpse.dead);

        this.getPlayerWW().sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.gravedigger.state",
                Formatter.player(corpse.dead.getName()),
                Formatter.number(state));

        if (clueEvent.getPlayerNames().isEmpty()) {
            this.getPlayerWW().sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.gravedigger.no_information");
        } else {
            this.getPlayerWW().sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.gravedigger.crossed",
                    Formatter.format("&players&", String.join(", ", clueEvent.getPlayerNames())));
        }

        if (clueEvent.getRoleKey() != null) {
            this.getPlayerWW().sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.gravedigger.true_role",
                    Formatter.role(game.translate(clueEvent.getRoleKey())));
        }
    }

    private static final class Corpse {

        private final IPlayerWW dead;
        private final Position location;
        private final int deathTime;
        private final List<IPlayerWW> lastCrossed;
        private final String roleKey;
        private boolean tracked = false;
        private int stay = 0;

        private Corpse(IPlayerWW dead, Position location, int deathTime, List<IPlayerWW> lastCrossed, String roleKey) {
            this.dead = dead;
            this.location = location;
            this.deathTime = deathTime;
            this.lastCrossed = lastCrossed;
            this.roleKey = roleKey;
        }
    }
}
