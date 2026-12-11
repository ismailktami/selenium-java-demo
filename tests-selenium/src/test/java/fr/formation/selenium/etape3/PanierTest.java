package fr.formation.selenium.etape3;

import fr.formation.selenium.pages.CataloguePage;
import fr.formation.selenium.pages.LoginPage;
import fr.formation.selenium.pages.PanierPage;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * CAS N°3 - Panier, avec le Page Object Model.
 *
 * <p>Comparez avec les étapes 1 et 2 : plus aucun {@code By}, plus aucun {@code WebDriverWait}
 * dans le test. Le test raconte un scénario métier ; les pages ({@code fr.formation.selenium.pages})
 * savent COMMENT le réaliser et attendre au bon moment.</p>
 *
 * <p>Reste un défaut : le navigateur est toujours créé en dur ici (voir l'étape 4).</p>
 */
public class PanierTest {

    private static final String MUG = "Mug du testeur";               // 14,90 €
    private static final String CASQUE = "Casque audio sans fil";     // 129,00 €
    private static final String SOURIS = "Souris ergonomique";        // 39,90 €

    private WebDriver driver;
    private CataloguePage catalogue;

    @BeforeMethod
    public void seConnecter() {
        driver = new ChromeDriver();
        driver.manage().window().setSize(new Dimension(1366, 900));
        catalogue = LoginPage.ouvrir(driver).seConnecter("alice", "Selenium2026!");
    }

    @AfterMethod(alwaysRun = true)
    public void fermerLeNavigateur() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test(description = "Cas n°3 - Ajouter deux produits met à jour le badge, les lignes et le total")
    public void ajouterDeuxProduitsMetAJourLePanier() {
        catalogue.ajouterAuPanier(MUG);
        assertTrue(catalogue.derniereNotification().contains(MUG), "La notification doit citer le produit");

        catalogue.ajouterAuPanier(CASQUE);
        assertEquals(catalogue.header().nombreArticlesPanier(), 2);

        PanierPage panier = catalogue.header().allerAuPanier();
        assertEquals(panier.nombreDeLignes(), 2);
        assertEquals(panier.sousTotalEnCentimes(), 14390L);
        assertEquals(panier.fraisDeLivraisonEnCentimes(), 0L, "Livraison offerte au-delà de 50 €");
        assertEquals(panier.totalEnCentimes(), 14390L);
        assertEquals(panier.totalAffiche(), "143,90 €");
    }

    @Test(description = "Valeur limite : la livraison devient offerte quand le panier atteint 50 €")
    public void laLivraisonDevientOfferteAPartirDe50Euros() {
        PanierPage panier = catalogue.ajouterAuPanier(MUG).header().allerAuPanier();

        panier.augmenterQuantite(MUG).augmenterQuantite(MUG);
        assertEquals(panier.quantiteDe(MUG), 3);
        assertEquals(panier.sousTotalEnCentimes(), 4470L);
        assertEquals(panier.fraisDeLivraisonEnCentimes(), 490L);
        assertEquals(panier.totalEnCentimes(), 4960L);

        panier.augmenterQuantite(MUG); // 4 x 14,90 = 59,60 €
        assertEquals(panier.fraisDeLivraisonEnCentimes(), 0L);
        assertEquals(panier.totalEnCentimes(), 5960L);
    }

    @Test(description = "Un code promo invalide est refusé, un code valide applique -10 %")
    public void lesCodesPromoSontVerifies() {
        PanierPage panier = catalogue.ajouterAuPanier(CASQUE).header().allerAuPanier();

        panier.appliquerCodePromo("NOEL2026");
        assertEquals(panier.messageCodePromo(), "Code promo invalide ou expiré.");
        assertEquals(panier.totalEnCentimes(), 12900L);

        panier.appliquerCodePromo("SELENIUM10");
        assertEquals(panier.messageCodePromo(), "Code SELENIUM10 appliqué : -10 % sur vos articles.");
        assertEquals(panier.remiseEnCentimes(), 1290L);
        assertEquals(panier.totalEnCentimes(), 11610L);
    }

    @Test(description = "Vider le panier demande une confirmation (boîte de dialogue JavaScript)")
    public void viderLePanierDemandeUneConfirmation() {
        PanierPage panier = catalogue.ajouterAuPanier(MUG).ajouterAuPanier(SOURIS).header().allerAuPanier();

        panier.annulerLeVidageDuPanier();
        assertEquals(panier.dernierMessageAlerte(), "Voulez-vous vraiment vider votre panier ?");
        assertEquals(panier.nombreDeLignes(), 2, "Annuler ne doit rien supprimer");

        panier.viderLePanier();
        assertTrue(panier.estVide());
        assertEquals(panier.header().nombreArticlesPanier(), 0);
    }

    @Test(description = "Un produit en rupture de stock ne peut pas être ajouté")
    public void unProduitEnRuptureNePeutPasEtreAjoute() {
        catalogue.afficherPlusDeProduits(); // la lampe est sur la « 2e page »

        assertEquals(catalogue.nombreDeProduitsAffiches(), 12);
        assertTrue(catalogue.estEnRupture("Lampe de bureau LED"));
    }
}
