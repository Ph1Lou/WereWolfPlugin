package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.platform.bukkit.BukkitAdapter;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import fr.ph1lou.werewolftestkit.Joue;
import fr.ph1lou.werewolftestkit.JoueurTest;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.WereWolfTest;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.plugin.Plugin;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static fr.ph1lou.werewolfapi.basekeys.RoleBase.*;
import static fr.ph1lou.werewolftestkit.PartieTest.verifier;

/**
 * Fichiers de langue : mêmes textes, mêmes variables et commandes existantes dans les neuf langues.
 */
public class LanguesTest {

    private static final String[] HISTORIQUES = {"fr_FR", "en_EN", "it_IT"};
    private static final String[] TRADUITES = {"es_ES", "de_DE", "pt_BR", "ru_RU", "ar_SA", "zh_CN"};

    private static final String MOT = "[\\p{L}\\p{N}_?]+";
    private static final Pattern VARIABLE = Pattern.compile("&\\w+&");
    private static final Pattern COMMANDE = Pattern.compile("/(ww|lg)\\s+(" + MOT + ")");

    @WereWolfTest
    public void lesTraductionsSontCompletes(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(SEER) JoueurTest voyante) {
        Map<String, String> anglais = textes("en_EN");
        Set<String> erreurs = new TreeSet<>();
        for (String langue : TRADUITES) {
            Map<String, String> textes = textes(langue);
            if (!textes.keySet().equals(anglais.keySet())) {
                erreurs.add(langue + " : clés différentes de l'anglais");
            }
            anglais.forEach((cle, texte) -> {
                String traduction = textes.getOrDefault(cle, "");
                if (!variables(texte).equals(variables(traduction))) {
                    erreurs.add(langue + " " + cle + " : variables " + variables(traduction));
                }
                if (estUneCommande(cle, texte) && !texte.equals(traduction)) {
                    erreurs.add(langue + " " + cle + " : commande " + traduction);
                }
            });
        }
        verifier(erreurs.isEmpty(), String.join("\n", erreurs));
    }

    @WereWolfTest
    public void lesCommandesCiteesExistent(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(SEER) JoueurTest voyante) {
        Set<String> erreurs = new TreeSet<>();
        Stream.of(HISTORIQUES, TRADUITES).flatMap(Stream::of).forEach(langue -> {
            Map<String, String> textes = textes(langue);
            Set<String> commandes = textes.entrySet().stream()
                    .filter(entree -> estUneCommande(entree.getKey(), entree.getValue()))
                    .map(Map.Entry::getValue).collect(Collectors.toSet());
            textes.forEach((cle, texte) -> {
                Matcher commande = COMMANDE.matcher(texte);
                while (commande.find()) {
                    if (commande.group(1).equals("lg") || !commandes.contains(commande.group(2))) {
                        erreurs.add(langue + " " + cle + " : " + commande.group());
                    }
                }
            });
        });
        verifier(erreurs.isEmpty(), String.join("\n", erreurs));
    }

    @WereWolfTest
    public void laLangueChangeEnCoursDePartie(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(SEER) JoueurTest voyante) {
        WereWolfAPI jeu = partie.jeu();
        String origine = jeu.getLanguage();
        try {
            for (String langue : TRADUITES) {
                partie.faire(() -> jeu.setLangage(langue));
                String attendu = textes(langue).get(SEER);
                String obtenu = partie.surServeur(() -> jeu.translate(SEER));
                verifier(attendu != null && attendu.equals(obtenu), langue + " : " + obtenu + " au lieu de " + attendu);
            }
        } finally {
            partie.faire(() -> jeu.setLangage(origine));
        }
    }

