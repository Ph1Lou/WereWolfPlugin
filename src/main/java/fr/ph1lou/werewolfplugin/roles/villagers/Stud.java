package fr.ph1lou.werewolfplugin.roles.villagers;


import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.RequireAbility;
import fr.ph1lou.werewolfapi.annotations.RequirePower;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.LoverBase;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.events.UpdateNameTagEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.FinalDeathEvent;
import fr.ph1lou.werewolfapi.events.game.life_cycle.SecondDeathEvent;
import fr.ph1lou.werewolfapi.events.roles.stud.StudLoverEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.lovers.ILover;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.role.impl.RoleImpl;
import fr.ph1lou.werewolfapi.role.interfaces.IPower;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfplugin.roles.lovers.LoverImpl;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;

@Role(key = RoleBase.STUD,
        category = Category.VILLAGER,
        attribute = RoleAttribute.HYBRID)
public class Stud extends RoleImpl implements IPower {
    private boolean power = true;

    public Stud(WereWolfAPI api, IPlayerWW playerWW) {
        super(api, playerWW);
    }


    @Override
    public @NotNull String getDescription() {
        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.stud.description"))
                .build();
    }


    @Override
    public void recoverPower() {

    }

    @GameEventHandler
    public void onDeath(FinalDeathEvent event) {

        if (!event.getPlayerWW().equals(getPlayerWW())) return;

        if (power) return;

        game.getConfig().addOneLover(LoverBase.LOVER); //pour rajouter dans la compo le couple à la mort du tombeur (puisque le couple du tombeur est pas affiché dans la compo)
    }

    @GameEventHandler(priority = HandlerPriority.LOWEST, ignoreCancelled = true)
    @RequireAbility
    @RequirePower
    public void onSecondDeathEvent(SecondDeathEvent event) {

        if (!getPlayerWW().equals(event.getPlayerWW())) return;

        Optional<IPlayerWW> killerWW = getPlayerWW().getLastKiller();

        if (!killerWW.isPresent()) return;

        if (!killerWW.get().isState(StatePlayer.ALIVE)) return;

        for (ILover lover : getPlayerWW().getLovers()) {
            if (lover.getLovers().contains(killerWW.get())) return;
        }

        GameEvents.call(new StudLoverEvent(getPlayerWW(), killerWW.get()));
        GameEvents.call(new UpdateNameTagEvent(this.getPlayerWW()));
        GameEvents.call(new UpdateNameTagEvent(killerWW.get()));

        setPower(false);

        LoverImpl loverImpl = new LoverImpl(game, new ArrayList<>(Arrays.asList(getPlayerWW(), killerWW.get())));

        game.getLoversManager().addLover(loverImpl);
        BukkitUtils.registerListener(loverImpl);
        loverImpl.announceLovers();

        event.setCancelled(true);

        game.resurrection(getPlayerWW());
    }

    @Override
    public void setPower(boolean power) {
        this.power = power;
    }

    @Override
    public boolean hasPower() {
        return power;
    }
}
