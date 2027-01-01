package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.events.game.actionablestory.ActionableStoryEvent;
import fr.ph1lou.werewolfapi.events.roles.mesquin_werewolf.MesquinRigUrnEvent;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Camp;
import fr.ph1lou.werewolfapi.events.buildings.UrnVoteCastEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.AnnouncementDeathEvent;
import fr.ph1lou.werewolfapi.events.roles.auramancer.AuramancerChangeAuraEvent;
import fr.ph1lou.werewolfapi.events.roles.avocat.AvocatDefenseEndEvent;
import fr.ph1lou.werewolfapi.events.roles.benefactor.BenefactorGiveHeartEvent;
import fr.ph1lou.werewolfapi.events.roles.bonesetter.BonesetterHealEvent;
import fr.ph1lou.werewolfapi.events.roles.comedian.UseMaskEvent;
import fr.ph1lou.werewolfapi.events.roles.hunter.HunterShotEvent;
import fr.ph1lou.werewolfapi.events.roles.illusionist.IllusionistAddPlayerOnWerewolfListEvent;
import fr.ph1lou.werewolfapi.events.roles.poacher.PoacherRecoverFurEvent;
import fr.ph1lou.werewolfapi.events.roles.servitor.ServitorMasterChosenEvent;
import fr.ph1lou.werewolfapi.events.roles.twin.AutoTwinEvent;
import fr.ph1lou.werewolfapi.events.roles.twin.TwinRevealEvent;
import fr.ph1lou.werewolfapi.player.impl.AuraModifier;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.Reglage;
import fr.ph1lou.werewolftestkit.WereWolfTest;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Rôles du Village qui se battent, protègent ou survivent.
 */
public class VillagePouvoirsTest {

    private static final long GRAINE_ROLE_VISIBLE = 174433; // premiers tirages sous 0,1 : l'Honneur ne cache pas le rôle

    @WereWolfTest
    public void ancien(@Joue(ELDER) JoueurTest ancien, @Joue(WEREWOLF) JoueurTest loup) {
        ancien.recoit(RESISTANCE);
        loup.frappe(ancien);
        ancien.attendreResurrection();
        loup.tue(ancien);
    }

    @WereWolfTest
    public void ancienTueParUnVillageois(@Joue(ELDER) JoueurTest ancien, @Joue(VILLAGER) JoueurTest coupable) {
        coupable.tue(ancien);
        verifier(!coupable.aSesPouvoirs(), "Le villageois garde ses pouvoirs");
    }

    @WereWolfTest
    public void auramancien(PartieTest partie, @Joue(AURAMANCER) JoueurTest auramancien) {
        verifier(auramancien.role(role -> role.isCamp(Camp.VILLAGER)), "Il ne commence pas au Village");
        partie.faire(() -> auramancien.joueurWW().getRole().addAuraModifier(new AuraModifier("test", Aura.DARK, 1, false)));
        partie.attendre(AuramancerChangeAuraEvent.class);
        verifier(auramancien.role(IRole::isNeutral), "Une aura obscure ne le rend pas solitaire");
    }

    @WereWolfTest
    @Reglage(cle = IntValueBase.AVOCAT_DEFENSE_DURATION, valeur = 5)
    public void avocat(PartieTest partie, @Joue(AVOCAT) JoueurTest avocat, @Joue(VILLAGER) JoueurTest client) {
        avocat.commande("command", client);
        client.changerHonneur(-1);
        verifier(client.honneur() == 0, "L'Honneur du client a baissé");
        client.changerHonneur(1);
        verifier(client.honneur() == 1, "L'Honneur du client ne peut plus monter");
        int evite = partie.attendre(AvocatDefenseEndEvent.class).getHonorAmount();
        verifier(evite == 1, "Baisse évitée : " + evite);
        client.attendreMessage("werewolf.roles.avocat.defense_end_client");
    }

