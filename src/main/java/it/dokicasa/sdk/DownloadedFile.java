package it.dokicasa.sdk;

import it.dokicasa.sdk.internal.StreamCopier;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * File scaricato (PDF, XLSX...).
 *
 * <ul>
 *   <li>Scaricato su file o OutputStream: {@link #path()} e {@link #bytes()} dicono dove e quanto,
 *       {@link #body()} e' null.</li>
 *   <li>Senza destinazione: {@link #body()} e' lo stream della risposta, da leggere o salvare con
 *       {@link #saveTo(Path)}; va chiuso (try-with-resources).</li>
 * </ul>
 */
public final class DownloadedFile implements AutoCloseable {
    private final String contentType;
    private final String filename;
    private final InputStream body;
    private final Path path;
    private final Long bytes;
    private boolean consumed;

    public DownloadedFile(String contentType, String filename, InputStream body, Path path, Long bytes) {
        this.contentType = contentType;
        this.filename = filename;
        this.body = body;
        this.path = path;
        this.bytes = bytes;
    }

    /** Content-Type della risposta, o null. */
    public String contentType() {
        return contentType;
    }

    /** Nome del file dal server (Content-Disposition, ripulito da eventuali percorsi), o null. */
    public String filename() {
        return filename;
    }

    /** Stream della risposta (solo senza destinazione), altrimenti null. */
    public InputStream body() {
        return body;
    }

    /** Dove e' stato scritto il file (solo con destinazione su file), altrimenti null. */
    public Path path() {
        return path;
    }

    /** Byte scritti, o la lunghezza dichiarata dal server se ancora da leggere (null se ignota). */
    public Long bytes() {
        return bytes;
    }

    /** Tutto il contenuto in memoria (solo per file piccoli; meglio saveTo). */
    public synchronized byte[] contents() {
        try {
            if (body == null) {
                if (path != null && Files.isRegularFile(path)) {
                    return Files.readAllBytes(path);
                }
                throw new IllegalStateException("Il file e' gia' stato scritto su uno stream: il contenuto non e' piu' qui");
            }
            ensureNotConsumed();
            consumed = true;
            try (InputStream in = body) {
                return in.readAllBytes();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Copia lo stream su un file o in una cartella esistente (si usa {@link #filename()}), a blocchi.
     * Restituisce i byte scritti.
     */
    public synchronized long saveTo(Path to) {
        if (body == null) {
            throw new IllegalStateException("Il file e' gia' stato salvato" + (path != null ? " in " + path : ""));
        }
        ensureNotConsumed();
        consumed = true;
        try (InputStream in = body) {
            return StreamCopier.copy(in, StreamCopier.target(to, filename), null);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Copia lo stream su un OutputStream (che resta aperto). Restituisce i byte scritti. */
    public synchronized long saveTo(OutputStream to) {
        if (body == null) {
            throw new IllegalStateException("Il file e' gia' stato salvato" + (path != null ? " in " + path : ""));
        }
        ensureNotConsumed();
        consumed = true;
        try (InputStream in = body) {
            return StreamCopier.copy(in, to, null);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void ensureNotConsumed() {
        if (consumed) {
            throw new IllegalStateException("Lo stream del file e' gia' stato letto");
        }
    }

    /** Chiude lo stream della risposta, se c'e'. */
    @Override
    public void close() {
        if (body != null) {
            try {
                body.close();
            } catch (IOException ignored) {
                // niente da fare
            }
        }
    }
}
