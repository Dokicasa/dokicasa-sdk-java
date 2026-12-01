package it.dokicasa.sdk.support;

import java.util.ArrayList;
import java.util.List;
import java.util.function.LongConsumer;

/**
 * Tempo finto: sleep() fa avanzare l'orologio senza aspettare davvero.
 */
public final class FakeClock {
    private static final long START = 1_000_000L;

    public volatile long now = START;
    public final List<Long> sleeps = new ArrayList<>();
    /** Chiamata a ogni pausa (es. per annullare a meta' attesa). */
    public LongConsumer onSleep;

    public void sleep(long ms) {
        sleeps.add(ms);
        now += ms;
        if (onSleep != null) {
            onSleep.accept(ms);
        }
    }

    public long now() {
        return now;
    }

    public long elapsed() {
        return now - START;
    }
}
