package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.LoverBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.events.lovers.DonEvent;
import fr.ph1lou.werewolfapi.events.lovers.RevealAmnesiacLoversEvent;
import fr.ph1lou.werewolfapi.events.lovers.RevealCursedLoversEvent;
import fr.ph1lou.werewolfapi.events.lovers.RevealLoversEvent;
import fr.ph1lou.werewolfapi.events.lovers.RevealNormalLoversEvent;
import fr.ph1lou.werewolfapi.events.roles.rival.RivalAnalyseEvent;
import fr.ph1lou.werewolfapi.events.roles.rival.RivalBonusEvent;
import fr.ph1lou.werewolfapi.events.roles.rival.RivalGuessEvent;
import fr.ph1lou.werewolfapi.events.roles.rival.RivalIsolateEvent;
import fr.ph1lou.werewolfapi.events.roles.rival.RivalLoverDeathEvent;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.Reglage;
import fr.ph1lou.werewolftestkit.WereWolfTest;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType.STRENGTH;
import static fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType.WITHER;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Dons de vie, couples maudits et amnésiques, et pouvoirs du Rival contre un couple.
 */
public class CouplesTest {

    private static final String COUPLE = "werewolf.lovers.lover.";

    private static void unir(PartieTest partie, JoueurTest cupidon, JoueurTest premier, JoueurTest second) {
        cupidon.commande("command", premier, second);
        partie.attendre(RevealLoversEvent.class);
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.LOVER_DURATION, valeur = 10)
    public void lesAmoureuxSeDonnentDeLaVie(PartieTest partie, @Joue(CUPID) JoueurTest cupidon, @Joue(WEREWOLF) JoueurTest loup,
                                            @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second) {
        unir(partie, cupidon, premier, second);
        second.fixerVie(4);
        premier.commande(COUPLE + "command", 50);
        verifierVies(premier, 10, second, 14);

        second.fixerVie(4);
        premier.commande(COUPLE + "command", 50, second);
        verifierVies(premier, 5, second, 9);

        second.fixerVie(18);
        premier.commande(COUPLE + "command", 50);
        premier.attendreMessage(COUPLE + "too_many_heart");
        premier.commande(COUPLE + "command", 100);
        premier.attendreMessage(COUPLE + "100");
        premier.commande(COUPLE + "command", 10, loup);
        premier.attendreMessage(COUPLE + "not_lover");
        loup.commande(COUPLE + "command", 10);
        loup.attendreMessage(COUPLE + "not_in_pairs");
        verifierVies(premier, 5, second, 18);
        verifier(partie.recus(DonEvent.class).size() == 2, "Dons acceptés : " + partie.recus(DonEvent.class).size());
    }

    private static void verifierVies(JoueurTest premier, double viePremier, JoueurTest second, double vieSecond) {
        verifier(Math.abs(premier.vie() - viePremier) < 0.01 && Math.abs(second.vie() - vieSecond) < 0.01,
                "Vies : " + premier.vie() + " et " + second.vie() + " au lieu de " + viePremier + " et " + vieSecond);
    }

    @WereWolfTest(joueurs = 6)
    @Reglage(cle = TimerBase.LOVER_DURATION, valeur = 10)
    public void leBonusDuCoupleMauditSArreteAvecLui(PartieTest partie, @Joue(value = WEREWOLF, nombre = 2) List<JoueurTest> loups) {
        demanderDesCouples(partie, LoverBase.CURSED_LOVER, 1);
        List<JoueurTest> maudits = joueurs(partie, partie.attendre(RevealCursedLoversEvent.class).getPlayerWWS());
        JoueurTest autre = horsDe(partie, maudits);
        maudits.get(0).attendreVieMax(22);
        maudits.get(1).attendreVieMax(22);
        verifier(chuteAnnulee(partie, maudits.get(0)) && chuteAnnulee(partie, maudits.get(1)), "La chute blesse un amoureux maudit");
        verifier(!chuteAnnulee(partie, autre), "La chute ne blesse personne");

        autre.tue(maudits.get(0));
        maudits.get(1).attendreMessage("werewolf.lovers.cursed_lover.death_cursed_lover");
        verifier(maudits.get(1).estEnVie(), "Il meurt avec l'autre maudit");
        verifier(maudits.get(1).vieMax() == 20, "Vie après la mort de l'autre : " + maudits.get(1).vieMax());
        verifier(!chuteAnnulee(partie, maudits.get(1)), "La chute ne le blesse toujours pas");
    }

