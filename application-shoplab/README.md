# ShopLab - l'application testée

Une petite boutique en ligne de démonstration, utilisée comme cible des tests Selenium.
**Elle se démarre à part, avant les tests, et reste ouverte toute la journée.**

## Démarrer

| Système | Action |
|---|---|
| Windows | double-clic sur `demarrer-shoplab.bat` |
| Mac / Linux | dans un terminal : `./demarrer-shoplab.sh` |
| Partout | `java -jar shoplab.jar` |

Puis ouvrir <http://localhost:8765>. **Laissez la fenêtre ouverte** : la fermer arrête l'application.
Pour l'arrêter : Ctrl+C dans la fenêtre.

Seul prérequis : Java 17 ou plus (`java -version`).

Port déjà utilisé ? `demarrer-shoplab.bat 9000` (ou `./demarrer-shoplab.sh 9000`), puis lancez les tests avec
`-Dbase.url=http://localhost:9000`.

## Comptes et données de test

| Élément | Valeur |
|---|---|
| Comptes | `alice` (standard), `bob.lent` (tout est 3 × plus lent), `charlie.bloque` (verrouillé) |
| Mot de passe | `Selenium2026!` |
| Carte acceptée | `4242 4242 4242 4242`, expiration `12/30`, cryptogramme `123` |
| Carte refusée | `4000 0000 0000 0002` |
| Code promo | `SELENIUM10` (-10 %) |
| Livraison | 4,90 €, offerte dès 50 € |

Les « appels serveur » sont simulés avec une durée aléatoire (environ 1 s). Ajoutez `?latency=3000` à
n'importe quelle URL pour ralentir l'application, `?latency=0` pour la rendre instantanée,
`?latency=1000` pour revenir au réglage par défaut.

## Contenu du dossier

```
shoplab.jar              l'application, prête à l'emploi
demarrer-shoplab.bat     lanceur Windows
demarrer-shoplab.sh      lanceur Mac / Linux
sources/                 pour les curieux : le serveur Java et les pages HTML/CSS/JS
  reconstruire.sh        reconstruit shoplab.jar (facultatif)
```
