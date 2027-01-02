package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.events.game.timers.WereWolfListEvent;
import fr.ph1lou.werewolfapi.events.roles.twin.TwinRoleEvent;
import fr.ph1lou.werewolfapi.events.roles.twin.TwinCampEvent;
import fr.ph1lou.werewolfapi.events.roles.twin.AutoTwinEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.Location;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.Bukkit;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Camp;
import fr.ph1lou.werewolfapi.events.game.actionablestory.ActionableStoryEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.AnnouncementDeathEvent;
import fr.ph1lou.werewolfapi.events.game.vote.MultiVoteResultEvent;
import fr.ph1lou.werewolfapi.events.roles.analyst.AnalystEvent;
import fr.ph1lou.werewolfapi.events.roles.analyst.AnalystExtraDetailsEvent;
import fr.ph1lou.werewolfapi.events.roles.astronomer.TrackEvent;
import fr.ph1lou.werewolfapi.events.roles.bear_trainer.GrowlEvent;
import fr.ph1lou.werewolfapi.events.roles.bohemian.BohemianSacrificeEvent;
import fr.ph1lou.werewolfapi.events.roles.croupier.CroupierEvent;
import fr.ph1lou.werewolfapi.events.roles.detective.InvestigateEvent;
import fr.ph1lou.werewolfapi.events.roles.druid.DruidUsePowerEvent;
import fr.ph1lou.werewolfapi.events.roles.fox.SniffEvent;
import fr.ph1lou.werewolfapi.events.roles.fruitmerchant.FruitMerchantRecoverInformationEvent;
import fr.ph1lou.werewolfapi.events.roles.gravedigger.TriggerGravediggerClueEvent;
import fr.ph1lou.werewolfapi.events.roles.innkeeper.ClientDeathEvent;
import fr.ph1lou.werewolfapi.events.roles.innkeeper.InnkeeperHostEvent;
import fr.ph1lou.werewolfapi.events.roles.librarian.LibrarianDeathEvent;
import fr.ph1lou.werewolfapi.events.roles.librarian.LibrarianGiveBackEvent;
import fr.ph1lou.werewolfapi.events.roles.mire.MireNearbyPlayerUnderThreeHeartEvent;
import fr.ph1lou.werewolfapi.events.roles.mire.MireUnderThreeHeartsEvent;
import fr.ph1lou.werewolfapi.events.roles.oracle.OracleEvent;
import fr.ph1lou.werewolfapi.events.roles.priestess.PriestessEvent;
import fr.ph1lou.werewolfapi.events.roles.scape_goat.ScapeGoatEvent;
import fr.ph1lou.werewolfapi.events.roles.shaman.ShamanEvent;
import fr.ph1lou.werewolfapi.events.roles.sister.SisterRevealEvent;
import fr.ph1lou.werewolfapi.events.roles.sister.SisterSeeNameEvent;
import fr.ph1lou.werewolfapi.events.roles.spy.SpyResultEvent;
import fr.ph1lou.werewolfapi.events.roles.storyteller.StoryTellerEvent;
import fr.ph1lou.werewolfapi.events.roles.vaudouiste.VoodooCreateDollEvent;
import fr.ph1lou.werewolfapi.events.roles.wise_elder.WiseElderRevealAuraAmountEvent;
import fr.ph1lou.werewolfapi.player.impl.AuraModifier;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.Reglage;
import fr.ph1lou.werewolftestkit.WereWolfTest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Rôles du Village qui obtiennent des informations.
 */
public class VillageInformationTest {

