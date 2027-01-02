package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.EventBase;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.Camp;
import fr.ph1lou.werewolfapi.events.buildings.UrnVote1StartEvent;
import fr.ph1lou.werewolfapi.events.buildings.UrnVote3StartEvent;
import fr.ph1lou.werewolfapi.events.buildings.UrnVoteResultEvent;
import fr.ph1lou.werewolfapi.events.game.day_cycle.NightEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.AnnouncementDeathEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.FinalDeathEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.ThirdDeathEvent;
import fr.ph1lou.werewolfapi.events.game.vote.VoteResultEvent;
import fr.ph1lou.werewolfapi.events.lovers.RevealLoversEvent;
import fr.ph1lou.werewolfapi.events.random_events.AmnesicEvent;
import fr.ph1lou.werewolfapi.events.random_events.AuroraBorealisEvent;
import fr.ph1lou.werewolfapi.events.random_events.BloodMoonEvent;
import fr.ph1lou.werewolfapi.events.random_events.CampfireEvent;
import fr.ph1lou.werewolfapi.events.random_events.CupidIndecisiveEvent;
import fr.ph1lou.werewolfapi.events.random_events.CupidRancunierEvent;
import fr.ph1lou.werewolfapi.events.random_events.DiscordEvent;
import fr.ph1lou.werewolfapi.events.random_events.DrunkenWereWolfEvent;
import fr.ph1lou.werewolfapi.events.random_events.ExposedEvent;
import fr.ph1lou.werewolfapi.events.random_events.GodMiracleEvent;
import fr.ph1lou.werewolfapi.events.random_events.GriGriAppearEvent;
import fr.ph1lou.werewolfapi.events.random_events.GriGriProtectEvent;
import fr.ph1lou.werewolfapi.events.random_events.GriGriSpawnEvent;
import fr.ph1lou.werewolfapi.events.random_events.GrumpyBearEvent;
import fr.ph1lou.werewolfapi.events.random_events.IncompleteListEvent;
import fr.ph1lou.werewolfapi.events.random_events.InfectionRandomEvent;
import fr.ph1lou.werewolfapi.events.random_events.LootBoxEvent;
import fr.ph1lou.werewolfapi.events.random_events.LoveAtFirstSightEvent;
import fr.ph1lou.werewolfapi.events.random_events.MysanthropeSisterEvent;
import fr.ph1lou.werewolfapi.events.random_events.NightAssemblyEndEvent;
import fr.ph1lou.werewolfapi.events.random_events.NotAllVillagersEvent;
import fr.ph1lou.werewolfapi.events.random_events.RumorsEvent;
import fr.ph1lou.werewolfapi.events.random_events.RumorsWriteEvent;
import fr.ph1lou.werewolfapi.events.random_events.SwapEvent;
import fr.ph1lou.werewolfapi.events.random_events.TroupleEvent;
import fr.ph1lou.werewolfapi.events.roles.bear_trainer.GrowlEvent;
import fr.ph1lou.werewolfapi.events.roles.infect_father_of_the_wolves.CorruptionCompleteEvent;
import fr.ph1lou.werewolfapi.events.werewolf.AppearInWereWolfListEvent;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.Reglage;
import fr.ph1lou.werewolftestkit.WereWolfTest;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Chest;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType.WEAKNESS;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Événements aléatoires, chacun activé seul.
 */
public class EvenementsAleatoiresTest {

    private static final String CLE = "werewolf.random_events.";
    private static final long GRAINE_FAIBLE = 174433; // trois premiers tirages sous 0,1, les cinq suivants sous 0,4
    private static final long GRAINE_INFIME = 5152; // premier nextDouble() : 0,0033
    private static final long GRAINE_VRAIE = 0; // premier nextBoolean() : true

