package fr.formation.selenium.core;

import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/**
 * Classe mère de tous les tests à partir de l'étape 4.
 *
 * <p>Elle ouvre un navigateur neuf avant chaque test et le ferme après, quel que soit le
 * résultat. Le navigateur vient, par ordre de priorité, du paramètre {@code browser} de la suite
 * TestNG (exécution multi-navigateurs), sinon de {@link Config#browser()}.</p>
 */
public abstract class BaseTest {

    @BeforeMethod(alwaysRun = true)
    @Parameters("browser")
    public void demarrerNavigateur(@Optional("") String browserDeLaSuite) {
        Browser browser = browserDeLaSuite.isBlank() ? Config.browser() : Browser.from(browserDeLaSuite);
        DriverManager.setDriver(DriverFactory.createDriver(browser));
    }

    @AfterMethod(alwaysRun = true)
    public void fermerNavigateur(ITestResult resultat) {
        try {
            if (resultat.getStatus() == ITestResult.FAILURE && DriverManager.hasDriver()) {
                // Le navigateur est encore ouvert : c'est le seul moment où la capture est possible.
                CaptureEcran.enregistrer(DriverManager.getDriver(), resultat);
            }
        } finally {
            DriverManager.quitDriver();
        }
    }

    protected WebDriver driver() {
        return DriverManager.getDriver();
    }
}