    @WereWolfTest
    public void leMenuProposeToutesLesLangues(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(SEER) JoueurTest voyante) {
        Player hote = partie.surServeur(() -> Bukkit.getOnlinePlayers().iterator().next());
        partie.surServeur(() -> ouvrir("LanguagesGUI", hote));
        // InventoryView est une classe en 1.8 et une interface en 1.21 : on passe par la réflexion.
        long bannieres = partie.surServeur(() -> {
            Object vue = hote.getOpenInventory();
            Inventory menu = (Inventory) InventoryView.class.getMethod("getTopInventory").invoke(vue);
            return Arrays.stream(menu.getContents()).filter(objet -> objet != null && objet.getItemMeta() instanceof BannerMeta
                    && !((BannerMeta) objet.getItemMeta()).getPatterns().isEmpty()).count();
        });
        partie.faire(hote::closeInventory);
        verifier(bannieres == HISTORIQUES.length + TRADUITES.length, "Langues proposées : " + bannieres);
    }

    @WereWolfTest
    public void lesTitresDesMenusSuiventLaLangue(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(SEER) JoueurTest voyante) {
        WereWolfAPI jeu = partie.jeu();
        String origine = jeu.getLanguage();
        Player hote = partie.surServeur(() -> Bukkit.getOnlinePlayers().iterator().next());
        try {
            for (String langue : new String[]{"es_ES", "de_DE", "fr_FR"}) {
                partie.faire(() -> jeu.setLangage(langue));
                String attendu = partie.surServeur(() -> jeu.translate("werewolf.menus.random_events.name_fix"));
                String obtenu = partie.surServeur(() -> {
                    ouvrir("RandomEventsGUI", hote);
                    Object vue = hote.getOpenInventory();
                    return (String) InventoryView.class.getMethod("getTitle").invoke(vue);
                });
                verifier(ChatColor.stripColor(attendu).equals(ChatColor.stripColor(obtenu)),
                        langue + " : « " + obtenu + " » au lieu de « " + attendu + " »");
            }
        } finally {
            partie.faire(() -> {
                hote.closeInventory();
                jeu.setLangage(origine);
            });
        }
    }

    @WereWolfTest
    public void unTitreTropLongNEmpechePasLeMenu(PartieTest partie, @Joue(WEREWOLF) JoueurTest loup, @Joue(SEER) JoueurTest voyante) {
        String titre = "Adivinhe o papel de §bAbcdefghijklmnop";
        int taille = partie.surServeur(() -> Bukkit.createInventory(null, 9,
                VersionUtils.getVersionUtils().limitInventoryTitle(titre)).getSize());
        verifier(taille == 9, "Menu de " + taille + " cases");
    }

    private static Object ouvrir(String menu, Player joueur) throws ReflectiveOperationException {
        Object inventaire = Class.forName("fr.ph1lou.werewolfplugin.guis." + menu, true, plugin().getClass().getClassLoader())
                .getMethod("getInventory").invoke(null);
        return inventaire.getClass().getMethod("open", OnlinePlayer.class).invoke(inventaire, BukkitAdapter.player(joueur));
    }

    private static Plugin plugin() {
        return Bukkit.getPluginManager().getPlugin("WereWolfPlugin");
    }

    private static boolean estUneCommande(String cle, String texte) {
        return cle.matches(".*\\.(command\\w*|(?!no_)\\w+_command)") && texte.matches(MOT);
    }

    private static Set<String> variables(String texte) {
        Set<String> variables = new TreeSet<>();
        Matcher variable = VARIABLE.matcher(texte);
        while (variable.find()) {
            variables.add(variable.group());
        }
        return variables;
    }

    /**
     * Un fichier JSON est aussi un fichier YAML : Bukkit sait le lire sur toutes les versions.
     */
    private static Map<String, String> textes(String langue) {
        YamlConfiguration fichier = YamlConfiguration.loadConfiguration(
                new InputStreamReader(plugin().getResource(langue + ".json"), StandardCharsets.UTF_8));
        Map<String, String> textes = new TreeMap<>();
        for (String cle : fichier.getKeys(true)) {
            if (fichier.isList(cle)) {
                List<String> lignes = fichier.getStringList(cle);
                textes.put(cle, lignes.size() + "\n" + String.join("\n", lignes));
            } else if (!fichier.isConfigurationSection(cle)) {
                textes.put(cle, fichier.getString(cle));
            }
        }
        verifier(textes.size() > 1000, "Fichier " + langue + " illisible");
        return textes;
    }
}