    @WereWolfTest
    @Reglage(cle = TimerBase.ANALYSE_DURATION, valeur = 0)
    public void analyste(PartieTest partie, @Joue(ANALYST) JoueurTest analyste, @Joue(VILLAGER) JoueurTest cible) {
        partie.faire(() -> cible.joueurWW().addPotionModifier(PotionModifier.add(SPEED, "test")));
        partie.laisserPasser(3);
        analyste.commande("command_analyse", cible);
        verifier(partie.recus(AnalystExtraDetailsEvent.class).isEmpty(), "L'Analyste a analysé un joueur qu'il n'avait pas observé");
        analyste.commande("command_see", cible);
        partie.attendre(AnalystEvent.class);
        // L'analyse donne les effets du moment de l'observation, pas ceux d'après.
        partie.faire(() -> cible.joueurWW().addPotionModifier(PotionModifier.remove(SPEED, "test", 0)));
        partie.faire(() -> cible.joueurWW().addPotionModifier(PotionModifier.add(WEAKNESS, "test")));
        analyste.commande("command_analyse", cible);
        verifier(partie.attendre(AnalystExtraDetailsEvent.class).getPotions().equals(Collections.singleton(SPEED)),
                "Effets donnés : " + partie.attendre(AnalystExtraDetailsEvent.class).getPotions());
        verifier(!analyste.aUnPouvoir(), "L'analyse complète peut resservir");
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.ANALYSE_DURATION, valeur = 0)
    public void analysteVoitLAbsorption(PartieTest partie, @Joue(ANALYST) JoueurTest analyste, @Joue(VILLAGER) JoueurTest cible) {
        partie.faire(() -> Bukkit.getPlayer(cible.nom()).addPotionEffect(new PotionEffect(ABSORPTION.getPotionEffectType(), 2400, 0)));
        analyste.commande("command_see", cible);
        verifier(partie.attendre(AnalystEvent.class).hasEffect(), "L'Absorption d'une pomme d'or n'est pas vue");
    }

    @WereWolfTest
    public void astronome(PartieTest partie, @Joue(ASTRONOMER) JoueurTest astronome, @Joue(WEREWOLF) JoueurTest loup) {
        partie.jour(3);
        astronome.commande("command");
        verifier(partie.recus(TrackEvent.class).isEmpty(), "L'Astronome a observé en plein jour");
        partie.nuit(3);
        astronome.commande("command");
        verifier(loup.est(partie.attendre(TrackEvent.class).getTargetWW()), "Il suit un villageois");
    }

    @WereWolfTest
    public void aubergiste(PartieTest partie, @Joue(INNKEEPER) JoueurTest aubergiste, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest client) {
        partie.jour(3);
        aubergiste.cliquerSur(client);
        verifier(client.est(partie.attendre(InnkeeperHostEvent.class).getTargetWW()), "Le client n'est pas hébergé");
        loup.tue(client);
        verifier(client.est(partie.attendre(ClientDeathEvent.class).getClient()), "L'Aubergiste n'apprend pas la mort de son client");
    }

    @WereWolfTest
    public void bibliothecaire(PartieTest partie, @Joue(LIBRARIAN) JoueurTest bibliothecaire, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest auteur) {
        bibliothecaire.commande("command", auteur);
        auteur.commande("werewolf.roles.librarian.request_command", "secret");
        verifier(partie.attendre(LibrarianGiveBackEvent.class).getInfo().contains("secret"), "Le message n'est pas arrivé");
        loup.tue(bibliothecaire);
        partie.attendre(LibrarianDeathEvent.class);
    }

    @WereWolfTest
    public void bohemienne(PartieTest partie, @Joue(BOHEMIAN) JoueurTest bohemienne, @Joue(VILLAGER) JoueurTest cible) {
        verifier(bohemienne.honneur() == 1, "Honneur de départ : " + bohemienne.honneur());
        bohemienne.commande("command", cible, 2);
        verifier(partie.recus(BohemianSacrificeEvent.class).isEmpty(), "Elle a sacrifié plus d'Honneur qu'elle n'en a");
        bohemienne.commande("command", cible, 1);
        verifier(partie.attendre(BohemianSacrificeEvent.class).getAmount() == 1, "Mauvais montant");
        verifier(bohemienne.honneur() == 0, "L'Honneur n'a pas été sacrifié");
    }

    @WereWolfTest
    public void boucEmissaire(PartieTest partie, @Joue(SCAPE_GOAT) JoueurTest bouc, @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second) {
        verifier(!bouc.aUnPouvoir(), "Il agit sans égalité");
        partie.declencher(new MultiVoteResultEvent(new ArrayList<>(Arrays.asList(premier.joueurWW(), second.joueurWW()))));
        verifier(bouc.aUnPouvoir(), "Il ne peut pas départager l'égalité");
        bouc.commande("command_name", second.uuid());
        verifier(second.est(partie.attendre(ScapeGoatEvent.class).getTargetWW()), "Mauvais joueur désigné");
    }

    @WereWolfTest
    public void chaman(PartieTest partie, @Joue(SHAMAN) JoueurTest chaman, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest victime) {
        loup.tue(victime);
        chaman.commande("command", victime.uuid());
        partie.attendre(ShamanEvent.class);
        chaman.attendreVieMax(18);
    }

