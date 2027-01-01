package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.Camp;
import fr.ph1lou.werewolfapi.events.roles.seer.SeerEvent;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.Reglage;
import fr.ph1lou.werewolftestkit.WereWolfTest;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

public class VoyanteTest {

    @WereWolfTest
    @Reglage(cle = ConfigBase.SEER_EVERY_OTHER_DAY, valeur = 0)
    @Reglage(cle = TimerBase.DAY_DURATION, valeur = 15)
    @Reglage(cle = TimerBase.POWER_DURATION, valeur = 60)
    public void elleVoitLeLoupUneFoisParJour(PartieTest partie, @Joue(SEER) JoueurTest voyante, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        partie.attendre("le pouvoir de la Voyante", 60, voyante::aUnPouvoir);
        partie.faire(() -> {
            // Dans le même tick : le jour ne peut pas changer entre les deux commandes.
            voyante.commande("command", loup);
            voyante.commande("command", villageois);
        });
        SeerEvent vision = partie.attendre(SeerEvent.class);
        verifier(loup.est(vision.getTargetWW()), "La Voyante a vu quelqu'un d'autre");
        verifier(vision.getCamp().equals(Camp.WEREWOLF.getKey()), "Camp du loup : " + vision.getCamp());
        verifier(partie.recus(SeerEvent.class).size() == 1, "La Voyante a utilisé son pouvoir deux fois le même jour");
    }
}
