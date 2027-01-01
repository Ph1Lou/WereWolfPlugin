package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.events.roles.ronin.RoninDuelEvent;
import fr.ph1lou.werewolfapi.events.werewolf.RequestResistanceRateEvent;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.Reglage;
import fr.ph1lou.werewolftestkit.WereWolfTest;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Taux de Force, de Vitesse et de Résistance réglés par l'hôte.
 */
public class EffetsTest {

    private static final String COMMANDE = "werewolf.commands.admin.effects.command";

    @WereWolfTest
    public void leMenuSAffiche(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup) {
        regler(partie, "");
        partie.attendre("le bouton des effets par joueur", () -> {
            // InventoryView est une classe en 1.8 et une interface en 1.21 : on passe par la réflexion.
            Object vue = Bukkit.getOnlinePlayers().iterator().next().getOpenInventory();
            Inventory menu = (Inventory) InventoryView.class.getMethod("getTopInventory").invoke(vue);
            return menu.getSize() == 9 && menu.getItem(8) != null;
        });
        partie.faire(() -> Bukkit.getOnlinePlayers().iterator().next().closeInventory());
    }

    @WereWolfTest
    public void laVitesseSuitLeTaux(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest cible) {
        partie.faire(() -> cible.joueurWW().addPotionModifier(PotionModifier.add(SPEED, "test")));
        verifierMarche(partie, cible, 0.2f);
        regler(partie, cible.nom() + " speed 40");
        // La potion donne déjà 20 % : 0,2 x 1,4 / 1,2
        verifierMarche(partie, cible, 0.2f * 1.4f / 1.2f);
        partie.faire(() -> cible.joueurWW().addPotionModifier(PotionModifier.remove(SPEED, "test", 0)));
        verifierMarche(partie, cible, 0.2f);
    }

    @WereWolfTest
    @Reglage(cle = IntValueBase.RONIN_HONOR_MIN, valeur = 0)
    public void lHemorragieRalentitMalgreLeTaux(PartieTest partie, @Joue(RONIN) JoueurTest ronin,
                                                @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest cible) {
        partie.faire(() -> cible.joueurWW().setWalkSpeed(0.22f));
        regler(partie, cible.nom() + " speed 40");
        verifierMarche(partie, cible, 0.24f);
        partie.jour(3);
        cible.changerHonneur(2);
        ronin.commande("command", cible);
        partie.attendre(RoninDuelEvent.class);
        partie.laisserPasser(1);
        verifierMarche(partie, cible, 0.15f);
        loup.tue(ronin);
        verifierMarche(partie, cible, 0.24f);
    }

    @WereWolfTest
    public void unePotionBueResteActive(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest cible) {
        partie.faire(() -> cible.joueurWW().addPotionModifier(PotionModifier.add(SPEED, "test")));
        regler(partie, cible.nom() + " speed 30");
        partie.faire(() -> cible.joueurWW().addPotionModifier(PotionModifier.add(SPEED, 1200, 1, "potion_drink")));
        partie.laisserPasser(1);
        verifier(partie.surServeur(() -> joueur(cible).getActivePotionEffects().stream()
                .anyMatch(effet -> effet.getType().equals(SPEED.getPotionEffectType()) && effet.getAmplifier() == 1)),
                "La potion de Vitesse II a disparu");
        verifierMarche(partie, cible, 0.2f);
    }

    @WereWolfTest
    public void unBonusTermineNeRevientPas(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest cible) {
        partie.faire(() -> cible.joueurWW().setWalkSpeed(0.22f));
        regler(partie, cible.nom() + " speed 0");
        verifierMarche(partie, cible, 0.2f);
        partie.faire(() -> cible.joueurWW().setWalkSpeed(0.2f));
        regler(partie, cible.nom() + " speed 20");
        verifierMarche(partie, cible, 0.2f);
    }

    @WereWolfTest
    public void laResistanceEstPlafonnee(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest cible) {
        partie.faire(() -> cible.joueurWW().addPotionModifier(PotionModifier.add(RESISTANCE, "test")));
        regler(partie, cible.nom() + " resistance 100");
        loup.blesser(cible, 1);
        int taux = partie.attendre(RequestResistanceRateEvent.class).getResistanceRate();
        verifier(taux == 80, "Taux de Résistance : " + taux);
    }

    private static void regler(PartieTest partie, String arguments) {
        partie.faire(() -> Bukkit.getOnlinePlayers().iterator().next()
                .performCommand(("a " + partie.jeu().translate(COMMANDE) + " " + arguments).trim()));
    }

    private static Player joueur(JoueurTest joueur) {
        return Bukkit.getPlayer(joueur.joueurWW().getUUID());
    }

    private static void verifierMarche(PartieTest partie, JoueurTest joueur, float attendue) {
        float vitesse = partie.surServeur(() -> joueur(joueur).getWalkSpeed());
        verifier(Math.abs(vitesse - attendue) < 0.001f, "Vitesse de marche : " + vitesse + " au lieu de " + attendue);
    }
}
