package fr.formation.selenium.etape5;

import fr.formation.selenium.core.BaseTest;
import fr.formation.selenium.core.Config;
import fr.formation.selenium.data.CarteBancaire;
import fr.formation.selenium.data.Client;
import fr.formation.selenium.data.JeuxDeDonnees;
import fr.formation.selenium.data.Utilisateur;
import fr.formation.selenium.pages.CataloguePage;
import fr.formation.selenium.pages.CommandePage;
import fr.formation.selenium.pages.CommandesPage;
import fr.formation.selenium.pages.ConfirmationPage;
import fr.formation.selenium.pages.LoginPage;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.time.Duration;
import java.util.List;

import static fr.formation.selenium.data.Utilisateur.ALICE;
import static fr.formation.selenium.data.Utilisateur.BOB_LENT;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * CAS N°5 - Cas critiques et robustesse.
 *
 * <ul>
 *   <li>data-driven : un même scénario rejoué avec 7 jeux de données ({@code @DataProvider}) ;</li>
 *   <li>paiement refusé puis accepté : traitement asynchrone long, panier conservé ;</li>
 *   <li>statut de commande qui évolue tout seul : {@code FluentWait} avec polling ;</li>
 *   <li>utilisateur 3 × plus lent : la preuve que nos attentes explicites sont robustes ;</li>
 *   <li>sécurité : une page protégée redirige vers la connexion ;</li>
 *   <li>assertions « douces » ({@link SoftAssert}) et capture d'écran automatique en cas d'échec.</li>
 * </ul>
 */
public class CasCritiquesTest extends BaseTest {

    @Test(dataProvider = "saisiesInvalides", dataProviderClass = JeuxDeDonnees.class,
          groups = "regression",
          description = "Chaque saisie invalide est signalée sur le bon champ, avec le bon message")
    public void uneSaisieInvalideEstSignaleeSurLeBonChamp(String champ, String valeur, String messageAttendu) {
        CommandePage commande = allerJusquAuPaiement(ALICE, "Mug du testeur")
                .remplirCoordonnees(Client.alice())
                .remplirCarte(CarteBancaire.acceptee())
                .saisirDansLeChamp(champ, valeur)
                .validerFormulaireInvalide();

        assertEquals(commande.champsEnErreur(), List.of(champ), "Seul le champ modifié doit être en erreur");
        assertEquals(commande.erreurDuChamp(champ), messageAttendu);
        assertEquals(commande.resumeDesErreurs(), "Le formulaire contient 1 erreur.");
    }

    @Test(groups = {"smoke", "regression"},
          description = "Cas n°5 - Un paiement refusé conserve le panier et peut être retenté")
    public void unPaiementRefuseConserveLePanierEtPeutEtreRetente() {
        CommandePage commande = allerJusquAuPaiement(ALICE, "Casque audio sans fil")
                .remplirCoordonnees(Client.alice())
                .remplirCarte(CarteBancaire.refusee())
                .payerEnAttendantUnRefus();

        assertEquals(commande.messageErreurPaiement(),
                "Paiement refusé par votre banque. Aucun montant n'a été débité.");
        assertEquals(commande.header().nombreArticlesPanier(), 1, "Le panier doit être conservé après un refus");

        ConfirmationPage confirmation = commande.remplirCarte(CarteBancaire.acceptee()).payer();

        // SoftAssert : toutes les vérifications sont exécutées, les échecs sont listés ensemble à la fin.
        SoftAssert verifications = new SoftAssert();
        verifications.assertEquals(confirmation.titreConfirmation(), "Merci pour votre commande !");
        verifications.assertEquals(confirmation.totalEnCentimes(), 12900L);
        verifications.assertEquals(confirmation.nombreArticles(), "1 article");
        verifications.assertEquals(confirmation.header().nombreArticlesPanier(), 0);
        verifications.assertAll();
    }

    @Test(groups = "regression",
          description = "Le statut d'une commande évolue seul jusqu'à « Expédiée » (polling)")
    public void leStatutDeLaCommandeEvolueJusquALExpedition() {
        ConfirmationPage confirmation = allerJusquAuPaiement(ALICE, "Enceinte Bluetooth")
                .remplirCoordonnees(Client.alice())
                .remplirCarte(CarteBancaire.acceptee())
                .payer();
        String numero = confirmation.numeroDeCommande();

        CommandesPage commandes = confirmation.voirMesCommandes();
        commandes.attendreStatut(numero, "Expédiée", Duration.ofSeconds(20));

        assertEquals(commandes.statutDe(numero), "Expédiée");
    }

    @Test(groups = "regression",
          description = "Avec un utilisateur 3 x plus lent, le parcours passe grâce aux attentes explicites")
    public void unUtilisateurLentPeutCommander() {
        ConfirmationPage confirmation = allerJusquAuPaiement(BOB_LENT, "Mug du testeur", "Souris ergonomique")
                .remplirCoordonnees(Client.bob())
                .remplirCarte(CarteBancaire.acceptee())
                .payer();

        assertTrue(confirmation.numeroDeCommande().startsWith("CMD-"));
        assertEquals(confirmation.totalEnCentimes(), 5480L); // 14,90 + 39,90 = 54,80 €, livraison offerte
    }

    @Test(groups = {"smoke", "regression"},
          description = "Une page protégée ouverte sans être connecté redirige vers la connexion")
    public void unePageProtegeeRedirigeVersLaConnexion() {
        driver().get(Config.url("panier.html"));

        LoginPage connexion = new LoginPage(driver());
        assertEquals(connexion.messageInformation(), "Veuillez vous connecter pour accéder à cette page.");
        assertTrue(connexion.url().contains("/login.html"), "URL inattendue : " + connexion.url());
    }

    /** Raccourci « Given » : connexion, ajout des produits, puis page de paiement. */
    private CommandePage allerJusquAuPaiement(Utilisateur utilisateur, String... produits) {
        CataloguePage catalogue = LoginPage.ouvrir(driver()).seConnecter(utilisateur);
        for (String produit : produits) {
            catalogue.ajouterAuPanier(produit);
        }
        return catalogue.header().allerAuPanier().passerCommande();
    }
}
