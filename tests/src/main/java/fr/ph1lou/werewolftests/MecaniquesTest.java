package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.events.elections.MayorVoteEvent;
import fr.ph1lou.werewolfapi.events.game.honor.OversizedGroupEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.FinalDeathEvent;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.Reglage;
import fr.ph1lou.werewolftestkit.WereWolfTest;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Honneur et déroulé d'une mort.
 */
public class MecaniquesTest {

    @WereWolfTest
    public void dixSecondesPourRessusciter(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest victime) {
        AtomicInteger delai = new AtomicInteger(-1);
        partie.modifier(FinalDeathEvent.class, mort -> delai.set(partie.jeu().getTimer() - mort.getPlayerWW().getDeathTime()));
        loup.tue(victime);
        verifier(Math.abs(delai.get() - 10) <= 1, "Mort définitive après " + delai.get() + " secondes");
    }

    @WereWolfTest
    public void leLoupBlancSuitLHonneurDesLoups(PartieTest partie, @Joue(WHITE_WEREWOLF) JoueurTest blanc, @Joue(ASSASSIN) JoueurTest assassin,
                                                @Joue(WEREWOLF) JoueurTest loup) {
        blanc.changerHonneur(-2);
        assassin.changerHonneur(-2);
        blanc.fixerVie(10);
        assassin.fixerVie(10);
        partie.jour(3);
        verifier(blanc.vie() == 10, "Il est soigné le jour comme un solitaire");
        verifier(assassin.vie() == 12, "Un solitaire n'est plus soigné le jour : " + assassin.vie());
        partie.nuit(3);
        verifier(blanc.vie() == 12, "Il n'est pas soigné la nuit comme un loup : " + blanc.vie());
        verifier(assassin.vie() == 12, "Un solitaire est soigné la nuit");

        blanc.changerHonneur(5);
        assassin.changerHonneur(5);
        verifier(blanc.role(IRole::getDisplayRole).equals(WHITE_WEREWOLF), "Il a la façade d'un solitaire à +3");
        verifier(!assassin.role(IRole::getDisplayRole).equals(ASSASSIN), "Un solitaire n'a plus de façade à +3");
    }

    @WereWolfTest(joueurs = 8)
    public void unGroupeTropGrandChangeLHonneur(PartieTest partie, @Joue(VILLAGER) JoueurTest premier, @Joue(WEREWOLF) JoueurTest loup,
                                                @Joue(ASSASSIN) JoueurTest assassin, @Joue(SEER) JoueurTest isole,
                                                @Joue(value = VILLAGER, nombre = 4) List<JoueurTest> autres) {
        loup.placerPresDe(premier, 3);
        assassin.placerPresDe(premier, 4);
        for (int i = 0; i < 4; i++) {
            autres.get(i).placerPresDe(premier, 5 + i);
        }
        loup.changerHonneur(2);
        assassin.changerHonneur(-2);
        partie.jour(3);
        verifier(premier.honneur() == -1, "Honneur du villageois : " + premier.honneur());
        verifier(loup.honneur() == 1, "Honneur du loup : " + loup.honneur());
        verifier(assassin.honneur() == -1, "Honneur du solitaire : " + assassin.honneur());
        verifier(isole.honneur() == 0, "Un joueur isolé est puni");
        Set<IPlayerWW> sanctionnes = partie.attendre(OversizedGroupEvent.class).getPlayersWW();
        verifier(sanctionnes.size() == 7 && !sanctionnes.contains(isole.joueurWW()), "Sanctions dans les stats : " + sanctionnes.size());
        partie.jour(4);
        verifier(premier.honneur() == -1, "Il est puni deux fois dans l'épisode");
    }

    @WereWolfTest
    @Reglage(cle = ConfigBase.ELECTIONS, valeur = 1)
    public void revoterPourLeMemeMaireNeCompteQuUneFois(PartieTest partie, @Joue(VILLAGER) JoueurTest electeur,
                                                        @Joue(SEER) JoueurTest premier, @Joue(WITCH) JoueurTest second) {
        voterPourLeMaire(partie, electeur, premier);
        voterPourLeMaire(partie, electeur, premier);
        verifier(partie.recus(MayorVoteEvent.class).size() == 1, "Un vote répété est enregistré");

        voterPourLeMaire(partie, electeur, second);
        voterPourLeMaire(partie, electeur, premier);
        verifier(partie.recus(MayorVoteEvent.class).size() == 3, "Un changement d'avis n'est pas enregistré");
    }

    /**
     * Comme un clic dans le menu de l'élection, dont la classe n'est pas dans l'API.
     */
    private static void voterPourLeMaire(PartieTest partie, JoueurTest electeur, JoueurTest candidat) {
        IPlayerWW electeurWW = electeur.joueurWW();
        IPlayerWW candidatWW = candidat.joueurWW();
        partie.surServeur(() -> {
            Object elections = partie.jeu().getListenersManager().getConfiguration(ConfigBase.ELECTIONS)
                    .orElseThrow(() -> new AssertionError("L'élection du Maire n'est pas activée"));
            return elections.getClass().getMethod("addVote", IPlayerWW.class, IPlayerWW.class)
                    .invoke(elections, electeurWW, candidatWW);
        });
    }
}
