package fr.formation.selenium.etape1;

import fr.formation.selenium.app.ShopLab;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * CAS N°1 - Connexion / déconnexion (niveau débutant).
 *
 * <p>Objectifs : créer un WebDriver, naviguer, localiser des éléments (id, name, CSS, XPath,
 * linkText), interagir (sendKeys, click), vérifier (assertions TestNG) et toujours fermer
 * le navigateur.</p>
 *
 * <p>Ici, tout est volontairement « brut » : le driver est créé en dur et les locators sont
 * répétés. Les étapes suivantes vont corriger ces défauts.</p>
 */
public class ConnexionTest {

    private WebDriver driver;

    @BeforeMethod
    public void ouvrirLaPageDeConnexion() {
        // Selenium Manager (inclus dans Selenium 4.6+) télécharge le bon chromedriver tout seul.
        driver = new ChromeDriver();
        driver.manage().window().setSize(new Dimension(1366, 900));
        // ShopLab doit être démarrée à part (dossier application-shoplab).
        driver.get(ShopLab.url("login.html"));
    }

    @AfterMethod(alwaysRun = true)
    public void fermerLeNavigateur() {
        // quit() ferme TOUTES les fenêtres et arrête le processus chromedriver (close() ne ferme que l'onglet).
        if (driver != null) {
            driver.quit();
        }
    }

    @Test(description = "Cas n°1 - Un utilisateur valide se connecte puis se déconnecte")
    public void unUtilisateurValideSeConnectePuisSeDeconnecte() {
        // GIVEN : on est sur la page de connexion
        assertEquals(driver.getTitle(), "ShopLab - Connexion");

        // WHEN : on saisit des identifiants valides
        driver.findElement(By.id("username")).sendKeys("alice");                 // par id
        driver.findElement(By.name("password")).sendKeys("Selenium2026!");       // par attribut name
        driver.findElement(By.cssSelector("button[type='submit']")).click();     // par sélecteur CSS

        // THEN : on arrive sur le catalogue, connecté·e en tant qu'Alice
        assertTrue(driver.getCurrentUrl().endsWith("/catalogue.html"),
                "URL inattendue après connexion : " + driver.getCurrentUrl());
        assertEquals(driver.findElement(By.id("user-name")).getText(), "Alice Martin");

        // WHEN : on se déconnecte
        driver.findElement(By.linkText("Déconnexion")).click();                  // par texte du lien

        // THEN : retour à la page de connexion avec un message d'information
        assertEquals(driver.findElement(By.id("login-info")).getText(), "Vous avez été déconnecté.");
    }

    @Test(description = "Un mot de passe incorrect affiche une erreur et on reste sur la page")
    public void unMauvaisMotDePasseAfficheUneErreur() {
        seConnecter("alice", "mauvais-mot-de-passe");

        WebElement erreur = driver.findElement(By.xpath("//div[@role='alert']"));  // par XPath
        assertTrue(erreur.isDisplayed(), "Le message d'erreur devrait être visible");
        assertEquals(erreur.getText(), "Identifiant ou mot de passe incorrect.");
        assertTrue(driver.getCurrentUrl().endsWith("/login.html"));
    }

    @Test(description = "Un compte verrouillé ne peut pas se connecter")
    public void unCompteVerrouilleNePeutPasSeConnecter() {
        seConnecter("charlie.bloque", "Selenium2026!");

        assertEquals(driver.findElement(By.id("login-error")).getText(),
                "Ce compte est verrouillé. Contactez le support.");
    }

    @Test(description = "Un identifiant vide est signalé")
    public void unIdentifiantVideEstSignale() {
        seConnecter("", "Selenium2026!");

        assertEquals(driver.findElement(By.id("login-error")).getText(), "L'identifiant est obligatoire.");
    }

    /** Première factorisation... qui annonce le Page Object Model de l'étape 3. */
    private void seConnecter(String identifiant, String motDePasse) {
        driver.findElement(By.id("username")).sendKeys(identifiant);
        driver.findElement(By.id("password")).sendKeys(motDePasse);
        driver.findElement(By.id("login-button")).click();
    }
}