    private static boolean chuteAnnulee(PartieTest partie, JoueurTest joueur) {
        return partie.surServeur(() -> {
            Player player = Bukkit.getPlayer(joueur.nom());
            // Cet effet, donné pendant les téléportations, protège aussi des chutes.
            player.removePotionEffect(WITHER.getPotionEffectType());
            EntityDamageEvent chute = new EntityDamageEvent(player, EntityDamageEvent.DamageCause.FALL, 1);
            Bukkit.getPluginManager().callEvent(chute);
            return chute.isCancelled();
        });
    }

    @WereWolfTest(joueurs = 8)
    @Reglage(cle = TimerBase.LOVER_DURATION, valeur = 10)
    @Reglage(cle = IntValueBase.AMNESIAC_LOVER_DISTANCE, valeur = 1)
    public void lesAmnesiquesNeMeurentEnsembleQueReveles(PartieTest partie, @Joue(value = WEREWOLF, nombre = 4) List<JoueurTest> loups) {
        demanderDesCouples(partie, LoverBase.AMNESIAC_LOVER, 2);
        partie.attendre(RevealLoversEvent.class);
        List<JoueurTest> ignores = joueurs(partie, partie.recus(RevealNormalLoversEvent.class).get(0).getPlayerWWS());
        List<JoueurTest> reveles = joueurs(partie, partie.recus(RevealNormalLoversEvent.class).get(1).getPlayerWWS());
        JoueurTest tueur = horsDe(partie, ignores, reveles);

        tueur.tue(ignores.get(0));
        partie.laisserPasser(1);
        verifier(ignores.get(1).estEnVie(), "Un amoureux meurt pour quelqu'un qu'il ne connaît pas");
        verifier(partie.recus(RevealAmnesiacLoversEvent.class).isEmpty(), "Un couple s'est découvert de loin");

        partie.faire(() -> partie.jeu().getConfig().setValue(IntValueBase.AMNESIAC_LOVER_DISTANCE, 40));
        reveles.get(1).placerPresDe(reveles.get(0), 5);
        verifier(partie.attendre(RevealAmnesiacLoversEvent.class).getPlayerWWS().contains(reveles.get(0).joueurWW()), "Un autre couple s'est découvert");
        tueur.tue(reveles.get(0));
        reveles.get(1).attendreMort();
    }

    /**
     * Ces couples sont tirés au sort à la fin du minuteur LOVER_DURATION.
     */
    private static void demanderDesCouples(PartieTest partie, String type, int nombre) {
        partie.faire(() -> partie.jeu().getConfig().setLoverCount(type, nombre));
    }

    private static List<JoueurTest> joueurs(PartieTest partie, Collection<IPlayerWW> playersWW) {
        return playersWW.stream().map(partie::joueur).collect(Collectors.toList());
    }

    @SafeVarargs
    private static JoueurTest horsDe(PartieTest partie, List<JoueurTest>... couples) {
        return partie.joueurs().stream().filter(joueur -> {
            for (List<JoueurTest> couple : couples) {
                if (couple.stream().anyMatch(amoureux -> amoureux.est(joueur.joueurWW()))) {
                    return false;
                }
            }
            return true;
        }).findFirst().orElseThrow(() -> new AssertionError("Tout le monde est en couple"));
    }

    /* ---------- Rival ---------- */

