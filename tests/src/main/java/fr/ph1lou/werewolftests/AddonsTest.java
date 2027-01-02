package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.events.PlayerCloseInventoryEvent;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.role.impl.RoleImpl;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.WereWolfTest;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.inventory.InventoryCloseEvent;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Filter;
import java.util.logging.Logger;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Les classes de ce fichier ne viennent pas du jar du plugin : il les traite comme celles d'un addon.
 */
public class AddonsTest {

    private static final String PANNE = "Panne volontaire d'AddonsTest";

    @WereWolfTest
    public void unRoleCasseNArretePasLaPartie(PartieTest partie, @Joue(VILLAGER) JoueurTest victime,
                                              @Joue(WEREWOLF) JoueurTest loup) {
        IPlayerWW joueur = victime.joueurWW();
        IRole origine = joueur.getRole();
        try (Console console = new Console(partie)) {
            int debut = partie.surServeur(() -> {
                joueur.setRole(new RoleCasse(partie.jeu(), joueur));
                return partie.jeu().getTimer();
            });
            try {
                // Une classe absente est une Error, pas une Exception : elle arrêtait tous les minuteurs.
                partie.attendre("trois secondes de partie", 10, () -> partie.jeu().getTimer() >= debut + 3);
            } finally {
                partie.faire(() -> joueur.setRole(origine));
            }
            verifier(console.pannes.size() == 1, "L'erreur est écrite " + console.pannes.size() + " fois");
            verifier(console.pannes.get(0).contains(RoleCasse.class.getName() + "#second"),
                    "Le coupable n'est pas nommé : " + console.pannes.get(0));
        }
    }

    @WereWolfTest
    public void unEcouteurCasseNEstSignaleQuUneFois(PartieTest partie, @Joue(VILLAGER) JoueurTest villageois,
                                                    @Joue(WEREWOLF) JoueurTest loup) {
        try (Console console = new Console(partie)) {
            int appels = partie.surServeur(() -> {
                EcouteurCasse ecouteur = new EcouteurCasse(partie.jeu());
                BukkitUtils.registerListener(ecouteur);
                for (int i = 0; i < 5; i++) {
                    Bukkit.getPluginManager().callEvent(new EvenementAddon());
                }
                HandlerList.unregisterAll(ecouteur);
                Bukkit.getPluginManager().callEvent(new EvenementAddon());
                return ecouteur.appels;
            });
            verifier(appels == 5, "Écouteur appelé " + appels + " fois au lieu de 5");
            verifier(console.pannes.size() == 1, "L'erreur est écrite " + console.pannes.size() + " fois");
        }
    }

    /**
     * Le paramètre de la méthode est une vue de l'API, pas un événement Bukkit : l'isolation ne doit pas l'écarter.
     */
    @WereWolfTest
    public void unEcouteurRecoitLesEvenementsDuServeur(PartieTest partie, @Joue(VILLAGER) JoueurTest villageois,
                                                        @Joue(WEREWOLF) JoueurTest loup) {
        int appels = partie.surServeur(() -> {
            EcouteurDeFermeture ecouteur = new EcouteurDeFermeture(partie.jeu());
            BukkitUtils.registerListener(ecouteur);
            Player player = Bukkit.getPlayer(villageois.nom());
            Bukkit.getPluginManager().callEvent(new InventoryCloseEvent(player.getOpenInventory()));
            HandlerList.unregisterAll(ecouteur);
            return ecouteur.appels;
        });
        verifier(appels == 1, "Écouteur appelé " + appels + " fois au lieu d'une");
    }

    /**
     * Retient les erreurs provoquées par ce test au lieu de les laisser dans la console, où le kit les signalerait.
     */
    private static final class Console implements AutoCloseable {

        private final List<String> pannes = new CopyOnWriteArrayList<>();
        private final PartieTest partie;
        private final Filter origine;

        private Console(PartieTest partie) {
            this.partie = partie;
            this.origine = partie.surServeur(() -> {
                Logger logger = Bukkit.getLogger();
                Filter avant = logger.getFilter();
                logger.setFilter(ligne -> {
                    if (ligne.getThrown() != null && String.valueOf(ligne.getThrown().getMessage()).contains(PANNE)) {
                        this.pannes.add(ligne.getMessage());
                        return false;
                    }
                    return avant == null || avant.isLoggable(ligne);
                });
                return avant;
            });
        }

        @Override
        public void close() {
            this.partie.faire(() -> Bukkit.getLogger().setFilter(this.origine));
        }
    }

    @Role(key = RoleBase.VILLAGER, category = Category.VILLAGER, attribute = RoleAttribute.VILLAGER)
    public static class RoleCasse extends RoleImpl {

        public RoleCasse(WereWolfAPI game, IPlayerWW playerWW) {
            super(game, playerWW);
        }

        @Override
        public void second() {
            throw new NoClassDefFoundError(PANNE);
        }

        @Override
        public String getDescription() {
            return "";
        }

        @Override
        public void recoverPower() {
        }
    }

    public static class EcouteurCasse extends ListenerWerewolf {

        private int appels = 0;

        public EcouteurCasse(WereWolfAPI game) {
            super(game);
        }

        @EventHandler
        public void onEvent(EvenementAddon event) {
            this.appels++;
            throw new IllegalStateException(PANNE);
        }
    }

    public static class EcouteurDeFermeture extends ListenerWerewolf {

        private int appels = 0;

        public EcouteurDeFermeture(WereWolfAPI game) {
            super(game);
        }

        @GameEventHandler
        public void onClose(PlayerCloseInventoryEvent event) {
            this.appels++;
        }
    }

    public static class EvenementAddon extends Event {

        private static final HandlerList HANDLERS = new HandlerList();

        @Override
        public HandlerList getHandlers() {
            return HANDLERS;
        }

        public static HandlerList getHandlerList() {
            return HANDLERS;
        }
    }
}
