package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.EventBase;
import fr.ph1lou.werewolfapi.basekeys.LoverBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.Camp;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.events.game.configs.LoneWolfEvent;
import fr.ph1lou.werewolfapi.events.game.timers.WereWolfListEvent;
import fr.ph1lou.werewolfapi.events.lovers.RevealCursedLoversEvent;
import fr.ph1lou.werewolfapi.events.lovers.RevealLoversEvent;
import fr.ph1lou.werewolfapi.events.lovers.RevealNormalLoversEvent;
import fr.ph1lou.werewolfapi.events.roles.angel.AngelTargetEvent;
import fr.ph1lou.werewolfapi.events.roles.succubus.CharmEvent;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.Reglage;
import fr.ph1lou.werewolftestkit.WereWolfTest;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;

/**
 * Qui gagne, et surtout qui empêche les autres de gagner.
 */
public class VictoiresTest {

    private static final String ZIZANIE = "werewolf.random_events.discord.";
    private static final String VILLAGE = Category.VILLAGER.getKey();
    private static final String LOUPS = Category.WEREWOLF.getKey();

    /**
     * La victoire est cherchée juste après chaque mort : on lui laisse le temps d'arriver.
     */
    private static void personneNeGagne(PartieTest partie) {
        partie.laisserPasser(1);
        partie.verifierPasDeVictoire();
    }

    private static List<JoueurTest> tousSauf(PartieTest partie, JoueurTest... exclus) {
        return partie.joueurs().stream().filter(joueur -> {
            for (JoueurTest exclu : exclus) {
                if (joueur.est(exclu.joueurWW())) {
                    return false;
                }
            }
            return true;
        }).collect(Collectors.toList());
    }

    /**
     * Les couples sans Cupidon sont tirés au sort à la fin du minuteur LOVER_DURATION.
     */
    private static void demanderUnCouple(PartieTest partie, String type) {
        partie.faire(() -> partie.jeu().getConfig().setLoverCount(type, 1));
    }

    private static List<JoueurTest> joueurs(PartieTest partie, Collection<IPlayerWW> playersWW) {
        return playersWW.stream().map(partie::joueur).collect(Collectors.toList());
    }

    /* ---------- Camps ---------- */

    @WereWolfTest(joueurs = 3)
    public void leVillageGagneQuandLeLoupMeurt(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        personneNeGagne(partie);
        villageois.tue(loup);
        partie.attendreVictoire(VILLAGE);
    }

    @WereWolfTest(joueurs = 3)
    public void lesLoupsGagnentQuandLeVillageEstMort(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup,
                                                     @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second) {
        loup.tue(premier);
        personneNeGagne(partie);
        loup.tue(second);
        partie.attendreVictoire(LOUPS);
    }

    @WereWolfTest(joueurs = 3)
    public void unSolitaireGagneSeul(PartieTest partie, @Joue(ASSASSIN) JoueurTest assassin, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        villageois.tue(loup);
        personneNeGagne(partie);
        assassin.tue(villageois);
        partie.attendreVictoire(ASSASSIN);
    }

    /* ---------- Rôles qui gagnent avec un autre joueur ---------- */

    @WereWolfTest(joueurs = 4)
    @Reglage(cle = TimerBase.ANGEL_DURATION, valeur = 2)
    public void lAngeGardienGagneAvecSonProtege(PartieTest partie, @Joue(GUARDIAN_ANGEL) JoueurTest ange, @Joue(WEREWOLF) JoueurTest loup) {
        JoueurTest protege = partie.joueur(partie.attendre(AngelTargetEvent.class).getTargetWW());
        for (JoueurTest autre : tousSauf(partie, ange, protege)) {
            personneNeGagne(partie);
            ange.tue(autre);
        }
        partie.attendreVictoire(GUARDIAN_ANGEL);
    }

    @WereWolfTest(joueurs = 4)
    @Reglage(cle = TimerBase.ANGEL_DURATION, valeur = 2)
    public void sansProtegeLAngeGardienGagneSeul(PartieTest partie, @Joue(GUARDIAN_ANGEL) JoueurTest ange, @Joue(WEREWOLF) JoueurTest loup) {
        JoueurTest protege = partie.joueur(partie.attendre(AngelTargetEvent.class).getTargetWW());
        List<JoueurTest> autres = tousSauf(partie, ange, protege);
        autres.get(0).tue(protege);
        for (JoueurTest autre : autres) {
            personneNeGagne(partie);
            ange.tue(autre);
        }
        partie.attendreVictoire(GUARDIAN_ANGEL);
    }