    @WereWolfTest
    public void leChamanNInterrogePasUneMortCachee(PartieTest partie, @Joue(SHAMAN) JoueurTest chaman, @Joue(WEREWOLF) JoueurTest loup,
                                                   @Joue(VILLAGER) JoueurTest victime) {
        victime.changerHonneur(-3);
        loup.tue(victime);
        chaman.attendreMessage("hidden_death");
        verifier(!chaman.aRecuMessage("choice_message"), "Il peut interroger un mort dont la mort est cachée");
    }

    @WereWolfTest
    @Reglage(cle = ConfigBase.HIDE_COMPOSITION, valeur = 1)
    public void citoyen(PartieTest partie, @Joue(CITIZEN) JoueurTest citoyen) {
        partie.jour(3);
        citoyen.attendreMessage("hide_composition");
    }

    @WereWolfTest
    public void conteuse(PartieTest partie, @Joue(STORY_TELLER) JoueurTest conteuse, @Joue(VILLAGER) JoueurTest acteur) {
        partie.declencher(new ActionableStoryEvent(acteur.joueurWW(), "test"));
        partie.jour(3);
        verifier(partie.recus(StoryTellerEvent.class).isEmpty(), "La Conteuse agit avant le jour 5");
        partie.declencher(new ActionableStoryEvent(acteur.joueurWW(), "test"));
        partie.jour(5);
        verifier(conteuse.attendreMessage("players").contains(acteur.nom()), "L'acteur n'est pas dans son récit");
    }

    @WereWolfTest(joueurs = 6)
    public void croupier(PartieTest partie, @Joue(CROUPIER) JoueurTest croupier, @Joue(WEREWOLF) JoueurTest loup, @Joue(ASSASSIN) JoueurTest assassin,
                         @Joue(VILLAGER) JoueurTest cible) {
        partie.jour(3);
        croupier.commande("command", cible);
        partie.attendre(CroupierEvent.class);
        verifier(!croupier.aUnPouvoir(), "Il peut redonner une carte le même jour");
    }

    @WereWolfTest
    public void detective(PartieTest partie, @Joue(DETECTIVE) JoueurTest detective, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        loup.placerPresDe(detective, 3);
        villageois.placerPresDe(detective, 5);
        partie.laisserPasser(3);
        partie.jour(3);
        verifier(!detective.aUnPouvoir(), "Il enquête avant le jour 5");
        partie.jour(5);
        detective.commande("command", loup, villageois);
        verifier(!partie.attendre(InvestigateEvent.class).isSameCamp(), "Un loup et un villageois sont donnés dans le même camp");
    }

    @WereWolfTest
    public void druide(PartieTest partie, @Joue(DRUID) JoueurTest druide, @Joue(WEREWOLF) JoueurTest loup) {
        loup.placerPresDe(druide, 10);
        druide.sAccroupir(true);
        partie.jour(3);
        druide.mangerPommeDor();
        partie.nuit(3);
        druide.mangerPommeDor();
        verifier(partie.recus(DruidUsePowerEvent.class).isEmpty(), "Le Druide a senti les auras avant l'épisode 3");
        partie.jour(5);
        druide.mangerPommeDor();
        verifier(partie.attendre(DruidUsePowerEvent.class).getDarkAura() == 1, "Il ne sent pas une seule aura obscure");
        partie.nuit(5);
        druide.mangerPommeDor();
        verifier(partie.recus(DruidUsePowerEvent.class).size() == 1, "Il sent les auras deux fois dans l'épisode");
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.SPY_DURATION, valeur = 4)
    public void espion(PartieTest partie, @Joue(SPY) JoueurTest espion, @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second,
                       @Joue(VILLAGER) JoueurTest autre) {
        partie.jour(3);
        verifier(!espion.aUnPouvoir(), "Il espionne avant l'épisode 3");
        partie.jour(5);
        espion.commande("command", premier, second);
        verifier(!espion.aUnPouvoir(), "Il espionne déjà d'autres joueurs");
        partie.declencher(new ActionableStoryEvent(second.joueurWW(), "test"));
        verifier(partie.attendre(SpyResultEvent.class, resultat -> premier.est(resultat.getTargetWW())).getActionsNumber() == 0, "Action du premier joueur");
        verifier(partie.attendre(SpyResultEvent.class, resultat -> second.est(resultat.getTargetWW())).getActionsNumber() == 1, "Action du second joueur manquée");
        espion.attendreMessage("result_action");

        espion.commande("command", autre);
        partie.attendre(SpyResultEvent.class, resultat -> autre.est(resultat.getTargetWW()));
        espion.attendreMessage("result_no_action");
    }

