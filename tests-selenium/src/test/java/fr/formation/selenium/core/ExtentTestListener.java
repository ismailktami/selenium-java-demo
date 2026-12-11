package fr.formation.selenium.core;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Listener TestNG : construit un rapport ExtentReports (HTML) au fil des tests.
 *
 * <p>Déclaré dans les suites ({@code <listeners>}), comme {@link JournalListener}.
 * Un {@link ExtentTest} par méthode est conservé PAR THREAD (ConcurrentHashMap)
 * pour rester correct en exécution parallèle (voir {@link DriverManager}).</p>
 *
 * <p>{@link ExtentReports#flush()} n'est appelé qu'à la fin de toute la suite
 * ({@code onFinish(ISuite)}), pour que le fichier HTML soit complet et unique
 * même si plusieurs balises {@code <test>} s'exécutent en parallèle.</p>
 */
public class ExtentTestListener implements ITestListener, ISuiteListener {

    private static final Map<Long, ExtentTest> TESTS_COURANTS = new ConcurrentHashMap<>();

    @Override
    public void onTestStart(ITestResult resultat) {
        ExtentReports extent = ExtentManager.getInstance();
        Object[] parametres = resultat.getParameters();
        String donnees = parametres.length == 0 ? "" : " " + Arrays.toString(parametres);

        ExtentTest test = extent.createTest(
                resultat.getTestClass().getRealClass().getSimpleName()
                        + "." + resultat.getMethod().getMethodName() + donnees);
        test.assignCategory(resultat.getTestClass().getRealClass().getSimpleName());
        TESTS_COURANTS.put(Thread.currentThread().getId(), test);
    }

    @Override
    public void onTestSuccess(ITestResult resultat) {
        testCourant().log(Status.PASS, "Test réussi en " + duree(resultat));
    }

    @Override
    public void onTestFailure(ITestResult resultat) {
        ExtentTest test = testCourant();
        Throwable cause = resultat.getThrowable();
        if (cause != null) {
            test.log(Status.FAIL, cause);
        } else {
            test.log(Status.FAIL, "Test en échec en " + duree(resultat));
        }
        ajouterCaptureEcranSiPossible(test);
    }

    @Override
    public void onTestSkipped(ITestResult resultat) {
        testCourant().log(Status.SKIP, "Test ignoré : " + resultat.getSkipCausedBy());
    }

    @Override
    public void onFinish(ISuite suite) {
        ExtentManager.getInstance().flush();
    }

    private ExtentTest testCourant() {
        return TESTS_COURANTS.get(Thread.currentThread().getId());
    }

    private static String duree(ITestResult resultat) {
        return (resultat.getEndMillis() - resultat.getStartMillis()) + " ms";
    }

    private static void ajouterCaptureEcranSiPossible(ExtentTest test) {
        if (!DriverManager.hasDriver()) {
            return;
        }
        try {
            WebDriver driver = DriverManager.getDriver();
            String base64 = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
            test.addScreenCaptureFromBase64String(base64, "Capture au moment de l'échec");
        } catch (Exception e) {
            System.err.println("Capture d'écran pour ExtentReports impossible : " + e.getMessage());
        }
    }
}
