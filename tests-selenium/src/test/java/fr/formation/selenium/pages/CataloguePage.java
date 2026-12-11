package fr.formation.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/** Page catalogue : recherche, filtre, tri, pagination et ajout au panier. */
public class CataloguePage extends PageConnectee {

    private static final By LOADER = By.id("loader");
    private static final By LISTE = By.id("product-list");
    private static final By CARTES = By.cssSelector("#product-list .product-card");
    private static final By NOM_PRODUIT = By.className("product-name");
    private static final By CHAMP_RECHERCHE = By.id("search");
    private static final By FILTRE_CATEGORIE = By.id("category");
    private static final By TRI = By.id("sort");
    private static final By COMPTEUR = By.id("results-count");
    private static final By AUCUN_RESULTAT = By.id("no-result");
    private static final By VOIR_PLUS = By.id("load-more");
    private static final By NOTIFICATIONS = By.cssSelector("#toast-container .toast");

    /** XPath paramétré : la carte dont le titre est exactement le nom du produit. */
    private static final String CARTE_PAR_NOM =
            "//article[contains(@class,'product-card')][.//h3[normalize-space()='%s']]";

    public CataloguePage(WebDriver driver) {
        super(driver);
        attendreFinDuChargement();
    }

    // ------------------------------------------------------------------ Actions

    public CataloguePage rechercher(String terme) {
        saisir(CHAMP_RECHERCHE, terme);
        // Contrat avec les développeurs : data-query = terme des résultats RÉELLEMENT affichés.
        wait.until(ExpectedConditions.attributeToBe(LISTE, "data-query", terme.trim()));
        attendreFinDuChargement();
        return this;
    }

    public CataloguePage filtrerParCategorie(String libelle) {
        Select categories = new Select(driver.findElement(FILTRE_CATEGORIE));
        categories.selectByVisibleText(libelle);
        String valeur = categories.getFirstSelectedOption().getDomAttribute("value");
        wait.until(ExpectedConditions.attributeToBe(LISTE, "data-category", valeur));
        attendreFinDuChargement();
        return this;
    }

    public CataloguePage trierPar(String libelle) {
        Select tri = new Select(driver.findElement(TRI));
        tri.selectByVisibleText(libelle);
        wait.until(ExpectedConditions.attributeToBe(LISTE, "data-sort", tri.getFirstSelectedOption().getDomAttribute("value")));
        return this;
    }

    public CataloguePage afficherPlusDeProduits() {
        int avant = nombreDeProduitsAffiches();
        cliquer(VOIR_PLUS);
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(CARTES, avant));
        return this;
    }

    /** Ajoute un produit VISIBLE et attend que le badge du panier soit incrémenté. */
    public CataloguePage ajouterAuPanier(String nomProduit) {
        int articlesAvant = header().nombreArticlesPanier();
        cliquer(boutonAjouterDe(nomProduit));
        header().attendreNombreArticlesPanier(articlesAvant + 1);
        return this;
    }

    // ------------------------------------------------------------------ Lectures

    public int nombreDeProduitsAffiches() {
        return driver.findElements(CARTES).size();
    }

    public List<String> nomsDesProduits() {
        return driver.findElements(CARTES).stream()
                .map(carte -> carte.findElement(NOM_PRODUIT).getText())
                .toList();
    }

    public List<Long> prixDesProduitsEnCentimes() {
        return driver.findElements(CARTES).stream()
                .map(carte -> Long.parseLong(carte.getDomAttribute("data-price-cents")))
                .toList();
    }

    public String compteurDeResultats() {
        return lireTexte(COMPTEUR);
    }

    public String messageAucunResultat() {
        return lireTexte(AUCUN_RESULTAT);
    }

    public boolean boutonVoirPlusEstAffiche() {
        return estAffiche(VOIR_PLUS);
    }

    public boolean estEnRupture(String nomProduit) {
        WebElement bouton = driver.findElement(boutonAjouterDe(nomProduit));
        return !bouton.isEnabled() && bouton.getText().contains("Rupture");
    }

    /** Texte de la dernière notification (« toast ») : elle disparaît après 3 secondes. */
    public String derniereNotification() {
        List<WebElement> notifications = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(NOTIFICATIONS));
        return notifications.get(notifications.size() - 1).getText();
    }

    // ------------------------------------------------------------------ Interne

    private void attendreFinDuChargement() {
        wait.until(ExpectedConditions.attributeToBe(LISTE, "data-state", "ready"));
        attendreDisparition(LOADER);
    }

    private static By boutonAjouterDe(String nomProduit) {
        return By.xpath(String.format(CARTE_PAR_NOM, nomProduit) + "//button[contains(@class,'add-to-cart')]");
    }
}