    @WereWolfTest(evenement = EventBase.AMNESIC)
    public void amnesie(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup) {
        JoueurTest amnesique = partie.joueur(partie.attendre(AmnesicEvent.class).getPlayerWW());
        verifier(!amnesique.estLoup(), "Il est déjà loup");
        loup.blesser(amnesique, 1);
        amnesique.devientLoup();
    }

    @WereWolfTest(evenement = EventBase.AMNESIC)
    public void amnesieNeTrahitPasUnLoupCache(PartieTest partie, @Joue(WEREWOLF) JoueurTest loupCache, @Joue(WEREWOLF) JoueurTest loupConnu) {
        JoueurTest amnesique = partie.joueur(partie.attendre(AmnesicEvent.class).getPlayerWW());
        partie.modifier(AppearInWereWolfListEvent.class, event -> {
            if (loupCache.est(event.getTargetWW())) {
                event.setAppear(false);
            }
        });
        loupCache.blesser(amnesique, 1);
        partie.laisserPasser(1);
        verifier(!amnesique.estLoup(), "Le loup caché est trahi");
        loupConnu.blesser(amnesique, 1);
        amnesique.devientLoup();
    }

    @WereWolfTest(evenement = CLE + "aurora_borealis.name")
    public void auroreBoreale(PartieTest partie, @Joue(VILLAGER) JoueurTest temoin) {
        partie.declencher(new VoteResultEvent(temoin.joueurWW()));
        temoin.attendreMessage(CLE + "aurora_borealis.message");
        temoin.attendreMessage(CLE + "aurora_borealis.pair");
        for (List<IPlayerWW> duo : partie.attendre(AuroraBorealisEvent.class).getPairs()) {
            verifier(duo.size() == 2 && duo.get(0).getRole().getAura() == duo.get(1).getRole().getAura(), "Un duo n'a pas la même aura");
        }
    }

    @WereWolfTest(evenement = EventBase.BEARING_RITUAL)
    @Reglage(cle = CLE + "bearing_ritual.timer_start", valeur = 2)
    @Reglage(cle = CLE + "bearing_ritual.period", valeur = 0)
    public void rituelDuPorteur(@Joue(VILLAGER) JoueurTest villageois) {
        villageois.attendreMessage(CLE + "bearing_ritual.message");
    }

    @WereWolfTest(evenement = EventBase.BLOOD_MOON)
    @Reglage(cle = CLE + "blood_moon.count", valeur = 3)
    public void luneDeSang(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest victime, @Joue(VILLAGER) JoueurTest temoin) {
        partie.nuit(3);
        partie.attendre(BloodMoonEvent.class);
        loup.tue(victime);
        verifierMortCachee(partie);
        partie.jour(4);
        temoin.attendreMessage(CLE + "blood_moon.end");
        verifier(temoin.attendreMessage("werewolf.announcement.death_message").contains(victime.nom()), "La mort n'est pas annoncée au lever du jour");
    }

    private static void verifierMortCachee(PartieTest partie) {
        List<AnnouncementDeathEvent> annonces = partie.recus(AnnouncementDeathEvent.class);
        verifier(!annonces.isEmpty() && annonces.stream().allMatch(AnnouncementDeathEvent::isCancelled), "La mort est annoncée");
    }

    @WereWolfTest(evenement = CLE + "campfire.name")
    @Reglage(cle = ConfigBase.URN_VOTE, valeur = 1)
    @Reglage(cle = ConfigBase.BUILDINGS, valeur = 1)
    public void feuDeCamp(PartieTest partie, @Joue(VILLAGER) JoueurTest villageois) {
        partie.declencher(new UrnVote3StartEvent());
        villageois.attendreMessage(CLE + "campfire.message");
        partie.attendre(CampfireEvent.class);
    }

    @WereWolfTest(evenement = EventBase.CUPID_INDECISIVE)
    public void coupleAleatoire(PartieTest partie, @Joue(CUPID) JoueurTest cupidon, @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second) {
        partie.attendre(CupidIndecisiveEvent.class);
        cupidon.commande("command", premier, second);
        verifier(cupidon.aUnPouvoir(), "Cupidon a choisi le couple");
        verifier(partie.attendre(RevealLoversEvent.class).getLovers().size() == 1, "Aucun couple n'a été tiré au sort");
    }