    @WereWolfTest
    public void fossoyeur(PartieTest partie, @Joue(GRAVEDIGGER) JoueurTest fossoyeur, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest victime) {
        loup.placerPresDe(victime, 3);
        partie.laisserPasser(3);
        fossoyeur.placerPresDe(victime, 1);
        loup.tue(victime);
        TriggerGravediggerClueEvent indice = partie.attendre(TriggerGravediggerClueEvent.class);
        verifier(indice.getRoleKey().equals(VILLAGER), "Rôle du cadavre frais : " + indice.getRoleKey());
        verifier(indice.getNumNearbyPlayers() >= 1, "Le loup croisé n'est pas compté");
    }

    @WereWolfTest
    public void inquisiteur(PartieTest partie, @Joue(INQUISITOR) JoueurTest inquisiteur, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest innocent) {
        partie.jour(3);
        inquisiteur.commande("command", loup);
        verifier(!loup.aSesPouvoirs(), "Le loup garde ses pouvoirs");
        verifier(inquisiteur.aSesPouvoirs(), "L'Inquisiteur a été puni à tort");
        partie.jour(4);
        inquisiteur.commande("command", innocent);
        verifier(!inquisiteur.aSesPouvoirs(), "Accuser un innocent n'a pas de conséquence");
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.FRUIT_MERCHANT_COOL_DOWN, valeur = 4)
    public void marchandeDeFruits(PartieTest partie, @Joue(FRUIT_MERCHANT) JoueurTest marchande, @Joue(VILLAGER) JoueurTest client) {
        client.placerPresDe(marchande, 5);
        marchande.commande("command");
        verifier(!marchande.aUnPouvoir(), "Le pouvoir n'est pas consommé");
        verifier(partie.attendre(FruitMerchantRecoverInformationEvent.class).getPlayerWWS().contains(client.joueurWW()), "Le client n'est pas suivi");
        partie.attendre("le retour du pouvoir", marchande::aUnPouvoir);
    }

    @WereWolfTest
    public void mire(PartieTest partie, @Joue(MIRE) JoueurTest mire, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest blesse) {
        blesse.placerPresDe(mire, 10);
        blesse.fixerVie(6);
        loup.blesser(blesse, 4); // assez fort pour passer sous 3 cœurs même s'il s'est un peu régénéré
        verifier(blesse.est(partie.attendre(MireNearbyPlayerUnderThreeHeartEvent.class).getTargetWW()), "Mauvais blessé");
        mire.fixerVie(6);
        loup.blesser(mire, 4);
        partie.attendre(MireUnderThreeHeartsEvent.class);
    }

    @WereWolfTest
    public void montreurDOurs(PartieTest partie, @Joue(BEAR_TRAINER) JoueurTest montreur, @Joue(WEREWOLF) JoueurTest loup) {
        loup.placerPresDe(montreur, 20);
        partie.jour(3);
        verifier(partie.attendre(GrowlEvent.class).getPlayerWWS().equals(Collections.singleton(loup.joueurWW())), "L'ours ne sent pas le loup");
        montreur.attendreMessage("growling_message");
    }

    @WereWolfTest(joueurs = 7)
    public void occultiste(PartieTest partie, @Joue(OCCULTIST) JoueurTest occultiste, @Joue(WEREWOLF) JoueurTest loup,
                           @Joue(VILLAGER) JoueurTest premier, @Joue(VILLAGER) JoueurTest second, @Joue(VILLAGER) JoueurTest troisieme) {
        // Tué par une aura obscure : l'Occultiste voit le rôle. Sinon il est caché.
        loup.tue(premier);
        verifier(roleVu(partie, occultiste, premier).equals(VILLAGER), "Il ne voit pas le rôle malgré l'aura obscure");
        second.tue(troisieme);
        verifier(!roleVu(partie, occultiste, troisieme).equals(VILLAGER), "Il voit un rôle sans aura obscure");
    }

