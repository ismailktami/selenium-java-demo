package fr.formation.selenium.etape4;

import fr.formation.selenium.core.BaseTest;
import fr.formation.selenium.data.CarteBancaire;
import fr.formation.selenium.data.Client;
import fr.formation.selenium.pages.CataloguePage;
import fr.formation.selenium.pages.CommandePage;
import fr.formation.selenium.pages.CommandesPage;
import fr.formation.selenium.pages.ConfirmationPage;
import fr.formation.selenium.pages.LoginPage;
import fr.formation.selenium.pages.PanierPage;
import org.testng.annotations.Test;

import static fr.formation.selenium.data.Utilisateur.ALICE;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * CAS N°4 - Parcours d'achat complet, multi-navigateurs.
 *
 * <p>Le test n'instancie plus aucun navigateur : {@link BaseTest} s'en charge via la
 * {@code DriverFactory}, et le navigateur se choisit SANS toucher au code :</p>
 * <pre>
 *   mvn test -Dsuite=ci -Dbrowser=firefox -Dheadless=true
 *   mvn test -Dsuite=cross-browser            (Chrome et Firefox en parallèle)
 * </pre>
 */
public class ParcoursAchatTest extends BaseTest {

    @Test(groups = {"smoke", "regression"},
          description = "Cas n°4 - De la connexion à la déconnexion, en passant par le paiement")
    public void parcoursAchatCompletDeBoutEnBout() {
        CataloguePage catalogue = LoginPage.ouvrir(driver()).seConnecter(ALICE);
        assertEquals(catalogue.header().utilisateurConnecte(), ALICE.nomAffiche());

        catalogue.rechercher("livre")
                 .ajouterAuPanier("Livre Selenium en pratique")    // 34,50 €
                 .ajouterAuPanier("Livre Tests E2E sans stress");  // 29,00 €

        PanierPage panier = catalogue.header().allerAuPanier();
        assertEquals(panier.nombreDeLignes(), 2);
        assertEquals(panier.totalEnCentimes(), 6350L, "63,50 € : la livraison est offerte");

        ConfirmationPage confirmation = panier.passerCommande()
                .remplirCoordonnees(Client.alice())
                .remplirCarte(CarteBancaire.acceptee())
                .payer();
        String numero = confirmation.numeroDeCommande();
        assertEquals(confirmation.titreConfirmation(), "Merci pour votre commande !");
        assertTrue(numero.matches("CMD-\\d{6}"), "Format de numéro inattendu : " + numero);
        assertEquals(confirmation.totalEnCentimes(), 6350L);

        CommandesPage commandes = confirmation.voirMesCommandes();
        assertTrue(commandes.numerosDeCommande().contains(numero), "La commande doit apparaître dans l'historique");
        assertEquals(commandes.header().nombreArticlesPanier(), 0, "Le panier est vidé après la commande");

        LoginPage connexion = commandes.header().seDeconnecter();
        assertEquals(connexion.messageInformation(), "Vous avez été déconnecté.");
    }

    @Test(groups = "regression",
          description = "Valider un formulaire de paiement vide signale les 9 champs obligatoires")
    public void unFormulaireVideAfficheToutesLesErreurs() {
        CommandePage commande = LoginPage.ouvrir(driver()).seConnecter(ALICE)
                .ajouterAuPanier("Souris ergonomique")
                .header().allerAuPanier()
                .passerCommande()
                .validerFormulaireInvalide();

        assertEquals(commande.champsEnErreur().size(), 9);
        assertEquals(commande.resumeDesErreurs(), "Le formulaire contient 9 erreurs.");
        assertEquals(commande.erreurDuChamp("email"), "Ce champ est obligatoire.");
    }
}
