package fr.ph1lou.werewolfplugin.statistiks;

import com.google.common.collect.Sets;
import com.google.common.primitives.Primitives;
import fr.ph1lou.werewolfapi.annotations.GameEventHandler;
import fr.ph1lou.werewolfapi.annotations.SpyEvent;
import fr.ph1lou.werewolfapi.annotations.TellableStoryEvent;
import fr.ph1lou.werewolfapi.annotations.statistics.StatisticsEvent;
import fr.ph1lou.werewolfapi.annotations.statistics.StatisticsExtraInfo;
import fr.ph1lou.werewolfapi.annotations.statistics.StatisticsExtraInt;
import fr.ph1lou.werewolfapi.annotations.statistics.StatisticsPlayer;
import fr.ph1lou.werewolfapi.annotations.statistics.StatisticsTarget;
import fr.ph1lou.werewolfapi.annotations.statistics.StatisticsTargets;
import fr.ph1lou.werewolfapi.enums.HandlerPriority;
import fr.ph1lou.werewolfapi.events.game.actionablestory.ActionableStoryEvent;
import fr.ph1lou.werewolfapi.events.game.game_cycle.StartEvent;
import fr.ph1lou.werewolfapi.events.game.game_cycle.StopEvent;
import fr.ph1lou.werewolfapi.events.game.game_cycle.WinEvent;
import fr.ph1lou.werewolfapi.events.game.spy.SpyInfoEvent;
import fr.ph1lou.werewolfapi.game.WereWolfAPI;
import fr.ph1lou.werewolfapi.platform.GameEvents;
import fr.ph1lou.werewolfapi.platform.GameServer;
import fr.ph1lou.werewolfapi.player.interfaces.IPlayerWW;
import fr.ph1lou.werewolfapi.statistics.impl.GameReview;
import fr.ph1lou.werewolfapi.statistics.impl.RegisteredAction;
import fr.ph1lou.werewolfplugin.Main;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.Nullable;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

@SuppressWarnings("unchecked")
public class StatisticsEvents implements Listener {
    public static final String DEBUG = "werewolf.debug";
    private final Main main;
    private UUID serverUUID;

    @Nullable
    private GameReview currentGameReview;

    public StatisticsEvents(Main main) {
        this.main = main;

        try {
            serverUUID = UUID.fromString(Objects.requireNonNull(main.getConfig().getString("server_uuid")));
        } catch (Exception e) {
            serverUUID = UUID.randomUUID();
            main.getConfig().set("server_uuid", serverUUID);
        }

        main.getRegisterManager().getEventsClass()
                .forEach(eventClass -> {

                    // Accesseurs annotés de cet événement, cherchés au premier appel seulement.
                    Map<Class<? extends Annotation>, Optional<Method>> accessors = new ConcurrentHashMap<>();

                    try {
                        Bukkit.getPluginManager().registerEvent(eventClass.getClazz(),
                                this,
                                EventPriority.MONITOR,
                                (ignored, event) -> {

                                    if (this.currentGameReview == null) {
                                        return;
                                    }
                                    StatisticsEvent statisticsEvent = eventClass.getClazz().getAnnotation(StatisticsEvent.class);
                                    WereWolfAPI api = main.getWereWolfAPI();

                                    @Nullable IPlayerWW playerWW = getValue(IPlayerWW.class,
                                            eventClass.getClazz(),
                                            accessors,
                                            event,
                                            StatisticsPlayer.class);

                                    @Nullable String extraInfo = getValue(String.class,
                                            eventClass.getClazz(),
                                            accessors,
                                            event,
                                            StatisticsExtraInfo.class);

                                    @Nullable Integer extraInt = getValue(Integer.class,
                                            eventClass.getClazz(),
                                            accessors,
                                            event,
                                            StatisticsExtraInt.class);

                                    @Nullable IPlayerWW targetWW = getValue(IPlayerWW.class,
                                            eventClass.getClazz(),
                                            accessors,
                                            event,
                                            StatisticsTarget.class);

                                    @Nullable Set<IPlayerWW> targetsWW = targetWW != null ? Sets.newHashSet(targetWW) : getValue(Set.class,
                                            eventClass.getClazz(),
                                            accessors,
                                            event,
                                            StatisticsTargets.class);

                                    boolean tellableStory = eventClass.getClazz().getAnnotation(TellableStoryEvent.class) != null;
                                    boolean spyEvent = eventClass.getClazz().getAnnotation(SpyEvent.class) != null;


                                    this.currentGameReview
                                            .addRegisteredAction(new RegisteredAction(statisticsEvent.key(),
                                                    playerWW,
                                                    targetsWW,
                                                    api.getTimer(),
                                                    extraInfo,
                                                    extraInt)
                                                    .setActionableStory(tellableStory)
                                                    .setSpyEvent(spyEvent));

                                    if (tellableStory && playerWW != null) {
                                        GameEvents.call(new ActionableStoryEvent(playerWW, statisticsEvent.key()));
                                    }
                                    if (spyEvent && playerWW != null && targetsWW != null && !targetsWW.isEmpty()) {
                                        targetsWW.forEach(target -> GameEvents.call(new SpyInfoEvent(playerWW, target, statisticsEvent.key())));
                                    }

                                    if (eventClass.getClazz().isAssignableFrom(WinEvent.class)) {
                                        this.currentGameReview.end(main.getWereWolfAPI(), extraInfo, targetsWW);
                                        StatistiksUtils.saveGame(main, this.currentGameReview);
                                        this.currentGameReview = null;
                                    }
                                }, main, true);
                    } catch (Exception exception) {
                        GameServer.getLogger().log(Level.SEVERE, String.format("Error when register event %s", eventClass.getMetaDatas().key()), exception);
                    }
                });
    }

