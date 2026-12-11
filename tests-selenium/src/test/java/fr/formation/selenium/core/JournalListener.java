package fr.formation.selenium.core;

import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.Arrays;

/**
 * Listener TestNG : journalise le début et le résultat de chaque test dans la console.
 * Très utile pour lire les logs d'une pipeline, surtout en exécution parallèle.
 *
 * <p>Déclaré dans les suites ({@code <listeners>}) : aucun test n'a besoin de le connaître.</p>
 */
public class JournalListener implements ITestListener {

    @Override
    public void onTestStart(ITestResult resultat) {
        journaliser("DEBUT ", resultat, "");
    }

    @Override
    public void onTestSuccess(ITestResult resultat) {
        journaliser("OK    ", resultat, duree(resultat));
    }

    @Override
    public void onTestFailure(ITestResult resultat) {
        Throwable cause = resultat.getThrowable();
        String message = cause == null ? "" : " -> " + cause.getClass().getSimpleName() + " : "
                + String.valueOf(cause.getMessage()).lines().findFirst().orElse("");
        journaliser("ECHEC ", resultat, duree(resultat) + message);
    }

    @Override
    public void onTestSkipped(ITestResult resultat) {
        journaliser("IGNORE", resultat, "");
    }

    private static void journaliser(String statut, ITestResult resultat, String details) {
        Object[] parametres = resultat.getParameters();
        String donnees = parametres.length == 0 ? "" : " " + Arrays.toString(parametres);
        System.out.printf("[%s] %s %s.%s%s %s%n",
                Thread.currentThread().getName(), statut,
                resultat.getTestClass().getRealClass().getSimpleName(),
                resultat.getMethod().getMethodName(), donnees, details);
    }

    private static String duree(ITestResult resultat) {
        return "(" + (resultat.getEndMillis() - resultat.getStartMillis()) + " ms)";
    }
}
