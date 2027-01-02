package fr.ph1lou.werewolfplugin.buildings;

import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfplugin.roles.neutrals.Ronin;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Camp;
import fr.ph1lou.werewolfapi.buildings.IBuildingsManager;
import fr.ph1lou.werewolfapi.buildings.IVoteOffice;
import fr.ph1lou.werewolfapi.events.buildings.UrnVoteCastEvent;
import fr.ph1lou.werewolfapi.events.buildings.UrnVoteResultEvent;
import fr.ph1lou.werewolfapi.events.game.vote.AbsentionistListVoteEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolfapi.vote.IUrnVoteManager;
import fr.ph1lou.werewolfplugin.utils.ExposedHelper;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class UrnVoteManager implements IUrnVoteManager {

    private final IBuildingsManager buildingsManager;
    private final WereWolfAPI game;

    private boolean active = false;
    private int session = 0;

    private static final int MIN_VOTES = 3;

    private final Set<IPlayerWW> votedAgainst = new HashSet<>();
    private final Set<IPlayerWW> votedBlankOnce = new HashSet<>();
    private final Map<IPlayerWW, Set<Location>> blankVotedUrns = new HashMap<>();
    private final Set<IPlayerWW> electedPlayers = new HashSet<>();
    private final Map<IPlayerWW, Integer> remoteVotesAgainst = new HashMap<>();
    /** Voix supplémentaires (Honneur, Corbeau), hors capacité des bureaux. */
    private final Map<IPlayerWW, Integer> extraVotesAgainst = new HashMap<>();
    private final Map<IPlayerWW, Integer> ballotDiscardedForSession = new HashMap<>();
    /** Qui a voté contre qui pendant la session en cours (bulletins comptés). */
    private final Map<IPlayerWW, Set<IPlayerWW>> votersAgainst = new HashMap<>();
    /** Rôles réduits au silence par le troisième vote, de façon permanente. */
    private final Set<IRole> silencedRoles = new HashSet<>();

    public UrnVoteManager(IBuildingsManager buildingsManager, WereWolfAPI game) {
        this.buildingsManager = buildingsManager;
        this.game = game;
    }

    @Override
    public boolean isActive() {
        return active;
    }

    public int getSession() {
        return session;
    }

    public boolean hasVotedAgainst(IPlayerWW player) {
        return votedAgainst.contains(player);
    }

    public boolean hasVotedBlankOnce(IPlayerWW player) {
        return votedBlankOnce.contains(player);
    }

    public boolean isElected(IPlayerWW player) {
        return electedPlayers.contains(player);
    }

    public boolean hasBlankVotedUrn(IPlayerWW player, Location urnLocation) {
        Set<Location> urns = blankVotedUrns.get(player);
        return urns != null && urns.contains(urnLocation);
    }

    public void markVotedAgainst(IPlayerWW player) {
        votedAgainst.add(player);
    }

    public void markVotedBlankOnce(IPlayerWW player) {
        votedBlankOnce.add(player);
    }

    public void markBlankVotedUrn(IPlayerWW player, Location urnLocation) {
        blankVotedUrns.computeIfAbsent(player, k -> new HashSet<>()).add(urnLocation);
    }

    /**
     * Result of an attempt to cast a vote-against ballot (office or remote).
     * REJECTED: voter/target not eligible (inactive session, already voted,
     *           target already elected, or office full).
     * COUNTED:  the ballot was recorded and will be tallied.
     * DISCARDED: the ballot was consumed (voter is penalized) but not recorded,
     *            so it will NOT be counted at dépouillement.
     */
    public enum CastResult {
        REJECTED, COUNTED, DISCARDED
    }

    /**
     * Spec : l'Ermite et le Loup-Garou Craintif ne peuvent voter que blanc,
     * et un joueur à -3 d'Honneur perd son droit de vote.
     */
    public boolean canVoteAgainst(IPlayerWW voter) {
        if (voter.getRole().isKey(RoleBase.HERMIT) || voter.getRole().isKey(RoleBase.FEARFUL_WEREWOLF)) {
            return false;
        }
        return voter.getHonor() > -3;
    }

    private boolean isVoteDoubledByHonor(IPlayerWW voter) {
        if (!voter.getRole().isCamp(Camp.VILLAGER)) {
            return false;
        }
        switch (voter.getHonor()) {
            case 3:
                return true;
            case 2:
                return game.getRandom().nextBoolean();
            case 1:
                return game.getRandom().nextInt(5) == 0;
            default:
                return false;
        }
    }

    public CastResult castVoteAgainst(IPlayerWW voter, IPlayerWW target, IVoteOffice office) {

        if (!active) return CastResult.REJECTED;
        if (!canVoteAgainst(voter)) return CastResult.REJECTED;
        if (hasVotedAgainst(voter)) return CastResult.REJECTED;
        if (isElected(target)) return CastResult.REJECTED;
        if (office != null && office.isFull()) return CastResult.REJECTED;

        boolean discarded = isBallotDiscardedFor(voter);

        if (!discarded) {
            if (office != null) {
                office.recordVoteAgainst(target);
            } else {
                remoteVotesAgainst.merge(target, 1, Integer::sum);
            }
            // Spec (Honneur, Villageois) : vote doublé à +3, à 50 % à +2, à 20 % à +1.
            if (isVoteDoubledByHonor(voter)) {
                extraVotesAgainst.merge(target, 1, Integer::sum);
            }
            // Spec (Corbeau) : son vote compte triple, mais n'occupe qu'une place dans l'urne.
            if (voter.getRole().isKey(RoleBase.RAVEN) && voter.getRole().isAbilityEnabled()) {
                extraVotesAgainst.merge(target, 2, Integer::sum);
            }
            votersAgainst.computeIfAbsent(target, k -> new LinkedHashSet<>()).add(voter);
        } else {
            ballotDiscardedForSession.remove(voter);
        }

        markVotedAgainst(voter);
        fireCastEvent(voter, target, false, office);

        return discarded ? CastResult.DISCARDED : CastResult.COUNTED;
    }

    /**
     * @return vrai si ce rôle a été réduit au silence par le troisième vote (sans fin prévue)
     */
    public boolean isSilencedByVote(IRole role) {
        return silencedRoles.contains(role);
    }

    /**
     * Les sanctuaires rendent la parole : un silence temporaire subi ensuite doit pouvoir prendre fin.
     */
    public void restoreSpeech(IRole role) {
        silencedRoles.remove(role);
        role.enableAbilities();
    }

    public void markBallotDiscarded(IPlayerWW player, int session) {
        ballotDiscardedForSession.put(player, session);
    }

    private boolean isBallotDiscardedFor(IPlayerWW voter) {
        Integer s = ballotDiscardedForSession.get(voter);
        return s != null && s == this.session;
    }

    public void startSession(int n) {
        if (active) {
            endSession(this.session);
        }
        this.session = n;
        this.active = true;
        votedAgainst.clear();
        votedBlankOnce.clear();
        blankVotedUrns.clear();
        remoteVotesAgainst.clear();
        extraVotesAgainst.clear();
        votersAgainst.clear();

        for (IVoteOffice office : buildingsManager.getVoteOffices()) {
            office.resetSession();
            if (n >= 2) {
                office.reduceCapacity(1);
            }
        }
    }

    public void endSession(int sessionNumber) {
        if (!active || this.session != sessionNumber) {
            return;
        }
        active = false;

        // Penalize abstention, mirroring the classic vote: villagers who did not take part
        // (neither voted against someone nor cast a blank ballot) lose 1 honor. The actual
        // honor change is applied by Honor#onAbstentionistList (villagers only).
        Set<IPlayerWW> participants = new HashSet<>(votedAgainst);
        participants.addAll(votedBlankOnce);
        GameEvents.call(new AbsentionistListVoteEvent(game.getAlivePlayersWW()
                .stream()
                .filter(playerWW -> !participants.contains(playerWW))
                .collect(Collectors.toList())));

        Map<IPlayerWW, Integer> totals = new HashMap<>();
        for (IVoteOffice office : buildingsManager.getVoteOffices()) {
            for (Map.Entry<IPlayerWW, Integer> e : office.getVotesAgainst().entrySet()) {
                IPlayerWW target = e.getKey();
                if (target == null) continue;
                totals.merge(target, e.getValue(), Integer::sum);
            }
        }
        for (Map.Entry<IPlayerWW, Integer> e : remoteVotesAgainst.entrySet()) {
            if (e.getKey() == null) continue;
            totals.merge(e.getKey(), e.getValue(), Integer::sum);
        }
        for (Map.Entry<IPlayerWW, Integer> e : extraVotesAgainst.entrySet()) {
            if (e.getKey() == null) continue;
            totals.merge(e.getKey(), e.getValue(), Integer::sum);
        }
        // Spec (Honneur, Villageois) : à -2 et -3, 1 vote contre soi à chaque vote.
        game.getAlivePlayersWW().stream()
                .filter(playerWW -> playerWW.getRole().isCamp(Camp.VILLAGER))
                .filter(playerWW -> playerWW.getHonor() <= -2)
                .filter(playerWW -> !isElected(playerWW))
                .forEach(playerWW -> totals.merge(playerWW, 1, Integer::sum));

        int max = 0;
        List<IPlayerWW> tied = new ArrayList<>();
        for (Map.Entry<IPlayerWW, Integer> e : totals.entrySet()) {
            if (e.getValue() > max) {
                max = e.getValue();
                tied.clear();
                tied.add(e.getKey());
            } else if (e.getValue() == max) {
                tied.add(e.getKey());
            }
        }

        IPlayerWW winner = null;
        if (tied.size() == 1) {
            winner = tied.get(0);
        } else if (tied.size() > 1 && max >= MIN_VOTES) {
            winner = resolveTie(tied);
        }

        if (winner == null || max < MIN_VOTES) {
            GameServer.broadcast(game.translate(Prefix.ORANGE, "werewolf.configurations.buildings.urn_vote_no_result",
                    Formatter.number(sessionNumber)));
            return;
        }

        UrnVoteResultEvent resultEvent = new UrnVoteResultEvent(winner, max, sessionNumber, totals);
        GameEvents.call(resultEvent);

        if (resultEvent.isCancelled()) {
            return;
        }

        electedPlayers.add(resultEvent.getPlayerWW());
        applySanctions(resultEvent.getPlayerWW(), sessionNumber, resultEvent.getVotes());
    }

    /**
     * Spec (Bouc Émissaire) : en cas d'égalité entre 2 joueurs ou plus, le Bouc Émissaire
     * vivant et pas encore élu devient la victime du vote et apprend qui était à égalité.
     * Sans Bouc Émissaire, l'égalité est tranchée au hasard (au lieu de l'ordre d'une HashMap).
     */
    private IPlayerWW resolveTie(List<IPlayerWW> tied) {

        IPlayerWW scapeGoat = game.getAlivePlayersWW().stream()
                .filter(playerWW -> playerWW.getRole().isKey(RoleBase.SCAPE_GOAT))
                .filter(playerWW -> !isElected(playerWW))
                .filter(playerWW -> playerWW.getRole().isAbilityEnabled())
                .findFirst()
                .orElse(null);

        if (scapeGoat != null) {
            scapeGoat.sendMessageWithKey(Prefix.ORANGE, "werewolf.roles.scape_goat.urn_tie",
                    Formatter.format("&players&", tied.stream()
                            .map(IPlayerWW::getName)
                            .collect(Collectors.joining(", "))));
            return scapeGoat;
        }

        return tied.get(game.getRandom().nextInt(tied.size()));
    }

    private void applySanctions(IPlayerWW target, int session, int votes) {

        // Spec : le Bouc Émissaire est insensible aux malus liés au vote.
        boolean immune = target.getRole().isKey(RoleBase.SCAPE_GOAT) && target.getRole().isAbilityEnabled();

        if (immune) {
            // Spec : quand il subit le vote, il apprend qui a voté contre lui.
            Set<IPlayerWW> voters = votersAgainst.getOrDefault(target, Collections.emptySet());
            if (voters.isEmpty()) {
                target.sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.scape_goat.no_voters");
            } else {
                target.sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.scape_goat.voters",
                        Formatter.format("&players&", voters.stream()
                                .map(IPlayerWW::getName)
                                .collect(Collectors.joining(", "))));
            }
            GameServer.broadcast(game.translate(Prefix.RED, "werewolf.configurations.buildings.urn_vote_result",
                    Formatter.player(target.getName()),
                    Formatter.number(votes)));
            return;
        }

        Ronin.changeHonor(target, -2);

        if (session >= 2) {
            // Spec : -2♥ permanents (4 PV).
            target.removePlayerMaxHealth(4);
        }

        if (session < 3) {
            ExposedHelper.expose(game, target);
        }

        if (session >= 3) {
            if (!Ronin.isImmuneToSilence(target.getRole())) {
                silencedRoles.add(target.getRole());
                target.getRole().disableAbilities();
            }
            GameServer.broadcast(game.translate(Prefix.RED, "werewolf.configurations.buildings.urn_vote_result_role",
                    Formatter.player(target.getName()),
                    Formatter.number(votes),
                    Formatter.role(game.translate(target.getRole().getKey()))));
        } else {
            GameServer.broadcast(game.translate(Prefix.RED, "werewolf.configurations.buildings.urn_vote_result",
                    Formatter.player(target.getName()),
                    Formatter.number(votes)));
        }
    }

    public void fireCastEvent(IPlayerWW voter, IPlayerWW target, boolean blank, IVoteOffice office) {
        UrnVoteCastEvent event = new UrnVoteCastEvent(voter, target, blank, session, office);
        GameEvents.call(event);
    }
}