    @WereWolfTest
    @Reglage(cle = IntValueBase.AVOCAT_DEFENSE_DURATION, valeur = 3)
    public void avocatApprendLHonneurSansLePrendre(PartieTest partie, @Joue(AVOCAT) JoueurTest avocat, @Joue(VILLAGER) JoueurTest client) {
        client.changerHonneur(2);
        avocat.commande("command", client);
        partie.attendre(AvocatDefenseEndEvent.class);
        verifier(avocat.attendreMessage("defense_end_exact").contains("2"), "Il n'apprend pas l'Honneur de son client");
        verifier(avocat.honneur() == 0, "L'Avocat a pris l'Honneur de son client : " + avocat.honneur());
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.ANALYSE_DURATION, valeur = 0)
    public void actionsRacontables(PartieTest partie, @Joue(AVOCAT) JoueurTest avocat, @Joue(BOHEMIAN) JoueurTest bohemienne,
                                   @Joue(MESQUIN_WEREWOLF) JoueurTest mesquin, @Joue(VILLAGER) JoueurTest cible) {
        avocat.commande("command", cible);
        bohemienne.commande("command", cible, 1);
        partie.faire(() -> partie.declencher(new MesquinRigUrnEvent(mesquin.joueurWW())));
        for (JoueurTest acteur : new JoueurTest[]{avocat, bohemienne, mesquin}) {
            partie.attendre(ActionableStoryEvent.class, action -> acteur.est(action.getPlayer()));
        }
    }

    @WereWolfTest
    public void bienfaiteur(PartieTest partie, @Joue(BENEFACTOR) JoueurTest bienfaiteur, @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second) {
        bienfaiteur.commande("command", premier);
        partie.attendre(BenefactorGiveHeartEvent.class);
        bienfaiteur.commande("command", second);
        partie.laisserPasser(1);
        verifier(partie.recus(BenefactorGiveHeartEvent.class).size() == 1, "Deux dons sans attendre 5 minutes");
    }

    @WereWolfTest
    public void braconnier(PartieTest partie, @Joue(POACHER) JoueurTest braconnier, @Joue(WEREWOLF) JoueurTest loup, @Joue(WEREWOLF) JoueurTest allie,
                           @Joue(VILLAGER) JoueurTest villageois) {
        partie.fixerHasard(AnnouncementDeathEvent.class, GRAINE_ROLE_VISIBLE);
        braconnier.placerPresDe(loup, 4);
        verifier(braconnier.role(role -> role.isDisplayCamp(Camp.VILLAGER.getKey())), "Il apparaît déjà comme loup");
        villageois.tue(loup);
        partie.attendre(PoacherRecoverFurEvent.class);
        partie.attendre("l'apparence de loup", () -> braconnier.role(role -> role.isDisplayCamp(Camp.WEREWOLF.getKey())));
        verifier(braconnier.role(IRole::getAura) == Aura.DARK, "Son aura n'est pas obscure");
    }

    @WereWolfTest
    public void chasseur(PartieTest partie, @Joue(HUNTER) JoueurTest chasseur, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest cible) {
        loup.tue(chasseur);
        partie.attendre("le droit de tirer", chasseur::aUnPouvoir);
        chasseur.commande("command", loup);
        verifier(partie.recus(HunterShotEvent.class).isEmpty(), "Le Chasseur a tiré sur son tueur");
        double avant = cible.vie();
        chasseur.commande("command", cible);
        partie.attendre(HunterShotEvent.class);
        verifier(cible.vie() == avant - 12, "Vie de la cible : " + cible.vie() + " au lieu de " + (avant - 12));
    }

    @WereWolfTest
    public void comedien(PartieTest partie, @Joue(COMEDIAN) JoueurTest comedien) {
        partie.jour(3);
        comedien.commande("command", 1);
        comedien.recoit(RESISTANCE);
        partie.jour(4);
        comedien.perd(RESISTANCE);
        comedien.commande("command", 1);
        partie.laisserPasser(1);
        verifier(partie.recus(UseMaskEvent.class).size() == 1, "Il remet un masque déjà porté");
    }

