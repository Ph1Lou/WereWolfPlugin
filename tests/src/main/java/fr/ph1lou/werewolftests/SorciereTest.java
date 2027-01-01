package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.events.game.life_cycle.ThirdDeathEvent;
import fr.ph1lou.werewolfapi.events.roles.witch.WitchCurseEvent;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.WereWolfTest;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

public class SorciereTest {

    private static void attendreSursis(PartieTest partie, JoueurTest victime) {
        partie.attendre(ThirdDeathEvent.class, event -> victime.est(event.getPlayerWW()));
    }

    @WereWolfTest
    public void elleSauveUnSeulJoueur(PartieTest partie, @Joue(WITCH) JoueurTest sorciere, @Joue(WEREWOLF) JoueurTest loup,
                                      @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second) {
        loup.frappe(premier);
        attendreSursis(partie, premier);
        sorciere.commande("command_life", premier.uuid());
        verifier(premier.estEnVie(), "La Sorcière n'a pas sauvé la première victime");

        loup.frappe(second);
        attendreSursis(partie, second);
        sorciere.commande("command_life", second.uuid());
        second.attendreMort();
        verifier(premier.estEnVie(), "Le joueur sauvé est finalement mort");
    }

    @WereWolfTest
    public void elleSeRessusciteUneSeuleFois(@Joue(WITCH) JoueurTest sorciere, @Joue(WEREWOLF) JoueurTest loup) {
        loup.frappe(sorciere);
        sorciere.attendreResurrection();
        loup.tue(sorciere);
    }

    @WereWolfTest
    public void elleMaudit(PartieTest partie, @Joue(WITCH) JoueurTest sorciere, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest victime) {
        loup.frappe(victime);
        attendreSursis(partie, victime);
        sorciere.commande("command_death", victime.uuid());
        partie.attendre(WitchCurseEvent.class);
        victime.attendreMort();
    }
}
