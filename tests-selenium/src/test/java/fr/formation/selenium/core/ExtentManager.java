package fr.formation.selenium.core;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Fournit une instance UNIQUE d'ExtentReports pour toute l'exécution (un seul fichier HTML,
 * même avec plusieurs {@code <test>} ou suites exécutés en parallèle).
 *
 * <p>Le rapport est écrit dans {@code target/extent-reports/report.html}.</p>
 */
public final class ExtentManager {

    private static final Path RAPPORT = Path.of("target", "extent-reports", "report.html");
    private static volatile ExtentReports extent;

    private ExtentManager() {
    }

    public static ExtentReports getInstance() {
        if (extent == null) {
            synchronized (ExtentManager.class) {
                if (extent == null) {
                    extent = creer();
                }
            }
        }
        return extent;
    }

    private static ExtentReports creer() {
        ExtentSparkReporter spark = new ExtentSparkReporter(RAPPORT.toString());
        spark.config().setTheme(Theme.STANDARD);
        spark.config().setDocumentTitle("Formation Selenium - Rapport d'exécution");
        spark.config().setReportName("Tests end-to-end ShopLab");

        ExtentReports rapport = new ExtentReports();
        rapport.attachReporter(spark);
        rapport.setSystemInfo("Date", DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
                .format(LocalDateTime.now()));
        rapport.setSystemInfo("Système", System.getProperty("os.name"));
        rapport.setSystemInfo("Java", System.getProperty("java.version"));
        return rapport;
    }
}
