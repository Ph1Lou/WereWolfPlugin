package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.GetWereWolfAPI;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.lovers.ILover;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.WereWolfTest;
import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;

import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.TreeSet;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Le serveur enchaîne les parties sans redémarrer : rien ne doit retenir celle qui vient de finir.
 */
public class FuitesMemoireTest {

    /**
     * Un seul écouteur oublié garde toute la partie en mémoire. L'Imitateur change de rôle en cours de route
     * et son pouvoir, qui n'est pas un rôle, écoute à part.
     */
    @WereWolfTest(joueurs = 6)
    public void unePartieFinieNeLaisseAucunEcouteur(PartieTest partie, @Joue(IMITATOR) JoueurTest imitateur,
                                                    @Joue(SEER) JoueurTest voyante, @Joue(WEREWOLF) JoueurTest loup) {
        imitateur.frappe(voyante);
        imitateur.commande("werewolf.roles.imitator.command", voyante.uuid());
        verifier(imitateur.aLeRole(SEER), "Il n'imite pas la Voyante");

        Set<String> oublies = partie.surServeur(() -> {
            WereWolfAPI ancienne = partie.jeu();
            ancienne.stopGame(); // comme un addon, sans passer par la commande
            verifier(partie.jeu() != ancienne, "La partie ne s'est pas arrêtée");
            verifier(ancienne.isState(StateGame.END), "La boucle de l'ancienne partie continue");
            return ecouteursOublies();
        });
        verifier(oublies.isEmpty(), "Écouteurs de l'ancienne partie encore inscrits : " + oublies);
    }

    /**
     * Au lobby il n'y a ni rôle ni couple, et chaque écouteur de la nouvelle partie n'existe qu'en un exemplaire.
     */
    private static Set<String> ecouteursOublies() {
        Plugin plugin = (Plugin) Bukkit.getServicesManager().load(GetWereWolfAPI.class);
        Set<Listener> ecouteurs = Collections.newSetFromMap(new IdentityHashMap<>());
        for (RegisteredListener inscrit : HandlerList.getRegisteredListeners(plugin)) {
            ecouteurs.add(inscrit.getListener());
        }
        Set<Class<?>> classes = new HashSet<>();
        Set<String> oublies = new TreeSet<>();
        for (Listener ecouteur : ecouteurs) {
            boolean enDouble = !classes.add(ecouteur.getClass());
            if (enDouble || ecouteur instanceof IRole || ecouteur instanceof ILover
                    || ecouteur.getClass().getSimpleName().equals("Imitation")) {
                oublies.add(ecouteur.getClass().getSimpleName());
            }
        }
        return oublies;
    }
}
