package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.AngelForm;
import fr.ph1lou.werewolfapi.events.game.life_cycle.AnnouncementDeathEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.SecondDeathEvent;
import fr.ph1lou.werewolfapi.events.lovers.RevealLoversEvent;
import fr.ph1lou.werewolfapi.events.roles.angel.AngelChoiceEvent;
import fr.ph1lou.werewolfapi.events.roles.angel.AngelTargetEvent;
import fr.ph1lou.werewolfapi.events.roles.angel.RegenerationEvent;
import fr.ph1lou.werewolfapi.events.roles.charmer.CharmedDeathEvent;
import fr.ph1lou.werewolfapi.events.roles.flute_player.EnchantedEvent;
import fr.ph1lou.werewolfapi.events.roles.necromancer.NecromancerResurrectionEvent;
import fr.ph1lou.werewolfapi.events.roles.pyromane.PyromaneCoverEvent;
import fr.ph1lou.werewolfapi.events.roles.rival.RivalLoverEvent;
import fr.ph1lou.werewolfapi.events.roles.ronin.RoninDuelEvent;
import fr.ph1lou.werewolfapi.events.roles.succubus.CharmEvent;
import fr.ph1lou.werewolfapi.events.roles.will_o_the_wisp.WillOTheWispRecoverRoleEvent;
import fr.ph1lou.werewolfapi.role.interfaces.IGuesser;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.Reglage;
import fr.ph1lou.werewolftestkit.WereWolfTest;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.List;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Rôles qui jouent seuls.
 */
public class SolitairesTest {

    @WereWolfTest
    @Reglage(cle = TimerBase.ANGEL_DURATION, valeur = 600)
    public void angeChoisitSaForme(PartieTest partie, @Joue(ANGEL) JoueurTest ange) {
        ange.attendreVieMax(24);
        ange.commande("command_1");
        verifier(partie.attendre(AngelChoiceEvent.class).getChoice() == AngelForm.GUARDIAN_ANGEL, "Mauvaise forme");
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.ANGEL_DURATION, valeur = 2)
    public void angeDechu(PartieTest partie, @Joue(FALLEN_ANGEL) JoueurTest ange, @Joue(WEREWOLF) JoueurTest loup) {
        ange.attendreVieMax(24);
        ange.tue(partie.joueur(partie.attendre(AngelTargetEvent.class).getTargetWW()));
        ange.attendreVieMax(30);
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.ANGEL_DURATION, valeur = 2)
    public void angeGardien(PartieTest partie, @Joue(GUARDIAN_ANGEL) JoueurTest ange, @Joue(WEREWOLF) JoueurTest loup,
                            @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second) {
        JoueurTest protege = partie.joueur(partie.attendre(AngelTargetEvent.class).getTargetWW());
        ange.attendreVieMax(30);
        ange.commande("command");
        verifier(partie.recus(RegenerationEvent.class).isEmpty(), "Il soigne un protégé en bonne santé");
        protege.fixerVie(6);
        ange.commande("command");
        protege.recoit(REGENERATION);
        (protege.est(premier.joueurWW()) ? second : premier).tue(protege);
        ange.attendreVieMax(24);
        ange.recoit(WEAKNESS);
    }

    @WereWolfTest
    public void assassin(PartieTest partie, @Joue(ASSASSIN) JoueurTest assassin, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest victime) {
        partie.jour(3);
        assassin.recoit(STRENGTH);
        partie.nuit(3);
        assassin.perd(STRENGTH);
        assassin.frappe(victime);
        partie.attendre(SecondDeathEvent.class);
        assassin.commande("command", victime.uuid());
        victime.attendreMort();
        verifier(partie.recus(AnnouncementDeathEvent.class).stream().allMatch(AnnouncementDeathEvent::isCancelled), "L'assassinat est annoncé");
    }

    @WereWolfTest
    public void barbare(PartieTest partie, @Joue(BARBARIAN) JoueurTest barbare, @Joue(VILLAGER) JoueurTest victime) {
        barbare.blesser(victime, 2);
        barbare.blesser(victime, 2);
        List<EntityDamageByEntityEvent> coups = partie.recus(EntityDamageByEntityEvent.class);
        verifier(coups.size() == 2, "Coups reçus : " + coups.size());
        verifier(coups.get(0).getDamage() == 2 * coups.get(1).getDamage(),
                "Le premier coup n'est pas doublé : " + coups.get(0).getDamage() + " puis " + coups.get(1).getDamage());
    }

    @WereWolfTest
    public void charmeuse(PartieTest partie, @Joue(CHARMER) JoueurTest charmeuse, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest charme) {
        charmeuse.commande("command", charme);
        verifier(charmeuse.aPourCible(charme), "La cible n'est pas charmée");
        loup.tue(charme);
        verifier(partie.attendre(CharmedDeathEvent.class).isBeforeCountDown(), "Le compte à rebours est déjà fini");
        partie.attendre("la perte de vie de la Charmeuse", () -> charmeuse.vieMax() < 20);
        verifier(charmeuse.estEnVie(), "La Charmeuse est morte avec sa cible");
    }

