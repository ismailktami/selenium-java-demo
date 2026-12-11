package fr.formation.selenium.core;

import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestResult;
import org.testng.Reporter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Enregistre une capture d'écran (PNG) et le code HTML de la page dans {@code target/captures}.
 * En CI, ce dossier est publié comme artefact du job : on voit l'écran au moment de l'échec.
 */
public final class CaptureEcran {

    private static final Path DOSSIER = Path.of("target", "captures");
    private static final DateTimeFormatter HORODATAGE = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private CaptureEcran() {
    }

    public static void enregistrer(WebDriver driver, ITestResult resultat) {
        String nom = String.join("_",
                resultat.getTestClass().getRealClass().getSimpleName(),
                resultat.getMethod().getMethodName(),
                nomDuNavigateur(driver),
                HORODATAGE.format(LocalDateTime.now()));
        try {
            Files.createDirectories(DOSSIER);
            Path image = DOSSIER.resolve(nom + ".png");
            Files.write(image, ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
            Files.writeString(DOSSIER.resolve(nom + ".html"), driver.getPageSource());
            Reporter.log("Capture d'écran : " + image.toAbsolutePath(), true);
        } catch (IOException | WebDriverException e) {
            System.err.println("Capture d'écran impossible : " + e.getMessage());
        }
    }

    private static String nomDuNavigateur(WebDriver driver) {
        return driver instanceof HasCapabilities avecCapacites
                ? avecCapacites.getCapabilities().getBrowserName()
                : "navigateur";
    }
}
