package it.dokicasa.sdk.support;

import it.dokicasa.sdk.http.HttpTransport;
import it.dokicasa.sdk.http.TransportRequest;
import it.dokicasa.sdk.http.TransportResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Trasporto finto: ogni richiesta passa dall'handler e resta registrata in {@link #calls}.
 */
public final class FakeTransport implements HttpTransport {
    /** Handler che puo' lanciare IOException (errori di rete simulati). */
    @FunctionalInterface
    public interface Handler {
        TransportResponse handle(RecordedRequest request) throws IOException;
    }

    public final List<RecordedRequest> calls = Collections.synchronizedList(new ArrayList<>());
    private final Handler handler;

    public FakeTransport(Handler handler) {
        this.handler = handler;
    }

    @Override
    public TransportResponse send(TransportRequest request) throws IOException {
        RecordedRequest recorded = RecordedRequest.from(request);
        calls.add(recorded);
        return handler.handle(recorded);
    }

    public RecordedRequest last() {
        if (calls.isEmpty()) {
            throw new IllegalStateException("Nessuna chiamata");
        }
        return calls.get(calls.size() - 1);
    }

    public RecordedRequest call(int index) {
        if (index >= calls.size()) {
            throw new IllegalStateException("Chiamata " + index + " assente");
        }
        return calls.get(index);
    }

    public List<RecordedRequest> byMethod(String method) {
        return calls.stream().filter(c -> c.method.equals(method)).collect(Collectors.toList());
    }

    public List<String> methods() {
        return calls.stream().map(c -> c.method).collect(Collectors.toList());
    }
}