    @WereWolfTest
    public void feuFollet(PartieTest partie, @Joue(WILL_O_THE_WISP) JoueurTest feuFollet, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        partie.nuit(3);
        feuFollet.cliquerSur(loup);
        verifier(partie.recus(WillOTheWispRecoverRoleEvent.class).isEmpty(), "Il lit un rôle en étant visible");
        feuFollet.retirerArmure();
        feuFollet.recoit(INVISIBILITY);
        feuFollet.cliquerSur(loup);
        verifier(partie.attendre(WillOTheWispRecoverRoleEvent.class).getRoleKey().equals(WEREWOLF), "Il ne lit pas le bon rôle");
        feuFollet.cliquerSur(villageois);
        partie.laisserPasser(1);
        verifier(partie.recus(WillOTheWispRecoverRoleEvent.class).size() == 1, "Il lit deux rôles la même nuit");
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.FLUTE_PLAYER_PROGRESS, valeur = 1)
    public void joueurDeFlute(PartieTest partie, @Joue(FLUTE_PLAYER) JoueurTest fluteur, @Joue(WEREWOLF) JoueurTest loup,
                              @Joue(value = VILLAGER, nombre = 3) List<JoueurTest> villageois) {
        double avant = fluteur.vieMax();
        fluteur.fabriquer("item");
        for (int i = 0; i < 3; i++) {
            villageois.get(i).placerPresDe(fluteur, 3 + i);
        }
        partie.attendre("3 joueurs charmés", 130, () -> partie.recus(EnchantedEvent.class).size() >= 3);
        partie.attendre("le premier palier", () -> fluteur.vieMax() > avant);
    }

    @WereWolfTest(joueurs = 3)
    public void loupGarouBlanc(PartieTest partie, @Joue(WHITE_WEREWOLF) JoueurTest blanc, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        blanc.attendreVieMax(30);
        verifier(loup.voitCommeLoup(blanc), "Les loups ne le voient pas dans leur liste");
        blanc.tue(villageois);
        partie.verifierPasDeVictoire();
        blanc.tue(loup);
        partie.attendreVictoire(WHITE_WEREWOLF);
    }

    @WereWolfTest
    public void mastermind(PartieTest partie, @Joue(MASTERMIND) JoueurTest mastermind, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        partie.faire(() -> ((IGuesser) mastermind.joueurWW().getRole()).resolveGuess(WEREWOLF, loup.joueurWW()));
        mastermind.attendreVieMax(22);
        partie.faire(() -> ((IGuesser) mastermind.joueurWW().getRole()).resolveGuess(SEER, villageois.joueurWW()));
        mastermind.attendreVieMax(20);
        mastermind.commande("command_disable", loup);
        verifier(!loup.aSesPouvoirs(), "Le rôle deviné n'est pas désactivé");
    }

    @WereWolfTest
    public void necromancien(PartieTest partie, @Joue(NECROMANCER) JoueurTest necromancien, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest victime) {
        victime.placerPresDe(necromancien, 5);
        necromancien.fixerVie(5);
        partie.attendre("la marque", () -> necromancien.aPourCible(victime));
        loup.frappe(victime);
        partie.attendre(NecromancerResurrectionEvent.class);
        victime.attendreResurrection();
    }

    @WereWolfTest
    public void pyromane(PartieTest partie, @Joue(PYROMANE) JoueurTest pyromane, @Joue(WEREWOLF) JoueurTest loup,
                         @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second) {
        pyromane.commande("cover_command", premier, second);
        verifier(partie.recus(PyromaneCoverEvent.class).isEmpty(), "Il recouvre des joueurs jamais croisés");
        premier.placerPresDe(pyromane, 3);
        second.placerPresDe(pyromane, 4);
        partie.laisserPasser(3);
        pyromane.commande("cover_command", premier, second);
        partie.attendre("l'essence", () -> partie.recus(PyromaneCoverEvent.class).size() == 2);
        partie.jour(3);
        pyromane.commande("ignite_command");
        premier.attendreVieMax(16);
        second.attendreVieMax(16);
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.LOVER_DURATION, valeur = 10)
    public void rival(PartieTest partie, @Joue(RIVAL) JoueurTest rival, @Joue(CUPID) JoueurTest cupidon, @Joue(WEREWOLF) JoueurTest loup,
                      @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second) {
        cupidon.commande("command", premier, second);
        partie.attendre(RevealLoversEvent.class);
        rival.tue(premier);
        partie.attendre(RivalLoverEvent.class);
        partie.laisserPasser(3);
        verifier(second.estEnVie(), "L'autre amoureux est mort de chagrin");
    }

    @WereWolfTest
    public void ronin(PartieTest partie, @Joue(RONIN) JoueurTest ronin, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest cible) {
        ronin.attendreVieMax(16);
        partie.jour(3);
        cible.changerHonneur(-2);
        ronin.commande("command", cible);
        partie.attendre(RoninDuelEvent.class);
        verifier(!cible.aSesPouvoirs(), "Un joueur sans Honneur n'est pas réduit au silence");
        ronin.tue(loup);
        ronin.attendreVieMax(18);
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.SUCCUBUS_DURATION, valeur = 3)
    public void succube(PartieTest partie, @Joue(SUCCUBUS) JoueurTest succube, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest charme) {
        charme.placerPresDe(succube, 5);
        succube.commande("command", charme);
        partie.attendre(CharmEvent.class);
        loup.frappe(succube);
        succube.attendreResurrection();
        charme.attendreMort();
    }

    @WereWolfTest
    public void tueurEnSerie(@Joue(SERIAL_KILLER) JoueurTest tueur, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest victime) {
        tueur.recoit(STRENGTH);
        tueur.tue(victime);
        tueur.perd(STRENGTH);
        tueur.attendreVieMax(22);
    }

    @WereWolfTest
    public void voyou(@Joue(THUG) JoueurTest voyou, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest masque) {
        voyou.commande("command", masque);
        verifier(voyou.aPourCible(masque), "Le joueur n'est pas masqué");
        verifier(!voyou.aEffet(RESISTANCE), "Il a déjà Résistance");
        voyou.tue(masque);
        voyou.recoit(RESISTANCE);
    }
}
