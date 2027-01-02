package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.GetWereWolfAPI;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.events.game.life_cycle.AnnouncementDeathEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.FirstDeathEvent;
import fr.ph1lou.werewolfapi.events.game.timers.WereWolfListEvent;
import fr.ph1lou.werewolfapi.events.roles.detective.DetectiveGuessEvent;
import fr.ph1lou.werewolfapi.events.roles.detective.InvestigateEvent;
import fr.ph1lou.werewolfapi.events.roles.falsifier_werewolf.NewDisplayRole;
import fr.ph1lou.werewolfapi.events.roles.renegade.RenegadeSwapEvent;
import fr.ph1lou.werewolfapi.events.roles.sister.SisterSeeRoleEvent;
import fr.ph1lou.werewolfapi.events.roles.trouble_maker.TroubleMakerEvent;
import fr.ph1lou.werewolfapi.events.roles.trouble_maker.TroubleMakerScatterEvent;
import fr.ph1lou.werewolfapi.events.werewolf.WereWolfChatEvent;
import fr.ph1lou.werewolfapi.events.werewolf.WereWolfHowlingEvent;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.Reglage;
import fr.ph1lou.werewolftestkit.WereWolfTest;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Commandes de rôle que les autres tests n'utilisent pas.
 */
public class PouvoirsTest {

    @WereWolfTest
    @Reglage(cle = ConfigBase.SHOW_ROLE_TO_DEATH, valeur = 1)
    public void leBarbareCacheUnRole(PartieTest partie, @Joue(BARBARIAN) JoueurTest barbare, @Joue(WEREWOLF) JoueurTest loup,
                                     @Joue(SEER) JoueurTest victime, @Joue(VILLAGER) JoueurTest temoin) {
        barbare.placerPresDe(victime, 5);
        loup.frappe(victime);
        partie.attendre(FirstDeathEvent.class);
        barbare.commande("command", victime.uuid());
        victime.attendreMort();
        verifier(annonceA(partie, temoin).getFormat().equals("werewolf.announcement.death_message"), "Le rôle du mort est annoncé");
        verifier(annonceA(partie, barbare).getFormat().equals("werewolf.announcement.death_message_with_role"), "Le Barbare ne voit pas le rôle qu'il cache");
        verifier(!barbare.aUnPouvoir(), "Il peut cacher un deuxième rôle");
    }

    private static AnnouncementDeathEvent annonceA(PartieTest partie, JoueurTest joueur) {
        return partie.attendre(AnnouncementDeathEvent.class, annonce -> joueur.est(annonce.getTargetPlayer()));
    }

    @WereWolfTest
    public void laSoeurApprendLeRoleDuTueur(PartieTest partie, @Joue(SISTER) JoueurTest victime, @Joue(SISTER) JoueurTest soeur, @Joue(WEREWOLF) JoueurTest loup) {
        loup.tue(victime);
        soeur.commande("command_role", loup.uuid());
        verifier(loup.est(partie.attendre(SisterSeeRoleEvent.class).getTargetWW()), "Mauvais assassin");
        String role = ChatColor.stripColor(partie.surServeur(() -> partie.jeu().translate(WEREWOLF)));
        verifier(soeur.attendreMessage("reveal_killer_role").contains(role), "Le rôle du tueur n'est pas donné");
        soeur.commande("command_name", loup.uuid());
        soeur.attendreMessage("already");
    }

