package fr.formation.selenium.data;

import org.testng.annotations.DataProvider;

/**
 * Jeux de données partagés (data-driven testing).
 *
 * <p>Utilisation : {@code @Test(dataProvider = "saisiesInvalides", dataProviderClass = JeuxDeDonnees.class)}.
 * Une méthode {@code @DataProvider} placée dans une autre classe que le test doit être {@code static}.</p>
 */
public final class JeuxDeDonnees {

    private JeuxDeDonnees() {
    }

    /** { identifiant du champ, valeur saisie, message d'erreur attendu } */
    @DataProvider(name = "saisiesInvalides")
    public static Object[][] saisiesInvalides() {
        return new Object[][] {
                {"email", "alice.martin@", "Adresse e-mail invalide."},
                {"zip", "750", "Le code postal doit contenir 5 chiffres."},
                {"zip", "75O11", "Le code postal doit contenir 5 chiffres."},
                {"card-number", "4242 4242 4242", "Le numéro de carte doit contenir 16 chiffres."},
                {"card-expiry", "13/30", "Format attendu : MM/AA."},
                {"card-expiry", "01/24", "La carte est expirée."},
                {"card-cvc", "12", "Le cryptogramme doit contenir 3 chiffres."},
        };
    }
}
