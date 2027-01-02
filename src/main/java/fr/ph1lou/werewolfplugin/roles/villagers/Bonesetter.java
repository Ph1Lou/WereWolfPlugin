package fr.ph1lou.werewolfplugin.roles.villagers;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.IntValue;
import fr.ph1lou.werewolfapi.annotations.RequireAbility;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Aura;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.events.roles.bonesetter.BonesetterHealEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.role.impl.RoleImpl;
import fr.ph1lou.werewolfapi.role.interfaces.IAffectedPlayers;
import fr.ph1lou.werewolfapi.role.interfaces.ILimitedUse;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@Role(key = RoleBase.BONESETTER,
        defaultAura = Aura.LIGHT,
        category = Category.VILLAGER,
        attribute = RoleAttribute.VILLAGER,
        configValues = {@IntValue(key = IntValueBase.BONESETTER_HEALTH_THRESHOLD,
                defaultValue = 8, meetUpValue = 8, step = 2, item = UniversalMaterial.RED_DYE),
                @IntValue(key = IntValueBase.BONESETTER_REGEN_DURATION,
                        defaultValue = 150, meetUpValue = 150, step = 25, item = UniversalMaterial.CLOCK),
                @IntValue(key = IntValueBase.BONESETTER_REGEN_AMPLIFIER,
                        defaultValue = 1, meetUpValue = 1, step = 1, item = UniversalMaterial.GOLDEN_APPLE),
                @IntValue(key = IntValueBase.BONESETTER_BONUS_HEALTH,
                        defaultValue = 2, meetUpValue = 2, step = 1, item = UniversalMaterial.APPLE)})
public class Bonesetter extends RoleImpl implements IAffectedPlayers, ILimitedUse {
    private final List<IPlayerWW> affectedPlayers = new ArrayList<>();
    private final List<IPlayerWW> alreadyUsed = new ArrayList<>();
    private int use = 0;

    public Bonesetter(WereWolfAPI game, IPlayerWW playerWW) {
        super(game, playerWW);
    }

    @Override
    public @NotNull String getDescription() {
        return new DescriptionBuilder(this.game, this)
                .setDescription(this.game.translate("werewolf.roles.bonesetter.description"))
                .setCommand(game.translate("werewolf.roles.bonesetter.command_description"))
                .build();
    }

    @Override
    public void recoverPower() {

    }

    @GameEventHandler(ignoreCancelled = true)
    @RequireAbility
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();

        IPlayerWW playerWW = game.getPlayerWW(player.getUniqueId()).orElse(null);

        if (playerWW == null) return;

        if (!affectedPlayers.contains(playerWW)) return;

        if (!game.isState(StateGame.GAME)) {
            return;
        }

        if (!playerWW.isState(StatePlayer.ALIVE)) return;

        if (playerWW.getHealth() - event.getFinalDamage() > game.getConfig().getValue(IntValueBase.BONESETTER_HEALTH_THRESHOLD)) return;

        BonesetterHealEvent bonesetterHealEvent = new BonesetterHealEvent(getPlayerWW(), playerWW);
        GameEvents.call(bonesetterHealEvent);
        if (!bonesetterHealEvent.isCancelled()) {
            //25 ticks = 1/2 heart
            playerWW.addPotionModifier(PotionModifier.add(UniversalPotionEffectType.REGENERATION, game.getConfig().getValue(IntValueBase.BONESETTER_REGEN_DURATION), game.getConfig().getValue(IntValueBase.BONESETTER_REGEN_AMPLIFIER), getKey()));
            getPlayerWW().sendMessageWithKey(Prefix.YELLOW, "werewolf.roles.bonesetter.activate");
            affectedPlayers.remove(playerWW);
        }
    }

    @GameEventHandler
    public void onConsume(PlayerItemConsumeEvent event) {
        if (!event.getPlayer().getUniqueId().equals(getPlayerUUID())) return;

        if (event.getItem().getType().equals(Material.GOLDEN_APPLE)) {
            getPlayerWW().addPlayerHealth(game.getConfig().getValue(IntValueBase.BONESETTER_BONUS_HEALTH));
        }
    }


    @Override
    public void addAffectedPlayer(IPlayerWW iPlayerWW) {
        this.affectedPlayers.add(iPlayerWW);
        this.alreadyUsed.add(iPlayerWW);
    }

    @Override
    public void removeAffectedPlayer(IPlayerWW iPlayerWW) {
        this.affectedPlayers.remove(iPlayerWW);
    }

    @Override
    public void clearAffectedPlayer() {
        this.affectedPlayers.clear();
    }

    @Override
    public List<? extends IPlayerWW> getAffectedPlayers() {
        return this.affectedPlayers;
    }

    @Override
    public int getUse() {
        return use;
    }

    @Override
    public void setUse(int i) {
        use = i;
    }

    public List<IPlayerWW> getAlreadyUsed() {
        return alreadyUsed;
    }
}
