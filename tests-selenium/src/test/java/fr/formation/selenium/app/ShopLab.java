package fr.formation.selenium.app;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adresse de l'application ShopLab testée.
 *
 * <p>ShopLab se démarre À PART, avant les tests : dossier {@code application-shoplab},
 * puis {@code demarrer-shoplab.bat} (Windows) ou {@code ./demarrer-shoplab.sh} (Mac / Linux).</p>
 *
 * <p>Adresse par défaut : http://localhost:8765. Autre adresse : {@code -Dbase.url=...}
 * ou variable d'environnement {@code E2E_BASE_URL}.</p>
 *
 * <pre>
 *   driver.get(ShopLab.url("login.html"));
 * </pre>
 */
public final class ShopLab {

    public static final String URL_PAR_DEFAUT = "http://localhost:8765";

    /** Délai laissé à l'application pour répondre (utile en CI, où elle démarre juste avant les tests). */
    private static final Duration ATTENTE_MAXIMUM = Duration.ofSeconds(15);

    private static final Set<String> DISPONIBLES = ConcurrentHashMap.newKeySet();
    private static final Set<String> INDISPONIBLES = ConcurrentHashMap.newKeySet();

    private ShopLab() {
    }

    /** URL racine de l'application, par défaut {@code http://localhost:8765}. */
    public static String baseUrl() {
        String url = System.getProperty("base.url");
        if (url == null || url.isBlank()) {
            url = System.getenv("E2E_BASE_URL");
        }
        if (url == null || url.isBlank()) {
            url = URL_PAR_DEFAUT;
        }
        return verifierDisponibilite(url);
    }

    /** URL complète d'une page, par exemple {@code ShopLab.url("login.html")}. */
    public static String url(String page) {
        return baseUrl() + "/" + page;
    }

    /**
     * Vérifie (une seule fois par exécution) que l'application répond, pour échouer tout de suite
     * avec un message clair plutôt qu'avec une erreur de connexion dans le navigateur.
     */
    public static String verifierDisponibilite(String url) {
        String base = url.trim().replaceAll("/+$", "");
        if (DISPONIBLES.contains(base)) {
            return base;
        }
        if (!INDISPONIBLES.contains(base)) {
            long limite = System.nanoTime() + ATTENTE_MAXIMUM.toNanos();
            do {
                if (repond(base)) {
                    DISPONIBLES.add(base);
                    return base;
                }
                patienter(); // attente d'infrastructure, avant tout test : pas une attente de test
            } while (System.nanoTime() < limite);
            INDISPONIBLES.add(base);
            System.err.println(messageApplicationArretee(base)); // visible dans la console, une seule fois
        }
        throw new IllegalStateException(messageApplicationArretee(base));
    }

    private static String messageApplicationArretee(String base) {
        return String.join(System.lineSeparator(),
                "",
                "  *****************************************************************",
                "  ShopLab ne répond pas sur " + base,
                "  -> Démarrez l'application AVANT de lancer les tests :",
                "     dossier application-shoplab, puis demarrer-shoplab.bat (Windows)",
                "     ou ./demarrer-shoplab.sh (Mac / Linux).",
                "  -> Laissez cette fenêtre ouverte, puis relancez les tests.",
                "  *****************************************************************",
                "");
    }

    private static boolean repond(String base) {
        try {
            HttpURLConnection connexion = (HttpURLConnection) URI.create(base + "/login.html").toURL().openConnection();
            connexion.setConnectTimeout(1000);
            connexion.setReadTimeout(2000);
            connexion.setRequestMethod("HEAD");
            int statut = connexion.getResponseCode();
            connexion.disconnect();
            return statut < 400;
        } catch (IOException | IllegalArgumentException e) {
            return false;
        }
    }

    private static void patienter() {
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
