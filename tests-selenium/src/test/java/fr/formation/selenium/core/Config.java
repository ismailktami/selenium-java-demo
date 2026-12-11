package fr.formation.selenium.core;

import fr.formation.selenium.app.ShopLab;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Configuration centralisée des tests.
 *
 * <p>Ordre de priorité pour chaque clé (la première valeur trouvée gagne) :</p>
 * <ol>
 *   <li>propriété système : {@code mvn test -Dbrowser=firefox} ;</li>
 *   <li>variable d'environnement préfixée {@code E2E_} : {@code E2E_BROWSER=firefox}
 *       (le préfixe évite les collisions, ex. la variable BROWSER définie par certains systèmes) ;</li>
 *   <li>fichier JSON d'environnement {@code src/test/resources/env/<env>.json}, choisi avec
 *       {@code -Denv=qa} (défaut : {@code local}) ;</li>
 *   <li>fichier {@code src/test/resources/config.properties} ;</li>
 *   <li>valeur par défaut codée ici.</li>
 * </ol>
 */
public final class Config {

    private static final Properties FICHIER = chargerFichier();
    private static final Map<String, String> FICHIER_ENV = chargerFichierEnv();

    private Config() {
    }

    public static String get(String cle, String valeurParDefaut) {
        String valeur = System.getProperty(cle);
        if (estRenseignee(valeur)) {
            return valeur.trim();
        }
        valeur = System.getenv(nomDeVariableEnvironnement(cle));
        if (estRenseignee(valeur)) {
            return valeur.trim();
        }
        valeur = FICHIER_ENV.get(cle);
        if (estRenseignee(valeur)) {
            return valeur.trim();
        }
        valeur = FICHIER.getProperty(cle);
        if (estRenseignee(valeur)) {
            return valeur.trim();
        }
        return valeurParDefaut;
    }

    /** Nom de l'environnement actif (fichier {@code env/<nom>.json}), surchargé par {@code -Denv=qa}. */
    public static String environnement() {
        return get("env", "local");
    }

    /** « base.url » devient « E2E_BASE_URL ». */
    static String nomDeVariableEnvironnement(String cle) {
        return "E2E_" + cle.toUpperCase(Locale.ROOT).replace('.', '_');
    }

    public static Browser browser() {
        return Browser.from(get("browser", "chrome"));
    }

    public static boolean headless() {
        return Boolean.parseBoolean(get("headless", "false"));
    }

    public static Duration timeoutExplicite() {
        return Duration.ofSeconds(Long.parseLong(get("timeout.explicite", "10")));
    }

    public static Duration timeoutChargementPage() {
        return Duration.ofSeconds(Long.parseLong(get("timeout.page", "30")));
    }

    public static int largeurFenetre() {
        return Integer.parseInt(get("window.width", "1366"));
    }

    public static int hauteurFenetre() {
        return Integer.parseInt(get("window.height", "900"));
    }

    /** Adresse d'une Selenium Grid (RemoteWebDriver), vide = navigateur local. */
    public static Optional<URL> gridUrl() {
        String url = get("grid.url", "");
        if (url.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(URI.create(url).toURL());
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new IllegalArgumentException("grid.url invalide : " + url, e);
        }
    }

    /** URL de l'application testée (ShopLab par défaut), vérifiée avant le premier test. */
    public static String baseUrl() {
        return ShopLab.verifierDisponibilite(get("base.url", ShopLab.URL_PAR_DEFAUT));
    }

    public static String url(String page) {
        return baseUrl() + "/" + page;
    }

    /** GitHub Actions et GitLab CI définissent tous les deux la variable CI. */
    public static boolean estEnIntegrationContinue() {
        return estRenseignee(System.getenv("CI"));
    }

    private static boolean estRenseignee(String valeur) {
        return valeur != null && !valeur.isBlank();
    }

    private static Properties chargerFichier() {
        Properties proprietes = new Properties();
        try (InputStream in = Config.class.getResourceAsStream("/config.properties")) {
            if (in != null) {
                proprietes.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Lecture de config.properties impossible", e);
        }
        return proprietes;
    }

    /**
     * Charge {@code env/<nom>.json} (objet JSON plat, clé/valeur string uniquement).
     *
     * <p>Le nom de l'environnement est lu directement ici (propriété système puis variable
     * {@code E2E_ENV}) : {@link #environnement()} ne peut pas être utilisée, car elle appelle
     * {@link #get(String, String)}, qui dépend de {@link #FICHIER_ENV} — on casserait
     * l'initialisation de la classe.</p>
     */
    private static Map<String, String> chargerFichierEnv() {
        String nom = System.getProperty("env");
        if (!estRenseignee(nom)) {
            nom = System.getenv("E2E_ENV");
        }
        if (!estRenseignee(nom)) {
            nom = "local";
        }
        String chemin = "/env/" + nom.trim() + ".json";
        try (InputStream in = Config.class.getResourceAsStream(chemin)) {
            if (in == null) {
                return Map.of();
            }
            String contenu = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            return analyserJsonPlat(contenu);
        } catch (IOException e) {
            throw new UncheckedIOException("Lecture de " + chemin + " impossible", e);
        }
    }

    /**
     * Parseur volontairement minimal : un objet JSON à un seul niveau, uniquement des
     * valeurs chaîne (ex. {@code {"base.url": "https://..."}}). Suffisant pour variabiliser
     * la configuration des tests sans ajouter de dépendance JSON au projet.
     */
    private static Map<String, String> analyserJsonPlat(String json) {
        Map<String, String> valeurs = new LinkedHashMap<>();
        Matcher matcher = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        while (matcher.find()) {
            valeurs.put(matcher.group(1), matcher.group(2));
        }
        return valeurs;
    }
}
