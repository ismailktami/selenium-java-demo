package fr.formation.selenium.etape2;

import fr.formation.selenium.app.ShopLab;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * CAS N°2 - Catalogue : recherche, filtre, tri et pagination ASYNCHRONES.
 *
 * <p>Objectifs : comprendre pourquoi un test « passe sur ma machine » puis échoue en CI,
 * et maîtriser les trois façons d'attendre :</p>
 * <ul>
 *   <li>attente implicite : {@code implicitlyWait} - globale, ne sait attendre que la PRÉSENCE ;</li>
 *   <li>attente explicite : {@link WebDriverWait} + {@link ExpectedConditions} - ciblée, sur une condition ;</li>
 *   <li>attente fluente : {@link FluentWait} - polling et exceptions ignorées configurables.</li>
 * </ul>
 * <p>Voir aussi {@link PiegesSynchronisationDemo} pour les anti-patterns à montrer en direct.</p>
 */
public class CatalogueAttentesTest {

    private static final By LOADER = By.id("loader");
    private static final By CARTES = By.cssSelector("#product-list .product-card");
    private static final By COMPTEUR = By.id("results-count");
    private static final By RECHERCHE = By.id("search");

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeMethod
    public void seConnecter() {
        driver = new ChromeDriver();
        driver.manage().window().setSize(new Dimension(1366, 900));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Duplication assumée avec l'étape 1... le Page Object Model (étape 3) va régler ça.
        driver.get(ShopLab.url("login.html"));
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

    @Test(description = "L'attente implicite suffit pour attendre la simple PRÉSENCE d'un élément")
    public void uneAttenteImpliciteSuffitPourUnePresenceSimple() {
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        try {
            // findElement réessaie pendant 10 s maximum tant que la 1re carte n'existe pas.
            WebElement premiereCarte = driver.findElement(CARTES);
            assertEquals(premiereCarte.findElement(By.className("product-name")).getText(), "Clavier mécanique");
        } finally {
            // Règle d'or : ne jamais mélanger attentes implicites et explicites.
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        }
    }

    @Test(description = "Le catalogue se charge en asynchrone puis « Voir plus » ajoute 4 produits")
    public void leCatalogueSeChargeDeFaconAsynchrone() {
        // 1. Attendre que le spinner disparaisse
        wait.until(ExpectedConditions.invisibilityOfElementLocated(LOADER));

        // 2. Attendre le bon NOMBRE d'éléments (la condition renvoie directement la liste)
        List<WebElement> cartes = wait.until(ExpectedConditions.numberOfElementsToBe(CARTES, 8));
        assertEquals(cartes.size(), 8);
        assertEquals(driver.findElement(COMPTEUR).getText(), "12 produits");

        // 3. Pagination asynchrone, attendue avec une FluentWait (polling et exceptions personnalisés)
        driver.findElement(By.id("load-more")).click();
        Wait<WebDriver> attenteFluente = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(10))
                .pollingEvery(Duration.ofMillis(200))
                .ignoring(NoSuchElementException.class)
                .withMessage("le 12e produit n'est jamais apparu");
        WebElement douzieme = attenteFluente.until(
                d -> d.findElement(By.cssSelector("#product-list .product-card:nth-child(12)")));

        assertEquals(douzieme.findElement(By.className("product-name")).getText(), "Lampe de bureau LED");
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("load-more")));
    }

    @Test(description = "La recherche (debounce + appel asynchrone) n'affiche que les produits correspondants")
    public void laRechercheFiltreLesProduits() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(LOADER));

        driver.findElement(RECHERCHE).sendKeys("casque");

        // On attend un RÉSULTAT observable, pas « que ça charge » : le compteur affiche 1 produit.
        wait.until(ExpectedConditions.textToBe(COMPTEUR, "1 produit"));
        List<WebElement> cartes = driver.findElements(CARTES);
        assertEquals(cartes.size(), 1);
        assertEquals(cartes.get(0).findElement(By.className("product-name")).getText(), "Casque audio sans fil");
    }

    @Test(description = "Une recherche sans résultat affiche un message explicite")
    public void uneRechercheSansResultatAfficheUnMessage() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(LOADER));

        driver.findElement(RECHERCHE).sendKeys("licorne");

        WebElement message = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("no-result")));
        assertEquals(message.getText(), "Aucun produit ne correspond à « licorne ».");
        assertTrue(driver.findElements(CARTES).isEmpty(), "Aucune carte produit ne doit être affichée");
    }

    @Test(description = "Filtrer par catégorie (asynchrone) puis trier par prix décroissant (synchrone)")
    public void filtrerParCategoriePuisTrierParPrixDecroissant() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(LOADER));

        new Select(driver.findElement(By.id("category"))).selectByVisibleText("Bureau");
        wait.until(ExpectedConditions.textToBe(COMPTEUR, "5 produits"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(LOADER));

        new Select(driver.findElement(By.id("sort"))).selectByVisibleText("Prix décroissant");

        // Le tri reconstruit la liste : on relit les éléments APRÈS le tri
        // (les anciennes références lèveraient une StaleElementReferenceException).
        List<Long> prix = driver.findElements(CARTES).stream()
                .map(carte -> Long.parseLong(carte.getDomAttribute("data-price-cents")))
                .toList();
        assertEquals(prix, List.of(24900L, 8990L, 6400L, 4990L, 3990L));
    }
}