    @WereWolfTest(joueurs = 4)
    @Reglage(cle = TimerBase.ANGEL_DURATION, valeur = 2)
    @Reglage(cle = ConfigBase.SWEET_ANGEL, valeur = 1)
    public void avecLOptionLAngeGardienFinitAvecLeVillage(PartieTest partie, @Joue(GUARDIAN_ANGEL) JoueurTest ange, @Joue(WEREWOLF) JoueurTest loup) {
        JoueurTest protege = partie.joueur(partie.attendre(AngelTargetEvent.class).getTargetWW());
        tousSauf(partie, ange, protege).get(0).tue(protege);
        if (loup.estEnVie()) {
            personneNeGagne(partie);
            ange.tue(loup);
        }
        partie.attendreVictoire(VILLAGE);
    }

    @WereWolfTest(joueurs = 4)
    @Reglage(cle = TimerBase.SUCCUBUS_DURATION, valeur = 3)
    public void laSuccubeGagneAvecSonCharme(PartieTest partie, @Joue(SUCCUBUS) JoueurTest succube, @Joue(WEREWOLF) JoueurTest loup,
                                            @Joue(VILLAGER) JoueurTest charme, @Joue(VILLAGER) JoueurTest autre) {
        charme.placerPresDe(succube, 5);
        succube.commande("command", charme);
        partie.attendre(CharmEvent.class);
        succube.tue(loup);
        personneNeGagne(partie);
        succube.tue(autre);
        partie.attendreVictoire(SUCCUBUS);
    }

    @WereWolfTest(joueurs = 3)
    public void laCharmeuseGagneSansSonCharme(PartieTest partie, @Joue(CHARMER) JoueurTest charmeuse, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest charme) {
        charmeuse.commande("command", charme);
        charmeuse.tue(loup);
        personneNeGagne(partie);
        charmeuse.tue(charme);
        partie.attendreVictoire(CHARMER);
    }

    @WereWolfTest(joueurs = 4)
    public void romulusEtRemusGagnentAvecLeurMere(PartieTest partie, @Joue(ROMULUS_REMUS) JoueurTest romulus, @Joue(ROMULUS_REMUS) JoueurTest remus,
                                                  @Joue(WEREWOLF) JoueurTest mere, @Joue(VILLAGER) JoueurTest villageois) {
        partie.attendre("la révélation de la famille", () -> romulus.aPourCible(remus) && romulus.aPourCible(mere));
        personneNeGagne(partie);
        romulus.tue(villageois);
        partie.attendreVictoire(ROMULUS_REMUS);
    }

    /* ---------- Couples ---------- */

    @WereWolfTest
    @Reglage(cle = TimerBase.LOVER_DURATION, valeur = 10)
    public void unCoupleDuVillageGagneAvecLeVillage(PartieTest partie, @Joue(CUPID) JoueurTest cupidon, @Joue(WEREWOLF) JoueurTest loup,
                                                    @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second, @Joue(VILLAGER) JoueurTest autre) {
        cupidon.commande("command", premier, second);
        partie.attendre(RevealLoversEvent.class);
        autre.tue(loup);
        partie.attendreVictoire(VILLAGE);
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.LOVER_DURATION, valeur = 10)
    @Reglage(cle = ConfigBase.VICTORY_LOVERS, valeur = 1)
    public void avecLOptionUnCoupleNeGagneQuEnCouple(PartieTest partie, @Joue(CUPID) JoueurTest cupidon, @Joue(WEREWOLF) JoueurTest loup,
                                                     @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second, @Joue(VILLAGER) JoueurTest autre) {
        cupidon.commande("command", premier, second);
        partie.attendre(RevealLoversEvent.class);
        autre.tue(loup);
        personneNeGagne(partie);
        premier.tue(autre);
        partie.attendreVictoire(LoverBase.LOVER);
    }

    @WereWolfTest(joueurs = 3)
    @Reglage(cle = TimerBase.LOVER_DURATION, valeur = 10)
    public void unCoupleAmnesiqueGagneEnsemble(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup) {
        demanderUnCouple(partie, LoverBase.AMNESIAC_LOVER);
        List<JoueurTest> couple = joueurs(partie, partie.attendre(RevealNormalLoversEvent.class).getPlayerWWS());
        couple.get(0).tue(tousSauf(partie, couple.get(0), couple.get(1)).get(0));
        partie.attendreVictoire(LoverBase.AMNESIAC_LOVER);
    }

