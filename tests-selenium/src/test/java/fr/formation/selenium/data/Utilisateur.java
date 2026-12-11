package fr.formation.selenium.data;

/** Comptes de démonstration de ShopLab. */
public record Utilisateur(String identifiant, String motDePasse, String nomAffiche) {

    private static final String MOT_DE_PASSE = "Selenium2026!";

    public static final Utilisateur ALICE = new Utilisateur("alice", MOT_DE_PASSE, "Alice Martin");
    /** Toutes les latences de l'application sont multipliées par 3 pour cet utilisateur. */
    public static final Utilisateur BOB_LENT = new Utilisateur("bob.lent", MOT_DE_PASSE, "Bob Lenoir");
    public static final Utilisateur CHARLIE_BLOQUE = new Utilisateur("charlie.bloque", MOT_DE_PASSE, "Charlie Dupont");
}
