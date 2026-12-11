package fr.formation.selenium.steps;

import io.cucumber.java.fr.Alors;
import io.cucumber.java.fr.Lorsque;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** Steps du cas n°2 (catalogue : recherche, filtre, tri, pagination asynchrones). */
public class CatalogueSteps {

    private final TestContext contexte;

    public CatalogueSteps(TestContext contexte) {
        this.contexte = contexte;
    }

    @Lorsque("je recherche {string} dans le catalogue")
    public void jeRechercheDansLeCatalogue(String terme) {
        contexte.cataloguePage(contexte.cataloguePage().rechercher(terme));
    }

    @Lorsque("je filtre le catalogue par la catégorie {string}")
    public void jeFiltreLeCatalogueParLaCategorie(String libelle) {
        contexte.cataloguePage(contexte.cataloguePage().filtrerParCategorie(libelle));
    }

    @Lorsque("je trie le catalogue par {string}")
    public void jeTrieLeCatalogue(String libelle) {
        contexte.cataloguePage(contexte.cataloguePage().trierPar(libelle));
    }

    @Lorsque("j'affiche plus de produits dans le catalogue")
    public void jAfficheplusDeProduits() {
        contexte.cataloguePage(contexte.cataloguePage().afficherPlusDeProduits());
    }

    @Alors("le catalogue affiche {int} produit\\(s)")
    public void leCatalogueAffiche(int nombreAttendu) {
        assertThat(contexte.cataloguePage().nombreDeProduitsAffiches()).isEqualTo(nombreAttendu);
    }

    @Alors("le compteur de résultats affiche {string}")
    public void leCompteurDeResultatsAffiche(String texteAttendu) {
        assertThat(contexte.cataloguePage().compteurDeResultats()).isEqualTo(texteAttendu);
    }

    @Alors("le message « aucun résultat » est {string}")
    public void leMessageAucunResultatEst(String messageAttendu) {
        assertThat(contexte.cataloguePage().messageAucunResultat()).isEqualTo(messageAttendu);
    }

    @Alors("le produit {string} est affiché")
    public void leProduitEstAffiche(String nomProduit) {
        assertThat(contexte.cataloguePage().nomsDesProduits()).contains(nomProduit);
    }

    @Alors("le produit en 12e position est {string}")
    public void leProduitEnPositionEst(String nomAttendu) {
        List<String> noms = contexte.cataloguePage().nomsDesProduits();
        assertThat(noms.get(11)).isEqualTo(nomAttendu);
    }

    @Alors("les prix des produits affichés sont, en centimes : {string}")
    public void lesPrixDesProduitsAffichesSont(String listePrix) {
        List<Long> prixAttendus = Stream.of(listePrix.split(","))
                .map(String::trim)
                .map(Long::parseLong)
                .toList();
        assertThat(contexte.cataloguePage().prixDesProduitsEnCentimes()).isEqualTo(prixAttendus);
    }
}
