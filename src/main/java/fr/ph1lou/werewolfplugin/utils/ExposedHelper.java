package fr.ph1lou.werewolfplugin.utils;

import fr.ph1lou.werewolfapi.enums.Camp;
import fr.ph1lou.werewolfapi.events.random_events.ExposedEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public final class ExposedHelper {

    private ExposedHelper() {
    }

    /**
     * Affiche un joueur à côté de 4 rôles : le sien, un rôle d'un autre camp et deux rôles au hasard,
     * dont au moins 2 rôles Villageois si la composition le permet.
     */
    public static boolean expose(WereWolfAPI game, IPlayerWW playerWW) {

        List<IRole> others = distinctRoles(game, playerWW);

        List<IRole> otherCamp = others.stream()
                .filter(r -> !r.isCamp(playerWW.getRole().getCamp()))
                .collect(Collectors.toList());

        if (otherCamp.isEmpty() || others.size() < 2) {
            return false;
        }

        List<IRole> chosen = new ArrayList<>();
        chosen.add(otherCamp.get(0));
        others.remove(otherCamp.get(0));

        // On complète d'abord avec des Villageois tant qu'il en manque, puis au hasard
        int villagers = (Camp.VILLAGER.getKey().equals(playerWW.getRole().getDisplayCamp()) ? 1 : 0)
                + (chosen.get(0).isCamp(Camp.VILLAGER) ? 1 : 0);

        while (chosen.size() < 3 && !others.isEmpty()) {
            boolean needVillager = villagers < 2;
            IRole role = others.stream()
                    .filter(r -> needVillager && r.isCamp(Camp.VILLAGER))
                    .findFirst()
                    .orElse(others.get(0));
            others.remove(role);
            chosen.add(role);
            if (role.isCamp(Camp.VILLAGER)) {
                villagers++;
            }
        }

        List<IPlayerWW> players = chosen.stream().map(IRole::getPlayerWW).collect(Collectors.toList());
        players.add(playerWW);

        ExposedEvent exposedEvent = new ExposedEvent(playerWW, players);

        GameEvents.call(exposedEvent);

        if (exposedEvent.isCancelled()) {
            return false;
        }

        List<String> roles = chosen.stream().map(IRole::getKey).collect(Collectors.toList());
        roles.add(playerWW.getRole().getDisplayRole());
        Collections.shuffle(roles, game.getRandom());

        GameServer.broadcast(game.translate("werewolf.random_events.exposed.message",
                Formatter.player(playerWW.getName()),
                Formatter.format("&roles&", roles.stream()
                        .map(key -> game.translate(key))
                        .collect(Collectors.joining("§f, §b")))));

        return true;
    }

    /**
     * @return un rôle en vie par clé, dans un ordre aléatoire, sans celui du joueur
     */
    private static List<IRole> distinctRoles(WereWolfAPI game, IPlayerWW playerWW) {

        List<IPlayerWW> players = new ArrayList<>(game.getAlivePlayersWW());
        Collections.shuffle(players, game.getRandom());

        Set<String> keys = new HashSet<>(Arrays.asList(playerWW.getRole().getKey(), playerWW.getRole().getDisplayRole()));

        return players.stream()
                .filter(p -> !p.equals(playerWW))
                .map(IPlayerWW::getRole)
                .filter(r -> keys.add(r.getKey()))
                .collect(Collectors.toList());
    }
}
