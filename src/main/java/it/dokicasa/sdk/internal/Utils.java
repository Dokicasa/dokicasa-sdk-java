package it.dokicasa.sdk.internal;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.ApiValue;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.DoubleSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Funzioni di servizio (query string Laravel, Retry-After, backoff, nome del file).
 *
 * <p>Uso interno: non fa parte dell'API pubblica.
 */
public final class Utils {
    private static final Pattern NUMERIC = Pattern.compile("^[+-]?(\\d+\\.?\\d*|\\.\\d+)([eE][+-]?\\d+)?$");
    private static final Pattern FILENAME_STAR = Pattern.compile("filename\\*\\s*=\\s*(?:UTF-8|utf-8)''([^;]+)");
    private static final Pattern FILENAME = Pattern.compile("filename\\s*=\\s*(\"([^\"]*)\"|[^;]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern BROKEN_PERCENT = Pattern.compile("%(?![0-9A-Fa-f]{2})");
    private static final DateTimeFormatter RFC_850 = DateTimeFormatter.ofPattern("EEEE, dd-MMM-yy HH:mm:ss zzz", Locale.ENGLISH);
    private static final DateTimeFormatter ASCTIME = DateTimeFormatter.ofPattern("EEE MMM d HH:mm:ss yyyy", Locale.ENGLISH);

    private Utils() {
    }

    /** Attesa esponenziale con jitter (full jitter), limitata a maxMs. */
    public static long backoffDelay(int attempt, long baseMs, long maxMs) {
        return backoffDelay(attempt, baseMs, maxMs, () -> ThreadLocalRandom.current().nextDouble());
    }

    /**
     * Attesa esponenziale con jitter, con il generatore casuale indicato (numero in [0, 1)).
     */
    public static long backoffDelay(int attempt, long baseMs, long maxMs, DoubleSupplier random) {
        double exp = Math.min((double) maxMs, baseMs * Math.pow(2, Math.min(attempt, 30)));
        return Math.round(exp / 2 + random.getAsDouble() * (exp / 2));
    }

    /** Retry-After in secondi (numero o data HTTP), oppure null. */
    public static Integer parseRetryAfter(String value) {
        return parseRetryAfter(value, System.currentTimeMillis());
    }

    /** Retry-After in secondi rispetto all'istante nowMs (millisecondi epoch), oppure null. */
    public static Integer parseRetryAfter(String value, long nowMs) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String v = value.trim();
        if (isNumeric(v)) {
            return (int) Math.ceil(Math.max(0.0, Double.parseDouble(v)));
        }
        ZonedDateTime date = parseHttpDate(v);
        if (date == null) {
            return null;
        }
        long diffMs = date.toInstant().toEpochMilli() - nowMs;
        return (int) Math.max(0, Math.ceil(diffMs / 1000.0));
    }

    private static ZonedDateTime parseHttpDate(String v) {
        for (DateTimeFormatter f : new DateTimeFormatter[]{DateTimeFormatter.RFC_1123_DATE_TIME, RFC_850, ASCTIME}) {
            try {
                if (f == ASCTIME) {
                    return java.time.LocalDateTime.parse(v, f).atZone(java.time.ZoneOffset.UTC);
                }
                return ZonedDateTime.parse(v, f);
            } catch (DateTimeParseException ignored) {
                // si prova il formato successivo
            }
        }
        return null;
    }

    /** true se il testo e' un numero (come is_numeric di PHP, senza spazi). */
    public static boolean isNumeric(String value) {
        return value != null && NUMERIC.matcher(value).matches();
    }

    /**
     * Query string nello stile di Laravel: liste come {@code a[]=1&a[]=2}, mappe come
     * {@code filters[foglio][]=12}, booleani come 1/0. I null si saltano.
     * Restituisce "" oppure una stringa che inizia con "?".
     */
    public static String buildQuery(Map<String, ?> params) {
        if (params == null || params.isEmpty()) {
            return "";
        }
        List<String> parts = new ArrayList<>();
        for (Map.Entry<String, ?> entry : params.entrySet()) {
            add(parts, entry.getKey(), entry.getValue());
        }
        return parts.isEmpty() ? "" : "?" + String.join("&", parts);
    }

    private static void add(List<String> parts, String key, Object value) {
        if (value == null) {
            return;
        }
        if (value instanceof JsonNode) {
            addJson(parts, key, (JsonNode) value);
            return;
        }
        if (value instanceof ApiValue) {
            value = ((ApiValue) value).value();
        } else if (value instanceof Enum) {
            value = ((Enum<?>) value).name();
        }
        if (value instanceof Map) {
            for (Map.Entry<?, ?> e : ((Map<?, ?>) value).entrySet()) {
                add(parts, key + "[" + e.getKey() + "]", e.getValue());
            }
            return;
        }
        if (value instanceof Collection) {
            for (Object item : (Collection<?>) value) {
                add(parts, key + "[]", item);
            }
            return;
        }
        if (value instanceof Object[]) {
            for (Object item : (Object[]) value) {
                add(parts, key + "[]", item);
            }
            return;
        }
        String text;
        if (value instanceof Boolean) {
            text = ((Boolean) value) ? "1" : "0";
        } else {
            text = String.valueOf(value);
        }
        parts.add(rawUrlEncode(key) + "=" + rawUrlEncode(text));
    }

