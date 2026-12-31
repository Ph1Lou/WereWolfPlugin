package fr.ph1lou.werewolfplugin.utils;

import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * Speed 0.5 de la spec, soit 10 % de vitesse. Passe par la vitesse de marche, car aucune potion n'a ce niveau.
 */
public class HalfSpeed {

    private static final float DEFAULT_WALK_SPEED = 0.2f;

    private boolean active = false;

    /**
     * À appeler chaque seconde : ne touche au joueur que si l'état change et s'il est connecté.
     */
    public void update(IPlayerWW playerWW, boolean active) {

        if (this.active == active) return;

        Player player = Bukkit.getPlayer(playerWW.getUUID());
        if (player == null) return;

        this.active = active;
        player.setWalkSpeed(active ? DEFAULT_WALK_SPEED * 1.1f : DEFAULT_WALK_SPEED);
    }
}
