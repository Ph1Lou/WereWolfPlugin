package fr.ph1lou.werewolfplugin.listeners;

import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.basekeys.Prefix;
import fr.ph1lou.werewolfapi.basekeys.TimerBase;
import fr.ph1lou.werewolfapi.enums.Day;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.enums.StateGame;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayEvent;
import fr.ph1lou.werewolfapi.events.game.day_cycle.DayWillComeEvent;
import fr.ph1lou.werewolfapi.events.game.day_cycle.NightEvent;
import fr.ph1lou.werewolfapi.events.roles.SelectionEndEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.player.utils.Formatter;
import fr.ph1lou.werewolfapi.utils.BukkitUtils;
import fr.ph1lou.werewolfapi.versions.VersionUtils;
import fr.ph1lou.werewolfplugin.game.GameManager;
import fr.ph1lou.werewolfplugin.statistiks.StatistiksUtils;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;


public class CycleListener implements Listener {

    private final GameManager game;

    public CycleListener(WereWolfAPI game) {
        this.game = (GameManager) game;
    }

    @GameEventHandler(priority = HandlerPriority.LOWEST)
    public void onDay(DayEvent event) {

        game.setDay(Day.DAY);
        game.setDayNumber(event.getNumber());

        if (game.isState(StateGame.END)) return;

        BukkitUtils.scheduleSyncDelayedTask(game, () -> GameEvents.call(new NightEvent(event.getNumber())), game.getConfig().getTimerValue(TimerBase.DAY_DURATION) * 20L);

        game.getMapManager().getWorld().setTime(23500);

        GameServer.broadcast(game.translate(Prefix.ORANGE, "werewolf.announcement.day",
                Formatter.number(event.getNumber())));
        groupSizeChange();


        long duration = game.getConfig().getTimerValue(TimerBase.POWER_DURATION);

        if (2L * game.getConfig().getTimerValue(TimerBase.DAY_DURATION)
                - duration > 0) {

            BukkitUtils.scheduleSyncDelayedTask(game, () -> GameEvents.call(new SelectionEndEvent()), duration * 20);

        }
    }

    @GameEventHandler(priority = HandlerPriority.LOWEST)
    public void onNight(NightEvent event) {

        long duration = game.getConfig().getTimerValue(TimerBase.DAY_DURATION)
                - 30;
        game.setDay(Day.NIGHT);
        game.setDayNumber(event.getNumber());

        if (game.isState(StateGame.END)) return;

        // Un message d'information une nuit sur deux, au milieu de la nuit.
        if (event.getNumber() % 2 == 0) {
            BukkitUtils.scheduleSyncDelayedTask(game, () -> {
                String message = StatistiksUtils.getMessage();
                if (!message.isEmpty()) {
                    GameServer.broadcast(message);
                }
            }, game.getConfig().getTimerValue(TimerBase.DAY_DURATION) * 10L);
        }

        game.getMapManager().getWorld().setTime(12000);

        GameServer.broadcast(game.translate(Prefix.YELLOW, "werewolf.announcement.night",
                Formatter.number(event.getNumber())));
        groupSizeChange();

        if (duration > 0) {
            BukkitUtils.scheduleSyncDelayedTask(game, () -> GameEvents.call(new DayWillComeEvent()), duration * 20);
        }

        BukkitUtils.scheduleSyncDelayedTask(game, () -> GameEvents.call(new DayEvent(event.getNumber() + 1)), (duration + 30) * 20);
    }

    /**
     * Spec : groupes de 5 au-dessus de 18 joueurs en vie, de 4 entre 18 et 12, de 3 en dessous de 12.
     *
     * @return le nombre de joueurs en vie à partir duquel la taille des groupes diminue
     */
    private static int getGroupLimit(int group) {
        switch (group) {
            case 5:
                return 18;
            case 4:
                return 11;
            default:
                return group * 3;
        }
    }

    public void groupSizeChange() {

        if (game.getGroup() > 3 && game.getPlayersCount() <= getGroupLimit(game.getGroup())) {
            game.setGroup(game.getGroup() - 1);

            Bukkit.getOnlinePlayers()
                    .forEach(player -> {
                        player.sendMessage(
                                game.translate(
                                        Prefix.ORANGE, "werewolf.commands.admin.group.group_change",
                                        Formatter.number(game.getGroup())));
                        VersionUtils.getVersionUtils().sendTitle(
                                player,
                                game.translate("werewolf.commands.admin.group.top_title"),
                                game.translate("werewolf.commands.admin.group.bot_title",
                                        Formatter.number(game.getGroup())),
                                20,
                                60,
                                20);
                    });
        }
    }
}
