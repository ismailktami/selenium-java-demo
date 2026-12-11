package fr.formation.selenium.app;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

/**
 * À lancer en tout début de formation, ShopLab démarrée : {@code mvn test -Dsuite=verification}.
 * Si les deux tests sont verts, ShopLab, Java, Maven, les navigateurs et Selenium Manager fonctionnent.
 */
public class VerificationPosteTest {

    @Test(description = "Chrome s'ouvre et affiche ShopLab")
    public void chromeFonctionne() {
        verifier(new ChromeDriver());
    }

    @Test(description = "Firefox s'ouvre et affiche ShopLab")
    public void firefoxFonctionne() {
        verifier(new FirefoxDriver());
    }

    private static void verifier(WebDriver driver) {
        try {
            driver.get(ShopLab.url("login.html"));
            assertEquals(driver.getTitle(), "ShopLab - Connexion");
        } finally {
            driver.quit();
        }
    }
}
