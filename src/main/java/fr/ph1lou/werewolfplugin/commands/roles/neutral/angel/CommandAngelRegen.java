package fr.ph1lou.werewolfplugin.commands.roles.neutral.angel;

import fr.ph1lou.werewolfapi.annotations.RoleCommand;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.RoleBase;
import fr.ph1lou.werewolfapi.commands.CommandContext;
import fr.ph1lou.werewolfapi.commands.IParameterizedCommandRole;
import fr.ph1lou.werewolfapi.enums.AngelForm;
import fr.ph1lou.werewolfapi.enums.UniversalPotionEffectType;
import fr.ph1lou.werewolfapi.events.roles.angel.RegenerationEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.platform.OnlinePlayer;
import fr.ph1lou.werewolfapi.player.impl.PotionModifier;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.role.interfaces.IAffectedPlayers;
import fr.ph1lou.werewolfapi.role.interfaces.ILimitedUse;
import fr.ph1lou.werewolfplugin.roles.neutrals.Angel;

@RoleCommand(key = "werewolf.roles.guardian_angel.command",
        roleKeys = {RoleBase.ANGEL, RoleBase.GUARDIAN_ANGEL},
        argNumbers = 0,
        requiredLimitedUse = 1)
public class CommandAngelRegen implements IParameterizedCommandRole {

    @Override
    public void execute(WereWolfAPI game, IPlayerWW playerWW, CommandContext commandContext) {

        if (playerWW == null) return;

        Angel guardianAngel = (Angel) playerWW.getRole();

        if (!guardianAngel.isChoice(AngelForm.GUARDIAN_ANGEL)) {
            playerWW.sendMessageWithKey(Prefix.RED, "werewolf.check.state_player");
            return;
        }


        if (((IAffectedPlayers) guardianAngel)
                .getAffectedPlayers().isEmpty()) {
            playerWW.sendMessageWithKey(Prefix.RED, "werewolf.roles.guardian_angel.no_protege");
            return;
        }

        IPlayerWW playerWW1 = ((IAffectedPlayers) guardianAngel).getAffectedPlayers().get(0);

        OnlinePlayer playerProtected = GameServer.getPlayer(playerWW1.getUUID());

        if (playerProtected == null) {
            playerWW.sendMessageWithKey(Prefix.RED, "werewolf.roles.guardian_angel.disconnected_protege");
            return;
        }


        // Spec : seulement si le protégé passe sous 4♥
        if (playerWW1.getHealth() >= 8) {
            playerWW.sendMessageWithKey(Prefix.RED, "werewolf.roles.guardian_angel.protege_healthy");
            return;
        }

        guardianAngel.setUse(guardianAngel.getUse() + 1);

        RegenerationEvent event = new RegenerationEvent(playerWW, ((IAffectedPlayers) guardianAngel)
                .getAffectedPlayers().get(0));

        GameEvents.call(event);

        if (event.isCancelled()) {
            playerWW.sendMessageWithKey(Prefix.RED, "werewolf.check.cancel");
            return;
        }

        playerWW1.addPotionModifier(PotionModifier.add(UniversalPotionEffectType.REGENERATION,
                60 * 20,
                0,
                playerWW.getRole().getKey()));

        playerWW1.sendMessageWithKey(Prefix.GREEN, "werewolf.roles.guardian_angel.get_regeneration");
        playerWW.sendMessageWithKey(
                Prefix.GREEN, "werewolf.roles.guardian_angel.perform",
                Formatter.number(1 - ((ILimitedUse) guardianAngel).getUse()));
    }
}