    @WereWolfTest(joueurs = 3)
    @Reglage(cle = TimerBase.LOVER_DURATION, valeur = 10)
    public void unCoupleMauditNeGagnePasEnsemble(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup) {
        demanderUnCouple(partie, LoverBase.CURSED_LOVER);
        List<JoueurTest> maudits = joueurs(partie, partie.attendre(RevealCursedLoversEvent.class).getPlayerWWS());
        // Dans le même camp, seule la malédiction peut les empêcher de gagner.
        for (JoueurTest maudit : maudits) {
            if (!maudit.estLoup()) {
                partie.faire(() -> maudit.joueurWW().getRole().setInfected());
            }
        }
        maudits.get(0).tue(tousSauf(partie, maudits.get(0), maudits.get(1)).get(0));
        personneNeGagne(partie);
        maudits.get(0).tue(maudits.get(1));
        partie.attendreVictoire(LOUPS);
    }

    @WereWolfTest(joueurs = 4)
    @Reglage(cle = TimerBase.LOVER_DURATION, valeur = 10)
    public void leRivalGagneSeul(PartieTest partie, @Joue(RIVAL) JoueurTest rival, @Joue(WEREWOLF) JoueurTest loup) {
        demanderUnCouple(partie, LoverBase.LOVER);
        List<JoueurTest> couple = joueurs(partie, partie.attendre(RevealNormalLoversEvent.class).getPlayerWWS());
        rival.tue(couple.get(0));
        for (JoueurTest autre : tousSauf(partie, rival, couple.get(0))) {
            personneNeGagne(partie);
            rival.tue(autre);
        }
        partie.attendreVictoire(RIVAL);
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.LOVER_DURATION, valeur = 10)
    public void leSurvivantDuRivalGagneAvecSonCupidon(PartieTest partie, @Joue(RIVAL) JoueurTest rival, @Joue(CUPID) JoueurTest cupidon,
                                                      @Joue(WEREWOLF) JoueurTest survivant, @Joue(VILLAGER) JoueurTest mort, @Joue(VILLAGER) JoueurTest autre) {
        cupidon.commande("command", survivant, mort);
        partie.attendre(RevealLoversEvent.class);
        rival.tue(mort);
        survivant.attendreMessage("werewolf.roles.rival.survivor_cupid");
        survivant.tue(rival);
        personneNeGagne(partie);
        survivant.tue(autre);
        partie.attendreVictoire(LoverBase.LOVER); // un loup et un villageois
    }

    /* ---------- Joueurs devenus solitaires ---------- */

    @WereWolfTest(joueurs = 4)
    @Reglage(cle = ConfigBase.LONE_WOLF, valeur = 1)
    public void leLoupSolitaireTrahitLesLoups(PartieTest partie, @Joue(WEREWOLF) JoueurTest premier, @Joue(WEREWOLF) JoueurTest second,
                                              @Joue(VILLAGER) JoueurTest victime, @Joue(VILLAGER) JoueurTest derniere) {
        partie.attendre(WereWolfListEvent.class);
        premier.tue(victime);
        premier.tue(derniere);
        JoueurTest solitaire = partie.joueur(partie.attendre(LoneWolfEvent.class).getPlayerWW());
        personneNeGagne(partie);
        solitaire.tue(solitaire.est(premier.joueurWW()) ? second : premier);
        partie.attendreVictoire(WEREWOLF);
    }

    @WereWolfTest(joueurs = 3)
    public void leTrublionSolitaireGagneSeul(PartieTest partie, @Joue(TROUBLEMAKER) JoueurTest trublion, @Joue(WEREWOLF) JoueurTest loup,
                                             @Joue(VILLAGER) JoueurTest villageois) {
        partie.faire(() -> trublion.joueurWW().getRole().setSolitary(true)); // tiré au sort en jeu
        villageois.tue(loup);
        personneNeGagne(partie);
        trublion.tue(villageois);
        partie.attendreVictoire(TROUBLEMAKER);
    }

    @WereWolfTest(joueurs = 3)
    public void leTrublionDuVillageGagneAvecLeVillage(PartieTest partie, @Joue(TROUBLEMAKER) JoueurTest trublion, @Joue(WEREWOLF) JoueurTest loup,
                                                      @Joue(VILLAGER) JoueurTest villageois) {
        partie.faire(() -> trublion.joueurWW().getRole().setSolitary(false)); // tiré au sort en jeu
        villageois.tue(loup);
        partie.attendreVictoire(VILLAGE);
    }

