package fr.formation.selenium.pages;

import fr.formation.selenium.core.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

/**
 * Socle commun à toutes les pages : driver, attente explicite et actions « sûres ».
 *
 * <p>Règles du Page Object Model appliquées dans ce projet :</p>
 * <ul>
 *   <li>les locators sont privés et déclarés une seule fois, en haut de chaque page ;</li>
 *   <li>les méthodes publiques parlent MÉTIER (seConnecter, ajouterAuPanier...), pas Selenium ;</li>
 *   <li>une action qui change de page renvoie le Page Object de la page suivante ;</li>
 *   <li>une page ne contient AUCUNE assertion : elle expose des valeurs, les step definitions
 *       les vérifient ;</li>
 *   <li>chaque action se termine en attendant l'état stable qui en résulte.</li>
 * </ul>
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Config.timeoutExplicite());
        // Les listes de ShopLab sont reconstruites en permanence : une référence périmée
        // pendant l'évaluation d'une condition n'est pas une erreur, on réessaie au tour suivant.
        this.wait.ignoring(StaleElementReferenceException.class);
    }

    protected WebElement attendreVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement attendreCliquable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void attendreDisparition(By locator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    protected void cliquer(By locator) {
        attendreCliquable(locator).click();
    }

    protected void saisir(By locator, String texte) {
        WebElement champ = attendreVisible(locator);
        champ.clear();
        champ.sendKeys(texte);
    }

    protected String lireTexte(By locator) {
        return attendreVisible(locator).getText();
    }

    protected boolean estAffiche(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        try {
            return !elements.isEmpty() && elements.get(0).isDisplayed();
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    /** Lit un montant exposé en centimes dans l'attribut data-cents (pas de parsing de "143,90 €"). */
    protected static long centimes(WebElement element) {
        return Long.parseLong(element.getDomAttribute("data-cents"));
    }

    public String titreDeLaPage() {
        return driver.getTitle();
    }

    public String url() {
        return driver.getCurrentUrl();
    }
}
