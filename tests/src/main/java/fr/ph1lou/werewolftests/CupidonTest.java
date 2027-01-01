package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.basekeys.LoverBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.events.lovers.RevealLoversEvent;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.Reglage;
import fr.ph1lou.werewolftestkit.WereWolfTest;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

public class CupidonTest {

    private static void unir(PartieTest partie, JoueurTest cupidon, JoueurTest premier, JoueurTest second) {
        cupidon.commande("command", premier, second);
        partie.attendre(RevealLoversEvent.class);
        verifier(partie.surServeur(() -> premier.joueurWW().getLovers().stream()
                .anyMatch(couple -> couple.getLovers().contains(second.joueurWW()))), "Cupidon n'a pas uni les deux joueurs choisis");
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.LOVER_DURATION, valeur = 15)
    public void lesAmoureuxMeurentEnsemble(PartieTest partie, @Joue(CUPID) JoueurTest cupidon, @Joue(WEREWOLF) JoueurTest loup,
                                           @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second, @Joue(VILLAGER) JoueurTest autre) {
        unir(partie, cupidon, premier, second);
        loup.tue(premier);
        second.attendreMort();
        verifier(autre.estEnVie(), "Un joueur hors du couple est mort");
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.LOVER_DURATION, valeur = 15)
    public void unCoupleMixteGagneAvecCupidon(PartieTest partie, @Joue(CUPID) JoueurTest cupidon, @Joue(WEREWOLF) JoueurTest loup,
                                              @Joue(VILLAGER) JoueurTest amoureux, @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second) {
        unir(partie, cupidon, loup, amoureux);
        loup.tue(premier);
        partie.verifierPasDeVictoire();
        loup.tue(second);
        partie.attendreVictoire(LoverBase.LOVER);
    }
}
