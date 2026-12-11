package fr.formation.selenium.etape2;

import fr.formation.selenium.app.ShopLab;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * DÉMONSTRATIONS EN DIRECT - les 5 pièges classiques de synchronisation.
 *
 * <p>Ces tests ÉCHOUENT VOLONTAIREMENT. Ils ne font partie d'aucune suite : lancez-les un par
 * un depuis l'IDE, lisez l'exception avec les participants, puis montrez la correction dans
 * {@link CatalogueAttentesTest}.</p>
 */
public class PiegesSynchronisationDemo {

    private WebDriver driver;

    @BeforeMethod
    public void seConnecter() {
        driver = new ChromeDriver();
        driver.manage().window().setSize(new Dimension(1366, 900));
        // latency=3000 : l'application devient nettement plus lente (entre 1,8 s et 4,2 s par appel).
        driver.get(ShopLab.url("login.html?latency=3000"));
        driver.findElement(By.id("username")).sendKeys("alice");
        driver.findElement(By.id("password")).sendKeys("Selenium2026!");
        driver.findElement(By.id("login-button")).click();
    }

    @AfterMethod(alwaysRun = true)
    public void fermerLeNavigateur() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test(groups = "pieges", description = "Piège 1 - Thread.sleep : trop court ici, trop long ailleurs")
    public void piege1_threadSleep() throws InterruptedException {
        Thread.sleep(1500); // « ça marchait sur mon poste »... avec une application plus rapide
        assertEquals(driver.findElements(By.cssSelector(".product-card")).size(), 8,
                "Thread.sleep(1500) ne suffit pas quand l'application met 1,8 à 4,2 s à répondre");
    }

    @Test(groups = "pieges", description = "Piège 2 - l'attente implicite ne voit pas une liste qui se met à jour")
    public void piege2_attenteImpliciteEtListePerimee() {
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.findElement(By.cssSelector(".product-card")); // attend le chargement initial : OK

        driver.findElement(By.id("search")).sendKeys("casque");
        List<WebElement> cartes = driver.findElements(By.cssSelector(".product-card"));

        // findElements renvoie IMMÉDIATEMENT les 8 anciennes cartes, toujours présentes dans le DOM :
        // l'attente implicite n'attend que si la liste est VIDE.
        assertEquals(cartes.size(), 1, "L'attente implicite ne sait pas attendre « 1 seul résultat »");
    }

    @Test(groups = "pieges", description = "Piège 3 - « cliquable » ne veut pas dire « rien ne le recouvre »")
    public void piege3_cliquableNeVeutPasDireCliquable() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("loader")));

        // Le changement de catégorie affiche immédiatement un spinner PAR-DESSUS les anciennes cartes.
        new Select(driver.findElement(By.id("category"))).selectByVisibleText("Audio");

        // elementToBeClickable vérifie seulement « visible + activé » : il répond tout de suite...
        WebElement bouton = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".add-to-cart")));
        bouton.click(); // ... et le clic part dans le spinner : ElementClickInterceptedException
    }

    @Test(groups = "pieges", description = "Piège 4 - garder une référence sur un élément reconstruit")
    public void piege4_referencePerimeeApresTri() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        List<WebElement> cartes = wait.until(
                ExpectedConditions.numberOfElementsToBe(By.cssSelector(".product-card"), 8));

        new Select(driver.findElement(By.id("sort"))).selectByVisibleText("Prix croissant");

        // La liste a été reconstruite : cet élément n'existe plus dans le DOM.
        cartes.get(0).getText(); // StaleElementReferenceException
    }

    @Test(groups = "pieges", description = "Piège 5 - mélanger attente implicite et explicite")
    public void piege5_melangerImpliciteEtExplicite() {
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(6));
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(2));

        long debut = System.currentTimeMillis();
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("element-inexistant")));
        } catch (org.openqa.selenium.TimeoutException attendu) {
            // On voulait attendre 2 s maximum...
        }
        long duree = System.currentTimeMillis() - debut;

        // ... mais chaque findElement interne bloque 6 s à cause de l'attente implicite.
        assertTrue(duree < 3000, "Attente réelle : " + duree + " ms au lieu de 2000 ms maximum");
    }
}
