package fr.ph1lou.werewolftests;

import fr.ph1lou.werewolfapi.GetWereWolfAPI;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.utils.Wrapper;
import fr.ph1lou.werewolftestkit.PartieTest;
import fr.ph1lou.werewolftestkit.WereWolfTest;
import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Met en jeu tous les rôles enregistrés, addons compris, pendant un jour et une nuit.
 * Les exceptions sont relevées dans les logs par le lanceur.
 */
public class TousLesRolesTest {

    private static final int JOUEURS = 24;

    @WereWolfTest(joueurs = JOUEURS, demarrer = false)
    public void groupe1(PartieTest partie) {
        this.jouer(partie, 0);
    }

    @WereWolfTest(joueurs = JOUEURS, demarrer = false)
    public void groupe2(PartieTest partie) {
        this.jouer(partie, 1);
    }

    @WereWolfTest(joueurs = JOUEURS, demarrer = false)
    public void groupe3(PartieTest partie) {
        this.jouer(partie, 2);
    }

    @WereWolfTest(joueurs = JOUEURS, demarrer = false)
    public void groupe4(PartieTest partie) {
        this.jouer(partie, 3);
    }

    @WereWolfTest(joueurs = JOUEURS, demarrer = false)
    public void groupe5(PartieTest partie) {
        this.jouer(partie, 4);
    }

    @WereWolfTest(joueurs = JOUEURS, demarrer = false)
    public void groupe6(PartieTest partie) {
        this.jouer(partie, 5);
    }

    private void jouer(PartieTest partie, int numero) {
        List<List<Role>> groupes = partie.surServeur(this::repartir);
        PartieTest.verifier(groupes.size() <= 6, groupes.size() + " groupes de rôles : ajouter une méthode de test");
        if (numero >= groupes.size()) {
            return;
        }

        groupes.get(numero).forEach(role -> partie.composition(role.key(), nombre(role)));
        partie.regler(TimerBase.DAY_DURATION, 10).demarrer();
        partie.laisserPasser(25);

        List<String> manquantes = partie.surServeur(() -> partie.jeu().getPlayersWW().stream()
                .map(playerWW -> playerWW.getRole())
                .filter(role -> (partie.jeu().translate(role.getKey()) + role.getDescription()).matches("(?s).*Message \\S+ (not found|is not a string).*"))
                .map(role -> role.getKey())
                .distinct()
                .collect(Collectors.toList()));
        PartieTest.verifier(manquantes.isEmpty(), "Traductions manquantes dans la description de " + manquantes);
    }

    private static int nombre(Role role) {
        return role.requireDouble() ? 2 : 1;
    }

    /**
     * Remplit des groupes en séparant les rôles incompatibles.
     */
    private List<List<Role>> repartir() {
        List<Role> roles = Bukkit.getServicesManager().load(GetWereWolfAPI.class).getRegisterManager()
                .getRolesRegister().stream()
                .map(Wrapper::getMetaDatas)
                .sorted(Comparator.comparing(Role::key))
                .collect(Collectors.toList());
        List<List<Role>> groupes = new ArrayList<>();
        for (Role role : roles) {
            List<Role> groupe = groupes.stream()
                    .filter(g -> g.stream().mapToInt(TousLesRolesTest::nombre).sum() + nombre(role) <= JOUEURS)
                    .filter(g -> g.stream().noneMatch(autre -> incompatibles(role, autre)))
                    .findFirst()
                    .orElseGet(() -> {
                        List<Role> nouveau = new ArrayList<>();
                        groupes.add(nouveau);
                        return nouveau;
                    });
            groupe.add(role);
        }
        return groupes;
    }

    private static boolean incompatibles(Role a, Role b) {
        return Arrays.asList(a.incompatibleRoles()).contains(b.key())
                || Arrays.asList(b.incompatibleRoles()).contains(a.key());
    }
}