    @WereWolfTest(evenement = EventBase.CUPID_RANCUNIER)
    @Reglage(cle = TimerBase.LOVER_DURATION, valeur = 10)
    public void cupidonRancunier(PartieTest partie, @Joue(CUPID) JoueurTest cupidon, @Joue(WEREWOLF) JoueurTest loup,
                                 @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second) {
        cupidon.commande("command", premier, second);
        partie.attendre(RevealLoversEvent.class);
        partie.jour(9);
        loup.tue(premier);
        partie.attendre("la vengeance de Cupidon", () -> cupidon.role(IRole::isSolitary));
        verifier(cupidon.est(partie.attendre(CupidRancunierEvent.class).getPlayerWW()), "Mauvais Cupidon enregistré");
    }

    @WereWolfTest(evenement = EventBase.DISCORD)
    @Reglage(cle = CLE + "discord.timer_start", valeur = 3)
    @Reglage(cle = CLE + "discord.period", valeur = 0)
    public void zizanie(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(ASSASSIN) JoueurTest assassin) {
        verifier(partie.attendre(DiscordEvent.class).getPlayerWWs().size() == 3, "Trois joueurs doivent changer de camp");
        partie.attendre("le loup solitaire", () -> loup.role(IRole::isSolitary));
        verifier(assassin.role(role -> role.isCamp(Camp.VILLAGER)), "Le solitaire n'a pas rejoint le Village");
        verifier(partie.joueurs(VILLAGER).stream().filter(JoueurTest::estLoup).count() == 1, "Aucun villageois n'a rejoint les loups");
    }

    @WereWolfTest(evenement = EventBase.DRUNKEN_WEREWOLF)
    public void loupBourre(PartieTest partie, @Joue(value = WEREWOLF, nombre = 2) List<JoueurTest> loups) {
        JoueurTest bourre = partie.joueur(partie.attendre(DrunkenWereWolfEvent.class).getPlayerWW());
        long vus = partie.joueurs().stream().filter(bourre::voitCommeLoup).count();
        verifier(vus == 2, "Sa liste contient " + vus + " joueurs au lieu de 2");
    }

    @WereWolfTest(joueurs = 6, evenement = EventBase.EXPOSED)
    @Reglage(cle = CLE + "exposed.timer_start_1", valeur = 3)
    @Reglage(cle = CLE + "exposed.period", valeur = 0)
    public void expose(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(ASSASSIN) JoueurTest assassin, @Joue(SEER) JoueurTest voyante,
                       @Joue(HUNTER) JoueurTest chasseur, @Joue(FOX) JoueurTest renard) {
        ExposedEvent expose = partie.attendre(ExposedEvent.class);
        verifier(expose.getRoles().size() == 4, expose.getRoles().size() + " rôles affichés au lieu de 4");
        verifier(expose.getRoles().contains(expose.getPlayerWW()), "Le vrai rôle n'est pas dans la liste");
        long village = partie.surServeur(() -> expose.getRoles().stream().filter(p -> p.getRole().isCamp(Camp.VILLAGER)).count());
        verifier(village >= 2, village + " rôle(s) du Village au lieu de 2 au moins");
    }

    @WereWolfTest(joueurs = 6, evenement = CLE + "reverse_exposed.name")
    @Reglage(cle = CLE + "reverse_exposed.timer_start", valeur = 3)
    @Reglage(cle = CLE + "reverse_exposed.period", valeur = 0)
    public void exposeInverse(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup) {
        String message = loup.attendreMessage(CLE + "reverse_exposed.message");
        long cites = partie.joueurs().stream().filter(joueur -> message.contains(joueur.nom())).count();
        verifier(cites == 5, cites + " joueurs cités au lieu de 5");
    }

