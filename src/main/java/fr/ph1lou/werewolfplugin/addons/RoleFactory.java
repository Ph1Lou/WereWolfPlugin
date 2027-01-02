package fr.ph1lou.werewolfplugin.addons;

import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.role.interfaces.IRole;
import fr.ph1lou.werewolfapi.utils.Wrapper;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Crée un rôle du registre, qu'il vienne du plugin ou d'un addon.
 */
public final class RoleFactory {

    private RoleFactory() {
    }

    /**
     * @return vide si le constructeur a échoué : l'erreur est déjà dans la console
     */
    public static Optional<IRole> create(Wrapper<IRole, Role> register, WereWolfAPI game, IPlayerWW playerWW) {
        AtomicReference<IRole> role = new AtomicReference<>();
        AddonGuard.get().run(register.getClazz(), "constructor", () -> role.set(register.getClazz()
                .getConstructor(WereWolfAPI.class, IPlayerWW.class)
                .newInstance(game, playerWW)));
        return Optional.ofNullable(role.get());
    }
}
