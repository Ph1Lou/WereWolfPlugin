package fr.ph1lou.werewolfplugin.scenarios;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.IntValue;
import fr.ph1lou.werewolfapi.annotations.Scenario;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.ScenarioBase;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.listeners.impl.ListenerWerewolf;
import fr.ph1lou.werewolfapi.platform.GameBlock;
import fr.ph1lou.werewolfapi.platform.events.EntityDropsEvent;
import fr.ph1lou.werewolfapi.platform.events.LeavesDecayingEvent;
import fr.ph1lou.werewolfapi.platform.events.PlayerBreakBlockEvent;


@Scenario(key = ScenarioBase.VANILLA_PLUS, defaultValue = true,
        configValues = {
                @IntValue(key = IntValueBase.FLINT_RATE, defaultValue = 10, meetUpValue = 0, step = 5,
                        item = UniversalMaterial.FLINT),
                @IntValue(key = IntValueBase.PEARL_RATE, defaultValue = 30,
                        meetUpValue = 0,
                        step = 5, item = UniversalMaterial.ENDER_PEARL),
                @IntValue(key = IntValueBase.APPLE_RATE, defaultValue = 2, meetUpValue = 0, step = 1, item = UniversalMaterial.APPLE)})
public class VanillaPlus extends ListenerWerewolf {

    public VanillaPlus(WereWolfAPI main) {
        super(main);
    }

    @GameEventHandler
    private void onGravelBreak(PlayerBreakBlockEvent event) {

        GameBlock block = event.getBlock();

        if (!block.is(UniversalMaterial.GRAVEL)) return;

        block.setType(UniversalMaterial.AIR);

        if (Math.random() * 100 < this.getGame().getConfig().getValue(IntValueBase.FLINT_RATE)) {
            block.getWorld().dropItem(block.getCenter(), UniversalMaterial.FLINT.getStack());
        } else {
            block.getWorld().dropItemNaturally(block.getPosition(), UniversalMaterial.GRAVEL.getStack());
        }
    }

    @GameEventHandler
    public void onLeaveDecay(LeavesDecayingEvent event) {

        GameBlock block = event.getBlock();
        block.setType(UniversalMaterial.AIR);

        if (Math.random() * 100 < this.getGame().getConfig().getValue(IntValueBase.APPLE_RATE)) {
            block.getWorld().dropItemNaturally(block.getPosition(), UniversalMaterial.APPLE.getStack());
        }
    }

    @GameEventHandler
    public void onEnderManDeath(EntityDropsEvent event) {

        if (!event.getEntityName().equals("ENDERMAN")) return;

        event.clearDrops();

        if (Math.random() * 100 < this.getGame().getConfig().getValue(IntValueBase.PEARL_RATE)) {
            event.addDrop(UniversalMaterial.ENDER_PEARL.getStack());
        }
    }
}