    @WereWolfTest(evenement = EventBase.CUPID_RANCUNIER)
    @Reglage(cle = TimerBase.LOVER_DURATION, valeur = 10)
    public void leCupidonRancunierGagneSeul(PartieTest partie, @Joue(CUPID) JoueurTest cupidon, @Joue(WEREWOLF) JoueurTest loup,
                                            @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second, @Joue(VILLAGER) JoueurTest autre) {
        cupidon.commande("command", premier, second);
        partie.attendre(RevealLoversEvent.class);
        partie.jour(9);
        loup.tue(premier);
        partie.attendre("la vengeance de Cupidon", () -> cupidon.role(IRole::isSolitary));
        autre.tue(loup);
        personneNeGagne(partie);
        cupidon.tue(autre);
        partie.attendreVictoire(CUPID);
    }

    @WereWolfTest(joueurs = 4, evenement = EventBase.DISCORD)
    @Reglage(cle = ZIZANIE + "timer_start", valeur = 3)
    @Reglage(cle = ZIZANIE + "period", valeur = 0)
    public void apresLaZizanieLeLoupGagneSeul(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(ASSASSIN) JoueurTest assassin,
                                              @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second) {
        partie.attendre("le loup solitaire", () -> loup.role(IRole::isSolitary));
        JoueurTest nouveauLoup = premier.estLoup() ? premier : second;
        loup.tue(premier.estLoup() ? second : premier);
        loup.tue(assassin);
        personneNeGagne(partie);
        loup.tue(nouveauLoup);
        partie.attendreVictoire(WEREWOLF);
    }

    @WereWolfTest(joueurs = 4, evenement = EventBase.DISCORD)
    @Reglage(cle = ZIZANIE + "timer_start", valeur = 3)
    @Reglage(cle = ZIZANIE + "period", valeur = 0)
    public void apresLaZizanieLAssassinGagneAvecLeVillage(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(ASSASSIN) JoueurTest assassin,
                                                          @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second) {
        partie.attendre("le loup solitaire", () -> loup.role(IRole::isSolitary));
        JoueurTest nouveauLoup = premier.estLoup() ? premier : second;
        assassin.tue(loup);
        personneNeGagne(partie);
        assassin.tue(nouveauLoup);
        partie.attendreVictoire(VILLAGE);
    }

    @WereWolfTest(joueurs = 4)
    public void lImitateurGagneSeulAvecLeRoleImite(PartieTest partie, @Joue(IMITATOR) JoueurTest imitateur, @Joue(SEER) JoueurTest voyante,
                                                   @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        imitateur.frappe(voyante);
        imitateur.commande("command", voyante.uuid());
        imitateur.attendreRole(SEER);
        villageois.tue(loup);
        personneNeGagne(partie);
        imitateur.tue(villageois);
        partie.attendreVictoire(SEER);
    }

    /* ---------- Joueurs qui changent de camp ---------- */

    @WereWolfTest(joueurs = 3)
    public void leVoleurGagneAvecLeCampVole(PartieTest partie, @Joue(THIEF) JoueurTest voleur, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        voleur.tue(loup);
        voleur.attendreRole(WEREWOLF);
        personneNeGagne(partie);
        voleur.tue(villageois);
        partie.attendreVictoire(LOUPS);
    }

    @WereWolfTest(joueurs = 3)
    public void lEnfantSauvageTransformeGagneAvecLesLoups(PartieTest partie, @Joue(WILD_CHILD) JoueurTest enfant, @Joue(WEREWOLF) JoueurTest loup,
                                                          @Joue(VILLAGER) JoueurTest modele) {
        enfant.commande("command", modele);
        loup.tue(modele);
        partie.attendreVictoire(LOUPS);
    }

    @WereWolfTest(joueurs = 3)
    @Reglage(cle = TimerBase.WEREWOLF_LIST, valeur = 600)
    public void leChienLoupTransformeGagneAvecLesLoups(PartieTest partie, @Joue(WOLF_DOG) JoueurTest chien, @Joue(WEREWOLF) JoueurTest loup,
                                                       @Joue(VILLAGER) JoueurTest villageois) {
        chien.commande("command");
        personneNeGagne(partie);
        loup.tue(villageois);
        partie.attendreVictoire(LOUPS);
    }

