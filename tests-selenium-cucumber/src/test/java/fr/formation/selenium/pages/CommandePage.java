package fr.formation.selenium.pages;

import fr.formation.selenium.data.CarteBancaire;
import fr.formation.selenium.data.Client;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/** Page de paiement : formulaire, validation et traitement asynchrone du paiement. */
public class CommandePage extends PageConnectee {

    /** Le paiement est l'opération la plus lente : il mérite son propre timeout. */
    private static final Duration TIMEOUT_PAIEMENT = Duration.ofSeconds(20);

    private static final By FORMULAIRE = By.id("checkout-form");
    private static final By PRENOM = By.id("firstname");
    private static final By NOM = By.id("lastname");
    private static final By EMAIL = By.id("email");
    private static final By ADRESSE = By.id("address");
    private static final By CODE_POSTAL = By.id("zip");
    private static final By VILLE = By.id("city");
    private static final By NUMERO_CARTE = By.id("card-number");
    private static final By EXPIRATION = By.id("card-expiry");
    private static final By CRYPTOGRAMME = By.id("card-cvc");
    private static final By BOUTON_PAYER = By.id("pay-button");
    private static final By TRAITEMENT_EN_COURS = By.id("payment-processing");
    private static final By ERREUR_PAIEMENT = By.id("payment-error");
    private static final By RESUME_DES_ERREURS = By.id("form-errors");
    private static final By ERREURS_VISIBLES = By.cssSelector(".field-error:not([hidden])");
    private static final By TOTAL = By.id("checkout-total");

    public CommandePage(WebDriver driver) {
        super(driver);
        attendreVisible(FORMULAIRE);
    }

    // ------------------------------------------------------------------ Actions

    public CommandePage remplirCoordonnees(Client client) {
        saisir(PRENOM, client.prenom());
        saisir(NOM, client.nom());
        saisir(EMAIL, client.email());
        saisir(ADRESSE, client.adresse());
        saisir(CODE_POSTAL, client.codePostal());
        saisir(VILLE, client.ville());
        return this;
    }

    public CommandePage remplirCarte(CarteBancaire carte) {
        saisir(NUMERO_CARTE, carte.numero());
        saisir(EXPIRATION, carte.expiration());
        saisir(CRYPTOGRAMME, carte.cryptogramme());
        return this;
    }

    /** Remplace la valeur d'un champ, identifié par son id HTML (utile pour le data-driven). */
    public CommandePage saisirDansLeChamp(String idDuChamp, String valeur) {
        saisir(By.id(idDuChamp), valeur);
        return this;
    }

    /** Paiement qui DOIT réussir : on attend la page de confirmation. */
    public ConfirmationPage payer() {
        cliquer(BOUTON_PAYER);
        new WebDriverWait(driver, TIMEOUT_PAIEMENT).until(ExpectedConditions.urlContains("confirmation.html"));
        return new ConfirmationPage(driver);
    }

    /** Paiement qui DOIT être refusé : on attend la fin du traitement puis le message d'erreur. */
    public CommandePage payerEnAttendantUnRefus() {
        cliquer(BOUTON_PAYER);
        WebDriverWait attentePaiement = new WebDriverWait(driver, TIMEOUT_PAIEMENT);
        attentePaiement.until(ExpectedConditions.invisibilityOfElementLocated(TRAITEMENT_EN_COURS));
        attentePaiement.until(ExpectedConditions.visibilityOfElementLocated(ERREUR_PAIEMENT));
        return this;
    }

    /** Soumission d'un formulaire invalide : la validation est immédiate (côté navigateur). */
    public CommandePage validerFormulaireInvalide() {
        cliquer(BOUTON_PAYER);
        attendreVisible(RESUME_DES_ERREURS);
        return this;
    }

    // ------------------------------------------------------------------ Lectures

    public List<String> champsEnErreur() {
        return driver.findElements(ERREURS_VISIBLES).stream()
                .map(erreur -> erreur.getDomAttribute("data-for"))
                .toList();
    }

    public String erreurDuChamp(String idDuChamp) {
        return lireTexte(By.id("error-" + idDuChamp));
    }

    public String resumeDesErreurs() {
        return lireTexte(RESUME_DES_ERREURS);
    }

    public String messageErreurPaiement() {
        return lireTexte(ERREUR_PAIEMENT);
    }

    public long totalEnCentimes() {
        return centimes(driver.findElement(TOTAL));
    }
}