    @WereWolfTest(evenement = EventBase.GOD_MIRACLE)
    public void miracle(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest victime) {
        partie.fixerHasard(ThirdDeathEvent.class, GRAINE_FAIBLE);
        loup.frappe(victime);
        partie.attendre(GodMiracleEvent.class);
        victime.attendreResurrection();
    }

    @WereWolfTest(evenement = EventBase.GRI_GRI_IMMUNITY)
    @Reglage(cle = ConfigBase.URN_VOTE, valeur = 1)
    @Reglage(cle = ConfigBase.BUILDINGS, valeur = 1)
    public void grigriDImmunite(PartieTest partie, @Joue(VILLAGER) JoueurTest villageois, @Joue(WEREWOLF) JoueurTest loup) {
        partie.declencher(new GriGriSpawnEvent());
        partie.declencher(new UrnVote1StartEvent()); // les bureaux de vote sont cachés avant le premier vote
        villageois.attendreMessage(CLE + "gri_gri_immunity.appeared");

        // Le villageois prend le Gri-gri : le vote désigne le suivant.
        Location coffre = partie.attendre(GriGriAppearEvent.class).getLocation();
        partie.faire(() -> {
            Inventory contenu = ((Chest) coffre.getBlock().getState()).getInventory();
            ItemStack gri = contenu.getItem(contenu.first(Material.NETHER_STAR));
            Bukkit.getPlayer(villageois.joueurWW().getUUID()).getInventory().addItem(gri.clone());
        });
        Map<IPlayerWW, Integer> voix = new HashMap<>();
        voix.put(villageois.joueurWW(), 3);
        voix.put(loup.joueurWW(), 1);
        UrnVoteResultEvent resultat = new UrnVoteResultEvent(villageois.joueurWW(), 3, 1, voix);
        partie.declencher(resultat);
        verifier(villageois.est(partie.attendre(GriGriProtectEvent.class).getPlayerWW()), "Mauvais joueur protégé");
        verifier(loup.est(resultat.getPlayerWW()), "Le Gri-gri ne protège pas le joueur désigné");
    }

    @WereWolfTest(evenement = CLE + "grumpy_bear.name")
    public void oursMalLeche(PartieTest partie, @Joue(BEAR_TRAINER) JoueurTest montreur, @Joue(WEREWOLF) JoueurTest loup) {
        loup.placerPresDe(montreur, 10);
        partie.jour(3);
        int grognements = partie.attendre(GrowlEvent.class).getPlayerWWS().size();
        verifier(grognements == 0 || grognements == 2, "L'ours grogne " + grognements + " fois pour un loup");
        verifier(partie.attendre(GrumpyBearEvent.class).getModifier() == grognements - 1, "Le changement enregistré est faux");
    }

    @WereWolfTest(evenement = EventBase.INCOMPLETE_LIST)
    public void listeIncomplete(PartieTest partie, @Joue(value = WEREWOLF, nombre = 3) List<JoueurTest> loups) {
        partie.attendre(IncompleteListEvent.class);
        partie.laisserPasser(1);
        verifier(loups.stream().filter(loups.get(0)::voitCommeLoup).count() < 3, "Le loup connaît toute la meute");
    }

    @WereWolfTest(evenement = EventBase.INFECTION)
    @Reglage(cle = CLE + "infection.timer_start", valeur = 3)
    @Reglage(cle = CLE + "infection.period", valeur = 0)
    public void infection(PartieTest partie) {
        partie.joueur(partie.attendre(InfectionRandomEvent.class).getPlayerWW()).devientLoup();
    }

    @WereWolfTest(evenement = EventBase.LOOT_BOX)
    public void coffresAuxTresors(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest victime) {
        partie.fixerHasard(FinalDeathEvent.class, GRAINE_FAIBLE);
        loup.tue(victime);
        verifier(partie.attendre(LootBoxEvent.class).getChestNumbers() >= 2, "Moins de deux coffres");
    }

