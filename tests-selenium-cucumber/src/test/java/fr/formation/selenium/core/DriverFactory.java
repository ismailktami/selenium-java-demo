package fr.formation.selenium.core;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.URL;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;

/**
 * Fabrique de WebDriver : le SEUL endroit du projet qui sait créer un navigateur.
 *
 * <p>Les step definitions ne font jamais {@code new ChromeDriver()} : elles demandent un driver
 * pour un {@link Browser} donné, et la configuration ({@link Config}) décide du reste (headless,
 * taille de fenêtre, exécution locale ou sur une Selenium Grid...).</p>
 */
public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver createDriver(Browser browser) {
        Optional<URL> grid = Config.gridUrl();
        WebDriver driver = switch (browser) {
            case CHROME -> {
                ChromeOptions options = chromeOptions();
                yield grid.isPresent() ? new RemoteWebDriver(grid.get(), options) : new ChromeDriver(options);
            }
            case FIREFOX -> {
                FirefoxOptions options = firefoxOptions();
                yield grid.isPresent() ? new RemoteWebDriver(grid.get(), options) : new FirefoxDriver(options);
            }
            case EDGE -> {
                EdgeOptions options = edgeOptions();
                yield grid.isPresent() ? new RemoteWebDriver(grid.get(), options) : new EdgeDriver(options);
            }
        };

        driver.manage().timeouts().pageLoadTimeout(Config.timeoutChargementPage());
        driver.manage().timeouts().implicitlyWait(Duration.ZERO); // uniquement des attentes explicites
        driver.manage().window().setSize(new Dimension(Config.largeurFenetre(), Config.hauteurFenetre()));
        return driver;
    }

    private static ChromeOptions chromeOptions() {
        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.NORMAL);
        if (Config.headless()) {
            options.addArguments("--headless=new");
        }
        // Pas de pop-up « enregistrer le mot de passe » ni « mot de passe compromis ».
        options.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        options.addArguments("--disable-search-engine-choice-screen");
        if (Config.estEnIntegrationContinue()) {
            // Indispensable dans un conteneur Docker (utilisateur root, /dev/shm limité).
            options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        }
        return options;
    }

    private static FirefoxOptions firefoxOptions() {
        FirefoxOptions options = new FirefoxOptions();
        options.setPageLoadStrategy(PageLoadStrategy.NORMAL);
        if (Config.headless()) {
            options.addArguments("-headless");
        }
        options.addPreference("signon.rememberSignons", false);
        return options;
    }

    private static EdgeOptions edgeOptions() {
        EdgeOptions options = new EdgeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.NORMAL);
        if (Config.headless()) {
            options.addArguments("--headless=new");
        }
        if (Config.estEnIntegrationContinue()) {
            options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        }
        return options;
    }
}