    @WereWolfTest
    @Reglage(cle = TimerBase.LOVER_DURATION, valeur = 10)
    @Reglage(cle = TimerBase.RIVAL_DEVINER_COOLDOWN, valeur = 0)
    public void leRivalDevineLeCouple(PartieTest partie, @Joue(RIVAL) JoueurTest rival, @Joue(CUPID) JoueurTest cupidon, @Joue(WEREWOLF) JoueurTest loup,
                                      @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second) {
        unir(partie, cupidon, premier, second);
        rival.commande("bonus_command", 3);
        rival.attendreMessage("bonus_need_kill");
        rival.commande("isoler_command");
        rival.attendreMessage("isolate_need_guess");

        partie.modifier(RivalAnalyseEvent.class, event -> event.setCancelled(event.getTargets().contains(cupidon.joueurWW())));
        rival.commande("analyser_command", premier, loup, cupidon);
        rival.attendreMessage("werewolf.check.cancel"); // annulée, l'analyse ne fait pas attendre la suivante
        rival.commande("analyser_command", premier, loup, second);
        String analyse = rival.attendreMessage("analyse_result");
        verifier(analyse.contains(" 2 "), "Il y a deux amoureux parmi les trois : " + analyse);
        verifier(partie.attendre(RivalAnalyseEvent.class, event -> !event.isCancelled()).getCount() == 2, "L'analyse enregistrée est fausse");
        rival.commande("analyser_command", premier, loup, cupidon);
        rival.attendreMessage("cooldown");

        rival.commande("deviner_command", premier, loup);
        rival.attendreMessage("deviner_fail");
        rival.commande("deviner_command", second, premier);
        rival.attendreMessage("deviner_success");
        List<RivalGuessEvent> essais = partie.recus(RivalGuessEvent.class);
        verifier(essais.size() == 2 && !essais.get(0).isCorrect() && essais.get(1).isCorrect(), "Les deux essais ne sont pas enregistrés");
        premier.blesser(rival, 10);
        double degats = partie.attendre(EntityDamageByEntityEvent.class, coup -> coup.getDamager().getName().equals(premier.nom())).getDamage();
        verifier(Math.abs(degats - 7) < 0.01, "Dégâts d'un amoureux deviné : " + degats + " au lieu de 7");

        rival.placerPresDe(premier, 5);
        rival.commande("isoler_command");
        rival.attendreMessage("isolate_perform");
        verifier(premier.est(partie.attendre(RivalIsolateEvent.class).getTargetWW()), "Mauvais amoureux isolé");
        second.fixerVie(4);
        premier.commande(COUPLE + "command", 50);
        verifier(partie.attendre(DonEvent.class).isCancelled() && second.vie() == 4, "Un amoureux isolé donne encore de la vie");

        rival.tue(premier);
        verifier(second.estEnVie(), "L'autre amoureux est mort de chagrin");
        rival.commande("bonus_command", 3);
        rival.recoit(STRENGTH);
        rival.commande("bonus_command", 1);
        rival.attendreMessage("bonus_already");
        List<RivalBonusEvent> bonus = partie.recus(RivalBonusEvent.class);
        verifier(bonus.size() == 1 && bonus.get(0).getChoice() == 3, "Le bonus enregistré n'est pas la Force");
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.LOVER_DURATION, valeur = 10)
    @Reglage(cle = TimerBase.RIVAL_REGEN_INTERVAL, valeur = 10)
    public void leRivalEstPuniSiLeCoupleMeurtSansLui(PartieTest partie, @Joue(RIVAL) JoueurTest rival, @Joue(CUPID) JoueurTest cupidon,
                                                     @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second) {
        unir(partie, cupidon, premier, second);
        loup.tue(premier);
        second.attendreMort();
        rival.attendreVieMax(10);
        verifier(partie.attendre(RivalLoverDeathEvent.class).getTargets().size() == 2, "Les deux amoureux morts ne sont pas enregistrés");
        rival.attendreVieMax(12); // 1 cœur rendu à chaque intervalle
    }
}
