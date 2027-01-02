package fr.ph1lou.werewolfplugin.roles.villagers;

import fr.ph1lou.werewolfapi.annotations.Configuration;
import fr.ph1lou.werewolfapi.annotations.ConfigurationBasic;
import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.IntValue;
import fr.ph1lou.werewolfapi.annotations.Role;
import fr.ph1lou.werewolfapi.basekeys.ConfigBase;
import fr.ph1lou.werewolfapi.basekeys.IntValueBase;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.enums.Category;
import fr.ph1lou.werewolfapi.enums.RoleAttribute;
import fr.ph1lou.werewolfapi.enums.StatePlayer;
import fr.ph1lou.werewolfapi.enums.UniversalMaterial;
import fr.ph1lou.werewolfapi.events.game.actionablestory.ActionableStoryEvent;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.events.roles.storyteller.StoryTellerEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.impl.RoleImpl;
import fr.ph1lou.werewolfapi.role.utils.DescriptionBuilder;
import fr.ph1lou.werewolfplugin.utils.EveryOtherDay;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;


@Role(key = RoleBase.STORY_TELLER,
        category = Category.VILLAGER, attribute = RoleAttribute.INFORMATION,
        configValues = @IntValue(key = IntValueBase.STORY_TELLER_DAY, defaultValue = 5, meetUpValue = 3, step = 1, item = UniversalMaterial.BED),
        configurations = @Configuration(config = @ConfigurationBasic(key = ConfigBase.STORY_TELLER_EVERY_OTHER_DAY, defaultValue = true)))
public class StoryTeller extends RoleImpl {

    private final EveryOtherDay everyOtherDay = new EveryOtherDay(ConfigBase.STORY_TELLER_EVERY_OTHER_DAY);

    private final Set<IPlayerWW> players = new HashSet<>();


    public StoryTeller(WereWolfAPI game, IPlayerWW playerWW) {
        super(game, playerWW);
    }

    @GameEventHandler
    public void onActionableStory(ActionableStoryEvent event) {
        players.add(event.getPlayer());
    }

    @GameEventHandler
    public void onDay(DayEvent event) {

        int firstDay = game.getConfig().getValue(IntValueBase.STORY_TELLER_DAY);

        // La première liste couvre elle aussi les deux derniers jours
        if (event.getNumber() == firstDay - 1 && game.getConfig().isConfigActive(ConfigBase.STORY_TELLER_EVERY_OTHER_DAY)) return;

        if (event.getNumber() >= firstDay) {

            if (this.everyOtherDay.skip(game, event.getNumber())) return;

            if (this.getPlayerWW().isState(StatePlayer.ALIVE)) {

                if (this.isAbilityEnabled()) {

                    if (!this.players.isEmpty()) {

                        StoryTellerEvent storyTellerEvent = new StoryTellerEvent(this.getPlayerWW(), this.players);

                        GameEvents.call(storyTellerEvent);

                        if (storyTellerEvent.isCancelled()) {
                            this.getPlayerWW().sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
                        } else {
                            this.getPlayerWW().sendMessageWithKey(Prefix.GREEN,
                                    "werewolf.roles.story_teller.players",
                                    Formatter.format("&players&", this.players.stream()
                                            .map(IPlayerWW::getName)
                                            .collect(Collectors.joining(", "))));
                        }
                    }
                }
            }
        }
        this.players.clear();
    }

    @Override
    public @NotNull String getDescription() {
        return new DescriptionBuilder(game, this)
                .setDescription(game.translate("werewolf.roles.story_teller.description",
                        Formatter.number(game.getConfig().getValue(IntValueBase.STORY_TELLER_DAY))))
                .setItems(game.translate("werewolf.roles.story_teller.items"))
                .build();
    }

    @Override
    public void recoverPower() {

    }
}
