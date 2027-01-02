package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.buildings.IVoteOffice;
import fr.ph1lou.werewolfapi.events.buildings.UrnVote1StartEvent;
import fr.ph1lou.werewolfapi.events.buildings.UrnVote2StartEvent;
import fr.ph1lou.werewolfapi.events.buildings.UrnVote3StartEvent;
import fr.ph1lou.werewolfapi.events.buildings.UrnVoteResultEvent;
import fr.ph1lou.werewolfapi.events.game.vote.VoteBeginEvent;
import fr.ph1lou.werewolfapi.events.game.vote.VoteEndEvent;
import fr.ph1lou.werewolfapi.events.game.vote.VoteResultEvent;
import fr.ph1lou.werewolfapi.events.game.vote.VoteStartEvent;
import fr.ph1lou.werewolfapi.events.roles.citizen.CitizenCancelVoteEvent;
import fr.ph1lou.werewolfapi.events.roles.citizen.CitizenChangeVoteEvent;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.Reglage;
import fr.ph1lou.werewolftestkit.WereWolfTest;
import org.bukkit.Bukkit;
import org.bukkit.event.entity.EntityDamageEvent;

import java.util.List;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Vote à main levée et vote par urne.
 */
public class VotesTest {

    private static final String VOTE = "werewolf.commands.player.vote.command";
    private static final String MAIN_LEVEE = "werewolf.configurations.vote.";

    /* ---------- Vote à main levée ---------- */

    @WereWolfTest(joueurs = 6)
    @Reglage(cle = ConfigBase.URN_VOTE, valeur = 0)
    @Reglage(cle = ConfigBase.VOTE, valeur = 1)
    @Reglage(cle = TimerBase.VOTE_START, valeur = 5) // après le jour 1, où le vote s'ouvrirait
    @Reglage(cle = TimerBase.VOTE_DURATION, valeur = 600)
    @Reglage(cle = TimerBase.VOTE_WAITING, valeur = 1)
    @Reglage(cle = IntValueBase.VOTE_END, valeur = 6)
    @Reglage(cle = IntValueBase.VOTE_DISTANCE, valeur = 1000)
    public void aMainLevee(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(value = VILLAGER, nombre = 5) List<JoueurTest> village) {
        ouvrirLesVotes(partie, village.get(0));
        partie.jour(3);
        for (int i = 0; i < 3; i++) {
            village.get(i).commande(VOTE, loup);
        }
        village.get(0).commande(VOTE, village.get(4));
        village.get(0).attendreMessage(MAIN_LEVEE + "already_voted");
        verifier(voix(partie, loup) == 3 && voix(partie, village.get(4)) == 0, "Voix contre le loup : " + voix(partie, loup));

        partie.declencher(new VoteEndEvent());
        verifier(loup.est(partie.attendre(VoteResultEvent.class).getPlayerWW()), "Le joueur le plus voté n'est pas désigné");
        loup.recoit(POISON);
        verifier(partie.surServeur(() -> {
            EntityDamageEvent poison = new EntityDamageEvent(Bukkit.getPlayer(loup.nom()), EntityDamageEvent.DamageCause.POISON, 1);
            Bukkit.getPluginManager().callEvent(poison);
            return !poison.isCancelled();
        }), "Le poison du vote ne blesse pas");
        village.get(4).attendreMessage(MAIN_LEVEE + "distance_voted");
        verifier(loup.honneur() == -2, "Honneur du joueur désigné : " + loup.honneur());
        verifier(village.get(0).honneur() == 1, "Honneur d'un votant : " + village.get(0).honneur());
        verifier(village.get(4).honneur() == -1, "Honneur d'un abstentionniste : " + village.get(4).honneur());

        // Un joueur déjà désigné ne peut plus l'être, et deux voix ne suffisent pas.
        partie.jour(4);
        village.get(3).commande(VOTE, loup);
        village.get(3).attendreMessage(MAIN_LEVEE + "player_already_voted");
        loup.commande(VOTE, village.get(0));
        village.get(4).commande(VOTE, village.get(0));
        partie.declencher(new VoteEndEvent());
        partie.attendre("le second résultat", () -> partie.recus(VoteResultEvent.class).size() == 2);
        verifier(partie.recus(VoteResultEvent.class).get(1).isCancelled(), "Un joueur est désigné avec deux voix");
        verifier(!village.get(0).aEffet(POISON), "Un joueur est empoisonné avec deux voix");

        // Il n'y a plus de vote quand il reste trop peu de joueurs.
        partie.faire(() -> partie.jeu().getConfig().setValue(IntValueBase.VOTE_END, 7));
        partie.jour(5);
        verifier(partie.recus(VoteBeginEvent.class).size() == 2, "Un vote commence avec trop peu de joueurs");
        village.get(0).commande(VOTE, village.get(1));
        village.get(0).attendreMessage(MAIN_LEVEE + "vote_disable");
    }

