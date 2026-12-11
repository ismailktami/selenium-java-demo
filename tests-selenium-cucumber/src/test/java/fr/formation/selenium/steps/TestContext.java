package fr.formation.selenium.steps;

import fr.formation.selenium.core.DriverManager;
import fr.formation.selenium.pages.CataloguePage;
import fr.formation.selenium.pages.CommandePage;
import fr.formation.selenium.pages.CommandesPage;
import fr.formation.selenium.pages.ConfirmationPage;
import fr.formation.selenium.pages.LoginPage;
import fr.formation.selenium.pages.PanierPage;
import org.openqa.selenium.WebDriver;

/**
 * Fait circuler le Page Object « courant » entre les step definitions d'un même scénario.
 *
 * <p>Cucumber instancie une classe différente par fichier de steps ; {@code TestContext} est le
 * point de partage entre elles (équivalent d'un champ d'instance dans un test TestNG classique).
 * Un {@code ThreadLocal} est inutile ici : {@link DriverManager} gère déjà l'isolation par thread,
 * et Cucumber crée une instance neuve de {@code TestContext} par scénario (injection par
 * constructeur serait possible avec PicoContainer, mais une instance partagée via Hooks suffit
 * pour ce projet pédagogique).</p>
 */
public class TestContext {

    private LoginPage loginPage;
    private CataloguePage cataloguePage;
    private PanierPage panierPage;
    private CommandePage commandePage;
    private ConfirmationPage confirmationPage;
    private CommandesPage commandesPage;
    private String numeroDeCommande;

    public WebDriver driver() {
        return DriverManager.getDriver();
    }

    public LoginPage loginPage() {
        if (loginPage == null) {
            loginPage = LoginPage.ouvrir(driver());
        }
        return loginPage;
    }

    public void loginPage(LoginPage page) {
        this.loginPage = page;
    }

    public CataloguePage cataloguePage() {
        return cataloguePage;
    }

    public void cataloguePage(CataloguePage page) {
        this.cataloguePage = page;
    }

    public PanierPage panierPage() {
        return panierPage;
    }

    public void panierPage(PanierPage page) {
        this.panierPage = page;
    }

    public CommandePage commandePage() {
        return commandePage;
    }

    public void commandePage(CommandePage page) {
        this.commandePage = page;
    }

    public ConfirmationPage confirmationPage() {
        return confirmationPage;
    }

    public void confirmationPage(ConfirmationPage page) {
        this.confirmationPage = page;
    }

    public CommandesPage commandesPage() {
        return commandesPage;
    }

    public void commandesPage(CommandesPage page) {
        this.commandesPage = page;
    }

    public String numeroDeCommande() {
        return numeroDeCommande;
    }

    public void numeroDeCommande(String numero) {
        this.numeroDeCommande = numero;
    }
}
