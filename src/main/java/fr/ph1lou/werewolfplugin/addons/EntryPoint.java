package fr.ph1lou.werewolfplugin.addons;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Compteurs d'une méthode d'un addon, pendant une partie.
 */
final class EntryPoint {

    final ClassLoader loader;
    final String name;
    final AtomicInteger slowCalls = new AtomicInteger();
    final Set<String> errorTypes = new HashSet<>();
    int errors = 0;
    boolean suspensionAnnounced = false;
    volatile int consecutiveErrors = 0;
    volatile boolean suspended = false;
    volatile long suspendedUntil = 0;
    // Fil principal seulement
    long nanosThisSecond = 0;
    long lastNanos = 0;

    EntryPoint(ClassLoader loader, String name) {
        this.loader = loader;
        this.name = name;
    }

    void succeeded() {
        if (this.consecutiveErrors != 0) {
            this.consecutiveErrors = 0;
            this.suspended = false;
        }
    }

    synchronized void reset() {
        this.slowCalls.set(0);
        this.errorTypes.clear();
        this.errors = 0;
        this.suspensionAnnounced = false;
        this.consecutiveErrors = 0;
        this.suspended = false;
        this.nanosThisSecond = 0;
    }
}