    @WereWolfTest(joueurs = 5)
    @Reglage(cle = ConfigBase.URN_VOTE, valeur = 0)
    @Reglage(cle = ConfigBase.VOTE, valeur = 1)
    @Reglage(cle = TimerBase.VOTE_START, valeur = 5)
    @Reglage(cle = TimerBase.VOTE_DURATION, valeur = 600)
    @Reglage(cle = TimerBase.VOTE_WAITING, valeur = 1)
    @Reglage(cle = IntValueBase.VOTE_END, valeur = 5)
    @Reglage(cle = IntValueBase.VOTE_DISTANCE, valeur = 1000)
    public void lHonneurPeseSurLeVote(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest honorable,
                                      @Joue(VILLAGER) JoueurTest suspect, @Joue(VILLAGER) JoueurTest dechu) {
        honorable.changerHonneur(3);
        suspect.changerHonneur(-2);
        dechu.changerHonneur(-3);
        honorable.attendreVieMax(22);
        dechu.attendreVieMax(18);

        ouvrirLesVotes(partie, honorable);
        partie.jour(3);
        verifier(voix(partie, suspect) == 1, "Voix d'office à -2 d'Honneur : " + voix(partie, suspect));
        verifier(voix(partie, dechu) == 1, "Voix d'office à -3 d'Honneur : " + voix(partie, dechu));
        honorable.commande(VOTE, suspect);
        verifier(voix(partie, suspect) == 3, "Le vote à +3 d'Honneur n'est pas doublé : " + voix(partie, suspect) + " voix");
        dechu.commande(VOTE, loup);
        dechu.attendreMessage("werewolf.check.cancel");
        verifier(voix(partie, loup) == 0, "Un joueur à -3 d'Honneur vote encore");

        partie.declencher(new VoteEndEvent());
        verifier(suspect.est(partie.attendre(VoteResultEvent.class).getPlayerWW()), "Le joueur à trois voix n'est pas désigné");
    }

    @WereWolfTest(joueurs = 6)
    @Reglage(cle = ConfigBase.URN_VOTE, valeur = 0)
    @Reglage(cle = ConfigBase.VOTE, valeur = 1)
    @Reglage(cle = TimerBase.VOTE_START, valeur = 5)
    @Reglage(cle = TimerBase.VOTE_DURATION, valeur = 600)
    @Reglage(cle = TimerBase.VOTE_WAITING, valeur = 15)
    @Reglage(cle = IntValueBase.VOTE_END, valeur = 6)
    @Reglage(cle = IntValueBase.VOTE_DISTANCE, valeur = 1000)
    public void leCitoyenDetourneLeVote(PartieTest partie, @Joue(CITIZEN) JoueurTest citoyen, @Joue(WEREWOLF) JoueurTest loup,
                                        @Joue(value = VILLAGER, nombre = 4) List<JoueurTest> village) {
        JoueurTest victime = village.get(3);
        ouvrirLesVotes(partie, village.get(0));
        partie.jour(3);
        for (int i = 0; i < 3; i++) {
            village.get(i).commande(VOTE, loup);
        }
        citoyen.commande("detourner_command", victime);
        citoyen.attendreMessage("redirect_not_now");

        partie.declencher(new VoteEndEvent());
        partie.laisserPasser(1); // il reste moins de 30 secondes avant le résultat
        citoyen.commande("command_1");
        citoyen.commande("detourner_command", victime);
        verifier(citoyen.attendreMessage("see_vote").contains(loup.nom()), "Il ne voit pas contre qui chacun a voté");
        verifier(victime.est(partie.attendre(CitizenChangeVoteEvent.class).getTargetWW()), "Mauvais joueur détourné");
        verifier(victime.est(partie.attendre(VoteResultEvent.class).getPlayerWW()), "Le résultat n'est pas détourné");
        victime.recoit(POISON);
        verifier(!loup.aEffet(POISON), "Le loup est empoisonné malgré le détournement");
    }

    /**
     * Attend que les votes soient permis et que les joueurs se soient croisés.
     */
    private static void ouvrirLesVotes(PartieTest partie, JoueurTest joueur) {
        partie.attendre(VoteStartEvent.class);
        partie.attendre("les rencontres", () -> partie.jeu().getPlayersWW().stream()
                .allMatch(playerWW -> playerWW.getPlayersMet().size() == partie.jeu().getPlayersWW().size() - 1));
        verifier(partie.recus(VoteBeginEvent.class).isEmpty(), "Un vote a commencé avant le jour suivant, pour " + joueur);
    }

