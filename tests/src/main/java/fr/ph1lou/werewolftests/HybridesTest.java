package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.Camp;
import fr.ph1lou.werewolfapi.events.roles.renegade.RenegadeJoinCampEvent;
import fr.ph1lou.werewolfapi.events.roles.stud.StudLoverEvent;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.Reglage;
import fr.ph1lou.werewolftestkit.WereWolfTest;

import java.util.List;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Rôles qui changent de camp ou lient leur sort à un autre joueur.
 */
public class HybridesTest {

    @WereWolfTest
    @Reglage(cle = TimerBase.WEREWOLF_LIST, valeur = 600)
    public void chienLoup(@Joue(WOLF_DOG) JoueurTest chien, @Joue(WEREWOLF) JoueurTest loup) {
        verifier(!chien.estLoup(), "Il commence loup");
        verifier(chien.role(role -> role.isDisplayCamp(Camp.WEREWOLF.getKey())), "Il n'apparaît pas comme loup");
        chien.commande("command");
        verifier(chien.estLoup(), "Il n'a pas rejoint les loups");
        verifier(chien.role(role -> role.isDisplayCamp(Camp.VILLAGER.getKey())), "Il n'apparaît pas comme villageois");
    }

    @WereWolfTest
    public void enfantSauvage(@Joue(WILD_CHILD) JoueurTest enfant, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest modele) {
        enfant.commande("command", modele);
        verifier(!enfant.estLoup(), "Il est loup avant la mort de son modèle");
        loup.tue(modele);
        enfant.devientLoup();
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.SCAMMER_DELAY, valeur = 1)
    public void escroc(PartieTest partie, @Joue(SCAMMER) JoueurTest escroc, @Joue(WEREWOLF) JoueurTest loup, @Joue(SEER) JoueurTest cible) {
        cible.placerPresDe(escroc, 5);
        partie.attendre("le vol du rôle", 130, () -> escroc.aLeRole(SEER));
        verifier(cible.aLeRole(VILLAGER), "La victime garde son rôle");
    }

    @WereWolfTest(joueurs = 6)
    public void imitateur(PartieTest partie, @Joue(IMITATOR) JoueurTest imitateur, @Joue(SEER) JoueurTest voyante, @Joue(WITNESS) JoueurTest temoin,
                          @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest epargne) {
        imitateur.recoit(STRENGTH);
        // Sans choisir, il garde son rôle et sa Force.
        imitateur.frappe(epargne);
        imitateur.attendreMessage("offer");
        epargne.attendreMort();
        verifier(imitateur.aLeRole(IMITATOR), "Il a imité un rôle sans l'avoir choisi");
        verifier(imitateur.aEffet(STRENGTH), "Il a perdu sa Force sans imiter personne");

        imitateur.frappe(voyante);
        imitateur.commande("werewolf.roles.imitator.command", voyante.uuid());
        verifier(imitateur.aLeRole(SEER), "Il n'imite pas la Voyante");
        verifier(imitateur.role(IRole::isNeutral), "Il ne gagne plus seul");
        imitateur.perd(STRENGTH);
        voyante.attendreMort();

        // Il peut changer de rôle au meurtre suivant.
        imitateur.frappe(temoin);
        imitateur.commande("werewolf.roles.imitator.command", temoin.uuid());
        verifier(imitateur.aLeRole(WITNESS), "Il ne peut imiter qu'une fois");
        verifier(imitateur.role(IRole::isNeutral), "Il ne gagne plus seul après sa deuxième imitation");
    }

    @WereWolfTest
    public void imitateurSeulementSesVictimes(@Joue(IMITATOR) JoueurTest imitateur, @Joue(SEER) JoueurTest voyante, @Joue(WEREWOLF) JoueurTest loup) {
        loup.frappe(voyante);
        imitateur.commande("command", voyante.uuid());
        verifier(imitateur.aLeRole(IMITATOR), "Il imite une victime du loup");
    }

    @WereWolfTest
    public void imitateurPerdSaForceALEpisode6(PartieTest partie, @Joue(IMITATOR) JoueurTest imitateur, @Joue(WEREWOLF) JoueurTest loup) {
        partie.jour(11);
        imitateur.recoit(STRENGTH);
        partie.jour(12);
        imitateur.perd(STRENGTH);
    }

    @WereWolfTest
    public void renegat(PartieTest partie, @Joue(RENEGADE) JoueurTest renegat, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        verifier(renegat.role(IRole::isNeutral), "Il a déjà un camp");
        villageois.placerPresDe(renegat, 5);
        partie.attendre("son nouveau camp", 50, () -> renegat.role(role -> role.isCamp(Camp.VILLAGER) || role.isCamp(Camp.WEREWOLF)));
        Camp camp = partie.attendre(RenegadeJoinCampEvent.class).getCamp();
        verifier(renegat.role(role -> role.isCamp(camp)), "Il n'a pas rejoint le camp annoncé");
    }

    @WereWolfTest
    public void romulusEtRemus(PartieTest partie, @Joue(value = ROMULUS_REMUS, nombre = 2) List<JoueurTest> freres, @Joue(WEREWOLF) JoueurTest mere,
                               @Joue(VILLAGER) JoueurTest villageois) {
        partie.attendre("la révélation de la famille", () -> freres.get(0).aPourCible(freres.get(1)) && freres.get(0).aPourCible(mere));
        verifier(freres.stream().allMatch(frere -> frere.role(IRole::isNeutral)), "Ils ont déjà un camp");
        villageois.tue(mere);
        partie.attendre("la transformation d'un seul frère", () -> freres.stream().filter(JoueurTest::estLoup).count() == 1);
        verifier(freres.stream().noneMatch(frere -> frere.role(IRole::isNeutral)), "Ils sont encore solitaires");
    }

    @WereWolfTest
    public void tombeur(PartieTest partie, @Joue(STUD) JoueurTest tombeur, @Joue(WEREWOLF) JoueurTest loup) {
        loup.frappe(tombeur);
        partie.attendre(StudLoverEvent.class);
        tombeur.attendreResurrection();
        verifier(partie.surServeur(() -> loup.joueurWW().getLovers().stream()
                .anyMatch(couple -> couple.getLovers().contains(tombeur.joueurWW()))), "Le tueur n'est pas en couple avec lui");
    }

    @WereWolfTest
    public void voleur(@Joue(THIEF) JoueurTest voleur, @Joue(SEER) JoueurTest victime, @Joue(WEREWOLF) JoueurTest loup) {
        voleur.recoit(RESISTANCE);
        voleur.frappe(victime);
        voleur.attendreRole(SEER);
        verifier(voleur.role(role -> role.isCamp(Camp.VILLAGER)), "Il n'a pas rejoint le camp volé");
        victime.attendreMort();
    }
}
