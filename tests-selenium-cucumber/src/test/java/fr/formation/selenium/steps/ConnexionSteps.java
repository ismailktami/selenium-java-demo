package fr.formation.selenium.steps;

import fr.formation.selenium.data.Utilisateur;
import fr.formation.selenium.pages.LoginPage;
import io.cucumber.java.fr.Alors;
import io.cucumber.java.fr.Étantdonnéque;
import io.cucumber.java.fr.Lorsque;

import static org.assertj.core.api.Assertions.assertThat;

/** Steps du cas n°1 (connexion / déconnexion) et pré-requis des autres fonctionnalités. */
public class ConnexionSteps {

    private final TestContext contexte;

    public ConnexionSteps(TestContext contexte) {
        this.contexte = contexte;
    }

    @Étantdonnéque("je suis sur la page de connexion de ShopLab")
    public void jeSuisSurLaPageDeConnexion() {
        contexte.loginPage(LoginPage.ouvrir(contexte.driver()));
    }

    @Étantdonnéque("je suis connecté en tant qu'{string}")
    public void jeSuisConnecteEnTantQue(String identifiant) {
        Utilisateur utilisateur = Utilisateur.parIdentifiant(identifiant);
        LoginPage login = LoginPage.ouvrir(contexte.driver());
        contexte.cataloguePage(login.seConnecter(utilisateur));
    }

    @Lorsque("je me connecte avec l'identifiant {string} et le mot de passe {string}")
    public void jeMeConnecteAvecSucces(String identifiant, String motDePasse) {
        contexte.cataloguePage(contexte.loginPage().seConnecter(identifiant, motDePasse));
    }

    @Lorsque("je tente de me connecter avec l'identifiant {string} et le mot de passe {string}")
    public void jeTenteDeMeConnecter(String identifiant, String motDePasse) {
        contexte.loginPage(contexte.loginPage().seConnecterEnEchec(identifiant, motDePasse));
    }

    @Lorsque("je me déconnecte")
    public void jeMeDeconnecte() {
        contexte.loginPage(contexte.cataloguePage().header().seDeconnecter());
    }

    @Alors("je suis redirigé vers le catalogue")
    public void jeSuisRedirigeVersLeCatalogue() {
        assertThat(contexte.cataloguePage().url()).endsWith("/catalogue.html");
    }

    @Alors("le nom affiché est {string}")
    public void leNomAfficheEst(String nomAttendu) {
        assertThat(contexte.cataloguePage().header().utilisateurConnecte()).isEqualTo(nomAttendu);
    }

    @Alors("je reste sur la page de connexion")
    public void jeResteSurLaPageDeConnexion() {
        assertThat(contexte.driver().getCurrentUrl()).endsWith("/login.html");
    }

    @Alors("le message d'erreur affiché est {string}")
    public void leMessageDErreurAfficheEst(String messageAttendu) {
        assertThat(contexte.loginPage().messageErreur()).isEqualTo(messageAttendu);
    }

    @Alors("le message d'information affiché est {string}")
    public void leMessageDInformationAfficheEst(String messageAttendu) {
        assertThat(contexte.loginPage().messageInformation()).isEqualTo(messageAttendu);
    }
}