    @WereWolfTest
    public void corbeau(PartieTest partie, @Joue(RAVEN) JoueurTest corbeau, @Joue(VILLAGER) JoueurTest cible) {
        partie.declencher(new UrnVoteCastEvent(corbeau.joueurWW(), cible.joueurWW(), false, 1, null));
        cible.recoit(WEAKNESS);
    }

    @WereWolfTest
    public void ermite(PartieTest partie, @Joue(HERMIT) JoueurTest ermite, @Joue(WEREWOLF) JoueurTest loup) {
        partie.jour(3);
        ermite.recoit(SPEED);
        ermite.recoit(STRENGTH);
        partie.nuit(3);
        ermite.perd(STRENGTH);
        ermite.recoit(RESISTANCE);
        loup.tue(ermite);
        verifier(partie.recus(AnnouncementDeathEvent.class).stream().allMatch(AnnouncementDeathEvent::isCancelled), "La mort de l'Ermite est annoncée");
    }

    @WereWolfTest
    public void frereSiamois(PartieTest partie, @Joue(SIAMESE_TWIN) JoueurTest blesse, @Joue(SIAMESE_TWIN) JoueurTest frere, @Joue(WEREWOLF) JoueurTest loup) {
        blesse.attendreVieMax(24);
        blesse.fixerVie(24);
        frere.fixerVie(24);
        loup.blesser(blesse, 8);
        partie.attendre("le partage des dégâts", () -> frere.vie() < 24 && frere.vie() == blesse.vie());
    }

    @WereWolfTest
    public void garde(PartieTest partie, @Joue(GUARD) JoueurTest garde, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest protege) {
        partie.jour(3);
        garde.commande("command", protege);
        loup.frappe(protege);
        protege.attendreResurrection();
        garde.recoit(RESISTANCE);
        loup.tue(protege);
    }

    @WereWolfTest
    public void idiotDuVillage(@Joue(VILLAGE_IDIOT) JoueurTest idiot, @Joue(VILLAGER) JoueurTest villageois) {
        villageois.frappe(idiot);
        idiot.attendreResurrection();
        idiot.attendreVieMax(16);
        villageois.tue(idiot);
    }

    @WereWolfTest
    public void idiotDuVillageFaceAuxLoups(@Joue(VILLAGE_IDIOT) JoueurTest idiot, @Joue(WEREWOLF) JoueurTest loup) {
        loup.tue(idiot);
    }

    @WereWolfTest
    public void illusionniste(PartieTest partie, @Joue(ILLUSIONIST) JoueurTest illusionniste, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest victime) {
        illusionniste.commande("command");
        loup.tue(victime);
        JoueurTest fauxLoup = partie.joueur(partie.attendre(IllusionistAddPlayerOnWerewolfListEvent.class).getTargetWW());
        verifier(!fauxLoup.estLoup(), "Le joueur ajouté est un vrai loup");
        verifier(loup.voitCommeLoup(fauxLoup), "Le loup ne voit pas le faux loup dans sa liste");
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.DAY_DURATION, valeur = 5)
    public void interprete(@Joue(INTERPRETER) JoueurTest interprete) {
        interprete.attendreMessage("click");
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.TWIN_DURATION, valeur = 1)
    public void jumeaux(PartieTest partie, @Joue(TWIN) JoueurTest mort, @Joue(TWIN) JoueurTest survivant, @Joue(WEREWOLF) JoueurTest loup,
                        @Joue(VILLAGER) JoueurTest villageois) {
        partie.declencher(new AutoTwinEvent());
        partie.attendre(TwinRevealEvent.class);
        loup.tue(mort);
        survivant.recoit(SPEED);
        survivant.blesser(villageois, 1);
        double degats = partie.attendre(EntityDamageByEntityEvent.class, coup -> coup.getDamager().getName().equals(survivant.nom())).getDamage();
        verifier(degats > 1, "Ses coups ne sont pas plus forts : " + degats);
    }

