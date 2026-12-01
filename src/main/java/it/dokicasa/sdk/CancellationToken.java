package it.dokicasa.sdk;

import it.dokicasa.sdk.exception.AbortException;

import java.util.function.BooleanSupplier;

/**
 * Annullamento cooperativo di un'attesa (l'equivalente Java di AbortSignal).
 *
 * <p>L'SDK controlla il token prima di ogni chiamata, durante le pause e a ogni blocco di un
 * download, e lancia {@link AbortException}. Una chiamata HTTP gia' partita non viene interrotta:
 * si ferma alla sua fine. Il token e' thread-safe: si puo' annullare da un altro thread.
 *
 * <pre>{@code
 * CancellationToken token = new CancellationToken();
 * executor.submit(() -> dk.scanner().wait(id, ScanOptions.builder().cancellation(token).build()));
 * // ... piu' tardi, da un altro thread
 * token.cancel("utente uscito");
 * }</pre>
 */
public final class CancellationToken {
    private volatile boolean cancelled;
    private volatile String reason;
    private final BooleanSupplier isCancelled;

    /** Token annullabile solo con {@link #cancel()}. */
    public CancellationToken() {
        this(null);
    }

    /**
     * @param isCancelled controllo esterno facoltativo (es. un flag in cache), chiamato a ogni verifica
     */
    public CancellationToken(BooleanSupplier isCancelled) {
        this.isCancelled = isCancelled;
    }

    public void cancel() {
        cancel(null);
    }

    public void cancel(String reason) {
        this.reason = reason;
        this.cancelled = true;
    }

    public boolean isCancelled() {
        if (!cancelled && isCancelled != null && isCancelled.getAsBoolean()) {
            cancelled = true;
        }
        return cancelled;
    }

    /**
     * @throws AbortException se annullato
     */
    public void throwIfCancelled() {
        if (isCancelled()) {
            throw new AbortException(reason != null ? reason : "Operazione annullata");
        }
    }
}
