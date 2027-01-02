package fr.ph1lou.werewolfplugin.addons;

import fr.ph1lou.werewolfapi.addons.IAddonGuard;
import org.bukkit.event.Event;
import org.bukkit.event.EventException;
import org.bukkit.event.Listener;
import org.bukkit.plugin.EventExecutor;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;

/**
 * Exécute le code des addons sans le laisser interrompre la partie : une erreur est attribuée à l'addon,
 * écrite une fois avec sa pile d'appels, puis seulement comptée.
 *
 * <p>Le compte se fait par « point d'entrée » : une méthode d'une classe ({@code MonRole#onDamage}). Un point
 * d'entrée qui échoue un grand nombre de fois d'affilée est suspendu quelque temps, puis réessayé. Le reste de
 * l'addon continue de fonctionner.</p>
 *
 * <p>Le code du plugin officiel passe aussi par {@link #run}, mais n'est ni chronométré ni suspendu.</p>
 */
public final class AddonGuard implements IAddonGuard {

    private static final long SECOND = 1_000_000_000L;
    private static final long MILLISECOND = 1_000_000L;
    private static final int MAX_ERROR_TYPES = 10;
    private static final Pattern LAMBDA = Pattern.compile("\\$\\$Lambda[^#]*");

    private static AddonGuard instance;

    private final Logger logger;
    private final Set<ClassLoader> trusted;
    private final int errorsBeforeSuspension;
    private final long suspension;
    private final long slowCall;
    private final long slowSecond;
    private final BiConsumer<String, String> onSuspension;
    private final Thread mainThread = Thread.currentThread();

    private final Map<ClassLoader, String> addonNames = new ConcurrentHashMap<>();
    private final Map<String, EntryPoint> entryPoints = new ConcurrentHashMap<>();
    private final Map<String, Integer> slowSeconds = new ConcurrentHashMap<>();
    // Temps des appels imbriqués dans l'appel en cours, sur le fil principal : il n'est compté qu'une fois.
    private long nested = 0;
    private long lastTick = System.nanoTime();

    /**
     * @param trusted                chargeurs des classes qui ne viennent pas d'un addon
     * @param errorsBeforeSuspension erreurs d'affilée avant suspension, 0 pour ne jamais suspendre
     * @param suspensionSeconds      durée d'une suspension
     * @param slowCallMs             durée d'un appel jugée trop longue, 0 pour ne pas avertir
     * @param slowSecondMs           temps par seconde jugé excessif pour un addon, 0 pour ne pas avertir
     * @param onSuspension           reçoit l'addon et le point d'entrée, à la première suspension de la partie
     */
    public AddonGuard(Logger logger, Set<ClassLoader> trusted, int errorsBeforeSuspension, int suspensionSeconds,
                      int slowCallMs, int slowSecondMs, BiConsumer<String, String> onSuspension) {
        this.logger = logger;
        this.trusted = trusted;
        this.errorsBeforeSuspension = errorsBeforeSuspension;
        this.suspension = suspensionSeconds * SECOND;
        this.slowCall = slowCallMs * MILLISECOND;
        this.slowSecond = slowSecondMs * MILLISECOND;
        this.onSuspension = onSuspension;
        instance = this;
    }

    public static AddonGuard get() {
        return instance;
    }

    public void setAddonName(Class<?> mainClass, String name) {
        this.addonNames.put(mainClass.getClassLoader(), name);
    }

    @Override
    public boolean isAddon(Class<?> clazz) {
        ClassLoader loader = clazz.getClassLoader();
        return loader != null && !this.trusted.contains(loader);
    }

    /**
     * Exécute une action sans jamais lever d'exception.
     *
     * @param owner  classe responsable de l'action
     * @param method ce qui est appelé, pour les messages
     * @return {@code false} si l'action a échoué ou est suspendue
     */
    public boolean run(Class<?> owner, String method, Action action) {

        if (this.isAddon(owner)) {
            return this.call(this.entryPoint(owner, method), action);
        }

        try {
            action.run();
            return true;
        } catch (Throwable throwable) {
            this.logger.log(Level.SEVERE, String.format("[WereWolfPlugin] Error in %s#%s", owner.getName(), method),
                    cause(throwable));
            return false;
        }
    }

    @Override
    public EventExecutor guard(Listener listener, Method handler, EventExecutor executor) {

        if (!this.isAddon(listener.getClass())) {
            return executor;
        }

        EntryPoint entryPoint = this.entryPoint(listener.getClass(), handler.getName());
        Class<?> parameter = handler.getParameterTypes()[0];
        // Une vue de platform.events n'est pas un événement Bukkit : c'est l'exécuteur qui la construit et la filtre.
        Class<?> eventClass = Event.class.isAssignableFrom(parameter) ? parameter : Event.class;

        return (target, event) -> {
            // Bukkit transmet aussi les événements voisins, qui partagent la même HandlerList.
            if (eventClass.isInstance(event)) {
                this.call(entryPoint, () -> executor.execute(target, event));
            }
        };
    }

    @Override
    public Runnable guard(Runnable task) {

        if (!this.isAddon(task.getClass())) {
            return task;
        }

        EntryPoint entryPoint = this.entryPoint(task.getClass(), "task");

        return () -> this.call(entryPoint, task::run);
    }

    private EntryPoint entryPoint(Class<?> owner, String method) {
        return this.entryPoints.computeIfAbsent(owner.getName() + "#" + method,
                key -> new EntryPoint(owner.getClassLoader(), LAMBDA.matcher(key).replaceFirst("")));
    }

