package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.events.roles.mesquin_werewolf.MesquinRigUrnEvent;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.events.game.life_cycle.AnnouncementDeathEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.SecondDeathEvent;
import fr.ph1lou.werewolfapi.events.roles.alerter_werewolf.AlerterEvent;
import fr.ph1lou.werewolfapi.events.roles.bloodthirsty_werewolf.BloodthirstyWerewolfHuntDownEvent;
import fr.ph1lou.werewolfapi.events.roles.counterfeiter_werewolf.CounterfeiterFalsifyEvent;
import fr.ph1lou.werewolfapi.events.roles.disloyal_werewolf.DisloyalHarmEvent;
import fr.ph1lou.werewolfapi.events.roles.falsifier_werewolf.NewDisplayRole;
import fr.ph1lou.werewolfapi.events.roles.mystical_werewolf.MysticalWerewolfRevelationEvent;
import fr.ph1lou.werewolfapi.events.roles.silencer_werewolf.SilencerMuzzleEvent;
import fr.ph1lou.werewolfapi.events.roles.tenebrous_werewolf.TenebrousEvent;
import fr.ph1lou.werewolfapi.events.werewolf.WereWolfHowlingEvent;
import fr.ph1lou.werewolfapi.platform.Position;
import fr.ph1lou.werewolfapi.platform.bukkit.BukkitAdapter;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.Reglage;
import fr.ph1lou.werewolftestkit.WereWolfTest;
import fr.ph1lou.werewolfapi.events.buildings.UrnVote1StartEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.List;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Rôles du camp des Loups-Garous.
 */
public class LoupsTest {

    @WereWolfTest
    public void loupGarou(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(WEREWOLF) JoueurTest allie, @Joue(VILLAGER) JoueurTest villageois) {
        partie.jour(3);
        loup.perd(STRENGTH);
        partie.nuit(3);
        loup.recoit(STRENGTH);
        verifier(loup.voitCommeLoup(allie), "Les loups ne se connaissent pas");
        verifier(!loup.voitCommeLoup(villageois), "Un villageois est dans la liste");
    }

    @WereWolfTest
    @Reglage(cle = IntValueBase.ALERTER_PROXIMITY_REQUIRED, valeur = 3)
    public void alerteur(PartieTest partie, @Joue(ALERTER_WEREWOLF) JoueurTest alerteur, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest cible) {
        verifier(alerteur.role(IRole::getAura) == Aura.NEUTRAL, "Son aura n'est pas neutre");
        partie.jour(3);
        alerteur.commande("command", cible);
        cible.placerPresDe(alerteur, 5);
        verifier(loup.est(partie.attendre(AlerterEvent.class).getTargetWW()), "Mauvais loup prévenu");
    }

    @WereWolfTest
    public void alpha(PartieTest partie, @Joue(ALPHA_WEREWOLF) JoueurTest alpha) {
        partie.nuit(3);
        alpha.recoit(ABSORPTION);
    }

    @WereWolfTest
    public void amnesique(PartieTest partie, @Joue(AMNESIAC_WEREWOLF) JoueurTest amnesique, @Joue(WEREWOLF) JoueurTest loup) {
        partie.laisserPasser(8);
        verifier(!amnesique.voitCommeLoup(loup), "Il connaît un loup qu'il n'a pas croisé");
        verifier(!loup.voitCommeLoup(amnesique), "Les loups le connaissent déjà");
        loup.placerPresDe(amnesique, 5);
        partie.attendre("la découverte du loup", () -> amnesique.voitCommeLoup(loup));
    }

    @WereWolfTest
    public void craintif(PartieTest partie, @Joue(FEARFUL_WEREWOLF) JoueurTest craintif, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        partie.jour(3);
        craintif.recoit(SPEED);
        craintif.recoit(RESISTANCE);
        partie.nuit(3);
        craintif.recoit(STRENGTH);
        villageois.tue(craintif);
        verifier(partie.recus(AnnouncementDeathEvent.class).stream().allMatch(AnnouncementDeathEvent::isCancelled), "La mort du Craintif est annoncée");
    }

    @WereWolfTest
    public void deloyal(PartieTest partie, @Joue(DISLOYAL_WEREWOLF) JoueurTest deloyal, @Joue(VILLAGER) JoueurTest proche, @Joue(VILLAGER) JoueurTest eloigne) {
        proche.placerPresDe(deloyal, 10);
        for (int i = 0; i < 3; i++) {
            deloyal.commande("nuire_command");
        }
        verifier(partie.recus(DisloyalHarmEvent.class).size() == 2, "Il n'a pas nui deux fois");
        verifier(proche.honneur() == -2, "Honneur de la cible : " + proche.honneur());
        verifier(eloigne.honneur() == 0, "Un joueur éloigné a perdu de l'Honneur");
    }