    private static String roleVu(PartieTest partie, JoueurTest joueur, JoueurTest mort) {
        return partie.attendre(AnnouncementDeathEvent.class,
                annonce -> joueur.est(annonce.getTargetPlayer()) && mort.est(annonce.getPlayerWW())).getRole();
    }

    @WereWolfTest
    public void oracle(PartieTest partie, @Joue(ORACLE) JoueurTest oracle, @Joue(WEREWOLF) JoueurTest loup) {
        partie.jour(5);
        verifier(!oracle.aUnPouvoir(), "L'Oracle agit avant le jour 6");
        partie.jour(6);
        oracle.commande("command", loup);
        verifier(partie.attendre(OracleEvent.class).getAura() == Aura.DARK, "L'aura du loup n'est pas obscure");
    }

    @WereWolfTest
    public void pretresse(PartieTest partie, @Joue(PRIESTESS) JoueurTest pretresse, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        partie.jour(3);
        pretresse.commande("command", loup);
        verifier(partie.recus(PriestessEvent.class).isEmpty(), "Elle a sondé un joueur trop loin");
        loup.placerPresDe(pretresse, 5);
        pretresse.commande("command", loup);
        verifier(partie.attendre(PriestessEvent.class).getCamp().equals(Camp.WEREWOLF.getKey()), "Elle ne voit pas le camp du loup");
        pretresse.attendreVieMax(16);
        villageois.tue(loup);
        pretresse.attendreVieMax(18);
    }

    @WereWolfTest
    public void pretresseEtUnVillageois(PartieTest partie, @Joue(PRIESTESS) JoueurTest pretresse, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        partie.jour(3);
        villageois.placerPresDe(pretresse, 5);
        pretresse.commande("command", villageois);
        pretresse.attendreVieMax(16);
        loup.tue(villageois);
        pretresse.attendreVieMax(18);
    }

    @WereWolfTest
    public void prophetesse(PartieTest partie, @Joue(PROPHETESS) JoueurTest prophetesse, @Joue(VILLAGER) JoueurTest change) {
        partie.jour(3);
        partie.faire(() -> change.joueurWW().getRole().addAuraModifier(new AuraModifier("test", Aura.DARK, 50, false)));
        partie.jour(5);
        String liste = prophetesse.attendreMessage("list");
        verifier(liste.contains(change.nom()), "Liste reçue : " + liste);
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.FOX_SMELL_DURATION, valeur = 2)
    public void renard(PartieTest partie, @Joue(FOX) JoueurTest renard, @Joue(WEREWOLF) JoueurTest loup) {
        loup.placerPresDe(renard, 5);
        partie.nuit(3);
        renard.recoit(SPEED);
        renard.commande("command", loup);
        verifier(partie.attendre(SniffEvent.class).isWereWolf(), "Le Renard ne reconnaît pas le loup");
        partie.jour(4);
        renard.perd(SPEED);
    }

    @WereWolfTest
    public void soeur(PartieTest partie, @Joue(SISTER) JoueurTest victime, @Joue(SISTER) JoueurTest soeur, @Joue(WEREWOLF) JoueurTest loup) {
        victime.placerPresDe(soeur, 5);
        victime.recoit(RESISTANCE);
        loup.tue(victime);
        soeur.commande("command_name", loup.uuid());
        verifier(loup.est(partie.attendre(SisterSeeNameEvent.class).getTargetWW()), "Mauvais assassin");
    }

    @WereWolfTest
    @Reglage(cle = "werewolf.roles.sister.timers.sister_list", valeur = 8)
    public void lesSoeursSeDecouvrentApresLaListeDesLoups(PartieTest partie, @Joue(SISTER) JoueurTest premiere, @Joue(SISTER) JoueurTest seconde,
                                                          @Joue(WEREWOLF) JoueurTest loup) {
        verifier(premiere.attendreMessage("sisters_list").contains(seconde.nom()), "Elle n'apprend pas qui est sa Soeur");
        verifier(!partie.recus(WereWolfListEvent.class).isEmpty(), "Les Soeurs se découvrent avant la liste des Loups");
        verifier(partie.attendre(SisterRevealEvent.class, e -> e.getPlayerWW().equals(premiere.joueurWW())).getSisters()
                .equals(Collections.singleton(seconde.joueurWW())), "La découverte n'est pas enregistrée avec l'autre Soeur");
    }

