package fr.formation.selenium.steps;

import fr.formation.selenium.pages.PanierPage;
import io.cucumber.java.fr.Alors;
import io.cucumber.java.fr.Et;
import io.cucumber.java.fr.Lorsque;

import static org.assertj.core.api.Assertions.assertThat;

/** Steps du cas n°3 (panier : quantités, code promo, vidage, Page Object Model). */
public class PanierSteps {

    private final TestContext contexte;

    public PanierSteps(TestContext contexte) {
        this.contexte = contexte;
    }

    @Lorsque("j'ajoute le produit {string} au panier")
    public void jAjouteLeProduitAuPanier(String nomProduit) {
        contexte.cataloguePage(contexte.cataloguePage().ajouterAuPanier(nomProduit));
    }

    @Lorsque("je vais au panier")
    public void jeVaisAuPanier() {
        contexte.panierPage(contexte.cataloguePage().header().allerAuPanier());
    }

    @Lorsque("j'augmente la quantité de {string} {int} fois")
    public void jAugmenteLaQuantiteDeFois(String nomProduit, int nombreDeFois) {
        PanierPage panier = contexte.panierPage();
        for (int i = 0; i < nombreDeFois; i++) {
            panier = panier.augmenterQuantite(nomProduit);
        }
        contexte.panierPage(panier);
    }

    @Lorsque("j'applique le code promo {string}")
    public void jAppliqueLeCodePromo(String code) {
        contexte.panierPage(contexte.panierPage().appliquerCodePromo(code));
    }

    @Et("j'annule le vidage du panier")
    public void jAnnuleLeVidageDuPanier() {
        contexte.panierPage(contexte.panierPage().annulerLeVidageDuPanier());
    }

    @Lorsque("je vide le panier")
    public void jeVideLePanier() {
        contexte.panierPage(contexte.panierPage().viderLePanier());
    }

    @Alors("la dernière notification contient {string}")
    public void laDerniereNotificationContient(String texteAttendu) {
        assertThat(contexte.cataloguePage().derniereNotification()).contains(texteAttendu);
    }

    @Alors("le badge du panier affiche {int} article\\(s)")
    public void leBadgeDuPanierAffiche(int nombreAttendu) {
        assertThat(contexte.cataloguePage().header().nombreArticlesPanier()).isEqualTo(nombreAttendu);
    }

    @Alors("le panier contient {int} ligne\\(s)")
    public void lePanierContientLignes(int nombreAttendu) {
        assertThat(contexte.panierPage().nombreDeLignes()).isEqualTo(nombreAttendu);
    }

    @Alors("le sous-total du panier est de {long} centimes")
    public void leSousTotalDuPanierEstDeCentimes(long valeurAttendue) {
        assertThat(contexte.panierPage().sousTotalEnCentimes()).isEqualTo(valeurAttendue);
    }

    @Alors("les frais de livraison sont de {long} centimes")
    public void lesFraisDeLivraisonSontDeCentimes(long valeurAttendue) {
        assertThat(contexte.panierPage().fraisDeLivraisonEnCentimes()).isEqualTo(valeurAttendue);
    }

    @Alors("le total du panier est de {long} centimes")
    public void leTotalDuPanierEstDeCentimes(long valeurAttendue) {
        assertThat(contexte.panierPage().totalEnCentimes()).isEqualTo(valeurAttendue);
    }

    @Alors("le total affiché du panier est {string}")
    public void leTotalAfficheDuPanierEst(String texteAttendu) {
        assertThat(contexte.panierPage().totalAffiche()).isEqualTo(texteAttendu);
    }

    @Alors("la quantité de {string} est {int}")
    public void laQuantiteDeEst(String nomProduit, int quantiteAttendue) {
        assertThat(contexte.panierPage().quantiteDe(nomProduit)).isEqualTo(quantiteAttendue);
    }

    @Alors("le message du code promo est {string}")
    public void leMessageDuCodePromoEst(String messageAttendu) {
        assertThat(contexte.panierPage().messageCodePromo()).isEqualTo(messageAttendu);
    }

    @Alors("la remise du panier est de {long} centimes")
    public void laRemiseDuPanierEstDeCentimes(long valeurAttendue) {
        assertThat(contexte.panierPage().remiseEnCentimes()).isEqualTo(valeurAttendue);
    }

    @Alors("le dernier message d'alerte est {string}")
    public void leDernierMessageDAlerteEst(String messageAttendu) {
        assertThat(contexte.panierPage().dernierMessageAlerte()).isEqualTo(messageAttendu);
    }

    @Alors("le panier est vide")
    public void lePanierEstVide() {
        assertThat(contexte.panierPage().estVide()).isTrue();
    }

    @Alors("le produit {string} est en rupture de stock")
    public void leProduitEstEnRuptureDeStock(String nomProduit) {
        assertThat(contexte.cataloguePage().estEnRupture(nomProduit)).isTrue();
    }
}
