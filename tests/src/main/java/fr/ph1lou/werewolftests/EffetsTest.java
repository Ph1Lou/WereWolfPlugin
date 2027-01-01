package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.events.roles.ronin.RoninDuelEvent;
import fr.ph1lou.werewolfapi.events.werewolf.RequestResistanceRateEvent;
import fr.ph1lou.werewolfapi.game.IConfiguration;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.Reglage;
import fr.ph1lou.werewolftestkit.WereWolfTest;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Taux de Force, de Vitesse et de Résistance réglés par l'hôte.
 */
public class EffetsTest {

    @WereWolfTest
    public void lesEffetsDesAutresSontCachesAuxVivants(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest cible) {
        verifier(ouvrir(partie, "EffectSettingsGUI", cible).getItem(8) == null, "Un joueur vivant peut ouvrir la vue des effets");
        verifier(tetes(ouvrir(partie, "PlayerEffectsGUI", cible)).isEmpty(), "Un joueur vivant voit les effets des autres");
        partie.faire(() -> joueur(cible).closeInventory());
    }

    @WereWolfTest
    public void laVueMontreLesEffetsReels(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest cible,
                                          @Joue(SEER) JoueurTest voyante) {
        partie.faire(() -> voyante.joueurWW().addPotionModifier(PotionModifier.add(SPEED, "test")));
        loup.tue(cible);
        List<ItemStack> tetes = tetes(ouvrir(partie, "PlayerEffectsGUI", cible));
        partie.faire(() -> joueur(cible).closeInventory());
        String vitesse = partie.jeu().translate("werewolf.menus.effect_settings.speed", Formatter.number(20));
        verifier(tetes.stream().map(ItemStack::getItemMeta)
                        .anyMatch(tete -> tete.getDisplayName().contains(voyante.nom()) && tete.hasLore() && tete.getLore().size() == 1
                                && tete.getLore().get(0).endsWith(vitesse)),
                "Vitesse de la Voyante absente de la vue : " + tetes);
        verifier(tetes.stream().noneMatch(tete -> tete.getItemMeta().getDisplayName().contains(cible.nom())), "Un mort est affiché");
    }

    @WereWolfTest
    public void laVitesseSuitLeTaux(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest cible) {
        partie.faire(() -> cible.joueurWW().addPotionModifier(PotionModifier.add(SPEED, "test")));
        verifierMarche(partie, cible, 0.2f);
        regler(partie, "Speed", 40);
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
        regler(partie, "Speed", 40);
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
        regler(partie, "Speed", 30);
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
        regler(partie, "Speed", 0);
        verifierMarche(partie, cible, 0.2f);
        partie.faire(() -> cible.joueurWW().setWalkSpeed(0.2f));
        regler(partie, "Speed", 20);
        verifierMarche(partie, cible, 0.2f);
    }

    @WereWolfTest
    public void laResistanceEstPlafonnee(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(VILLAGER) JoueurTest cible) {
        partie.faire(() -> cible.joueurWW().addPotionModifier(PotionModifier.add(RESISTANCE, "test")));
        regler(partie, "Resistance", 100);
        loup.blesser(cible, 1);
        int taux = partie.attendre(RequestResistanceRateEvent.class).getResistanceRate();
        verifier(taux == 80, "Taux de Résistance : " + taux);
    }

    /**
     * Le taux de Vitesse ne fait pas partie de l'API : on passe par la réflexion.
     */
    private static void regler(PartieTest partie, String effet, int taux) {
        partie.surServeur(() -> {
            IConfiguration config = partie.jeu().getConfig();
            config.getClass().getMethod("set" + effet + "Rate", int.class).invoke(config, taux);
            for (IPlayerWW joueurWW : partie.jeu().getPlayersWW()) {
                joueurWW.getClass().getMethod("updateWalkSpeed").invoke(joueurWW);
            }
            return taux;
        });
    }

    private static Inventory ouvrir(PartieTest partie, String menu, JoueurTest joueur) {
        return partie.surServeur(() -> {
            ClassLoader plugin = Bukkit.getPluginManager().getPlugin("WereWolfPlugin").getClass().getClassLoader();
            Object inventaire = Class.forName("fr.ph1lou.werewolfplugin.guis." + menu, true, plugin).getField("INVENTORY").get(null);
            inventaire.getClass().getMethod("open", Player.class).invoke(inventaire, joueur(joueur));
            // InventoryView est une classe en 1.8 et une interface en 1.21 : on passe par la réflexion.
            Object vue = joueur(joueur).getOpenInventory();
            return (Inventory) InventoryView.class.getMethod("getTopInventory").invoke(vue);
        });
    }

    private static List<ItemStack> tetes(Inventory menu) {
        return Arrays.stream(menu.getContents())
                .filter(objet -> objet != null && objet.getItemMeta() instanceof SkullMeta)
                .collect(Collectors.toList());
    }

    private static Player joueur(JoueurTest joueur) {
        return Bukkit.getPlayer(joueur.joueurWW().getUUID());
    }

    private static void verifierMarche(PartieTest partie, JoueurTest joueur, float attendue) {
        float vitesse = partie.surServeur(() -> joueur(joueur).getWalkSpeed());
        verifier(Math.abs(vitesse - attendue) < 0.001f, "Vitesse de marche : " + vitesse + " au lieu de " + attendue);
    }
}
