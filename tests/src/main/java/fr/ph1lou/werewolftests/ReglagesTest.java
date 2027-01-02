package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.enums.Camp;
import fr.ph1lou.werewolfapi.events.game.life_cycle.AnnouncementDeathEvent;
import fr.ph1lou.werewolfapi.events.werewolf.RequestStrengthRateEvent;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.Reglage;
import fr.ph1lou.werewolftestkit.WereWolfTest;
import org.bukkit.Bukkit;
import org.bukkit.Location;

import java.util.List;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Options de la partie : annonce des morts et force de la meute.
 */
public class ReglagesTest {

    private static final long GRAINE_FAIBLE = 174433; // premiers tirages sous 0,1 : ni l'Honneur ni les 20 % d'erreur ne jouent
    private static final String MASQUE = "werewolf.configurations.hidden_roles.magic";

    @WereWolfTest
    @Reglage(cle = ConfigBase.HIDDEN_ROLES, valeur = 1)
    public void rolesMasques(PartieTest partie, @Joue(value = WEREWOLF, nombre = 2) List<JoueurTest> loups, @Joue(VILLAGER) JoueurTest villageois) {
        partie.fixerHasard(AnnouncementDeathEvent.class, GRAINE_FAIBLE);
        villageois.tue(loups.get(0));
        // Le joueur du Village tiré au sort est en vie : ce sont les loups qui ne voient pas le rôle.
        verifier(annonceA(partie, loups.get(1)).getRole().equals(MASQUE), "Un loup voit le rôle du mort");
        verifier(annonceA(partie, villageois).getRole().equals(WEREWOLF), "Un villageois ne voit pas le rôle du mort");
        verifier(annonceA(partie, loups.get(0)).getRole().equals(WEREWOLF), "Le mort ne voit pas son propre rôle");
    }

    @WereWolfTest
    @Reglage(cle = ConfigBase.SHOW_ROLE_TO_DEATH, valeur = 0)
    @Reglage(cle = ConfigBase.SHOW_ROLE_CATEGORY_TO_DEATH, valeur = 1)
    public void campDesMorts(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(SEER) JoueurTest voyante, @Joue(VILLAGER) JoueurTest temoin) {
        partie.fixerHasard(AnnouncementDeathEvent.class, GRAINE_FAIBLE);
        loup.tue(voyante);
        AnnouncementDeathEvent annonce = annonceA(partie, temoin);
        verifier(annonce.getFormat().equals("werewolf.announcement.death_message_with_camp"), "Format de l'annonce : " + annonce.getFormat());
        verifier(annonce.getRole().equals(Camp.VILLAGER.getKey()), "Camp annoncé : " + annonce.getRole());
    }

    private static AnnouncementDeathEvent annonceA(PartieTest partie, JoueurTest joueur) {
        return partie.attendre(AnnouncementDeathEvent.class, annonce -> joueur.est(annonce.getTargetPlayer()));
    }

    @WereWolfTest
    @Reglage(cle = ConfigBase.THIERCELIEUX, valeur = 1)
    public void lesMortsDeLaNuitSontAnnonceesLeMatin(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest victime,
                                                     @Joue(VILLAGER) JoueurTest temoin) {
        partie.nuit(3);
        loup.tue(victime);
        partie.laisserPasser(1);
        verifier(!temoin.aRecuMessage("werewolf.announcement.death_message"), "La mort est annoncée en pleine nuit");
        verifier(partie.surServeur(() -> partie.jeu().getPlayersCount()) == 5, "Le nombre de joueurs trahit la mort");
        partie.jour(4);
        verifier(temoin.attendreMessage("werewolf.announcement.death_message").contains(victime.nom()), "La mort n'est pas annoncée au matin");
        verifier(partie.surServeur(() -> partie.jeu().getPlayersCount()) == 4, "Le nombre de joueurs ne baisse pas au matin");
    }

    @WereWolfTest
    @Reglage(cle = "werewolf.configurations.new_pack.name", valeur = 1)
    public void laForceDependDeLaMeuteEtDeLHonneur(PartieTest partie, @Joue(value = WEREWOLF, nombre = 4) List<JoueurTest> loups, @Joue(VILLAGER) JoueurTest villageois) {
        // Dans le même tick : personne ne bouge entre deux mesures.
        partie.faire(() -> {
            JoueurTest loup = loups.get(0);
            Location ici = partie.jeu().getMapManager().getWorld().getSpawnLocation();
            ici.setY(loup.joueurWW().getLocation().getY());
            ici.setX(ici.getX() - 60);
            placer(loup, ici, 0);
            placer(villageois, ici, 3); // un villageois ne compte pas dans la meute
            for (JoueurTest allie : loups.subList(1, 4)) {
                placer(allie, ici, 120);
            }

            loup.changerHonneur(3);
            verifierForce(partie, loup, 1, "seul, même à +3 d'Honneur");
            placer(loups.get(1), ici, 50);
            verifierForce(partie, loup, 0.75, "avec un allié à 50 blocs et +3 d'Honneur");
            loup.changerHonneur(-1);
            verifierForce(partie, loup, 5 / 6.0, "à +2 d'Honneur");
            loup.changerHonneur(-2);
            verifierForce(partie, loup, 1, "sans Honneur ni allié à moins de 20 blocs");

            placer(loups.get(1), ici, 5);
            verifierForce(partie, loup, 0.8, "à deux");
            placer(loups.get(2), ici, 5);
            verifierForce(partie, loup, 0.6, "à trois");
            placer(loups.get(3), ici, 5);
            verifierForce(partie, loup, 0.25, "à quatre");
        });
    }

    private static void placer(JoueurTest joueur, Location origine, double distance) {
        Bukkit.getPlayer(joueur.nom()).teleport(origine.clone().add(distance, 0, 0));
    }

    private static void verifierForce(PartieTest partie, JoueurTest loup, double part, String situation) {
        int base = partie.jeu().getConfig().getStrengthRate();
        RequestStrengthRateEvent demande = new RequestStrengthRateEvent(loup.joueurWW(), base);
        Bukkit.getPluginManager().callEvent(demande);
        verifier(Math.abs(demande.getStrengthRate() - base * part) <= 1,
                "Force " + situation + " : " + demande.getStrengthRate() + " % au lieu de " + base * part);
    }
}
