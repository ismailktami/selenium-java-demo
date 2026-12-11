# Formation Selenium - tests end-to-end

Projet fil rouge d'une journée de formation : **5 cas de test E2E progressifs** écrits avec
**Selenium 4 + TestNG + Maven**, sur une application de démonstration fournie à part
(**ShopLab**, dossier `../application-shoplab`),
puis exécutés en intégration continue sur **Chrome et Firefox** (GitHub Actions ou GitLab CI).

| Cas | Thème | Notions principales |
|---|---|---|
| 1 | Connexion / déconnexion | WebDriver, locators, actions, assertions, cycle de vie TestNG |
| 2 | Catalogue asynchrone | attente implicite, `WebDriverWait`, `ExpectedConditions`, `FluentWait`, pièges de synchronisation |
| 3 | Panier | **Page Object Model**, composant, interface fluide, `Alert`, valeurs limites |
| 4 | Parcours d'achat complet | **DriverFactory**, `ThreadLocal`, `BaseTest`, configuration externalisée, multi-navigateurs, parallélisme |
| 5 | Cas critiques | data-driven (`@DataProvider`), `SoftAssert`, polling, captures d'écran, listener, groupes |
| CI | Pipeline | matrice de navigateurs, headless, artefacts, rapports, lancement manuel, planification |

Énoncés détaillés : [docs/EXERCICES.md](docs/EXERCICES.md)

---

## Prérequis

- **JDK 17 ou plus** (`java -version`)
- **Maven 3.9+** (`mvn -version`) avec accès à Maven Central
- **Google Chrome** et **Mozilla Firefox** installés
- Un IDE Java (IntelliJ IDEA conseillé) et Git

Aucun driver à installer : **Selenium Manager** (inclus dans Selenium) télécharge automatiquement
chromedriver / geckodriver adaptés à vos navigateurs au premier lancement.

> Derrière un proxy d'entreprise, Selenium Manager doit pouvoir accéder à Internet
> (variables `HTTPS_PROXY` / `https_proxy`). Sinon, placez les drivers dans le `PATH`.

## Démarrage rapide

**1. Démarrer l'application testée** (une fois, et laisser la fenêtre ouverte toute la journée) :
dossier `application-shoplab`, puis `demarrer-shoplab.bat` (Windows) ou `./demarrer-shoplab.sh` (Mac / Linux).
Elle répond sur <http://localhost:8765>.

**2. Lancer les tests**, depuis ce dossier `tests-selenium` :

```bash
mvn test-compile                  # télécharge les dépendances et compile
mvn test -Dsuite=verification     # ouvre Chrome puis Firefox sur ShopLab : 2 tests verts = poste prêt
```

Dans l'IDE : ouvrir **uniquement** le dossier `tests-selenium`, puis clic droit sur une classe de test → *Run*.

Si ShopLab n'est pas démarrée, les tests s'arrêtent avec le message « ShopLab ne répond pas sur http://localhost:8765 ».

## Lancer les tests

| Commande | Effet |
|---|---|
| `mvn test -Dsuite=verification` | vérifie que Chrome et Firefox se lancent |
| `mvn test` | les 5 cas (`suites/testng.xml`), Chrome avec fenêtre |
| `mvn test -Dsuite=ci` | étapes 4 et 5, 3 navigateurs en parallèle (suite des pipelines) - *à partir de l'étape 4* |
| `mvn test -Dsuite=ci -Dbrowser=firefox -Dheadless=true` | idem, Firefox sans fenêtre |
| `mvn test -Dsuite=smoke` | uniquement le groupe `smoke` - *à partir de l'étape 4* |
| `mvn test -Dsuite=cross-browser -Dheadless=true` | le parcours d'achat sur Chrome **et** Firefox en parallèle - *à partir de l'étape 4* |

