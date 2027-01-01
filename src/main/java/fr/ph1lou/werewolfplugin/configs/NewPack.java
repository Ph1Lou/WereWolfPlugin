package fr.ph1lou.werewolfplugin.configs;

import fr.ph1lou.werewolfapi.annotations.Configuration;
import fr.ph1lou.werewolfapi.annotations.ConfigurationBasic;
import fr.ph1lou.werewolfapi.annotations.IntValue;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.events.werewolf.RequestStrengthRateEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfplugin.effects.PlayerEffectType;
import fr.ph1lou.werewolfplugin.effects.PlayerEffects;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

/**
 * Spec « Nouvelle Meute » (https://doc.uhcworld.fr/loup-garou/nouvelle-meute/) : l'effet de Force
 * d'un Loup-Garou dépend de son Honneur et du nombre de Loups-Garous à moins de 20 blocs.
 * Une meute complète voit son effet fortement réduit ; un loup sans allié à moins de 80 blocs
 * obtient un effet quel que soit son Honneur.
 * <p>
 * La spec ne chiffre rien. Choix par défaut, tous réglables :
 * - chaque allié à moins de 20 blocs retire 20 % du bonus de Force ;
 * - à partir de 4 loups ensemble (groupe complet), il ne reste que 25 % du bonus ;
 * - un loup isolé (aucun allié à moins de 80 blocs) garde le bonus de base, sans la réduction
 *   due à l'Honneur.
 * La réduction liée à l'Honneur (Honor.onPatchPotion) s'applique avant celle-ci.
 */
@Configuration(config = @ConfigurationBasic(key = NewPack.KEY,
        loreKey = "werewolf.configurations.new_pack.description",
        defaultValue = true, meetUpValue = true),
        configValues = {
                @IntValue(key = NewPack.PACK_RADIUS, defaultValue = 20, meetUpValue = 20, step = 5,
                        item = UniversalMaterial.RED_WOOL),
                @IntValue(key = NewPack.LONE_RADIUS, defaultValue = 80, meetUpValue = 80, step = 10,
                        item = UniversalMaterial.GRAY_WOOL),
                @IntValue(key = NewPack.FULL_PACK_SIZE, defaultValue = 4, meetUpValue = 4, step = 1,
                        item = UniversalMaterial.BLACK_WOOL),
                @IntValue(key = NewPack.MALUS_PER_ALLY, defaultValue = 20, meetUpValue = 20, step = 5,
                        item = UniversalMaterial.ORANGE_WOOL),
                @IntValue(key = NewPack.FULL_PACK_PERCENT, defaultValue = 25, meetUpValue = 25, step = 5,
                        item = UniversalMaterial.BROWN_WOOL)
        })
public class NewPack extends ListenerWerewolf {

    public static final String KEY = "werewolf.configurations.new_pack.name";
    public static final String PACK_RADIUS = "werewolf.configurations.new_pack.pack_radius";
    public static final String LONE_RADIUS = "werewolf.configurations.new_pack.lone_radius";
    public static final String FULL_PACK_SIZE = "werewolf.configurations.new_pack.full_pack_size";
    public static final String MALUS_PER_ALLY = "werewolf.configurations.new_pack.malus_per_ally";
    public static final String FULL_PACK_PERCENT = "werewolf.configurations.new_pack.full_pack_percent";

    public NewPack(WereWolfAPI game) {
        super(game);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onStrength(RequestStrengthRateEvent event) {

        IPlayerWW wolf = event.getPlayerWW();
        if (!wolf.getRole().isWereWolf()) return;

        WereWolfAPI game = this.getGame();
        int packRadius = game.getConfig().getValue(PACK_RADIUS);
        int loneRadius = game.getConfig().getValue(LONE_RADIUS);

        int allies = 0;
        boolean allyInLoneRadius = false;

        for (IPlayerWW other : game.getAlivePlayersWW()) {
            if (other.equals(wolf)) continue;
            if (!other.isState(StatePlayer.ALIVE)) continue;
            if (!other.getRole().isWereWolf()) continue;
            double distance = wolf.distance(other);
            if (distance <= packRadius) {
                allies++;
            }
            if (distance <= loneRadius) {
                allyInLoneRadius = true;
            }
        }

        if (!allyInLoneRadius) {
            // Loup isolé : bonus de base, quel que soit l'Honneur.
            event.setStrengthRate(PlayerEffects.potionRate(game, wolf, PlayerEffectType.STRENGTH));
            return;
        }

        if (allies == 0) {
            return;
        }

        int fullPercent = game.getConfig().getValue(FULL_PACK_PERCENT);
        int percent;
        if (allies + 1 >= game.getConfig().getValue(FULL_PACK_SIZE)) {
            percent = fullPercent;
        } else {
            percent = Math.max(fullPercent, 100 - allies * game.getConfig().getValue(MALUS_PER_ALLY));
        }

        event.setStrengthRate(event.getStrengthRate() * percent / 100);
    }
}
