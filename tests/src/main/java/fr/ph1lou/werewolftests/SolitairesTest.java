package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.events.buildings.UrnVote1StartEvent;
import fr.ph1lou.werewolfapi.events.roles.pyromane.PyromaneTrapEvent;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import java.util.Optional;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.block.Action;
import org.bukkit.entity.Player;
import org.bukkit.entity.Arrow;
import org.bukkit.block.BlockFace;
import org.bukkit.Material;
import org.bukkit.Location;
import org.bukkit.Bukkit;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.buildings.IVoteOffice;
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
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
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
        partie.jour(4);
        partie.laisserPasser(1);
        verifier(feuFollet.aEffet(INVISIBILITY), "Le lever du jour le rend visible");
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.WILL_O_THE_WISP_INVISIBILITY_DURATION, valeur = 8)
    public void feuFolletInvisibleLeJour(PartieTest partie, @Joue(WILL_O_THE_WISP) JoueurTest feuFollet, @Joue(WEREWOLF) JoueurTest loup) {
        partie.jour(3);
        feuFollet.retirerArmure();
        feuFollet.recoit(INVISIBILITY);
        verifier(!feuFollet.aEffet(ABSORPTION), "Il gagne encore de l'Absorption");
        partie.laisserPasser(5);
        verifier(feuFollet.aEffet(INVISIBILITY), "Il redevient visible trop tôt");
        feuFollet.perd(INVISIBILITY);

        feuFollet.retirerArmure();
        partie.laisserPasser(1);
        verifier(!feuFollet.aEffet(INVISIBILITY), "Il redevient invisible sans avoir remis son armure");
        mettreUnCasque(partie, feuFollet);
        feuFollet.retirerArmure();
        feuFollet.recoit(INVISIBILITY);
        mettreUnCasque(partie, feuFollet);
        feuFollet.perd(INVISIBILITY);
    }

    @WereWolfTest(joueurs = 3)
    @Reglage(cle = TimerBase.WILL_O_THE_WISP_INVISIBILITY_DURATION, valeur = 60)
    public void feuFolletDernierObstacle(PartieTest partie, @Joue(WILL_O_THE_WISP) JoueurTest feuFollet, @Joue(WEREWOLF) JoueurTest loup,
                                         @Joue(VILLAGER) JoueurTest villageois) {
        villageois.tue(loup);
        int debut = partie.surServeur(() -> partie.jeu().getTimer());
        feuFollet.retirerArmure();
        feuFollet.recoit(INVISIBILITY);
        feuFollet.perd(INVISIBILITY); // en moins de 40 secondes, donc avant les 60 habituelles
        int duree = partie.surServeur(() -> partie.jeu().getTimer()) - debut;
        verifier(duree >= 28, "Invisible seulement " + duree + " secondes");
    }

    @WereWolfTest
    public void feuFolletSuitLesTraces(PartieTest partie, @Joue(WILL_O_THE_WISP) JoueurTest feuFollet, @Joue(WEREWOLF) JoueurTest loup,
                                       @Joue(VILLAGER) JoueurTest villageois) {
        IPlayerWW suivi = partie.surServeur(() -> {
            Player player = Bukkit.getPlayer(feuFollet.nom());
            Location ici = player.getLocation();
            ici.setYaw(-90); // vers les x croissants
            ici.setPitch(0);
            player.teleport(ici);
            partie.joueurs().forEach(joueur -> {
                if (!joueur.nom().equals(feuFollet.nom())) Bukkit.getPlayer(joueur.nom()).teleport(ici.clone().add(-5, 0, 0));
            });
            Bukkit.getPlayer(loup.nom()).teleport(ici.clone().add(20, 0, 0));
            Bukkit.getPlayer(villageois.nom()).teleport(ici.clone().add(12, 0, 3));
            // getTrackedPlayer n'est pas dans l'API.
            Object role = feuFollet.joueurWW().getRole();
            return (IPlayerWW) ((Optional<?>) role.getClass().getMethod("getTrackedPlayer").invoke(role)).orElse(null);
        });
        verifier(villageois.est(suivi), "Il ne suit pas le plus proche devant lui : " + (suivi == null ? "personne" : suivi.getName()));
    }

    @WereWolfTest
    public void feuFolletEnflammeALArc(PartieTest partie, @Joue(WILL_O_THE_WISP) JoueurTest feuFollet, @Joue(WEREWOLF) JoueurTest loup) {
        verifier(tirer(partie, feuFollet, loup) <= 0, "Ses flèches enflamment hors de sa folie");
        feuFollet.commande("command_incendiary");
        feuFollet.recoit(SPEED);
        verifier(tirer(partie, feuFollet, loup) > 0, "Ses flèches n'enflamment pas");
    }

    /** Touche la cible d'une flèche et rend la durée pendant laquelle elle brûle. */
    private static int tirer(PartieTest partie, JoueurTest archer, JoueurTest cible) {
        return partie.surServeur(() -> {
            Player touche = Bukkit.getPlayer(cible.nom());
            Arrow fleche = Bukkit.getPlayer(archer.nom()).launchProjectile(Arrow.class);
            Bukkit.getPluginManager().callEvent(new EntityDamageByEntityEvent(fleche, touche, EntityDamageEvent.DamageCause.PROJECTILE, 1));
            fleche.remove();
            return touche.getFireTicks();
        });
    }

    @WereWolfTest
    public void feuFolletSeTeleporte(PartieTest partie, @Joue(WILL_O_THE_WISP) JoueurTest feuFollet, @Joue(WEREWOLF) JoueurTest loup) {
        Location depart = partie.surServeur(() -> Bukkit.getPlayer(feuFollet.nom()).getLocation());
        partie.faire(() -> Bukkit.getPluginManager().callEvent(new PlayerInteractEvent(Bukkit.getPlayer(feuFollet.nom()),
                Action.RIGHT_CLICK_AIR, new ItemStack(Material.FEATHER), null, BlockFace.SELF)));
        partie.attendre("la téléportation de 50 blocs", () -> {
            Location arrivee = Bukkit.getPlayer(feuFollet.nom()).getLocation();
            return Math.abs(Math.hypot(arrivee.getX() - depart.getX(), arrivee.getZ() - depart.getZ()) - 50) < 2;
        });
        verifier(!feuFollet.aEffet(WITHER), "La plume donne encore Wither");
        verifier(feuFollet.estEnVie(), "Il meurt à l'arrivée");
    }

    private static void mettreUnCasque(PartieTest partie, JoueurTest joueur) {
        partie.faire(() -> {
            Player player = Bukkit.getPlayer(joueur.nom());
            player.getInventory().setHelmet(new ItemStack(Material.IRON_HELMET));
            Bukkit.getPluginManager().callEvent(new InventoryCloseEvent(player.getOpenInventory()));
        });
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
    @Reglage(cle = ConfigBase.URN_VOTE, valeur = 1)
    @Reglage(cle = ConfigBase.BUILDINGS, valeur = 1)
    public void pyromanePiegeUnBatiment(PartieTest partie, @Joue(PYROMANE) JoueurTest pyromane, @Joue(WEREWOLF) JoueurTest loup) {
        partie.jour(3);
        pyromane.commande("burn_command");
        pyromane.attendreMessage("not_in_building");

        partie.declencher(new UrnVote1StartEvent()); // les bureaux de vote sont cachés avant le premier vote
        IVoteOffice bureau = partie.surServeur(() -> partie.jeu().getBuildingsManager().getVoteOffices().get(0));
        partie.faire(() -> pyromane.joueurWW().teleport(bureau.getUrnLocation().clone().add(0.5, 1, 0.5)));
        partie.attendre("l'arrivée du Pyromane", () -> pyromane.joueurWW().getLocation().distance(bureau.getUrnLocation()) < 3);
        pyromane.commande("burn_command");
        pyromane.attendreMessage("burn_pending");
        verifier(partie.attendre(PyromaneTrapEvent.class).getBuilding().equals(bureau), "Mauvais bâtiment piégé");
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

    @WereWolfTest(joueurs = 7)
    public void roninEtLesUrnes(PartieTest partie, @Joue(RONIN) JoueurTest ronin, @Joue(value = WEREWOLF, nombre = 3) List<JoueurTest> loups,
                                @Joue(value = VILLAGER, nombre = 3) List<JoueurTest> electeurs) {
        ronin.tue(loups.get(0));
        ronin.tue(loups.get(1));
        ronin.attendreVieMax(20); // palier 0
        int honneur = partie.surServeur(() -> {
            // Les votes ne sont pas dans l'API : c'est l'interface de l'urne qui les enregistre.
            Object urnes = partie.jeu().getBuildingsManager().getUrnVoteManager();
            urnes.getClass().getMethod("startSession", int.class).invoke(urnes, 1);
            for (JoueurTest electeur : electeurs) {
                urnes.getClass().getMethod("castVoteAgainst", IPlayerWW.class, IPlayerWW.class, IVoteOffice.class)
                        .invoke(urnes, electeur.joueurWW(), ronin.joueurWW(), null);
            }
            urnes.getClass().getMethod("endSession", int.class).invoke(urnes, 1);
            IRole role = ronin.joueurWW().getRole();
            return (int) role.getClass().getMethod("getRoninHonor").invoke(role);
        });
        verifier(honneur == -2, "Désigné sans avoir voté, le Ronin devrait passer de 0 à -2, et non à " + honneur);
    }

    /** Avec cette graine, un duel contre un joueur à 0 d'Honneur est un silence. */
    private static final long GRAINE_SILENCE = 900000L;

    @WereWolfTest(joueurs = 6)
    public void roninImmuniseAuSilence(PartieTest partie, @Joue(RONIN) JoueurTest ronin, @Joue(RONIN) JoueurTest immunise,
                                       @Joue(value = WEREWOLF, nombre = 3) List<JoueurTest> loups) {
        partie.fixerHasard(RoninDuelEvent.class, GRAINE_SILENCE);
        partie.jour(3);
        immunise.tue(loups.get(0));
        immunise.tue(loups.get(1));
        immunise.attendreVieMax(20); // palier 0
        ronin.commande("command", immunise);
        ronin.attendreMessage("silence_immune");
        verifier(immunise.aSesPouvoirs(), "Un Ronin au palier 0 est réduit au silence");
    }

    @WereWolfTest(joueurs = 6)
    public void roninHemorragieAuPalierZero(PartieTest partie, @Joue(RONIN) JoueurTest ronin, @Joue(value = WEREWOLF, nombre = 3) List<JoueurTest> loups,
                                            @Joue(VILLAGER) JoueurTest cible, @Joue(VILLAGER) JoueurTest frappeur) {
        partie.jour(3);
        ronin.tue(loups.get(0));
        ronin.tue(loups.get(1));
        ronin.attendreVieMax(20);
        cible.changerHonneur(2);
        ronin.commande("command", cible);
        frappeur.blesser(cible, 10);
        double degats = partie.attendre(EntityDamageByEntityEvent.class, coup -> coup.getDamager().getName().equals(frappeur.nom())).getDamage();
        verifier(Math.abs(degats - 10.5) < 0.01, "Résistance -0.25 attendue, soit 10.5 de dégâts au lieu de " + degats);
    }
}
