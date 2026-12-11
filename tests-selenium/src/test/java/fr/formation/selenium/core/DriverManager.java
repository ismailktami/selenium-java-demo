package fr.formation.selenium.core;

import org.openqa.selenium.WebDriver;

/**
 * Conserve un WebDriver PAR THREAD.
 *
 * <p>Indispensable dès que TestNG exécute des tests en parallèle
 * ({@code parallel="methods"} ou {@code parallel="tests"}) : chaque thread a son propre navigateur
 * et aucun test ne pilote, par erreur, la fenêtre d'un autre.</p>
 */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "Aucun WebDriver pour ce thread : la méthode @BeforeMethod de BaseTest a-t-elle été exécutée ?");
        }
        return driver;
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    static void setDriver(WebDriver driver) {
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
