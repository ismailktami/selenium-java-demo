package fr.formation.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;

import java.time.Duration;
import java.util.List;

/** Page « Mes commandes » : le tableau est rafraîchi (reconstruit) toutes les secondes. */
public class CommandesPage extends PageConnectee {

    private static final By CONTENEUR = By.id("orders");
    private static final By LIGNES = By.cssSelector("#orders-list tr.order-row");
    private static final By NUMERO = By.className("order-id");
    private static final By AUCUNE_COMMANDE = By.id("orders-empty");

    public CommandesPage(WebDriver driver) {
        super(driver);
        wait.until(ExpectedConditions.attributeToBe(CONTENEUR, "data-state", "ready"));
    }

    public List<String> numerosDeCommande() {
        // Le tableau peut être reconstruit pendant la lecture : on réessaie si une ligne devient périmée.
        return wait.until(d -> d.findElements(LIGNES).stream()
                .map(ligne -> ligne.findElement(NUMERO).getText())
                .toList());
    }

    public String statutDe(String numeroDeCommande) {
        return wait.until(d -> d.findElement(statut(numeroDeCommande)).getText());
    }

    /**
     * Attend qu'une commande atteigne un statut, en interrogeant la page régulièrement.
     * FluentWait permet de régler finement le délai max, la fréquence et les exceptions ignorées.
     */
    public CommandesPage attendreStatut(String numeroDeCommande, String statutAttendu, Duration delaiMaximum) {
        Wait<WebDriver> attente = new FluentWait<>(driver)
                .withTimeout(delaiMaximum)
                .pollingEvery(Duration.ofMillis(300))
                .ignoring(StaleElementReferenceException.class) // le tableau est reconstruit chaque seconde
                .ignoring(NoSuchElementException.class)
                .withMessage(() -> "la commande " + numeroDeCommande + " n'a pas atteint le statut « " + statutAttendu + " »");
        attente.until(d -> statutAttendu.equals(d.findElement(statut(numeroDeCommande)).getText()));
        return this;
    }

    public boolean aucuneCommande() {
        return estAffiche(AUCUNE_COMMANDE);
    }

    private static By statut(String numeroDeCommande) {
        return By.cssSelector("tr.order-row[data-order-id='" + numeroDeCommande + "'] .order-status");
    }
}