Les étapes 1 à 3 créent volontairement un `ChromeDriver` « en dur » (c'est le défaut que corrige
l'étape 4) : seules les suites `ci`, `smoke` et `cross-browser` respectent `-Dbrowser` et `-Dheadless`.

### Paramètres

Ordre de priorité : `-Dcle=valeur` > variable d'environnement `E2E_CLE` > `src/test/resources/config.properties`.

| Clé | Variable d'environnement | Défaut | Rôle |
|---|---|---|---|
| `browser` | `E2E_BROWSER` | `chrome` | `chrome`, `firefox` ou `edge` |
| `headless` | `E2E_HEADLESS` | `false` | navigateur sans fenêtre |
| `base.url` | `E2E_BASE_URL` | `http://localhost:8765` | URL de l'application testée |
| `grid.url` | `E2E_GRID_URL` | *(vide)* | Selenium Grid ; vide = navigateur local |
| `timeout.explicite` | `E2E_TIMEOUT_EXPLICITE` | `10` | attente explicite par défaut (s) |
| `timeout.page` | `E2E_TIMEOUT_PAGE` | `30` | chargement de page (s) |
| `window.width` / `window.height` | `E2E_WINDOW_WIDTH` / `E2E_WINDOW_HEIGHT` | `1366` / `900` | taille de fenêtre |

Rapports : `target/surefire-reports/` (ouvrir `index.html` ou `emailable-report.html`).
Captures en cas d'échec (étape 5) : `target/captures/` (PNG + HTML de la page).

## Organisation du code

```
src/test/java/fr/formation/selenium/
├── app/        ShopLab (adresse de l'application) + VerificationPosteTest (fournis, rien à modifier)
├── etape1/     Cas 1 - premier test « brut »
├── etape2/     Cas 2 - attentes (+ PiegesSynchronisationDemo : échecs volontaires à montrer en direct)
├── etape3/     Cas 3 - test écrit avec les Page Objects
├── etape4/     Cas 4 - test qui hérite de BaseTest
├── etape5/     Cas 5 - cas critiques (+ DemoCaptureEcranTest : échec volontaire)
├── pages/      Page Objects : BasePage, PageConnectee, Header, LoginPage, CataloguePage, PanierPage...
├── core/       Browser, Config, DriverFactory, DriverManager, BaseTest, CaptureEcran, JournalListener
└── data/       Utilisateur, Client, CarteBancaire, JeuxDeDonnees
src/test/resources/
└── config.properties   configuration par défaut
suites/                 suites TestNG : verification, testng, ci, smoke, cross-browser
```

Convention : le vocabulaire **technique** reste en anglais (`DriverFactory`, `BasePage`...), le
vocabulaire **métier** est en français (`seConnecter`, `ajouterAuPanier`, `passerCommande`...).

## ShopLab, l'application de démonstration

Une petite boutique en HTML/JS, sans backend, servie par un mini serveur HTTP du JDK
(`java -jar shoplab.jar`, dossier `application-shoplab`). Autre port : `demarrer-shoplab.bat 9000`,
puis `-Dbase.url=http://localhost:9000` pour les tests.
**Tous les « appels serveur » ont une durée aléatoire** (60 % à 140 % de la latence) : impossible de
s'en sortir avec des `Thread.sleep`.

| Élément | Valeur |
|---|---|
| Comptes | `alice`, `bob.lent` (3 × plus lent), `charlie.bloque` (verrouillé) - mot de passe `Selenium2026!` |
| Carte acceptée | `4242 4242 4242 4242`, expiration future (ex. `12/30`), cryptogramme `123` |
| Carte refusée | `4000 0000 0000 0002` |
| Code promo | `SELENIUM10` (-10 %) |
| Livraison | 4,90 €, offerte dès 50 € (après remise) |
| Latence | 1 000 ms par défaut ; `?latency=3000` sur n'importe quelle URL pour ralentir, `?latency=0` pour supprimer, `?latency=1000` pour revenir au défaut (réglage mémorisé par le navigateur) |

Comportements asynchrones à tester : chargement du catalogue, recherche *debouncée*, filtre par catégorie
(spinner par-dessus les anciennes cartes), « Voir plus », ajout au panier + notification éphémère,
recalcul du panier, vérification du code promo, paiement (2 s), statut de commande qui évolue tout seul.

Points d'accroche prévus pour les tests (le « contrat » avec les développeurs) :
`#product-list[data-state|data-query|data-category|data-sort]`, `#cart-badge[data-count]`,
`[data-cents]` sur tous les montants, `#cart-items[data-state]`, `#promo-message[data-status]`,
`#orders[data-state]`.

## Historique Git : une étape = un tag

| Tag | Contenu |
|---|---|
| `depart` | ShopLab + squelettes des 5 cas (tests rouges) - **point de départ des participants** |
| `etape-1` … `etape-5` | solution de chaque cas |
| `pipeline` | + `.github/workflows/e2e.yml` et `.gitlab-ci.yml` |

```bash
git checkout etape-3                  # repartir de la solution du cas 3
git diff etape-3 etape-4 --stat       # ce que change la DriverFactory
```

## Intégration continue

Les fichiers de pipeline sont à la racine du dépôt (`../.github/workflows/e2e.yml`, `../.gitlab-ci.yml`).
Chaque job démarre d'abord ShopLab en arrière-plan (`java -jar application-shoplab/shoplab.jar &`), puis lance les tests.

- **GitHub Actions** - `.github/workflows/e2e.yml` : matrice Chrome/Firefox sur `ubuntu-latest`
  (navigateurs préinstallés), cache Maven, résumé dans l'onglet *Summary*, rapports et captures en artefacts,
  lancement manuel (*Run workflow*) avec choix du navigateur et de la suite, exécution planifiée en semaine.
- **GitLab CI** - `.gitlab-ci.yml` : compilation puis un job par navigateur, rapport JUnit dans l'onglet
  *Tests*, artefacts, variables `SUITE` / `NAVIGATEURS` proposées dans *Exécuter le pipeline*.
  Chrome vient de l'image `markhobson/maven-chrome:jdk-21`, Firefox ESR est installé dans une image Maven Debian.

## Dépannage

| Symptôme | Cause probable / solution |
|---|---|
| « ShopLab ne répond pas sur http://localhost:8765 » | démarrer `application-shoplab/demarrer-shoplab` et laisser la fenêtre ouverte |
| « Le port 8765 est déjà utilisé » au démarrage de ShopLab | elle tourne déjà (ouvrir http://localhost:8765), sinon `demarrer-shoplab 9000` + `-Dbase.url=http://localhost:9000` |
| `SessionNotCreatedException` | navigateur absent, ou driver impossible à télécharger (proxy) |
| `WARNING: Unable to find CDP implementation matching NNN` | navigateur plus récent que Selenium : sans effet ici (pas de DevTools). Mettez à jour `selenium.version` si besoin |
| `ElementClickInterceptedException` | un spinner / overlay recouvre l'élément : attendre sa disparition |
| `StaleElementReferenceException` | la liste a été reconstruite : relire l'élément après l'action |
| Tests « ignorés » (*Skipped*) | une méthode `@BeforeMethod` a échoué (ex. `-Dbrowser=safari` → « Navigateur inconnu ») |
| Accents illisibles dans la console Windows | `chcp 65001` avant `mvn`, ou lire les rapports HTML |
