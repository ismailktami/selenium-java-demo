package fr.formation.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Composant « en-tête » présent sur toutes les pages connectées.
 * Un Page Object peut représenter un MORCEAU de page réutilisable, pas seulement une page entière.
 */
public class Header extends BasePage {

    private static final By NOM_UTILISATEUR = By.id("user-name");
    private static final By BADGE_PANIER = By.id("cart-badge");
    private static final By LIEN_CATALOGUE = By.id("nav-catalogue");
    private static final By LIEN_PANIER = By.id("cart-link");
    private static final By LIEN_COMMANDES = By.id("orders-link");
    private static final By LIEN_DECONNEXION = By.id("logout-link");

    public Header(WebDriver driver) {
        super(driver);
    }

    public String utilisateurConnecte() {
        return lireTexte(NOM_UTILISATEUR);
    }

    /** Le badge est masqué quand le panier est vide : on lit son attribut data-count. */
    public int nombreArticlesPanier() {
        return Integer.parseInt(driver.findElement(BADGE_PANIER).getDomAttribute("data-count"));
    }

    public Header attendreNombreArticlesPanier(int nombreAttendu) {
        wait.until(ExpectedConditions.attributeToBe(BADGE_PANIER, "data-count", String.valueOf(nombreAttendu)));
        return this;
    }

    public CataloguePage allerAuCatalogue() {
        cliquer(LIEN_CATALOGUE);
        return new CataloguePage(driver);
    }

    public PanierPage allerAuPanier() {
        cliquer(LIEN_PANIER);
        return new PanierPage(driver);
    }

    public CommandesPage allerAMesCommandes() {
        cliquer(LIEN_COMMANDES);
        return new CommandesPage(driver);
    }

    public LoginPage seDeconnecter() {
        cliquer(LIEN_DECONNEXION);
        return new LoginPage(driver);
    }
}