    @WereWolfTest
    public void leTrublionTeleporte(PartieTest partie, @Joue(TROUBLEMAKER) JoueurTest trublion, @Joue(WEREWOLF) JoueurTest loup,
                                    @Joue(VILLAGER) JoueurTest cible, @Joue(VILLAGER) JoueurTest autre) {
        partie.faire(() -> trublion.joueurWW().getRole().setSolitary(false)); // tiré au sort en jeu
        trublion.commande("command_tp", cible);
        trublion.attendreMessage("not_solo");
        verifier(partie.recus(TroubleMakerEvent.class).isEmpty(), "Il téléporte un joueur en jouant pour le Village");

        partie.faire(() -> trublion.joueurWW().getRole().setSolitary(true));
        trublion.commande("command_tp", cible);
        verifier(cible.est(partie.attendre(TroubleMakerEvent.class).getTargetWW()), "Mauvais joueur téléporté");
        cible.attendreMessage("werewolf.roles.troublemaker.get_switch");
        trublion.commande("command_tp", autre);
        trublion.attendreMessage("werewolf.check.power");
        verifier(partie.recus(TroubleMakerEvent.class).size() == 1, "Il téléporte deux joueurs");

        trublion.commande("command_tpall");
        trublion.attendreMessage("tpall_perform");
        partie.attendre(TroubleMakerScatterEvent.class);
        loup.tue(trublion);
        partie.laisserPasser(1);
        verifier(!loup.aRecuMessage("werewolf.roles.troublemaker.troublemaker_death"), "Sa mort disperse les joueurs une seconde fois");
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.DAY_DURATION, valeur = 60)
    public void leFeutreChoisitSonApparence(PartieTest partie, @Joue(FALSIFIER_WEREWOLF) JoueurTest feutre, @Joue(SEER) JoueurTest voyante,
                                            @Joue(HUNTER) JoueurTest chasseur) {
        partie.nuit(3);
        feutre.attendreMessage("choose");
        // Deux rôles sont proposés parmi trois : au moins un n'est pas Simple Villageois.
        String choix = partie.surServeur(() -> {
            IRole role = feutre.joueurWW().getRole();
            for (String cle : new String[]{SEER, HUNTER}) {
                if ((boolean) role.getClass().getMethod("isProposed", String.class).invoke(role, cle)) {
                    return cle;
                }
            }
            throw new AssertionError("Ni la Voyante ni le Chasseur ne sont proposés");
        });
        feutre.commande("command", choix);
        verifier(feutre.role(IRole::getDisplayRole).equals(choix), "Il n'apparaît pas comme le rôle choisi");
        partie.jour(4);
        verifier(partie.recus(NewDisplayRole.class).size() == 1, "Un second rôle est tiré au sort malgré son choix");
        verifier(feutre.role(IRole::getDisplayRole).equals(choix), "Son apparence change au matin");
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.DAY_DURATION, valeur = 5)
    public void lInterpreteJoueUnRole(PartieTest partie, @Joue(INTERPRETER) JoueurTest interprete) {
        // Ses quatre rôles sont tirés au sort : on les remplace par la Voyante.
        partie.surServeur(() -> {
            IRole role = interprete.joueurWW().getRole();
            Field champ = role.getClass().getDeclaredField("roles");
            champ.setAccessible(true);
            @SuppressWarnings("unchecked") List<Object> roles = (List<Object>) champ.get(role);
            roles.clear();
            Bukkit.getServicesManager().load(GetWereWolfAPI.class).getRegisterManager().getRolesRegister().stream()
                    .filter(wrapper -> wrapper.getMetaDatas().key().equals(SEER))
                    .forEach(roles::add);
            return null;
        });
        partie.nuit(2);
        // Dans le même tick : la proposition ne dure que jusqu'au matin.
        partie.attendre("la proposition d'un rôle", () -> {
            if (!interprete.aUnPouvoir()) {
                return false;
            }
            interprete.commande("command", SEER);
            return true;
        });
        interprete.attendreRole(SEER);
        interprete.attendreRole(INTERPRETER); // au bout d'un épisode
        verifier(!partie.surServeur(() -> {
            IRole role = interprete.joueurWW().getRole();
            return (boolean) role.getClass().getMethod("isRoleValid", String.class).invoke(role, SEER);
        }), "Il peut reprendre le même rôle sans attendre deux épisodes");
    }

    @WereWolfTest(joueurs = 7)
    @Reglage(cle = IntValueBase.VOTE_DISTANCE, valeur = 1000) // distance à laquelle deux joueurs se sont croisés
    public void leDetectiveDevineLeCode(PartieTest partie, @Joue(DETECTIVE) JoueurTest detective, @Joue(WEREWOLF) JoueurTest loup,
                                        @Joue(value = VILLAGER, nombre = 5) List<JoueurTest> village) {
        partie.attendre("les rencontres", () -> detective.joueurWW().getPlayersMet().size() == 6);
        partie.jour(5);
        detective.commande("command", village.get(0), village.get(1));
        verifier(partie.attendre(InvestigateEvent.class).isSameCamp(), "Deux villageois sont donnés dans des camps différents");
        boolean bleu = detective.attendreMessage("code").contains("Bleu"); // la couleur des joueurs du même camp
        detective.commande("command_guess", bleu ? "bleu" : "jaune");
        detective.attendreMessage("guess_unavailable"); // pas avant le jour 9

        partie.jour(9);
        detective.commande("command", loup, village.get(2));
        detective.commande("command_guess", bleu ? "bleu" : "jaune");
        detective.attendreMessage("guess_correct");
        partie.jour(11);
        verifier(detective.aUnPouvoir(), "Il perd son pouvoir en ayant trouvé");

        detective.commande("command", village.get(3), village.get(4));
        detective.commande("command_guess", bleu ? "jaune" : "bleu");
        detective.attendreMessage("guess_wrong");
        List<DetectiveGuessEvent> essais = partie.recus(DetectiveGuessEvent.class);
        verifier(essais.size() == 2 && essais.get(0).isCorrect() && !essais.get(1).isCorrect(), "Les deux essais ne sont pas enregistrés");
        partie.jour(13);
        verifier(!detective.aUnPouvoir(), "Il enquête encore après s'être trompé");
    }

