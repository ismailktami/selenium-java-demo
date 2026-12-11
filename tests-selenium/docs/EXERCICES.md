# Énoncés des exercices

Cinq cas de test end-to-end, du plus simple au plus complet. Chaque cas introduit de nouvelles notions
et s'appuie sur le précédent. Les squelettes se trouvent dans `src/test/java/fr/formation/selenium/etapeN/` :
les tests sont **rouges** (`fail("À implémenter")`) tant que vous ne les avez pas écrits.

> **Bloqué·e ?** Le formateur publie la solution de chaque étape sous forme de tag git
> (`etape-1` … `etape-5`, puis `pipeline`). Pour repartir d'une solution :
> `git fetch --tags && git stash && git checkout etape-2` (remplacez par l'étape voulue).

**Avant tout test, démarrez ShopLab**, l'application testée : dossier `application-shoplab`, puis
`demarrer-shoplab.bat` (Windows) ou `./demarrer-shoplab.sh` (Mac / Linux). Laissez cette fenêtre ouverte
toute la journée et ouvrez <http://localhost:8765> pour découvrir l'application.

| Compte | Mot de passe | Particularité |
|---|---|---|
| `alice` | `Selenium2026!` | utilisatrice standard |
| `bob.lent` | `Selenium2026!` | toutes les réponses sont 3 × plus lentes |
| `charlie.bloque` | `Selenium2026!` | compte verrouillé |

---

## Cas n°1 - Connexion et déconnexion

**Classe :** `etape1/ConnexionTest` · **Durée indicative :** 45 min

**Notions :** WebDriver, Selenium Manager, `get`, locators (`id`, `name`, `cssSelector`, `xpath`, `linkText`),
`sendKeys`, `click`, `getText`, assertions TestNG, `@BeforeMethod` / `@AfterMethod`, `quit()`.

**Scénario principal**

```
GIVEN je suis sur la page de connexion (titre « ShopLab - Connexion »)
WHEN  je me connecte avec alice / Selenium2026!
THEN  l'URL se termine par /catalogue.html
AND   le nom affiché en haut à droite est « Alice Martin »
WHEN  je clique sur « Déconnexion »
THEN  le message « Vous avez été déconnecté. » s'affiche
```

**Cas critiques à couvrir**

| Saisie | Message attendu (`#login-error`) |
|---|---|
| `alice` / `mauvais-mot-de-passe` | Identifiant ou mot de passe incorrect. |
| `charlie.bloque` / `Selenium2026!` | Ce compte est verrouillé. Contactez le support. |
| *(vide)* / `Selenium2026!` | L'identifiant est obligatoire. |

**Indices :** `#username`, `password` (attribut `name`), `button[type='submit']`, `#user-name`,
lien « Déconnexion », `#login-info`. Utilisez au moins une fois chaque type de locator.

**Pour aller plus loin :** factorisez la saisie des identifiants dans une méthode privée `seConnecter(...)`.

---

## Cas n°2 - Catalogue : recherche, filtre, tri et pagination asynchrones

**Classe :** `etape2/CatalogueAttentesTest` · **Durée indicative :** 1 h 15

**Notions :** attente implicite, `WebDriverWait` + `ExpectedConditions`, `FluentWait`, condition personnalisée
(lambda), `Select`, `StaleElementReferenceException`, règle « ne jamais mélanger implicite et explicite ».

Le catalogue se charge en **1 seconde environ, de façon aléatoire** (entre 0,6 et 1,4 s). La recherche attend
350 ms que vous arrêtiez de taper, puis interroge le « serveur ». Un spinner (`#loader`) recouvre la liste
pendant chaque chargement.

**Scénarios**

1. **Présence simple** - avec une attente implicite de 10 s, vérifier que la première carte produit est
   « Clavier mécanique ». Remettez l'attente implicite à zéro à la fin.
2. **Chargement + pagination** - attendre la disparition du spinner, vérifier qu'il y a **8** cartes et que
   le compteur affiche « 12 produits » ; cliquer sur « Voir plus » et attendre, **avec une `FluentWait`**
   (polling 200 ms, `NoSuchElementException` ignorée), que la 12e carte soit « Lampe de bureau LED ».
3. **Recherche** - taper « casque » : une seule carte, « Casque audio sans fil », compteur « 1 produit ».
4. **Recherche sans résultat** - taper « licorne » : message « Aucun produit ne correspond à « licorne ». »
5. **Filtre + tri** - catégorie « Bureau » (5 produits) puis tri « Prix décroissant » : les prix (attribut
   `data-price-cents`) valent `24900, 8990, 6400, 4990, 3990`.

**Indices :** `#loader`, `#product-list .product-card`, `.product-name`, `#results-count`, `#search`,
`#no-result`, `#load-more`, `#category`, `#sort`, `ExpectedConditions.textToBe(...)`.

**Question à se poser à chaque attente :** *quel état observable de la page prouve que l'action est terminée ?*

---

## Cas n°3 - Panier, avec le Page Object Model

**Classe :** `etape3/PanierTest` · **Paquet à créer :** `fr.formation.selenium.pages` · **Durée indicative :** 1 h 15

**Notions :** Page Object Model, `BasePage` (attentes centralisées), composant réutilisable (`Header`),
interface fluide (une action qui change de page renvoie la page suivante), pas d'assertion dans les pages,
boîte de dialogue JavaScript (`Alert`), valeurs limites.

**Pages à créer :** `BasePage`, `PageConnectee`, `Header`, `LoginPage`, `CataloguePage`, `PanierPage`.

**Scénarios** (prix : Mug du testeur 14,90 € · Casque audio sans fil 129,00 € · Souris ergonomique 39,90 €)

1. **Ajout de deux produits** - Mug puis Casque : la notification cite le produit, le badge vaut 2, le panier a
   2 lignes, sous-total et total = **143,90 €**, livraison **offerte**.
2. **Valeur limite livraison** - 1 Mug, puis « + » deux fois : quantité 3, total **49,60 €** (dont 4,90 € de
   livraison). Encore « + » : **59,60 €**, livraison offerte.
3. **Codes promo** - avec le Casque : `NOEL2026` → « Code promo invalide ou expiré. » ; `SELENIUM10` →
   « Code SELENIUM10 appliqué : -10 % sur vos articles. », remise **12,90 €**, total **116,10 €**.
4. **Vider le panier** - deux produits ; « Vider le panier » puis **Annuler** la confirmation : rien ne change.
   Recommencer et **Confirmer** : le panier est vide et le badge vaut 0.
5. **Rupture de stock** - afficher tous les produits : « Lampe de bureau LED » ne peut pas être ajoutée.

**Indices :** les montants sont exposés en centimes dans l'attribut `data-cents` ; le badge dans
`#cart-badge[data-count]` ; la liste du panier est reconstruite après chaque modification
(`#cart-items[data-state]` vaut `updating` puis `ready`).

---

## Cas n°4 - Parcours d'achat complet, multi-navigateurs

**Classe :** `etape4/ParcoursAchatTest` · **Paquets à créer :** `core`, `data` · **Durée indicative :** 1 h

**Notions :** `DriverFactory`, `DriverManager` (`ThreadLocal`), `BaseTest`, configuration externalisée
(`config.properties` < variables d'environnement `E2E_*` < `-D...`), headless, `@Parameters` TestNG,
exécution parallèle, objets de données (`record`).

**Scénario de bout en bout**

```
GIVEN je suis connecté·e en tant qu'Alice
WHEN  je recherche « livre » et j'ajoute les deux livres au panier
THEN  le panier contient 2 lignes pour un total de 63,50 € (livraison offerte)
WHEN  je passe commande, je remplis mes coordonnées et la carte 4242 4242 4242 4242 (12/30, 123)
THEN  la confirmation affiche « Merci pour votre commande ! », un numéro CMD-xxxxxx et 63,50 €
AND   la commande apparaît dans « Mes commandes » et le panier est vide
WHEN  je me déconnecte
THEN  le message « Vous avez été déconnecté. » s'affiche
```

**Cas critique :** valider le formulaire de paiement **vide** → 9 champs en erreur et le message
« Le formulaire contient 9 erreurs. »

**À démontrer :** le même test, sans changer une ligne de code :

```bash
mvn test -Dsuite=ci -Dbrowser=firefox
mvn test -Dsuite=ci -Dbrowser=chrome -Dheadless=true
E2E_BROWSER=firefox mvn test -Dsuite=ci
mvn test -Dsuite=cross-browser -Dheadless=true     # Chrome et Firefox en parallèle
```

---

## Cas n°5 - Cas critiques et robustesse

**Classe :** `etape5/CasCritiquesTest` · **Durée indicative :** 1 h

**Notions :** `@DataProvider` (data-driven), `SoftAssert`, `FluentWait` avec polling sur un état qui évolue
seul, traitement asynchrone long (timeout dédié), capture d'écran automatique en cas d'échec,
listener TestNG, groupes (`smoke`, `regression`).

**Scénarios**

1. **Data-driven** - un seul test, 7 jeux de données : chaque saisie invalide n'affiche qu'**une** erreur,
   sur le bon champ, et « Le formulaire contient 1 erreur. »

   | Champ | Saisie | Message |
   |---|---|---|
   | `email` | `alice.martin@` | Adresse e-mail invalide. |
   | `zip` | `750` | Le code postal doit contenir 5 chiffres. |
   | `zip` | `75O11` (lettre O) | Le code postal doit contenir 5 chiffres. |
   | `card-number` | `4242 4242 4242` | Le numéro de carte doit contenir 16 chiffres. |
   | `card-expiry` | `13/30` | Format attendu : MM/AA. |
   | `card-expiry` | `01/24` | La carte est expirée. |
   | `card-cvc` | `12` | Le cryptogramme doit contenir 3 chiffres. |

2. **Paiement refusé puis accepté** - carte `4000 0000 0000 0002` : après le traitement (2 s environ),
   « Paiement refusé par votre banque. Aucun montant n'a été débité. », le panier est conservé.
   Nouvel essai avec la carte acceptée → confirmation (vérifications groupées avec `SoftAssert`).
3. **Suivi de commande** - le statut passe seul de « Paiement validé » à « En préparation » puis
   « Expédiée » (en 5 s environ). Le tableau est reconstruit chaque seconde : attendez avec une `FluentWait`
   qui ignore `StaleElementReferenceException`.
4. **Utilisateur lent** - le parcours complet avec `bob.lent` doit passer **sans modifier aucun timeout**.
5. **Sécurité** - ouvrir directement `panier.html` sans être connecté·e → retour à la connexion avec
   « Veuillez vous connecter pour accéder à cette page. »

**Bonus :** lancez `etape5/DemoCaptureEcranTest` (échec volontaire) puis ouvrez `target/captures/`.

---

## Après-midi - Intégration continue

**Fichiers :** `.github/workflows/e2e.yml` ou `.gitlab-ci.yml`

1. Écrire un premier pipeline qui compile et lance `mvn test -Dsuite=ci -Dheadless=true` sur Chrome.
2. Ajouter Firefox **sans dupliquer** le job (matrice GitHub / `extends` GitLab).
3. Publier les rapports `target/surefire-reports/` et les captures `target/captures/` **même en cas d'échec**.
4. Afficher les résultats dans l'interface (onglet *Summary* GitHub / onglet *Tests* GitLab).
5. Permettre un lancement manuel en choisissant le navigateur et la suite (`smoke` ou `ci`).
6. Planifier une exécution quotidienne (cron).
7. Casser volontairement un test, pousser, et retrouver la capture d'écran dans les artefacts.
