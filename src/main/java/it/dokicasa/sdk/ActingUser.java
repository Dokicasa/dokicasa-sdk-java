package it.dokicasa.sdk;

import java.util.Map;

/**
 * Utente per conto del quale chiama un partner SSO (header {@code X-Dokicasa-User}):
 * <ul>
 *   <li>stringa gia' pronta: {@code "wikicasa:98765"} o {@code "email:mario@agenzia.it"};</li>
 *   <li>{@code {"source": "wikicasa", "id": 98765}} diventa {@code "wikicasa:98765"};</li>
 *   <li>{@code {"email": "mario@agenzia.it"}} diventa {@code "email:mario@agenzia.it"}.</li>
 * </ul>
 */
public final class ActingUser {
    /** Header di default. */
    public static final String DEFAULT_HEADER = "X-Dokicasa-User";

    private ActingUser() {
    }

    /** La stringa cosi' com'e' (es. "wikicasa:98765"). */
    public static String format(String user) {
        if (user == null || user.isEmpty()) {
            throw new IllegalArgumentException("Utente non valido: serve una stringa, {source, id} o {email}");
        }
        return user;
    }

    /**
     * Da una mappa {@code {source, id}} o {@code {email}}.
     *
     * @throws IllegalArgumentException se mancano i campi
     */
    public static String format(Map<String, ?> user) {
        if (user != null) {
            Object email = user.get("email");
            if (email != null) {
                return "email:" + email;
            }
            Object source = user.get("source");
            Object id = user.get("id");
            if (source != null && id != null) {
                return source + ":" + id;
            }
        }
        throw new IllegalArgumentException("Utente non valido: serve una stringa, {source, id} o {email}");
    }

    /** {@code source:id}, es. {@code ActingUser.of("wikicasa", 98765)}. */
    public static String of(String source, Object id) {
        if (source == null || id == null) {
            throw new IllegalArgumentException("Utente non valido: servono source e id");
        }
        return source + ":" + id;
    }

    /** {@code email:indirizzo}. */
    public static String email(String email) {
        if (email == null || email.isEmpty()) {
            throw new IllegalArgumentException("Utente non valido: email vuota");
        }
        return "email:" + email;
    }
}
