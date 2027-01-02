package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.enums.MayorState;
import fr.ph1lou.werewolfapi.events.elections.MayorDeathEvent;
import fr.ph1lou.werewolfapi.events.elections.MayorElectionApplicationBeginEvent;
import fr.ph1lou.werewolfapi.events.elections.MayorElectionVoteBeginEvent;
import fr.ph1lou.werewolfapi.events.elections.MayorElectionVoteEndEvent;
import fr.ph1lou.werewolfapi.events.elections.MayorGoldenAppleEvent;
import fr.ph1lou.werewolfapi.events.elections.MayorResurrectionEvent;
import fr.ph1lou.werewolfapi.events.elections.MayorSelectionEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.Reglage;
import fr.ph1lou.werewolftestkit.WereWolfTest;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.lang.reflect.Field;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType.SATURATION;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Élection et pouvoirs du Maire.
 */
public class ElectionsTest {

    private static final String ELECTION = "werewolf.elections.election.";

    @WereWolfTest
    @Reglage(cle = ConfigBase.ELECTIONS, valeur = 1)
    public void leMaireEluVoteDouble(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(SEER) JoueurTest maire, @Joue(WITCH) JoueurTest rival,
                                     @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second) {
        maire.commande(ELECTION + "command", "votez", "pour", "moi");
        maire.attendreMessage(ELECTION + "not_begin");
        partie.declencher(new MayorElectionApplicationBeginEvent());
        maire.commande(ELECTION + "command");
        maire.attendreMessage(ELECTION + "empty");
        maire.commande(ELECTION + "command", "votez", "pour", "moi");
        maire.attendreMessage(ELECTION + "register");
        rival.commande(ELECTION + "command", "non", "moi");

        partie.declencher(new MayorElectionVoteBeginEvent());
        voter(partie, premier, maire);
        voter(partie, second, maire);
        voter(partie, loup, rival);
        voter(partie, maire, maire); // ne compte pas
        choisirRegime(partie, MayorState.BLACK_SMITH);
        partie.declencher(new MayorElectionVoteEndEvent());
        MayorSelectionEvent election = partie.attendre(MayorSelectionEvent.class);
        verifier(maire.est(election.getPlayerWW()), "Le candidat le plus voté n'est pas élu");
        verifier(election.getNumberVotes() == 2, "Voix du Maire : " + election.getNumberVotes());
        loup.attendreMessage(ELECTION + "result");

        verifier(voixApresLeVote(partie, maire, loup) == 2, "Le vote du Maire ne compte pas double");
        verifier(voixApresLeVote(partie, premier, loup) == 3, "Le vote d'un autre joueur compte double");
        maire.changerHonneur(-6);
        verifier(voixApresLeVote(partie, maire, rival) == 0, "Le vote refusé du Maire ajoute une voix");
    }

    @WereWolfTest
    @Reglage(cle = ConfigBase.ELECTIONS, valeur = 1)
    public void lesQuatreRegimes(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(SEER) JoueurTest maire,
                                 @Joue(VILLAGER) JoueurTest electeur, @Joue(VILLAGER) JoueurTest allie) {
        choisirRegime(partie, MayorState.FARMER);
        voter(partie, electeur, maire);
        partie.declencher(new MayorElectionVoteEndEvent());
        maire.recoit(SATURATION);

        choisirRegime(partie, MayorState.BLACK_SMITH);
        electeur.blesser(maire, 10);
        double degats = partie.attendre(EntityDamageByEntityEvent.class, coup -> coup.getDamager().getName().equals(electeur.nom())).getDamage();
        verifier(Math.abs(degats - 9) < 0.01, "Dégâts subis par le Forgeron : " + degats + " au lieu de 9");

        choisirRegime(partie, MayorState.UNDERTAKER);
        loup.tue(allie);
        verifier(maire.est(partie.attendre(MayorGoldenAppleEvent.class).getPlayerWW()), "Le Croque-mort ne reçoit pas sa pomme");

        choisirRegime(partie, MayorState.DOCTOR);
        loup.frappe(maire);
        maire.attendreResurrection();
        partie.attendre(MayorResurrectionEvent.class);
        loup.tue(maire); // une seule fois
        partie.attendre(MayorDeathEvent.class);
        loup.attendreMessage(ELECTION + "death");
    }

    /**
     * Comme un clic dans le menu de l'élection, dont la classe n'est pas dans l'API.
     */
    private static void voter(PartieTest partie, JoueurTest electeur, JoueurTest candidat) {
        partie.surServeur(() -> {
            Object elections = elections(partie.jeu());
            return elections.getClass().getMethod("addVote", IPlayerWW.class, IPlayerWW.class)
                    .invoke(elections, electeur.joueurWW(), candidat.joueurWW());
        });
    }

    /**
     * Le régime est tiré au sort au début de la partie.
     */
    private static void choisirRegime(PartieTest partie, MayorState regime) {
        partie.surServeur(() -> {
            Object elections = elections(partie.jeu());
            Field champ = elections.getClass().getDeclaredField("mayorState");
            champ.setAccessible(true);
            champ.set(elections, regime);
            return null;
        });
    }

    private static Object elections(WereWolfAPI jeu) {
        return jeu.getListenersManager().getConfiguration(ConfigBase.ELECTIONS)
                .orElseThrow(() -> new AssertionError("L'élection du Maire n'est pas activée"));
    }

    private static int voixApresLeVote(PartieTest partie, JoueurTest votant, JoueurTest cible) {
        return partie.surServeur(() -> {
            votant.joueurWW().addMetPlayer(cible.joueurWW());
            partie.jeu().getVoteManager().setOneVote(votant.joueurWW(), cible.joueurWW());
            return partie.jeu().getVoteManager().getVotes(cible.joueurWW());
        });
    }
}
