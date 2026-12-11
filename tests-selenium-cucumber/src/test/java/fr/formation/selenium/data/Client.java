package fr.formation.selenium.data;

/** Coordonnées de livraison saisies sur la page de paiement. */
public record Client(String prenom, String nom, String email, String adresse, String codePostal, String ville) {

    public static Client alice() {
        return new Client("Alice", "Martin", "alice.martin@exemple.fr", "12 rue des Tests", "75011", "Paris");
    }

    public static Client bob() {
        return new Client("Bob", "Lenoir", "bob.lenoir@exemple.fr", "3 place de la Recette", "69002", "Lyon");
    }
}
