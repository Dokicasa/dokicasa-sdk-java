package it.dokicasa.sdk;

/**
 * Pausa tra un tentativo e l'altro e tra un controllo e l'altro. Di default {@code Thread.sleep};
 * nei test si sostituisce con un orologio finto.
 */
@FunctionalInterface
public interface Sleeper {
    /** Pausa standard basata su {@link Thread#sleep(long)}. */
    Sleeper SYSTEM = ms -> {
        if (ms > 0) {
            Thread.sleep(ms);
        }
    };

    void sleep(long ms) throws InterruptedException;
}