    @WereWolfTest
    public void faussaire(PartieTest partie, @Joue(COUNTERFEITER_WEREWOLF) JoueurTest faussaire, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest cible) {
        partie.jour(3);
        faussaire.commande("falsify_command", cible);
        String faux = partie.attendre(CounterfeiterFalsifyEvent.class).getFacadeRole();
        verifier(cible.role(IRole::getDisplayRole).equals(faux), "La cible n'a pas le faux rôle");
        verifier(cible.role(IRole::getAura) == Aura.DARK, "L'aura du villageois n'est pas obscurcie");
        loup.tue(cible);
        String annonce = partie.attendre(AnnouncementDeathEvent.class).getRole();
        verifier(annonce.equals(faux), "Rôle annoncé : " + annonce);
        faussaire.attendreVieMax(16);
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.DAY_DURATION, valeur = 60)
    public void feutre(PartieTest partie, @Joue(FALSIFIER_WEREWOLF) JoueurTest feutre, @Joue(SEER) JoueurTest voyante, @Joue(HUNTER) JoueurTest chasseur) {
        verifier(feutre.role(IRole::getDisplayRole).equals(VILLAGER), "Il n'apparaît pas Simple Villageois au départ");
        partie.nuit(3);
        feutre.attendreMessage("choose");
        partie.jour(4);
        String apparence = partie.attendre(NewDisplayRole.class).getNewDisplayRole();
        verifier(feutre.role(IRole::getDisplayRole).equals(apparence), "Son apparence n'a pas changé");
        verifier(feutre.estLoup(), "Il n'est plus loup");
    }

    @WereWolfTest
    public void grandMechantLoup(PartieTest partie, @Joue(BIG_BAD_WEREWOLF) JoueurTest grandMechant, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        partie.jour(3);
        grandMechant.recoit(STRENGTH);
        villageois.tue(loup);
        grandMechant.perd(STRENGTH);
        partie.jour(4);
        verifier(!grandMechant.aEffet(STRENGTH), "Il retrouve sa Force trop tôt");
        partie.jour(5);
        grandMechant.recoit(STRENGTH);
    }

    @WereWolfTest
    public void grimeur(PartieTest partie, @Joue(GRIMY_WEREWOLF) JoueurTest grimeur, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest victime) {
        grimeur.frappe(victime);
        partie.attendre(SecondDeathEvent.class);
        grimeur.commande("command", victime.uuid());
        victime.attendreMort();
        String annonce = partie.attendre(AnnouncementDeathEvent.class).getRole();
        verifier(annonce.equals(WEREWOLF), "Rôle annoncé : " + annonce);
    }

    @WereWolfTest
    @Reglage(cle = ConfigBase.WEREWOLF_HOWLING, valeur = 0)
    public void hurleur(PartieTest partie, @Joue(HOWLING_WEREWOLF) JoueurTest hurleur, @Joue(WEREWOLF) JoueurTest loup) {
        for (int i = 0; i < 4; i++) {
            hurleur.commande("werewolf.configurations.werewolf_howling.command");
        }
        // Un événement par autre joueur en vie, pour chaque hurlement.
        int hurlements = partie.recus(WereWolfHowlingEvent.class).size() / 4;
        verifier(hurlements == 3, "Hurlements : " + hurlements + " au lieu de 3");
        partie.faire(() -> partie.declencher(new WereWolfHowlingEvent(loup.joueurWW(), hurleur.joueurWW(), hurleur.joueurWW().getLocation())));
        hurleur.recoit(REGENERATION);
    }

    @WereWolfTest
    public void mesquin(PartieTest partie, @Joue(MESQUIN_WEREWOLF) JoueurTest mesquin) {
        int truquees = partie.surServeur(() -> {
            IRole role = mesquin.joueurWW().getRole();
            int total = 0;
            for (int x = 0; x < 5; x++) {
                Location urne = new Location(partie.jeu().getMapManager().getWorld(), x, 100, 0);
                // rigUrn n'est pas dans l'API : c'est l'interface de vote qui l'appelle.
                if ((boolean) role.getClass().getMethod("rigUrn", Position.class).invoke(role, BukkitAdapter.position(urne))) {
                    total++;
                }
            }
            return total;
        });
        verifier(partie.recus(MesquinRigUrnEvent.class).size() == 3, "Chaque urne truquée doit être racontable");
        verifier(truquees == 3, "Urnes truquées : " + truquees + " au lieu de 3");
    }