    @WereWolfTest
    @Reglage(cle = TimerBase.RENEGADE_DISCOVERY, valeur = 1)
    public void leRenegatEchangeSaCouleur(PartieTest partie, @Joue(RENEGADE) JoueurTest renegat, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest voisin) {
        partie.jour(3);
        renegat.commande("command", voisin);
        renegat.attendreMessage("not_discovered");
        voisin.placerPresDe(renegat, 5);
        renegat.attendreMessage("discover");
        // Les couleurs sont tirées au sort et ne sont pas dans l'API : on en donne deux différentes.
        Object[] avant = partie.surServeur(() -> {
            Map<UUID, Object> couleurs = couleurs(renegat);
            Object[] possibles = couleurs.get(voisin.joueurWW().getUUID()).getClass().getEnumConstants();
            couleurs.put(voisin.joueurWW().getUUID(), possibles[0]);
            couleurs.put(renegat.joueurWW().getUUID(), possibles[1]);
            Field sienne = renegat.joueurWW().getRole().getClass().getDeclaredField("renegadeColor");
            sienne.setAccessible(true);
            sienne.set(renegat.joueurWW().getRole(), possibles[1]);
            return possibles;
        });
        renegat.commande("command", voisin);
        verifier(voisin.est(partie.attendre(RenegadeSwapEvent.class).getTargetWW()), "Échange avec un autre joueur");
        verifier(partie.surServeur(() -> couleurs(renegat).get(voisin.joueurWW().getUUID()) == avant[1]
                && couleurs(renegat).get(renegat.joueurWW().getUUID()) == avant[0]), "Les couleurs ne sont pas échangées");
        verifier(!renegat.aUnPouvoir(), "Il échange deux fois dans l'épisode");
    }

    @SuppressWarnings("unchecked")
    private static Map<UUID, Object> couleurs(JoueurTest renegat) throws ReflectiveOperationException {
        IRole role = renegat.joueurWW().getRole();
        Field champ = role.getClass().getDeclaredField("playerColors");
        champ.setAccessible(true);
        return (Map<UUID, Object>) champ.get(role);
    }

    @WereWolfTest
    @Reglage(cle = ConfigBase.WEREWOLF_CHAT, valeur = 1)
    @Reglage(cle = ConfigBase.WEREWOLF_HOWLING, valeur = 1)
    @Reglage(cle = TimerBase.WEREWOLF_CHAT_DURATION, valeur = 10)
    public void chatEtHurlementDesLoups(PartieTest partie, @Joue(value = WEREWOLF, nombre = 2) List<JoueurTest> loups,
                                        @Joue(LITTLE_GIRL) JoueurTest petiteFille, @Joue(VILLAGER) JoueurTest villageois) {
        String chat = "werewolf.commands.player.ww_chat.";
        partie.attendre(WereWolfListEvent.class);
        partie.laisserPasser(1);
        partie.nuit(3);
        loups.get(0).commande(chat + "command", "rendezvous", "au", "centre");
        loups.get(0).commande(chat + "command", "encore");
        List<WereWolfChatEvent> messages = partie.recus(WereWolfChatEvent.class);
        verifier(messages.stream().allMatch(message -> message.getMessage().contains("rendezvous")), "Il écrit deux messages dans la nuit");
        verifier(lit(messages, loups.get(1)), "L'autre loup ne lit pas le message");
        verifier(lit(messages, petiteFille), "La Petite Fille ne lit pas le message");
        verifier(!lit(messages, villageois), "Un villageois lit le message");
        villageois.commande(chat + "command", "bonjour");
        villageois.attendreMessage(chat + "not_access");

        partie.attendre("la fermeture du chat", () -> !partie.jeu().getWerewolfChatHandler().isWereWolfChatEnable());
        loups.get(1).commande(chat + "command", "trop", "tard");
        loups.get(1).attendreMessage(chat + "timer");

        String hurlement = "werewolf.configurations.werewolf_howling.";
        loups.get(0).commande(hurlement + "command");
        loups.get(0).commande(hurlement + "command");
        loups.get(0).attendreMessage(hurlement + "not_allowed");
        loups.get(1).attendreMessage(hurlement + "warn");
        List<WereWolfHowlingEvent> hurlements = partie.recus(WereWolfHowlingEvent.class);
        verifier(Stream.of(loups.get(1), petiteFille, villageois).allMatch(joueur ->
                hurlements.stream().filter(hurle -> joueur.est(hurle.getTargetWW())).count() == 1), "Un loup hurle deux fois");
    }

    private static boolean lit(List<WereWolfChatEvent> messages, JoueurTest joueur) {
        return messages.stream().anyMatch(message -> joueur.est(message.getTargetWW()) && !message.isCancelled());
    }
}
