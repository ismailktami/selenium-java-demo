package fr.formation.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page de confirmation affichée après un paiement accepté. */
public class ConfirmationPage extends PageConnectee {

    private static final By TITRE = By.id("confirmation-title");
    private static final By NUMERO_DE_COMMANDE = By.id("order-number");
    private static final By TOTAL = By.id("order-total");
    private static final By NOMBRE_ARTICLES = By.id("order-items-count");
    private static final By LIEN_MES_COMMANDES = By.id("view-orders");
    private static final By LIEN_CONTINUER = By.id("continue-shopping");

    public ConfirmationPage(WebDriver driver) {
        super(driver);
        attendreVisible(NUMERO_DE_COMMANDE);
    }

    public String titreConfirmation() {
        return lireTexte(TITRE);
    }

    public String numeroDeCommande() {
        return lireTexte(NUMERO_DE_COMMANDE);
    }

    public long totalEnCentimes() {
        return centimes(driver.findElement(TOTAL));
    }

    public String nombreArticles() {
        return lireTexte(NOMBRE_ARTICLES);
    }

    public CommandesPage voirMesCommandes() {
        cliquer(LIEN_MES_COMMANDES);
        return new CommandesPage(driver);
    }

    public CataloguePage continuerMesAchats() {
        cliquer(LIEN_CONTINUER);
        return new CataloguePage(driver);
    }
}