    private static int voix(PartieTest partie, JoueurTest joueur) {
        return partie.surServeur(() -> partie.jeu().getVoteManager().getVotes(joueur.joueurWW()));
    }

    /* ---------- Vote par urne ---------- */

    @WereWolfTest(joueurs = 7)
    @Reglage(cle = ConfigBase.URN_VOTE, valeur = 1)
    @Reglage(cle = ConfigBase.BUILDINGS, valeur = 1)
    public void lesTroisVotesParUrne(PartieTest partie, @Joue(RAVEN) JoueurTest corbeau, @Joue(value = WEREWOLF, nombre = 3) List<JoueurTest> loups,
                                     @Joue(value = VILLAGER, nombre = 3) List<JoueurTest> village) {
        corbeau.commande(VOTE, loups.get(0));
        corbeau.attendreMessage("werewolf.configurations.buildings.urn_vote_not_active");

        // Premier vote : la voix du Corbeau compte triple.
        partie.declencher(new UrnVote1StartEvent());
        corbeau.commande(VOTE, loups.get(0));
        loups.get(0).recoit(WEAKNESS);
        verifier(corbeau.honneur() == 1, "Honneur du votant : " + corbeau.honneur());
        cloturer(partie, 1);
        verifierResultat(partie, 1, loups.get(0), 3);
        verifier(loups.get(0).honneur() == -2, "Honneur du joueur désigné : " + loups.get(0).honneur());
        verifier(loups.get(0).vieMax() == 20, "Il perd déjà des cœurs au premier vote : " + loups.get(0).vieMax());
        verifier(loups.get(1).honneur() == 0, "Un loup est puni pour s'être abstenu");
        verifier(village.get(0).honneur() == -1, "Honneur d'un villageois abstentionniste : " + village.get(0).honneur());

        // Deuxième vote : le bulletin du joueur que le Corbeau a fait désigner ne compte pas.
        partie.declencher(new UrnVote2StartEvent());
        verifier(voter(partie, village.get(0), loups.get(0), null).equals("REJECTED"), "Un joueur déjà désigné peut l'être de nouveau");
        for (JoueurTest villageois : village) {
            verifier(voter(partie, villageois, loups.get(1), null).equals("COUNTED"), "Le vote d'un villageois est refusé");
        }
        verifier(voter(partie, village.get(0), loups.get(2), null).equals("REJECTED"), "Un joueur vote deux fois");
        verifier(voter(partie, loups.get(0), loups.get(1), null).equals("DISCARDED"), "Le bulletin du joueur visé par le Corbeau compte");
        cloturer(partie, 2);
        verifierResultat(partie, 2, loups.get(1), 3);
        verifier(loups.get(1).honneur() == -2, "Honneur du deuxième désigné : " + loups.get(1).honneur());
        verifier(loups.get(1).vieMax() == 16, "Vie du deuxième désigné : " + loups.get(1).vieMax());
        verifier(loups.get(1).aSesPouvoirs(), "Il est déjà réduit au silence au deuxième vote");

        // Troisième vote : silence et rôle révélé.
        partie.declencher(new UrnVote3StartEvent());
        for (JoueurTest villageois : village) {
            voter(partie, villageois, loups.get(2), null);
        }
        cloturer(partie, 3);
        verifierResultat(partie, 3, loups.get(2), 3);
        verifier(loups.get(2).vieMax() == 16, "Vie du troisième désigné : " + loups.get(2).vieMax());
        verifier(!loups.get(2).aSesPouvoirs(), "Il n'est pas réduit au silence au troisième vote");
        verifier(village.get(0).attendreMessage("werewolf.configurations.buildings.urn_vote_result_role").contains(loups.get(2).nom()), "Son rôle n'est pas révélé");
    }

    @WereWolfTest(joueurs = 6)
    @Reglage(cle = ConfigBase.URN_VOTE, valeur = 1)
    @Reglage(cle = ConfigBase.BUILDINGS, valeur = 1)
    public void leBoucEmissaireTrancheLEgalite(PartieTest partie, @Joue(SCAPE_GOAT) JoueurTest bouc, @Joue(RAVEN) JoueurTest corbeau,
                                               @Joue(value = WEREWOLF, nombre = 2) List<JoueurTest> loups, @Joue(value = VILLAGER, nombre = 2) List<JoueurTest> village) {
        partie.declencher(new UrnVote1StartEvent());
        corbeau.commande(VOTE, loups.get(0));
        voter(partie, village.get(0), loups.get(1), null);
        voter(partie, village.get(1), loups.get(1), null);
        voter(partie, bouc, loups.get(1), null);
        cloturer(partie, 1);
        verifierResultat(partie, 1, bouc, 3);
        String egalite = bouc.attendreMessage("urn_tie");
        verifier(egalite.contains(loups.get(0).nom()) && egalite.contains(loups.get(1).nom()), "Joueurs à égalité : " + egalite);
        bouc.attendreMessage("no_voters");
        verifier(bouc.honneur() == 0, "Il subit les sanctions du vote : " + bouc.honneur());
        verifier(loups.get(0).honneur() == 0 && loups.get(1).honneur() == 0, "Un joueur à égalité est puni");
    }