    private boolean call(EntryPoint entryPoint, Action action) {

        long start = System.nanoTime();

        if (entryPoint.suspended && start - entryPoint.suspendedUntil < 0) {
            return false;
        }

        boolean onMainThread = Thread.currentThread() == this.mainThread;
        long outerNested = this.nested;

        if (onMainThread) {
            this.nested = 0;
        }

        try {
            action.run();
            entryPoint.succeeded();
            return true;
        } catch (Throwable throwable) {
            this.failed(entryPoint, cause(throwable));
            return false;
        } finally {
            long elapsed = System.nanoTime() - start;
            long own = elapsed;

            if (onMainThread) {
                own -= this.nested;
                this.nested = outerNested + elapsed;
                entryPoint.nanosThisSecond += own;
            }
            if (this.slowCall > 0 && own > this.slowCall) {
                this.slow(entryPoint, own);
            }
        }
    }

    private void failed(EntryPoint entryPoint, Throwable throwable) {

        String addon = this.addonName(entryPoint.loader);
        int total;
        boolean newError;
        boolean firstSuspension = false;

        synchronized (entryPoint) {
            total = ++entryPoint.errors;
            newError = entryPoint.errorTypes.size() < MAX_ERROR_TYPES
                    && entryPoint.errorTypes.add(throwable.getClass().getName());

            if (this.errorsBeforeSuspension > 0 && ++entryPoint.consecutiveErrors >= this.errorsBeforeSuspension) {
                entryPoint.suspendedUntil = System.nanoTime() + this.suspension;
                entryPoint.suspended = true;
                firstSuspension = !entryPoint.suspensionAnnounced;
                entryPoint.suspensionAnnounced = true;
            }
        }

        if (newError) {
            this.logger.log(Level.SEVERE, String.format("[WereWolfPlugin] Error in addon %s, in %s. "
                    + "The game goes on without it; the same error will only be counted from now on.",
                    addon, entryPoint.name), throwable);
        } else if (isPowerOfTen(total)) {
            this.logger.warning(String.format("[WereWolfPlugin] Addon %s: %d errors in %s since the start of the game",
                    addon, total, entryPoint.name));
        }

        if (firstSuspension) {
            this.logger.warning(String.format("[WereWolfPlugin] Addon %s: %s failed %d times in a row. "
                            + "It is suspended, and retried every %d seconds",
                    addon, entryPoint.name, this.errorsBeforeSuspension, this.suspension / SECOND));
            this.onSuspension.accept(addon, entryPoint.name);
        }
    }

    private void slow(EntryPoint entryPoint, long nanos) {
        int count = entryPoint.slowCalls.incrementAndGet();
        if (isWorthWarning(count)) {
            this.logger.warning(String.format("[WereWolfPlugin] Addon %s: %s took %d ms (slow call number %d of the game). "
                            + "A server tick lasts 50 ms",
                    this.addonName(entryPoint.loader), entryPoint.name, nanos / MILLISECOND, count));
        }
    }

    /**
     * À appeler environ une fois par seconde : avertit si un addon occupe une part excessive du fil principal,
     * même avec des appels très courts.
     */
    public void tick() {

        long now = System.nanoTime();
        double seconds = Math.max(1, (now - this.lastTick) / (double) SECOND);
        this.lastTick = now;

        Map<ClassLoader, Long> totals = null;
        Map<ClassLoader, EntryPoint> worsts = null;

        for (EntryPoint entryPoint : this.entryPoints.values()) {
            long nanos = entryPoint.nanosThisSecond;
            if (nanos == 0) {
                continue;
            }
            entryPoint.nanosThisSecond = 0;
            entryPoint.lastNanos = nanos;
            if (totals == null) {
                totals = new HashMap<>();
                worsts = new HashMap<>();
            }
            totals.merge(entryPoint.loader, nanos, Long::sum);
            worsts.merge(entryPoint.loader, entryPoint, (a, b) -> a.lastNanos >= b.lastNanos ? a : b);
        }

        if (totals == null || this.slowSecond <= 0) {
            return;
        }

        for (Map.Entry<ClassLoader, Long> total : totals.entrySet()) {
            long perSecond = (long) (total.getValue() / seconds);
            if (perSecond <= this.slowSecond) {
                continue;
            }
            String addon = this.addonName(total.getKey());
            if (isWorthWarning(this.slowSeconds.merge(addon, 1, Integer::sum))) {
                this.logger.warning(String.format("[WereWolfPlugin] Addon %s uses %d ms per second of the main thread, mostly in %s",
                        addon, perSecond / MILLISECOND, worsts.get(total.getKey()).name));
            }
        }
    }

    /**
     * Nouvelle partie : les compteurs repartent de zéro et les suspensions sont levées.
     */
    public void reset() {
        this.entryPoints.values().forEach(EntryPoint::reset);
        this.slowSeconds.clear();
    }

    private String addonName(ClassLoader loader) {
        return this.addonNames.getOrDefault(loader, "(unknown)");
    }

    private static Throwable cause(Throwable throwable) {
        Throwable result = throwable;
        while ((result instanceof InvocationTargetException || result instanceof EventException)
                && result.getCause() != null) {
            result = result.getCause();
        }
        return result;
    }

    private static boolean isPowerOfTen(int count) {
        int value = count;
        while (value >= 10 && value % 10 == 0) {
            value /= 10;
        }
        return value == 1;
    }

    /** 3, 30, 300... : un ralentissement isolé du serveur n'accuse pas l'addon. */
    private static boolean isWorthWarning(int count) {
        return count % 3 == 0 && isPowerOfTen(count / 3);
    }

    @FunctionalInterface
    public interface Action {
        void run() throws Throwable;
    }
}
