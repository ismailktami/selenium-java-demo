package fr.formation.selenium.data;

/** Comptes de démonstration de ShopLab. */
public record Utilisateur(String identifiant, String motDePasse, String nomAffiche) {

    private static final String MOT_DE_PASSE = "Selenium2026!";

    public static final Utilisateur ALICE = new Utilisateur("alice", MOT_DE_PASSE, "Alice Martin");
    /** Toutes les latences de l'application sont multipliées par 3 pour cet utilisateur. */
    public static final Utilisateur BOB_LENT = new Utilisateur("bob.lent", MOT_DE_PASSE, "Bob Lenoir");
    public static final Utilisateur CHARLIE_BLOQUE = new Utilisateur("charlie.bloque", MOT_DE_PASSE, "Charlie Dupont");

    /** Retrouve un utilisateur connu à partir de son identifiant (utilisé dans les step definitions). */
    public static Utilisateur parIdentifiant(String identifiant) {
        return switch (identifiant) {
            case "alice" -> ALICE;
            case "bob.lent" -> BOB_LENT;
            case "charlie.bloque" -> CHARLIE_BLOQUE;
            default -> new Utilisateur(identifiant, MOT_DE_PASSE, identifiant);
        };
    }
}
