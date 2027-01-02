package fr.ph1lou.werewolfplugin.roles.villagers;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.IntValue;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.events.roles.mire.MireEatGappleEvent;
import fr.ph1lou.werewolfapi.events.roles.mire.MireNearbyPlayerUnderThreeHeartEvent;
import fr.ph1lou.werewolfapi.events.roles.mire.MireUnderThreeHeartsEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.impl.RoleImpl;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Role(key = RoleBase.MIRE,
        category = Category.VILLAGER,
        attribute = RoleAttribute.MINOR_INFORMATION,
        defaultAura = Aura.NEUTRAL,
        configValues = @IntValue(
                key = IntValueBase.MIRE_DISTANCE,
                defaultValue = 60,
                meetUpValue = 60,
                step = 5,
                item = UniversalMaterial.SKELETON_SKULL
        )
)
public class Mire extends RoleImpl {

    public Mire(WereWolfAPI game, IPlayerWW playerWW) {
        super(game, playerWW);
    }

    @Override
    public @NotNull String getDescription() {
        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.mire.description",
                        Formatter.number(game.getConfig().getValue(IntValueBase.MIRE_DISTANCE))))
                .setEffects(game.translate("werewolf.roles.mire.effect"))
                .build();
    }

    @GameEventHandler(priority = HandlerPriority.HIGHEST, ignoreCancelled = true)
    public void playerDamage(EntityDamageEvent event) {

        if (!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();

        IPlayerWW playerWW = game.getPlayerWW(player.getUniqueId()).orElse(null);

        if (playerWW == null) return;

        if (!this.game.isState(StateGame.GAME)) {
            return;
        }

        if (!playerWW.isState(StatePlayer.ALIVE)) return;

        // Seulement quand ce coup fait passer le joueur sous 3♥, sans le tuer
        double healthAfter = playerWW.getHealth() - event.getFinalDamage();
        if (playerWW.getHealth() < 6 || healthAfter >= 6 || healthAfter <= 0) return;

        if (playerWW.equals(getPlayerWW())) {

            MireUnderThreeHeartsEvent event1 = new MireUnderThreeHeartsEvent(this.getPlayerWW());

            GameEvents.call(event1);

            if (!event1.isCancelled()) {
                playerWW.addPlayerAbsorptionHealth(2);
            } else {
                this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
            }

        } else if (getPlayerWW().distance(playerWW) <
                   game.getConfig().getValue(IntValueBase.MIRE_DISTANCE)) {

            MireNearbyPlayerUnderThreeHeartEvent event1 = new MireNearbyPlayerUnderThreeHeartEvent(this.getPlayerWW(), playerWW);

            GameEvents.call(event1);

            if (!event1.isCancelled()) {
                getPlayerWW().sendMessageWithKey(Prefix.ORANGE, "werewolf.roles.mire.warning_death",
                        Formatter.number(game.getConfig().getValue(IntValueBase.MIRE_DISTANCE)));
            } else {
                this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
            }
        }

    }

    @GameEventHandler
    public void eatGoldenApple(PlayerItemConsumeEvent event) {
        if (!event.getItem().getType().equals(Material.GOLDEN_APPLE)) return;

        if (!event.getPlayer().getUniqueId().equals(getPlayerUUID())) return;

        List<IPlayerWW> playerWWS = Bukkit.getOnlinePlayers()
                .stream()
                .map(Entity::getUniqueId)
                .map(game::getPlayerWW)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .filter(playerWW -> playerWW.isState(StatePlayer.ALIVE))
                .sorted(Comparator.comparingDouble(value -> value.getHealth() / value.getMaxHealth()))
                .collect(Collectors.toList());

        if (playerWWS.isEmpty()) {
            getPlayerWW().sendMessageWithKey(Prefix.ORANGE, "werewolf.roles.mire.all_full",
                    Formatter.number(game.getConfig().getValue(IntValueBase.MIRE_DISTANCE)));
        } else {
            IPlayerWW playerWW = playerWWS.get(0);
            MireEatGappleEvent event1 = new MireEatGappleEvent(this.getPlayerWW(), playerWW);

            GameEvents.call(event1);

            if (!event1.isCancelled()) {
                getPlayerWW().sendMessageWithKey(Prefix.ORANGE, "werewolf.roles.mire.min_health",
                        Formatter.player(playerWW.getName()));
            }
        }
    }

    @Override
    public void recoverPower() {

    }
}
