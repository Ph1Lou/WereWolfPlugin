package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.events.game.game_cycle.WinEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.Reglage;
import fr.ph1lou.werewolftestkit.WereWolfTest;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType.STRENGTH;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Ce qui se passe après la victoire.
 */
public class FinDePartieTest {

    @WereWolfTest(joueurs = 2)
    public void personneNeGagneSiToutLeMondeMeurt(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        loup.frappe(villageois);
        villageois.frappe(loup); // avant la mort définitive du villageois
        villageois.attendreMort();
        loup.attendreMort();
        partie.attendreVictoire("werewolf.end.death");
    }

    @WereWolfTest(joueurs = 3)
    @Reglage(cle = TimerBase.AUTO_RESTART_DURATION, valeur = 5)
    public void unePartieNeufeSuitLaVictoire(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup,
                                             @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second) {
        WereWolfAPI ancienne = partie.jeu();
        partie.nuit(3);
        loup.recoit(STRENGTH);
        loup.changerHonneur(2);
        partie.faire(() -> premier.joueurWW().addPlayerMaxHealth(4));
        loup.tue(second);
        loup.tue(premier);
        partie.attendreVictoire(Category.WEREWOLF.getKey());

        partie.attendre("le retour au lobby", 90, () -> partie.jeu() != ancienne && partie.jeu().isState(StateGame.LOBBY)
                && partie.jeu().getPlayersCount() == 3);
        partie.demarrer();
        for (JoueurTest joueur : partie.joueurs()) {
            verifier(joueur.estEnVie(), joueur + " commence mort");
            verifier(joueur.vieMax() == 20 && joueur.vie() == 20, joueur + " commence avec " + joueur.vie() + " / " + joueur.vieMax() + " de vie");
            verifier(!joueur.aEffet(STRENGTH), joueur + " garde la Force de la partie précédente");
        }
        verifier(partie.recus(WinEvent.class).size() == 1, "La nouvelle partie est déjà finie");

        JoueurTest nouveauLoup = partie.joueur(WEREWOLF);
        partie.joueur(VILLAGER).tue(nouveauLoup);
        WinEvent victoire = partie.attendre(WinEvent.class, event -> event != partie.recus(WinEvent.class).get(0));
        verifier(victoire.getRole().equals(Category.VILLAGER.getKey()), "Victoire de " + victoire.getRole());
    }
}