    @WereWolfTest(joueurs = 3)
    @Reglage(cle = TimerBase.SCAMMER_DELAY, valeur = 1)
    public void lEscrocGagneAvecLeCampVole(PartieTest partie, @Joue(SCAMMER) JoueurTest escroc, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        loup.placerPresDe(escroc, 5);
        partie.attendre("le vol du rôle", 130, () -> escroc.aLeRole(WEREWOLF));
        personneNeGagne(partie);
        escroc.tue(villageois);
        partie.attendreVictoire(LOUPS); // sa victime reste un loup, sans pouvoir
    }

    @WereWolfTest(joueurs = 4)
    public void romulusGagneAvecLeVillage(PartieTest partie, @Joue(value = ROMULUS_REMUS, nombre = 2) List<JoueurTest> freres, @Joue(WEREWOLF) JoueurTest mere,
                                          @Joue(VILLAGER) JoueurTest villageois) {
        JoueurTest remus = tuerLaMere(partie, freres, mere, villageois);
        personneNeGagne(partie);
        villageois.tue(remus);
        partie.attendreVictoire(VILLAGE);
    }

    @WereWolfTest(joueurs = 4)
    public void remusGagneAvecLesLoups(PartieTest partie, @Joue(value = ROMULUS_REMUS, nombre = 2) List<JoueurTest> freres, @Joue(WEREWOLF) JoueurTest mere,
                                       @Joue(VILLAGER) JoueurTest villageois) {
        JoueurTest remus = tuerLaMere(partie, freres, mere, villageois);
        remus.tue(villageois);
        personneNeGagne(partie);
        remus.tue(remus.est(freres.get(0).joueurWW()) ? freres.get(1) : freres.get(0));
        partie.attendreVictoire(LOUPS);
    }

    /**
     * À la mort de leur mère, un frère rejoint le Village (Romulus) et l'autre les Loups (Remus).
     */
    private static JoueurTest tuerLaMere(PartieTest partie, List<JoueurTest> freres, JoueurTest mere, JoueurTest villageois) {
        partie.attendre("la révélation de la famille", () -> freres.get(0).aPourCible(mere));
        villageois.tue(mere);
        partie.attendre("la transformation de Remus", () -> freres.stream().anyMatch(JoueurTest::estLoup));
        return freres.get(0).estLoup() ? freres.get(0) : freres.get(1);
    }

    @WereWolfTest(joueurs = 3)
    public void leRenegatDuVillageGagneAvecLeVillage(PartieTest partie, @Joue(RENEGADE) JoueurTest renegat, @Joue(WEREWOLF) JoueurTest loup,
                                                     @Joue(VILLAGER) JoueurTest villageois) {
        rejoindre(partie, renegat, villageois, Camp.VILLAGER);
        personneNeGagne(partie);
        villageois.tue(loup);
        partie.attendreVictoire(VILLAGE);
    }

    @WereWolfTest(joueurs = 3)
    public void leRenegatDesLoupsGagneAvecLesLoups(PartieTest partie, @Joue(RENEGADE) JoueurTest renegat, @Joue(WEREWOLF) JoueurTest loup,
                                                   @Joue(VILLAGER) JoueurTest villageois) {
        rejoindre(partie, renegat, villageois, Camp.WEREWOLF);
        personneNeGagne(partie);
        loup.tue(villageois);
        partie.attendreVictoire(LOUPS);
    }

    /**
     * Le camp de chaque couleur est tiré au sort et n'est pas dans l'API : on choisit celui de la couleur du voisin.
     */
    private static void rejoindre(PartieTest partie, JoueurTest renegat, JoueurTest voisin, Camp camp) {
        partie.surServeur(() -> {
            IRole role = renegat.joueurWW().getRole();
            Field couleurs = role.getClass().getDeclaredField("playerColors");
            couleurs.setAccessible(true);
            boolean bleu = ((Map<?, ?>) couleurs.get(role)).get(voisin.joueurWW().getUUID()).toString().equals("BLUE");
            Field bleuEstVillage = role.getClass().getDeclaredField("blueIsVillage");
            bleuEstVillage.setAccessible(true);
            bleuEstVillage.setBoolean(role, bleu == (camp == Camp.VILLAGER));
            return null;
        });
        voisin.placerPresDe(renegat, 5);
        partie.attendre("son nouveau camp", 60, () -> renegat.role(role -> role.isCamp(camp)));
    }
}
