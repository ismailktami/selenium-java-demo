package fr.formation.selenium.pages;

import fr.formation.selenium.core.Config;
import fr.formation.selenium.data.Utilisateur;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page de connexion. */
public class LoginPage extends BasePage {

    private static final By CHAMP_IDENTIFIANT = By.id("username");
    private static final By CHAMP_MOT_DE_PASSE = By.id("password");
    private static final By BOUTON_CONNEXION = By.id("login-button");
    private static final By MESSAGE_ERREUR = By.id("login-error");
    private static final By MESSAGE_INFORMATION = By.id("login-info");

    public LoginPage(WebDriver driver) {
        super(driver);
        attendreVisible(BOUTON_CONNEXION); // la page est « chargée » quand le bouton est visible
    }

    /** Point d'entrée : ouvre la page de connexion. */
    public static LoginPage ouvrir(WebDriver driver) {
        driver.get(Config.url("login.html"));
        return new LoginPage(driver);
    }

    public CataloguePage seConnecter(String identifiant, String motDePasse) {
        remplirEtValider(identifiant, motDePasse);
        return new CataloguePage(driver);
    }

    public CataloguePage seConnecter(Utilisateur utilisateur) {
        return seConnecter(utilisateur.identifiant(), utilisateur.motDePasse());
    }

    /** Connexion qui DOIT échouer : on reste sur la même page. */
    public LoginPage seConnecterEnEchec(String identifiant, String motDePasse) {
        remplirEtValider(identifiant, motDePasse);
        attendreVisible(MESSAGE_ERREUR);
        return this;
    }

    public String messageErreur() {
        return lireTexte(MESSAGE_ERREUR);
    }

    public String messageInformation() {
        return lireTexte(MESSAGE_INFORMATION);
    }

    private void remplirEtValider(String identifiant, String motDePasse) {
        saisir(CHAMP_IDENTIFIANT, identifiant);
        saisir(CHAMP_MOT_DE_PASSE, motDePasse);
        cliquer(BOUTON_CONNEXION);
    }
}