    private static void addJson(List<String> parts, String key, JsonNode node) {
        if (node == null || node.isNull() || node.isMissingNode()) {
            return;
        }
        if (node.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> it = node.properties().iterator();
            while (it.hasNext()) {
                Map.Entry<String, JsonNode> e = it.next();
                addJson(parts, key + "[" + e.getKey() + "]", e.getValue());
            }
            return;
        }
        if (node.isArray()) {
            for (JsonNode item : node) {
                addJson(parts, key + "[]", item);
            }
            return;
        }
        String text = node.isBoolean() ? (node.asBoolean() ? "1" : "0") : node.asText();
        parts.add(rawUrlEncode(key) + "=" + rawUrlEncode(text));
    }

    /** Codifica percentuale RFC 3986 (come rawurlencode di PHP). */
    public static String rawUrlEncode(String value) {
        StringBuilder sb = new StringBuilder();
        for (byte b : value.getBytes(StandardCharsets.UTF_8)) {
            int c = b & 0xFF;
            if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == '.' || c == '~') {
                sb.append((char) c);
            } else {
                sb.append('%').append(Character.toUpperCase(Character.forDigit(c >> 4, 16))).append(Character.toUpperCase(Character.forDigit(c & 0xF, 16)));
            }
        }
        return sb.toString();
    }

    /** Decodifica percentuale in UTF-8 stretto; null se le sequenze sono rotte o non UTF-8. */
    public static String rawUrlDecode(String value) {
        if (BROKEN_PERCENT.matcher(value).find()) {
            return null;
        }
        ByteBuffer buffer = ByteBuffer.allocate(value.length() * 4);
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '%') {
                buffer.put((byte) Integer.parseInt(value.substring(i + 1, i + 3), 16));
                i += 2;
            } else {
                buffer.put(String.valueOf(ch).getBytes(StandardCharsets.UTF_8));
            }
        }
        buffer.flip();
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(buffer)
                    .toString();
        } catch (CharacterCodingException e) {
            return null;
        }
    }

    /** Nome del file da Content-Disposition (filename* RFC 5987 o filename), senza percorsi. */
    public static String filenameFromContentDisposition(String header) {
        if (header == null || header.isEmpty()) {
            return null;
        }
        Matcher star = FILENAME_STAR.matcher(header);
        if (star.find()) {
            String raw = trimQuotes(star.group(1).trim());
            String decoded = rawUrlDecode(raw);
            if (decoded != null) {
                return safeFilename(decoded);
            }
        }
        Matcher plain = FILENAME.matcher(header);
        if (plain.find()) {
            String value = plain.group(2) != null && !plain.group(2).isEmpty() ? plain.group(2) : plain.group(1);
            value = trimQuotes(value.trim());
            return value.isEmpty() ? null : safeFilename(value);
        }
        return null;
    }

    private static String trimQuotes(String value) {
        int start = 0;
        int end = value.length();
        while (start < end && value.charAt(start) == '"') {
            start++;
        }
        while (end > start && value.charAt(end - 1) == '"') {
            end--;
        }
        return value.substring(start, end);
    }

    /** Niente percorsi nel nome che arriva dal server (../../etc/passwd diventa passwd). */
    public static String safeFilename(String name) {
        String n = name.replace('\\', '/');
        while (n.endsWith("/")) {
            n = n.substring(0, n.length() - 1);
        }
        int slash = n.lastIndexOf('/');
        if (slash >= 0) {
            n = n.substring(slash + 1);
        }
        n = n.replace("\u0000", "");
        return n.isEmpty() || n.equals(".") || n.equals("..") ? null : n;
    }

    /** Testo di un nodo scalare non vuoto, altrimenti null. */
    public static String text(JsonNode node, String key) {
        if (node == null) {
            return null;
        }
        JsonNode value = node.get(key);
        if (value == null || value.isNull() || !value.isValueNode()) {
            return null;
        }
        String text = value.asText();
        return text.isEmpty() ? null : text;
    }

    /** Valore intero di un nodo (numero o stringa numerica), altrimenti null. */
    public static Long longValue(JsonNode value) {
        if (value == null || value.isNull()) {
            return null;
        }
        if (value.isIntegralNumber()) {
            return value.asLong();
        }
        if (value.isNumber()) {
            return (long) value.asDouble();
        }
        if (value.isTextual() && isNumeric(value.asText().trim())) {
            return (long) Double.parseDouble(value.asText().trim());
        }
        return null;
    }
}
