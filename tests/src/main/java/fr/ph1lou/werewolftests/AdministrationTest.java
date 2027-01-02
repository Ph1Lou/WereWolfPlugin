package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.game.IModerationManager;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.WereWolfTest;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Commandes de l'organisateur pendant la partie. Lancer et arrêter la partie sont déjà vérifiés par chaque test.
 */
public class AdministrationTest {

    private static final String CLE = "werewolf.commands.admin.";

    @WereWolfTest
    public void ressusciterEtModerer(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(SEER) JoueurTest mort, @Joue(VILLAGER) JoueurTest hote) {
        commande(partie, hote, "kill", loup);
        hote.attendreMessage(CLE + "kill.on_line");
        commande(partie, hote, "revive", loup);
        hote.attendreMessage(CLE + "revive.not_death");
        commande(partie, hote, "role", loup);
        hote.attendreMessage(CLE + "role.in_game");
        commande(partie, hote, "moderator", loup);
        hote.attendreMessage(CLE + "moderator.player_living");
        verifier(loup.estEnVie() && !moderateur(partie, loup), "Un joueur en vie et connecté est retiré de la partie");

        loup.tue(mort);
        verifier(joueursAffiches(partie) == 4, "Joueurs affichés après la mort : " + joueursAffiches(partie));
        commande(partie, mort, "role", loup);
        mort.attendreMessage(CLE + "role.honor");
        commande(partie, hote, "moderator", mort);
        verifier(moderateur(partie, mort), "Un mort ne peut pas devenir modérateur");

        commande(partie, hote, "revive", mort);
        mort.attendreResurrection();
        verifier(mort.aLeRole(SEER), "Il revient avec un autre rôle");
        verifier(joueursAffiches(partie) == 5, "Joueurs affichés après son retour : " + joueursAffiches(partie));
        verifier(!moderateur(partie, mort), "Il joue en restant modérateur");
        partie.attendre("le retour en mode survie", () -> Bukkit.getPlayer(mort.nom()).getGameMode() == GameMode.SURVIVAL);
    }

    @WereWolfTest
    public void soinsGroupesEtOrganisateurs(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest hote, @Joue(VILLAGER) JoueurTest autre) {
        loup.fixerVie(5);
        commande(partie, hote, "final_heal");
        verifier(loup.vie() == 20, "Vie après le soin : " + loup.vie());

        commande(partie, hote, "set_group", 4);
        verifier(partie.surServeur(() -> partie.jeu().getGroup()) == 4, "La taille des groupes ne change pas");
        loup.attendreMessage(CLE + "group.respect_limit");

        partie.faire(() -> partie.jeu().getModerationManager().getHosts().clear());
        commande(partie, hote, "host", hote);
        commande(partie, hote, "host", hote);
        hote.attendreMessage(CLE + "host.one");
        commande(partie, hote, "host", autre);
        commande(partie, hote, "host", hote);
        IModerationManager moderation = partie.surServeur(() -> partie.jeu().getModerationManager());
        verifier(partie.surServeur(() -> moderation.getHosts().size() == 1 && moderation.getHosts().contains(autre.joueurWW().getUUID())),
                "Le changement d'organisateur a échoué");
    }

    @WereWolfTest
    public void modesDeJeu(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest hote) {
        GameMode[] attendus = {GameMode.SURVIVAL, GameMode.CREATIVE, GameMode.ADVENTURE, GameMode.SPECTATOR};
        for (int numero = attendus.length - 1; numero >= 0; numero--) {
            commande(partie, hote, "gamemode", numero);
            GameMode obtenu = partie.surServeur(() -> Bukkit.getPlayer(hote.nom()).getGameMode());
            verifier(obtenu == attendus[numero], "Mode de jeu " + numero + " : " + obtenu);
        }
    }

    /**
     * Les bots sont opérateurs : ils ont accès à toutes les commandes.
     */
    private static void commande(PartieTest partie, JoueurTest auteur, String nom, Object... arguments) {
        partie.faire(() -> {
            StringBuilder commande = new StringBuilder("a ").append(partie.jeu().translate(CLE + nom + ".command"));
            for (Object argument : arguments) {
                commande.append(' ').append(argument);
            }
            Bukkit.getPlayer(auteur.nom()).performCommand(commande.toString());
        });
    }

    private static boolean moderateur(PartieTest partie, JoueurTest joueur) {
        return partie.surServeur(() -> partie.jeu().getModerationManager().getModerators().contains(joueur.joueurWW().getUUID()));
    }

    private static int joueursAffiches(PartieTest partie) {
        return partie.surServeur(() -> partie.jeu().getPlayersCount());
    }
}
