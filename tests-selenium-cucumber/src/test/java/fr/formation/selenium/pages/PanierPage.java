package fr.formation.selenium.pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Page panier : quantités, code promo, vidage avec confirmation et passage de commande. */
public class PanierPage extends PageConnectee {

    private static final By LISTE = By.id("cart-items");
    private static final By LIGNES = By.cssSelector("#cart-items .cart-item");
    private static final By PANIER_VIDE = By.id("cart-empty");
    private static final By SOUS_TOTAL = By.id("cart-subtotal");
    private static final By REMISE = By.id("cart-discount");
    private static final By LIVRAISON = By.id("cart-shipping");
    private static final By TOTAL = By.id("cart-total");
    private static final By CHAMP_CODE_PROMO = By.id("promo-code");
    private static final By BOUTON_CODE_PROMO = By.id("apply-promo");
    private static final By MESSAGE_CODE_PROMO = By.id("promo-message");
    private static final By BOUTON_VIDER = By.id("clear-cart");
    private static final By BOUTON_COMMANDER = By.id("checkout-button");

    private static final String LIGNE_PAR_NOM =
            "//li[contains(@class,'cart-item')][.//*[contains(@class,'item-name') and normalize-space()='%s']]";

    private String dernierMessageAlerte;

    public PanierPage(WebDriver driver) {
        super(driver);
        attendreStabilite();
    }

    // ------------------------------------------------------------------ Actions

    public PanierPage augmenterQuantite(String nomProduit) {
        return changerQuantite(nomProduit, "qty-plus", +1);
    }

    public PanierPage diminuerQuantite(String nomProduit) {
        return changerQuantite(nomProduit, "qty-minus", -1);
    }

    public PanierPage supprimer(String nomProduit) {
        int lignesAvant = nombreDeLignes();
        cliquer(boutonDeLaLigne(nomProduit, "remove-item"));
        wait.until(ExpectedConditions.numberOfElementsToBe(LIGNES, lignesAvant - 1));
        attendreStabilite();
        return this;
    }

    public PanierPage appliquerCodePromo(String code) {
        saisir(CHAMP_CODE_PROMO, code);
        cliquer(BOUTON_CODE_PROMO);
        // data-status passe à "pending" pendant la vérification asynchrone
        wait.until(d -> {
            String statut = d.findElement(MESSAGE_CODE_PROMO).getDomAttribute("data-status");
            return "success".equals(statut) || "error".equals(statut);
        });
        return this;
    }

    public PanierPage viderLePanier() {
        return repondreALaConfirmationDeVidage(true);
    }

    public PanierPage annulerLeVidageDuPanier() {
        return repondreALaConfirmationDeVidage(false);
    }

    public CommandePage passerCommande() {
        cliquer(BOUTON_COMMANDER); // elementToBeClickable : attend que le bouton soit réactivé
        return new CommandePage(driver);
    }

    // ------------------------------------------------------------------ Lectures

    public int nombreDeLignes() {
        return driver.findElements(LIGNES).size();
    }

    public boolean estVide() {
        return estAffiche(PANIER_VIDE);
    }

    public int quantiteDe(String nomProduit) {
        return Integer.parseInt(driver.findElement(ligne(nomProduit)).findElement(By.className("item-qty")).getText());
    }

    public long sousTotalEnCentimes() {
        return centimes(driver.findElement(SOUS_TOTAL));
    }

    public long remiseEnCentimes() {
        return centimes(driver.findElement(REMISE));
    }

    public long fraisDeLivraisonEnCentimes() {
        return centimes(driver.findElement(LIVRAISON));
    }

    public long totalEnCentimes() {
        return centimes(driver.findElement(TOTAL));
    }

    public String totalAffiche() {
        return lireTexte(TOTAL);
    }

    public String messageCodePromo() {
        return lireTexte(MESSAGE_CODE_PROMO);
    }

    public String dernierMessageAlerte() {
        return dernierMessageAlerte;
    }

    // ------------------------------------------------------------------ Interne

    private PanierPage changerQuantite(String nomProduit, String classeDuBouton, int variation) {
        int quantiteAttendue = quantiteDe(nomProduit) + variation;
        cliquer(boutonDeLaLigne(nomProduit, classeDuBouton));
        // Condition personnalisée (lambda) : la ligne affiche la nouvelle quantité
        wait.until(d -> quantiteDe(nomProduit) == quantiteAttendue);
        attendreStabilite();
        return this;
    }

    private PanierPage repondreALaConfirmationDeVidage(boolean confirmer) {
        cliquer(BOUTON_VIDER);
        Alert alerte = wait.until(ExpectedConditions.alertIsPresent()); // window.confirm() natif
        dernierMessageAlerte = alerte.getText();
        if (confirmer) {
            alerte.accept();
            attendreVisible(PANIER_VIDE);
        } else {
            alerte.dismiss();
        }
        return this;
    }

    private void attendreStabilite() {
        wait.until(ExpectedConditions.attributeToBe(LISTE, "data-state", "ready"));
    }

    private static By ligne(String nomProduit) {
        return By.xpath(String.format(LIGNE_PAR_NOM, nomProduit));
    }

    private static By boutonDeLaLigne(String nomProduit, String classeDuBouton) {
        return By.xpath(String.format(LIGNE_PAR_NOM, nomProduit)
                + "//button[contains(@class,'" + classeDuBouton + "')]");
    }
}