    @WereWolfTest(evenement = EventBase.LOVE_AT_FIRST_SIGHT)
    @Reglage(cle = TimerBase.LOVER_DURATION, valeur = 10)
    public void coupDeFoudre(PartieTest partie, @Joue(CUPID) JoueurTest cupidon, @Joue(WEREWOLF) JoueurTest loup,
                             @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second) {
        partie.attendre(LoveAtFirstSightEvent.class);
        cupidon.commande("command", premier, second);
        partie.attendre(RevealLoversEvent.class);
        loup.tue(premier);
        partie.laisserPasser(3);
        verifier(second.estEnVie(), "Mort d'un amoureux jamais rencontré");
    }

    @WereWolfTest(evenement = EventBase.SISTER_MISANTHROPE)
    public void soeurMisanthrope(PartieTest partie, @Joue(value = SISTER, nombre = 2) List<JoueurTest> soeurs, @Joue(WEREWOLF) JoueurTest loup) {
        JoueurTest misanthrope = partie.joueur(partie.attendre(MysanthropeSisterEvent.class).getPlayerWW());
        misanthrope.devientLoup();
        verifier(!loup.voitCommeLoup(misanthrope), "Les loups la connaissent");
    }

    @WereWolfTest(evenement = EventBase.NIGHT_ASSEMBLY)
    public void assembleeNocturne(PartieTest partie, @Joue(WEREWOLF) JoueurTest votant, @Joue(WEREWOLF) JoueurTest absent, @Joue(VILLAGER) JoueurTest cible) {
        partie.fixerHasard(NightEvent.class, GRAINE_VRAIE);
        partie.nuit(3);
        partie.laisserPasser(1);
        verifier(!votant.aRecuMessage(CLE + "night_assembly.announce"), "L'assemblée a lieu avant l'épisode 3");
        partie.nuit(5);
        votant.attendreMessage(CLE + "night_assembly.announce");
        votant.commande(CLE + "night_assembly.command", cible);
        partie.declencher(new NightAssemblyEndEvent(new HashSet<>(Collections.singleton(votant.joueurWW()))));
        verifier(votant.honneur() == -1, "Honneur du votant : " + votant.honneur());
        verifier(absent.honneur() == 1, "Honneur du non-votant : " + absent.honneur());
        partie.jour(6);
        cible.recoit(WEAKNESS);
        partie.jour(7);
        cible.perd(WEAKNESS);
    }

    @WereWolfTest(evenement = CLE + "not_all_villagers.name")
    public void pasTousVillageois(PartieTest partie, @Joue(SEER) JoueurTest voyante, @Joue(WEREWOLF) JoueurTest loup) {
        partie.attendre(NotAllVillagersEvent.class);
        partie.fixerHasard(AnnouncementDeathEvent.class, GRAINE_FAIBLE);
        loup.tue(voyante);
        String annonce = partie.attendre(AnnouncementDeathEvent.class).getRole();
        verifier(annonce.equals(VILLAGER), "Rôle annoncé : " + annonce);
    }

    @WereWolfTest(evenement = EventBase.NOT_ALL_WEREWOLFS)
    public void pasTousLoups(PartieTest partie, @Joue(NAUGHTY_LITTLE_WOLF) JoueurTest petitLoup, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        partie.fixerHasard(AnnouncementDeathEvent.class, GRAINE_FAIBLE);
        villageois.tue(petitLoup);
        String annonce = partie.attendre(AnnouncementDeathEvent.class).getRole();
        verifier(annonce.equals(WEREWOLF), "Rôle annoncé : " + annonce);
    }

    @WereWolfTest(evenement = EventBase.PUTREFACTION)
    @Reglage(cle = CLE + "putrefaction.timer_start", valeur = 3)
    @Reglage(cle = CLE + "putrefaction.period", valeur = 0)
    public void putrefaction(@Joue(VILLAGER) JoueurTest villageois) {
        villageois.attendreMessage(CLE + "putrefaction.message");
    }

