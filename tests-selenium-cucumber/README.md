# Formation Selenium - tests end-to-end (Cucumber / BDD)

Variante **BDD** du projet [`tests-selenium`](../tests-selenium) : **les mêmes scénarios**, sur
la même application de démonstration (**ShopLab**, dossier `../application-shoplab`), mais écrits
en **Gherkin** (fichiers `.feature`) et exécutés avec **Cucumber 7 + Selenium 4 + JUnit 5 + Maven**,
au lieu de TestNG avec des méthodes `@Test`.

Objectif pédagogique : comparer les deux approches sur un **même métier** (connexion, catalogue,
panier, parcours d'achat) pour voir ce que Cucumber apporte (scénarios lisibles par un non-développeur,
séparation stricte scénario / implémentation) et ce qu'il coûte (une couche de « step definitions »
à maintenir, un mapping texte → code à ne pas casser).

Les **Page Objects** (`pages/`) et la configuration (`core/`) sont identiques à `tests-selenium` :
seule la couche d'exécution change (hooks Cucumber au lieu de `BaseTest` TestNG, step definitions
au lieu de méthodes `@Test`).

| Fichier `.feature` | Équivalent dans `tests-selenium` | Thème |
|---|---|---|
| `connexion.feature` | `etape1/ConnexionTest` | Connexion / déconnexion |
| `catalogue.feature` | `etape2/CatalogueAttentesTest` | Recherche, filtre, tri, pagination asynchrones |
| `panier.feature` | `etape3/PanierTest` | Panier : quantités, code promo, vidage, rupture de stock |
| `parcours_achat.feature` | `etape4/ParcoursAchatTest` | Parcours d'achat complet + validation de formulaire |

## Prérequis

Identiques à `tests-selenium` : **JDK 17+**, **Maven 3.9+**, **Chrome** et **Firefox** installés.
Aucun driver à installer (Selenium Manager).

## Démarrage rapide

**1. Démarrer l'application testée** (dossier `application-shoplab`, voir le README racine) :
`demarrer-shoplab.bat` (Windows) ou `./demarrer-shoplab.sh` (Mac / Linux). Elle répond sur
<http://localhost:8765>.

**2. Lancer les tests**, depuis ce dossier `tests-selenium-cucumber` :

```bash
mvn test-compile                  # télécharge les dépendances et compile
mvn test                          # exécute toutes les .feature (Chrome, avec fenêtre)
```

## Lancer les tests

| Commande | Effet |
|---|---|
| `mvn test` | toutes les `.feature`, Chrome avec fenêtre |
| `mvn test -Dbrowser=firefox -Dheadless=true` | idem, Firefox sans fenêtre |
| `mvn test -Dcucumber.filter.tags="@smoke"` | uniquement les scénarios tagués `@smoke` |
| `mvn test -Dcucumber.filter.tags="@panier or @catalogue"` | plusieurs tags (expression Cucumber) |
| `mvn test -Dcucumber.execution.dry-run=true` | vérifie que chaque étape Gherkin a bien une step definition, sans ouvrir de navigateur |

### Tags disponibles

`@smoke`, `@regression`, `@connexion`, `@catalogue`, `@panier`, `@parcours`.

### Paramètres

Mêmes clés et même ordre de priorité que `tests-selenium` (`-Dcle=valeur` > variable
d'environnement `E2E_CLE` > `src/test/resources/config.properties`) : `browser`, `headless`,
`base.url`, `grid.url`, `timeout.explicite`, `timeout.page`, `window.width` / `window.height`.
Voir le [README de tests-selenium](../tests-selenium/README.md#paramètres) pour le détail.

Rapport Cucumber : `target/cucumber-report/index.html` (HTML) et `cucumber.json`.
Captures en cas d'échec : `target/captures/` (PNG + HTML de la page), également jointes au
scénario dans le rapport HTML.

## Organisation du code

```
src/test/java/fr/formation/selenium/
├── app/        ShopLab (adresse de l'application)
├── core/       Browser, Config, DriverFactory, DriverManager, CaptureEcran
├── data/       Utilisateur, Client, CarteBancaire
├── pages/      Page Objects : BasePage, PageConnectee, Header, LoginPage, CataloguePage...
├── steps/      Step definitions Cucumber (Connexion/Catalogue/Panier/Commande) + TestContext + Hooks
└── runner/     RunCucumberTest (point d'entrée JUnit 5 / Surefire)
src/test/resources/
├── features/   Scénarios Gherkin (connexion, catalogue, panier, parcours_achat)
├── config.properties
└── env/        local.json, qa.json, prod.json
```

### Comment lire les step definitions

- **`steps/TestContext.java`** fait circuler le Page Object « courant » entre les différentes
  classes de steps d'un même scénario (injecté par Cucumber-Picocontainer).
- **`steps/Hooks.java`** ouvre un navigateur avant chaque scénario (`@Before`) et le ferme après
  (`@After`), avec capture d'écran automatique en cas d'échec — l'équivalent du `BaseTest` TestNG.
- **`steps/*Steps.java`** : une classe par thème métier, chaque méthode annotée `@EtantDonnéque`,
  `@Lorsque`, `@Alors` ou `@Et` correspond à une ligne Gherkin. Les step definitions utilisent les
  **mêmes Page Objects** que `tests-selenium` : aucune logique Selenium n'y est dupliquée, elles ne
  font qu'appeler une méthode métier (`catalogue.ajouterAuPanier(...)`) et vérifier le résultat
  avec AssertJ.

Convention : les fichiers `.feature` sont en **français** (`# language: fr`), tout comme le
vocabulaire métier du code (`seConnecter`, `ajouterAuPanier`...). Le vocabulaire technique reste
en anglais (`DriverFactory`, `TestContext`...).

## Dépannage

Voir le [README de tests-selenium](../tests-selenium/README.md#dépannage) : les causes (ShopLab
non démarrée, proxy, éléments masqués par un spinner...) sont les mêmes. Spécifique à Cucumber :

| Symptôme | Cause probable / solution |
|---|---|
| `DuplicateStepDefinitionException` | deux méthodes différentes déclarent le même texte Gherkin (ex. deux annotations sur une même méthode) |
| `UndefinedStepException` | aucune step definition ne correspond à la ligne du `.feature` ; `mvn test -Dcucumber.execution.dry-run=true` liste les étapes manquantes avec un squelette de code |
| Une parenthèse littérale dans un texte Gherkin (ex. `article(s)`) casse le matching | les parenthèses sont une syntaxe Cucumber Expressions (groupe optionnel) : les échapper dans l'annotation Java, `article\\(s)` |
