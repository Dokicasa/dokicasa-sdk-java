package it.dokicasa.sdk.internal;

import it.dokicasa.sdk.CancellationToken;
import it.dokicasa.sdk.exception.DokicasaException;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Copia a blocchi da uno stream a un file o a un OutputStream.
 *
 * <p>Uso interno: non fa parte dell'API pubblica.
 */
public final class StreamCopier {
    private static final int CHUNK = 65536;

    /** Nome usato quando il server non manda il nome del file. */
    public static final String DEFAULT_FILENAME = "documento.pdf";

    private StreamCopier() {
    }

    /**
     * Percorso finale: se {@code to} e' una cartella esistente ci si aggiunge il nome del file.
     */
    public static Path target(Path to, String filename) {
        if (to == null) {
            throw new IllegalArgumentException("Destinazione non valida: serve un percorso o un OutputStream");
        }
        return Files.isDirectory(to) ? to.resolve(filename != null ? filename : DEFAULT_FILENAME) : to;
    }

    /** Scrive lo stream su file (cancellandolo se la copia non riesce). Restituisce i byte scritti. */
    public static long copy(InputStream from, Path path, CancellationToken cancellation) {
        OutputStream out;
        try {
            out = Files.newOutputStream(path);
        } catch (IOException e) {
            throw new DokicasaException(String.format("Impossibile scrivere il file %s", path), "WRITE_ERROR", e);
        }
        try {
            long bytes;
            try (OutputStream o = out) {
                bytes = pump(from, o, cancellation);
            }
            return bytes;
        } catch (IOException e) {
            deleteQuietly(path);
            throw new DokicasaException("Scrittura del file non riuscita: " + e.getMessage(), "WRITE_ERROR", e);
        } catch (RuntimeException e) {
            deleteQuietly(path);
            throw e;
        }
    }

    /** Scrive lo stream su un OutputStream (che resta aperto). Restituisce i byte scritti. */
    public static long copy(InputStream from, OutputStream to, CancellationToken cancellation) {
        try {
            return pump(from, to, cancellation);
        } catch (IOException e) {
            throw new DokicasaException("Scrittura del file non riuscita: " + e.getMessage(), "WRITE_ERROR", e);
        }
    }

    private static long pump(InputStream from, OutputStream to, CancellationToken cancellation) throws IOException {
        byte[] buffer = new byte[CHUNK];
        long bytes = 0;
        while (true) {
            if (cancellation != null) {
                cancellation.throwIfCancelled();
            }
            int read = from.read(buffer);
            if (read < 0) {
                break;
            }
            to.write(buffer, 0, read);
            bytes += read;
        }
        to.flush();
        return bytes;
    }

    private static void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // niente da fare
        }
    }
}
