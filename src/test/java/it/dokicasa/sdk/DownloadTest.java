package it.dokicasa.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.exception.AbortException;
import it.dokicasa.sdk.exception.DokicasaException;
import it.dokicasa.sdk.http.TransportResponse;
import it.dokicasa.sdk.support.FakeTransport;
import it.dokicasa.sdk.support.TestBase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DownloadTest extends TestBase {
    private static final int SIZE = 200_009;

    @TempDir
    Path dir;

    private static byte[] pdf() {
        return ("%PDF-1.4 " + "x".repeat(200_000)).getBytes(StandardCharsets.US_ASCII);
    }

    private static FakeTransport pdfServer(String disposition) {
        return fake(r -> {
            Map<String, String> h = new LinkedHashMap<>();
            h.put("Content-Type", "application/pdf");
            h.put("Content-Disposition", disposition);
            h.put("Content-Length", String.valueOf(SIZE));
            return TransportResponse.of(200, h, pdf());
        });
    }

    private static FakeTransport pdfServer() {
        return pdfServer("attachment; filename*=UTF-8''visura%20Rossi.pdf");
    }

    @Test
    void streamsToAFileWithTheApiKeyAndTheServerFilename() throws IOException {
        FakeTransport http = pdfServer();
        Params request = map("id", 55, "status", "SUCCESS", "result", map("pdf_path", "https://api.dokicasa.it/api/visura-catasto/55"));
        Path out = dir.resolve("out.pdf");
        DownloadedFile file = client(http).scanner().downloadDocument(node(request), out);

        assertEquals("visura Rossi.pdf", file.filename());
        assertEquals("application/pdf", file.contentType());
        assertEquals(out, file.path());
        assertEquals(SIZE, file.bytes());
        assertTrue(new String(Files.readAllBytes(out), StandardCharsets.US_ASCII).startsWith("%PDF"));
        assertEquals("Bearer tok", http.call(0).header("Authorization"));
        assertEquals("*/*", http.call(0).header("Accept"));
        assertNull(file.body());
    }

    @Test
    void theDeedOfAnAttoCompravendutoSearch() throws IOException {
        JsonNode atto = it.dokicasa.sdk.internal.Json.decode("{\"key\":\"19929/2026\",\"pdf_path\":\"https://api.dokicasa.it/api/visure/2085015445\"}");
        FakeTransport http = pdfServer();
        DownloadedFile file = client(http).scanner().downloadDocument(it.dokicasa.sdk.scanner.model.Atto.of(atto), dir.resolve("atto.pdf"));
        assertEquals(SIZE, file.bytes());
        assertTrue(http.call(0).url.endsWith("/api/visure/2085015445"));

        JsonNode noPdf = it.dokicasa.sdk.internal.Json.decode("{\"key\":\"1/2026\",\"nota_status\":\"NOT_REQUESTED\"}");
        assertThrows(DokicasaException.class, () -> client(pdfServer()).scanner().downloadDocument(it.dokicasa.sdk.scanner.model.Atto.of(noPdf), dir));
    }

    @Test
    void intoADirectoryUsesTheServerFilenameWithoutPaths() {
        DownloadedFile file = client(pdfServer("attachment; filename=\"../../etc/mappa.pdf\"")).scanner().downloadDocument("/api/mappa-catasto/1", dir);
        assertEquals(dir.resolve("mappa.pdf"), file.path());
        assertTrue(Files.exists(dir.resolve("mappa.pdf")));
    }

    @Test
    void intoADirectoryWithoutAServerFilename() {
        FakeTransport http = fake(r -> TransportResponse.of(200, Map.of("Content-Type", "application/pdf"), pdf()));
        DownloadedFile file = client(http).scanner().downloadDocument("/api/mappa-catasto/1", dir);
        assertEquals(dir.resolve("documento.pdf"), file.path());
        assertNull(file.filename());
    }

    @Test
    void toAnOutputStreamOrAsAStream() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        DownloadedFile file = client(pdfServer()).scanner().downloadDocument("/api/visura-catasto/1", out);
        assertEquals(SIZE, out.size());
        assertEquals(SIZE, file.bytes());
        assertNull(file.path());

        try (DownloadedFile streamed = client(pdfServer()).scanner().downloadDocument("/api/visura-catasto/1")) {
            assertNotNull(streamed.body());
            assertEquals(SIZE, streamed.bytes());
            assertTrue(new String(streamed.contents(), StandardCharsets.US_ASCII).startsWith("%PDF"));
            assertThrows(IllegalStateException.class, () -> streamed.saveTo(dir));
        }

        try (DownloadedFile streamed = client(pdfServer()).scanner().downloadDocument("/api/visura-catasto/1")) {
            assertEquals(SIZE, streamed.saveTo(dir.resolve("copia.pdf")));
            assertTrue(Files.exists(dir.resolve("copia.pdf")));
        }

        try (DownloadedFile streamed = client(pdfServer()).scanner().downloadDocument("/api/visura-catasto/1")) {
            assertEquals(SIZE, streamed.saveTo(dir));
            assertTrue(Files.exists(dir.resolve("visura Rossi.pdf")));
        }
    }

    @Test
    void contentsOfAFileSavedOnDiskAreReadBack() {
        DownloadedFile file = client(pdfServer()).scanner().downloadDocument("/api/visura-catasto/1", dir.resolve("a.pdf"));
        assertEquals(SIZE, file.contents().length);
        assertThrows(IllegalStateException.class, () -> file.saveTo(dir.resolve("b.pdf")));
    }

    @Test
    void foreignDocumentUrlsGetNoApiKey() {
        FakeTransport http = pdfServer();
        client(http).scanner().downloadDocument("https://storage.example.com/signed/1.pdf", dir);
        assertNull(http.call(0).header("Authorization"));
    }

    @Test
    void cancellationDuringTheDownloadRemovesThePartialFile() {
        CancellationToken token = new CancellationToken();
        FakeTransport http = fake(r -> new TransportResponse(200, Map.of(), new InputStream() {
            private int n;

            @Override
            public int read() {
                return -1;
            }

            @Override
            public int read(byte[] b, int off, int len) {
                if (++n > 2) {
                    token.cancel("basta");
                }
                java.util.Arrays.fill(b, off, off + len, (byte) 'x');
                return len;
            }
        }));
        Path out = dir.resolve("parziale.pdf");
        AbortException e = assertThrows(AbortException.class,
                () -> client(http).scanner().downloadDocument("/api/visura-catasto/1", out, RequestOptions.cancellable(token)));
        assertEquals("basta", e.getMessage());
        assertFalse(Files.exists(out));
    }

    @Test
    void errorsOnDownloadAreTyped() {
        FakeTransport http = fake(r -> json(404, map("message", "Documento non trovato")));
        assertThrows(it.dokicasa.sdk.exception.NotFoundException.class,
                () -> client(http).scanner().downloadDocument("/api/visura-catasto/1", dir));
        assertEquals(0, dir.toFile().list().length);
    }
}
