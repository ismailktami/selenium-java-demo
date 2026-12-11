package fr.formation.selenium.steps;

import fr.formation.selenium.core.CaptureEcran;
import fr.formation.selenium.core.Config;
import fr.formation.selenium.core.DriverFactory;
import fr.formation.selenium.core.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

/**
 * Cycle de vie Cucumber : ouvre un navigateur neuf avant chaque scénario et le ferme après,
 * quel que soit le résultat. En cas d'échec, une capture d'écran est jointe au rapport Cucumber.
 *
 * <p>Équivalent du {@code BaseTest} TestNG du module {@code tests-selenium}, adapté aux hooks
 * {@code @Before}/{@code @After} de Cucumber.</p>
 */
public class Hooks {

    @Before
    public void demarrerNavigateur() {
        DriverManager.setDriver(DriverFactory.createDriver(Config.browser()));
    }

    @After
    public void fermerNavigateur(Scenario scenario) {
        try {
            if (scenario.isFailed() && DriverManager.hasDriver()) {
                byte[] capture = CaptureEcran.capturer(DriverManager.getDriver(), scenario.getName());
                if (capture.length > 0) {
                    scenario.attach(capture, "image/png", "echec");
                }
            }
        } finally {
            DriverManager.quitDriver();
        }
    }
}
