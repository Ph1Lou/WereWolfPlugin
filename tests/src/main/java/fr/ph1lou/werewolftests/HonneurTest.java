package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.events.game.life_cycle.AnnouncementDeathEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.ResurrectionEvent;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.WereWolfTest;

import java.util.List;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Ce qui fait varier l'Honneur, et ce qu'il change. Son effet sur les votes est dans {@link VotesTest}.
 */
public class HonneurTest {

    @WereWolfTest(joueurs = 9)
    public void chaqueMeurtreChangeLHonneur(PartieTest partie, @Joue(value = WEREWOLF, nombre = 3) List<JoueurTest> loups,
                                            @Joue(value = ASSASSIN, nombre = 2) List<JoueurTest> assassins, @Joue(SERIAL_KILLER) JoueurTest tueur,
                                            @Joue(value = VILLAGER, nombre = 3) List<JoueurTest> village) {
        tueur.changerHonneur(-2);
        village.get(0).frappe(assassins.get(0));
        village.get(1).frappe(loups.get(0));
        loups.get(1).frappe(village.get(2));
        tueur.frappe(assassins.get(1));
        // À -2 d'Honneur, un meurtre donne ces effets à un solitaire.
        tueur.recoit(SPEED);
        tueur.recoit(ABSORPTION);

        assassins.get(0).attendreMort();
        loups.get(0).attendreMort();
        village.get(2).attendreMort();
        assassins.get(1).attendreMort();
        verifier(village.get(0).honneur() == 2, "Un villageois tue un solitaire : " + village.get(0).honneur());
        verifier(village.get(1).honneur() == 1, "Un villageois tue un loup : " + village.get(1).honneur());
        verifier(loups.get(1).honneur() == -1, "Un loup tue un villageois : " + loups.get(1).honneur());
        verifier(tueur.honneur() == -1, "Un solitaire tue un solitaire : " + tueur.honneur());
    }

    @WereWolfTest
    public void sansHonneurPasDeResurrection(PartieTest partie, @Joue(ELDER) JoueurTest ancien, @Joue(WEREWOLF) JoueurTest loup) {
        ancien.changerHonneur(-3);
        loup.tue(ancien);
        verifier(partie.recus(ResurrectionEvent.class).isEmpty(), "L'Ancien ressuscite à -3 d'Honneur");
        List<AnnouncementDeathEvent> annonces = partie.recus(AnnouncementDeathEvent.class);
        verifier(!annonces.isEmpty() && annonces.stream().allMatch(AnnouncementDeathEvent::isCancelled), "Sa mort est annoncée");
    }
}