    @WereWolfTest(joueurs = 6)
    @Reglage(cle = ConfigBase.URN_VOTE, valeur = 1)
    @Reglage(cle = ConfigBase.BUILDINGS, valeur = 1)
    @Reglage(cle = IntValueBase.URN_CAPACITY, valeur = 3)
    public void leCitoyenAnnuleUnBureauPlein(PartieTest partie, @Joue(CITIZEN) JoueurTest citoyen, @Joue(WEREWOLF) JoueurTest loup,
                                             @Joue(value = VILLAGER, nombre = 4) List<JoueurTest> village) {
        citoyen.commande("annuler_command");
        citoyen.attendreMessage("urn_not_active");
        partie.declencher(new UrnVote1StartEvent());
        IVoteOffice bureau = partie.surServeur(() -> partie.jeu().getBuildingsManager().getVoteOffices().stream().findFirst()
                .orElseThrow(() -> new AssertionError("Aucun bureau de vote")));
        for (int i = 0; i < 3; i++) {
            verifier(voter(partie, village.get(i), loup, bureau).equals("COUNTED"), "Le bulletin n°" + (i + 1) + " est refusé");
        }
        verifier(voter(partie, village.get(3), loup, bureau).equals("REJECTED"), "Une urne pleine accepte un bulletin");

        citoyen.commande("annuler_command");
        citoyen.attendreMessage("urn_not_near"); // les joueurs sont à 100 blocs au-dessus du sol
        partie.faire(() -> citoyen.joueurWW().teleport(bureau.getUrnLocation().clone().add(0, 10, 0)));
        partie.attendre("l'arrivée du Citoyen", () -> citoyen.joueurWW().getLocation().distance(bureau.getUrnLocation()) < 12);
        citoyen.commande("annuler_command");
        citoyen.attendreMessage("urn_cancel_perform");
        verifier(partie.attendre(CitizenCancelVoteEvent.class).getSession() == 1, "L'annulation est enregistrée pour un autre vote");
        verifier(partie.surServeur(() -> bureau.getVotesCast() == 0 && bureau.getVotesAgainst().isEmpty()), "Les votes du bureau sont gardés");
        citoyen.commande("annuler_command");
        citoyen.attendreMessage("urn_already_canceled");

        cloturer(partie, 1);
        verifier(partie.recus(UrnVoteResultEvent.class).isEmpty(), "Un joueur est désigné par des votes annulés");
        partie.declencher(new UrnVote2StartEvent());
        int places = partie.surServeur(bureau::getCapacity);
        verifier(places == 2, "Places au deuxième vote : " + places + " au lieu d'une de moins");
    }

    private static void verifierResultat(PartieTest partie, int numero, JoueurTest designe, int voix) {
        UrnVoteResultEvent resultat = partie.attendre(UrnVoteResultEvent.class, vote -> vote.getSession() == numero);
        verifier(designe.est(resultat.getPlayerWW()), "Vote " + numero + " : " + resultat.getPlayerWW().getName() + " est désigné au lieu de " + designe);
        verifier(resultat.getVotes() == voix, "Vote " + numero + " : " + resultat.getVotes() + " voix au lieu de " + voix);
    }

    /**
     * Un bulletin contre un joueur. Le dépôt et la clôture ne sont pas dans l'API : on passe par la réflexion.
     *
     * @param bureau null pour un vote à distance, qui ne dépend pas des places d'une urne
     * @return COUNTED, DISCARDED ou REJECTED
     */
    private static String voter(PartieTest partie, JoueurTest votant, JoueurTest cible, IVoteOffice bureau) {
        return partie.surServeur(() -> {
            Object urnes = partie.jeu().getBuildingsManager().getUrnVoteManager();
            return urnes.getClass().getMethod("castVoteAgainst", IPlayerWW.class, IPlayerWW.class, IVoteOffice.class)
                    .invoke(urnes, votant.joueurWW(), cible.joueurWW(), bureau).toString();
        });
    }

    /**
     * Dépouille sans attendre la fin des 3 minutes.
     */
    private static void cloturer(PartieTest partie, int numero) {
        partie.surServeur(() -> {
            Object urnes = partie.jeu().getBuildingsManager().getUrnVoteManager();
            return urnes.getClass().getMethod("endSession", int.class).invoke(urnes, numero);
        });
    }
}