    @WereWolfTest(evenement = EventBase.RUMORS)
    @Reglage(cle = CLE + "rumors.timer_start", valeur = 3)
    @Reglage(cle = CLE + "rumors.period", valeur = 0)
    public void rumeurs(PartieTest partie, @Joue(VILLAGER) JoueurTest auteur, @Joue(WEREWOLF) JoueurTest loup) {
        partie.attendre(RumorsEvent.class);
        partie.laisserPasser(1);
        auteur.commande(CLE + "rumors.command", "bruitdecouloir");
        verifier(partie.attendre(RumorsWriteEvent.class).getMessage().contains("bruitdecouloir"), "La rumeur n'est pas enregistrée");
        loup.attendreMessage(CLE + "rumors.rumors_announcement");
    }

    @WereWolfTest(evenement = EventBase.SWAP)
    @Reglage(cle = TimerBase.WEREWOLF_LIST, valeur = 8)
    @Reglage(cle = TimerBase.LOVER_DURATION, valeur = 8)
    public void echangeDeRoles(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(SEER) JoueurTest voyante, @Joue(HUNTER) JoueurTest chasseur,
                               @Joue(FOX) JoueurTest renard, @Joue(WITCH) JoueurTest sorciere) {
        SwapEvent echange = partie.attendre(SwapEvent.class);
        voyante.attendreMessage(CLE + "swap.message");
        verifier(partie.surServeur(() -> echange.getPlayerWW1().getRole().getPlayerWW().equals(echange.getPlayerWW1())),
                "Le rôle échangé appartient encore à l'autre joueur");
    }

    @WereWolfTest(evenement = CLE + "tombstones.name")
    public void pierresTombales(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest victime) {
        loup.tue(victime);
        verifierMortCachee(partie);
    }

    @WereWolfTest(evenement = EventBase.TRIPLE)
    @Reglage(cle = TimerBase.LOVER_DURATION, valeur = 10)
    public void trouple(PartieTest partie, @Joue(CUPID) JoueurTest cupidon) {
        partie.fixerHasard(RevealLoversEvent.class, GRAINE_INFIME);
        IPlayerWW troisieme = partie.attendre(TroupleEvent.class).getPlayerWW();
        partie.attendre("un couple à trois", () -> troisieme.getLovers().stream().anyMatch(couple -> couple.getLovers().size() == 3));
    }

    @WereWolfTest(evenement = EventBase.VACCINATION)
    @Reglage(cle = IntValueBase.INFECT_CORRUPTION_TIME, valeur = 1)
    @Reglage(cle = IntValueBase.INFECT_CORRUPTION_DISTANCE, valeur = 1000)
    public void vaccination(PartieTest partie, @Joue(INFECT) JoueurTest infect, @Joue(VILLAGER) JoueurTest victime) {
        partie.attendre(CorruptionCompleteEvent.class);
        infect.frappe(victime);
        infect.commande("command", victime.uuid());
        verifier(victime.estEnVie(), "Le vacciné n'est pas ressuscité");
        verifier(!victime.estLoup(), "Le vacciné a rejoint les loups");
        verifier(infect.voitCommeLoup(victime), "Les loups savent que l'infection a échoué");
    }

    @WereWolfTest(evenement = EventBase.WOLF_FLEAS)
    @Reglage(cle = CLE + "wolf_fleas.timer_start", valeur = 12)
    @Reglage(cle = CLE + "wolf_fleas.period", valeur = 0)
    @Reglage(cle = CLE + "wolf_fleas.duration", valeur = 3)
    public void pucesDeLoups(@Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        villageois.placerPresDe(loup, 5);
        loup.attendreMessage(CLE + "wolf_fleas.werewolf_message");
        villageois.attendreMessage(CLE + "wolf_fleas.target_message");
    }
}
