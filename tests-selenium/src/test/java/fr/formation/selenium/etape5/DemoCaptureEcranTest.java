package fr.formation.selenium.etape5;

import fr.formation.selenium.core.BaseTest;
import fr.formation.selenium.pages.CataloguePage;
import fr.formation.selenium.pages.LoginPage;
import org.testng.annotations.Test;

import static fr.formation.selenium.data.Utilisateur.ALICE;
import static org.testng.Assert.assertEquals;

/**
 * DÉMONSTRATION : ce test ÉCHOUE VOLONTAIREMENT pour montrer la capture d'écran automatique.
 * Il n'est inclus dans aucune suite : lancez-le depuis l'IDE puis ouvrez {@code target/captures/}.
 */
public class DemoCaptureEcranTest extends BaseTest {

    @Test(groups = "demo", description = "Échec volontaire : une capture PNG + HTML est enregistrée")
    public void echecVolontairePourVoirLaCapture() {
        CataloguePage catalogue = LoginPage.ouvrir(driver()).seConnecter(ALICE);

        assertEquals(catalogue.compteurDeResultats(), "13 produits",
                "Échec volontaire : ouvrez target/captures/ pour voir l'écran au moment de l'échec");
    }
}
