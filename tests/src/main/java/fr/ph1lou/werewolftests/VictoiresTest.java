package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.WereWolfTest;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

public class VictoiresTest {

    @WereWolfTest(joueurs = 3)
    public void leVillageGagneQuandLeLoupMeurt(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        partie.verifierPasDeVictoire();
        villageois.tue(loup);
        partie.attendreVictoire(Category.VILLAGER.getKey());
    }

    @WereWolfTest(joueurs = 3)
    public void lesLoupsGagnentQuandLeVillageEstMort(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup,
                                                     @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second) {
        loup.tue(premier);
        partie.verifierPasDeVictoire();
        loup.tue(second);
        partie.attendreVictoire(Category.WEREWOLF.getKey());
    }
}