    @WereWolfTest
    public void lapin(PartieTest partie, @Joue(RABBIT) JoueurTest lapin) {
        partie.nuit(3);
        lapin.recoit(WEAKNESS);
        partie.jour(4);
        lapin.perd(WEAKNESS);
    }

    @WereWolfTest
    public void petiteFille(PartieTest partie, @Joue(LITTLE_GIRL) JoueurTest petiteFille) {
        partie.jour(3);
        petiteFille.retirerArmure();
        verifier(!petiteFille.aEffet(INVISIBILITY), "Elle est invisible en plein jour");
        partie.nuit(3);
        petiteFille.retirerArmure();
        petiteFille.recoit(INVISIBILITY);
        partie.jour(4);
        petiteFille.perd(INVISIBILITY);
    }

    @WereWolfTest
    public void rebouteux(PartieTest partie, @Joue(BONESETTER) JoueurTest rebouteux, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest cible) {
        rebouteux.commande("command", cible);
        verifier(rebouteux.aPourCible(cible), "La cible n'est pas soignée");
        cible.fixerVie(9);
        loup.blesser(cible, 2);
        verifier(cible.vie() < 9, "Le coup n'a pas porté : " + cible.vie() + " de vie");
        partie.attendre(BonesetterHealEvent.class);
        cible.recoit(REGENERATION);
    }

    @WereWolfTest
    public void salvateur(PartieTest partie, @Joue(PROTECTOR) JoueurTest salvateur, @Joue(VILLAGER) JoueurTest protege) {
        partie.jour(3);
        salvateur.commande("command", protege);
        protege.recoit(RESISTANCE);
        verifier(protege.role(IRole::getAura) == Aura.LIGHT, "L'aura du protégé n'est pas lumineuse");
        partie.jour(5);
        protege.perd(RESISTANCE);
    }

    @WereWolfTest
    public void servanteDevouee(PartieTest partie, @Joue(DEVOTED_SERVANT) JoueurTest servante, @Joue(SEER) JoueurTest voyante, @Joue(WEREWOLF) JoueurTest loup) {
        loup.frappe(voyante);
        partie.laisserPasser(2);
        servante.commande("command", voyante.uuid());
        servante.attendreRole(SEER);
    }

    @WereWolfTest
    public void serviteur(PartieTest partie, @Joue(SERVITOR) JoueurTest serviteur) {
        partie.jour(3);
        verifier(partie.recus(ServitorMasterChosenEvent.class).isEmpty(), "Il a un maître avant l'épisode 3");
        partie.jour(5);
        JoueurTest maitre = partie.joueur(partie.attendre(ServitorMasterChosenEvent.class).getTargetWW());
        serviteur.placerPresDe(maitre, 5);
        serviteur.recoit(STRENGTH);
        maitre.frappe(serviteur);
        serviteur.attendreResurrection();
        serviteur.placerPresDe(maitre, 5);
        serviteur.recoit(WEAKNESS);
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.WEREWOLF_LIST, valeur = 600)
    public void trublion(@Joue(TROUBLEMAKER) JoueurTest trublion, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        trublion.commande("command", loup, villageois);
        verifier(villageois.aLeRole(WEREWOLF) && loup.aLeRole(VILLAGER), "Les rôles n'ont pas été échangés");
    }

    @WereWolfTest
    public void simpleVillageois(PartieTest partie, @Joue(VILLAGER) JoueurTest villageois) {
        verifier(villageois.role(role -> role.isCamp(Camp.VILLAGER)), "Il n'est pas du Village");
        partie.nuit(3);
        verifier(!villageois.aEffet(STRENGTH) && !villageois.aEffet(SPEED) && !villageois.aEffet(RESISTANCE), "Il a un effet de potion");
    }
}
