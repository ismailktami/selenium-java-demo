package fr.formation.selenium.data;

/** Cartes de test reconnues par ShopLab. */
public record CarteBancaire(String numero, String expiration, String cryptogramme) {

    public static CarteBancaire acceptee() {
        return new CarteBancaire("4242 4242 4242 4242", "12/30", "123");
    }

    /** La banque (simulée) refuse systématiquement ce numéro, après le délai de traitement. */
    public static CarteBancaire refusee() {
        return new CarteBancaire("4000 0000 0000 0002", "12/30", "123");
    }
}
