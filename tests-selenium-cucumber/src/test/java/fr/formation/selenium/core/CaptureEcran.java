package fr.formation.selenium.core;

import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;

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

    /** @return le chemin absolu du PNG enregistré, en octets, intégrable dans le rapport Cucumber. */
    public static byte[] capturer(WebDriver driver, String nomDuScenario) {
        String nom = String.join("_",
                nomDuScenario.replaceAll("[^a-zA-Z0-9-_]", "-"),
                nomDuNavigateur(driver),
                HORODATAGE.format(LocalDateTime.now()));
        try {
            Files.createDirectories(DOSSIER);
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Path image = DOSSIER.resolve(nom + ".png");
            Files.write(image, png);
            Files.writeString(DOSSIER.resolve(nom + ".html"), driver.getPageSource());
            System.out.println("Capture d'écran : " + image.toAbsolutePath());
            return png;
        } catch (IOException | WebDriverException e) {
            System.err.println("Capture d'écran impossible : " + e.getMessage());
            return new byte[0];
        }
    }

    private static String nomDuNavigateur(WebDriver driver) {
        return driver instanceof HasCapabilities avecCapacites
                ? avecCapacites.getCapabilities().getBrowserName()
                : "navigateur";
    }
}
