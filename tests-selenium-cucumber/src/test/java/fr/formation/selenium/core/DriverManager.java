package fr.formation.selenium.core;

import org.openqa.selenium.WebDriver;

/**
 * Conserve un WebDriver PAR THREAD.
 *
 * <p>Indispensable dès que Cucumber exécute des scénarios en parallèle : chaque thread a son
 * propre navigateur et aucun scénario ne pilote, par erreur, la fenêtre d'un autre. Le cycle de
 * vie (création / fermeture) est piloté par {@link fr.formation.selenium.steps.Hooks}.</p>
 */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "Aucun WebDriver pour ce thread : le hook @Before a-t-il été exécuté ?");
        }
        return driver;
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    public static void setDriver(WebDriver driver) {
        DRIVER.set(driver);
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER.remove(); // évite les fuites mémoire quand les threads sont réutilisés
            }
        }
    }
}
