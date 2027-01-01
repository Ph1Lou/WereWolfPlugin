package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.events.roles.infect_father_of_the_wolves.CorruptionCompleteEvent;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.Reglage;
import fr.ph1lou.werewolftestkit.WereWolfTest;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

public class InfectTest {

    @WereWolfTest(joueurs = 4)
    @Reglage(cle = IntValueBase.INFECT_CORRUPTION_TIME, valeur = 1)
    @Reglage(cle = IntValueBase.INFECT_CORRUPTION_DISTANCE, valeur = 1000)
    public void laVictimeInfecteeRejointLesLoups(PartieTest partie, @Joue(INFECT) JoueurTest infect, @Joue(VILLAGER) JoueurTest victime,
                                                 @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second) {
        partie.attendre(CorruptionCompleteEvent.class);
        infect.frappe(victime);
        infect.commande("command", victime.uuid());
        verifier(victime.estEnVie(), "La victime n'a pas été ressuscitée");
        verifier(victime.estLoup(), "La victime n'est pas devenue loup");

        infect.tue(premier);
        partie.verifierPasDeVictoire();
        infect.tue(second);
        partie.attendreVictoire(Category.WEREWOLF.getKey());
    }

    @WereWolfTest(joueurs = 4)
    @Reglage(cle = IntValueBase.INFECT_CORRUPTION_TIME, valeur = 500)
    public void sansCorruptionPasDInfection(@Joue(INFECT) JoueurTest infect, @Joue(VILLAGER) JoueurTest victime) {
        infect.frappe(victime);
        infect.commande("command", victime.uuid());
        victime.attendreMort();
    }
}