    @WereWolfTest
    public void temoin(PartieTest partie, @Joue(WITNESS) JoueurTest temoin, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest villageois) {
        partie.attendre("la révélation du coupable", () -> temoin.aPourCible(loup));
        villageois.tue(loup);
        temoin.attendreVieMax(16);
    }

    @WereWolfTest
    public void trappeur(PartieTest partie, @Joue(TRAPPER) JoueurTest trappeur, @Joue(VILLAGER) JoueurTest cible) {
        verifier(!trappeur.aUnPouvoir(), "Il traque avant le lever du jour");
        partie.jour(3);
        trappeur.commande("command", cible);
        verifier(trappeur.aPourCible(cible), "La cible n'est pas traquée");
        verifier(!trappeur.aUnPouvoir(), "Il peut traquer deux joueurs le même jour");
    }

    @WereWolfTest
    @Reglage(cle = IntValueBase.VAUDOUISTE_PROXIMITY_REQUIRED, valeur = 3)
    public void vaudouiste(PartieTest partie, @Joue(VAUDOUISTE) JoueurTest vaudouiste, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest cible) {
        vaudouiste.commande("vaudou_command", cible);
        verifier(partie.recus(VoodooCreateDollEvent.class).isEmpty(), "Poupée créée sans proximité");
        cible.placerPresDe(vaudouiste, 5);
        partie.laisserPasser(5);
        vaudouiste.commande("vaudou_command", cible);
        partie.attendre(VoodooCreateDollEvent.class);
        loup.tue(cible);
        vaudouiste.commande("sacrifice_command");
        vaudouiste.attendreVieMax(18);
    }

    @WereWolfTest
    public void vieuxSage(PartieTest partie, @Joue(WISE_ELDER) JoueurTest sage, @Joue(WEREWOLF) JoueurTest loup) {
        loup.placerPresDe(sage, 5);
        partie.jour(5);
        verifier(partie.recus(WiseElderRevealAuraAmountEvent.class).isEmpty(), "Le Vieux Sage agit avant le jour 6");
        partie.jour(6);
        partie.laisserPasser(3);
        partie.jour(8);
        verifier(partie.attendre(WiseElderRevealAuraAmountEvent.class, bilan -> bilan.getDark() > 0).getDark() <= 6, "Trop d'auras obscures comptées");
    }

    @WereWolfTest(joueurs = 6)
    public void jumeauxInformations(PartieTest partie, @Joue(TWIN) JoueurTest premier, @Joue(TWIN) JoueurTest second, @Joue(WEREWOLF) JoueurTest loup,
                                    @Joue(WEREWOLF) JoueurTest autreLoup) {
        partie.declencher(new AutoTwinEvent());
        // Les Jumeaux sont éloignés sans tenir compte du relief : personne ne doit en mourir.
        partie.modifier(EntityDamageEvent.class, degats -> degats.setCancelled(true));
        partie.faire(() -> {
            Location loin = premier.joueurWW().getLocation();
            loin.setX(loin.getX() + (loin.getX() < 0 ? 300 : -300));
            second.joueurWW().teleport(loin);
        });
        partie.laisserPasser(3);
        loup.placerPresDe(premier, 0);
        autreLoup.placerPresDe(second, 0);
        partie.jour(5);
        verifier(partie.recus(TwinRoleEvent.class).isEmpty() && partie.recus(TwinCampEvent.class).isEmpty(), "Ils ont une information avant le milieu de l'épisode 3");

        partie.jour(6);
        TwinRoleEvent role = partie.attendre(TwinRoleEvent.class);
        TwinCampEvent camp = partie.attendre(TwinCampEvent.class);
        verifier(!role.getPlayerWW().equals(camp.getPlayerWW()), "Un Jumeau a reçu les deux informations");
        verifier(partie.joueur(role.getTargetWW()).estLoup(), "Mauvais joueur proche");
        verifier(camp.getExcludedCamp() == Camp.NEUTRAL, "Un loup n'appartiendrait pas au camp " + camp.getExcludedCamp());

        partie.jour(7);
        partie.jour(8);
        verifier(partie.recus(TwinRoleEvent.class).size() == 2, "Une information par épisode attendue");
        verifier(!partie.recus(TwinRoleEvent.class).get(1).getPlayerWW().equals(role.getPlayerWW()), "Les informations ne s'échangent pas");
    }
}