    @WereWolfTest
    @Reglage(cle = ConfigBase.URN_VOTE, valeur = 1)
    @Reglage(cle = ConfigBase.BUILDINGS, valeur = 1)
    public void leMesquinTrafiqueDepuisLeMenuDeLUrne(PartieTest partie, @Joue(MESQUIN_WEREWOLF) JoueurTest mesquin) {
        partie.declencher(new UrnVote1StartEvent()); // les bureaux de vote sont cachés avant le premier vote
        partie.faire(() -> {
            Block urne = partie.jeu().getBuildingsManager().getVoteOffices().get(0).getUrnLocation().getBlock();
            Bukkit.getPluginManager().callEvent(new PlayerInteractEvent(Bukkit.getPlayer(mesquin.nom()),
                    Action.RIGHT_CLICK_BLOCK, null, urne, BlockFace.UP));
        });
        verifier(partie.recus(MesquinRigUrnEvent.class).isEmpty(), "Ouvrir l'urne suffit à la trafiquer : il ne peut pas voter");
        partie.faire(() -> Bukkit.getPluginManager().callEvent(new InventoryClickEvent(
                Bukkit.getPlayer(mesquin.nom()).getOpenInventory(), InventoryType.SlotType.CONTAINER,
                2 * 9 + 4, ClickType.LEFT, InventoryAction.PICKUP_ALL)));
        partie.attendre(MesquinRigUrnEvent.class);
    }

    @WereWolfTest(joueurs = 24)
    public void museleur(PartieTest partie, @Joue(SILENCER_WEREWOLF) JoueurTest museleur, @Joue(value = WEREWOLF, nombre = 20) List<JoueurTest> loups,
                         @Joue(VILLAGER) JoueurTest cible) {
        partie.jour(3);
        museleur.commande("command", cible);
        // 5 minutes seul : chaque loup proche accélère la progression.
        museleur.placerPresDe(cible, 5);
        loups.forEach(loup -> loup.placerPresDe(cible, 5));
        partie.attendre("le musellement", 60, () -> !partie.recus(SilencerMuzzleEvent.class).isEmpty());
        verifier(cible.aSesPouvoirs(), "Le silence commence avant l'épisode suivant");
        partie.jour(5);
        verifier(!cible.aSesPouvoirs(), "La cible n'est pas muette");
        partie.jour(6);
        partie.jour(7);
        verifier(cible.aSesPouvoirs(), "Le silence dure plus d'un épisode");
    }

    @WereWolfTest
    public void mystique(PartieTest partie, @Joue(MYSTICAL_WEREWOLF) JoueurTest mystique, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        villageois.tue(loup);
        JoueurTest vu = partie.joueur(partie.attendre(MysticalWerewolfRevelationEvent.class).getTargetWW());
        verifier(!vu.estLoup(), "Il apprend le rôle d'un loup");
    }

    @WereWolfTest
    public void perfide(PartieTest partie, @Joue(MISCHIEVOUS_WEREWOLF) JoueurTest perfide) {
        partie.nuit(3);
        perfide.perd(STRENGTH);
        perfide.retirerArmure();
        perfide.recoit(INVISIBILITY);
        perfide.recoit(STRENGTH);
        partie.jour(4);
        perfide.perd(INVISIBILITY);
    }

    @WereWolfTest
    public void sanguinaire(PartieTest partie, @Joue(BLOODTHIRSTY_WEREWOLF) JoueurTest sanguinaire, @Joue(VILLAGER) JoueurTest cible) {
        sanguinaire.commande("command", cible);
        verifier(cible.est(partie.attendre(BloodthirstyWerewolfHuntDownEvent.class).getTargetWW()), "Mauvaise cible");
        verifier(!sanguinaire.aUnPouvoir(), "Il traque deux joueurs à la fois");
    }

    @WereWolfTest
    public void tenebreux(PartieTest partie, @Joue(TENEBROUS_WEREWOLF) JoueurTest tenebreux, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest victime) {
        loup.placerPresDe(tenebreux, 5);
        victime.placerPresDe(tenebreux, 8);
        partie.jour(3);
        tenebreux.commande("command");
        verifier(partie.recus(TenebrousEvent.class).isEmpty(), "Il aveugle en plein jour");
        partie.nuit(3);
        tenebreux.commande("command");
        victime.recoit(BLINDNESS);
        verifier(!loup.aEffet(BLINDNESS), "Un loup est aveuglé");
        loup.blesser(victime, 1);
        victime.perd(BLINDNESS);
    }

    @WereWolfTest
    public void vengeur(@Joue(AVENGER_WEREWOLF) JoueurTest vengeur, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        vengeur.attendreVieMax(14);
        villageois.tue(loup);
        vengeur.attendreVieMax(16);
    }

    @WereWolfTest
    public void vilainPetitLoup(PartieTest partie, @Joue(NAUGHTY_LITTLE_WOLF) JoueurTest petitLoup) {
        partie.nuit(3);
        petitLoup.recoit(SPEED);
        partie.jour(4);
        petitLoup.perd(SPEED);
    }

    @WereWolfTest
    public void unVillageoisRendLaVue(PartieTest partie, @Joue(TENEBROUS_WEREWOLF) JoueurTest tenebreux, @Joue(VILLAGER) JoueurTest victime,
                                      @Joue(VILLAGER) JoueurTest villageois) {
        victime.placerPresDe(tenebreux, 8);
        partie.nuit(3);
        tenebreux.commande("command");
        victime.recoit(BLINDNESS);
        villageois.blesser(victime, 1);
        victime.perd(BLINDNESS);
    }
}