    @GameEventHandler(priority = HandlerPriority.MONITOR, ignoreCancelled = true)
    public void onGameStart(StartEvent event) {
        this.currentGameReview = new GameReview(main.getWereWolfAPI(), serverUUID);
    }

    @GameEventHandler(priority = HandlerPriority.MONITOR, ignoreCancelled = true)
    public void onGameStop(StopEvent event) {

        if (this.currentGameReview != null) {
            this.currentGameReview.end(event.getWereWolfAPI(), DEBUG, new HashSet<>());
            StatistiksUtils.saveGame(main, this.currentGameReview);
            this.currentGameReview = null;
        }
    }

    @Nullable
    public GameReview getGameReview() {
        return this.currentGameReview;
    }

    private <T> T getValue(Class<T> returnedClazz, Class<Event> eventClass, Map<Class<? extends Annotation>, Optional<Method>> accessors,
                           Event event, Class<? extends Annotation> annotationClass) {
        return accessors.computeIfAbsent(annotationClass, annotation -> Arrays.stream(eventClass.getMethods())
                        .filter(method -> method.getAnnotation(annotation) != null)
                        .findFirst())
                .map(method -> {
                    try {
                        Object object = method.invoke(event);

                        if (object == null) {
                            return null;
                        }
                        Class<?> objectClass = object.getClass();
                        if (objectClass.isPrimitive()) { // Handle Integer and int
                            objectClass = Primitives.wrap(objectClass);
                        }

                        if (returnedClazz.isInterface() &&
                            Arrays.stream(objectClass.getInterfaces())
                                    .anyMatch(aClass -> aClass.isAssignableFrom(returnedClazz))) {
                            return (T) object;
                        }

                        if (objectClass.isAssignableFrom(returnedClazz)) {
                            return (T) object;
                        }
                        GameServer.getLogger()
                                .warning(String
                                        .format("%s class has method %s annotated with %s but not returned %s",
                                                eventClass.getName(),
                                                method.getName(),
                                                annotationClass.getName(),
                                                returnedClazz.getName()));
                        return null;
                    } catch (IllegalAccessException |
                             InvocationTargetException e) {
                        GameServer.getLogger()
                                .warning(String
                                        .format("%s class has method %s annotated with %s but not callable with no arg",
                                                eventClass.getName(),
                                                method.getName(),
                                                annotationClass.getName()));
                        return null;
                    }
                })
                .orElse(null);
    }
}
