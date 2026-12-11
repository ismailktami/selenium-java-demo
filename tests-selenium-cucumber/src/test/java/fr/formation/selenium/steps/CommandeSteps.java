package fr.formation.selenium.steps;

import fr.formation.selenium.data.CarteBancaire;
import fr.formation.selenium.data.Client;
import io.cucumber.java.fr.Alors;
import io.cucumber.java.fr.Et;
import io.cucumber.java.fr.Lorsque;

import static org.assertj.core.api.Assertions.assertThat;

/** Steps du cas n°4 (parcours d'achat complet : paiement, confirmation, historique des commandes). */
public class CommandeSteps {

    private final TestContext contexte;

    public CommandeSteps(TestContext contexte) {
        this.contexte = contexte;
    }

    @Lorsque("je passe la commande")
    public void jePasseLaCommande() {
        contexte.commandePage(contexte.panierPage().passerCommande());
    }

    @Et("je renseigne les coordonnées du client {string}")
    public void jeRenseigneLesCoordonneesDuClient(String identifiant) {
        Client client = "bob.lent".equals(identifiant) ? Client.bob() : Client.alice();
        contexte.commandePage(contexte.commandePage().remplirCoordonnees(client));
    }

    @Et("je renseigne la carte bancaire acceptée")
    public void jeRenseigneLaCarteBancaireAcceptee() {
        contexte.commandePage(contexte.commandePage().remplirCarte(CarteBancaire.acceptee()));
    }

    @Et("je renseigne la carte bancaire refusée")
    public void jeRenseigneLaCarteBancaireRefusee() {
        contexte.commandePage(contexte.commandePage().remplirCarte(CarteBancaire.refusee()));
    }

    @Et("je paie la commande")
    public void jePaieLaCommande() {
        contexte.confirmationPage(contexte.commandePage().payer());
    }

    @Et("je paie la commande en attendant un refus")
    public void jePaieLaCommandeEnAttendantUnRefus() {
        contexte.commandePage(contexte.commandePage().payerEnAttendantUnRefus());
    }

    @Et("je valide le formulaire de paiement sans le remplir")
    public void jeValideLeFormulaireDePaiementSansLeRemplir() {
        contexte.commandePage(contexte.commandePage().validerFormulaireInvalide());
    }

    @Lorsque("je consulte mes commandes")
    public void jeConsulteMesCommandes() {
        contexte.commandesPage(contexte.confirmationPage().voirMesCommandes());
    }

    @Alors("le titre de confirmation est {string}")
    public void leTitreDeConfirmationEst(String titreAttendu) {
        assertThat(contexte.confirmationPage().titreConfirmation()).isEqualTo(titreAttendu);
    }

    @Alors("le numéro de commande respecte le format {string}")
    public void leNumeroDeCommandeRespecteLeFormat(String regexAttendue) {
        String numero = contexte.confirmationPage().numeroDeCommande();
        contexte.numeroDeCommande(numero); // la page de confirmation disparaît après navigation
        assertThat(numero).matches(regexAttendue);
    }

    @Alors("le total de la commande confirmée est de {long} centimes")
    public void leTotalDeLaCommandeConfirmeeEstDeCentimes(long valeurAttendue) {
        assertThat(contexte.confirmationPage().totalEnCentimes()).isEqualTo(valeurAttendue);
    }

    @Alors("le numéro de commande figure dans l'historique")
    public void leNumeroDeCommandeFigureDansLHistorique() {
        assertThat(contexte.commandesPage().numerosDeCommande()).contains(contexte.numeroDeCommande());
    }

    @Alors("le message d'erreur de paiement est {string}")
    public void leMessageDErreurDePaiementEst(String messageAttendu) {
        assertThat(contexte.commandePage().messageErreurPaiement()).isEqualTo(messageAttendu);
    }

    @Alors("le formulaire de paiement contient {int} champ\\(s) en erreur")
    public void leFormulaireDePaiementContientChampsEnErreur(int nombreAttendu) {
        assertThat(contexte.commandePage().champsEnErreur()).hasSize(nombreAttendu);
    }

    @Alors("le résumé des erreurs est {string}")
    public void leResumeDesErreursEst(String messageAttendu) {
        assertThat(contexte.commandePage().resumeDesErreurs()).isEqualTo(messageAttendu);
    }

    @Alors("l'erreur du champ {string} est {string}")
    public void lErreurDuChampEst(String idDuChamp, String messageAttendu) {
        assertThat(contexte.commandePage().erreurDuChamp(idDuChamp)).isEqualTo(messageAttendu);
    }
}
