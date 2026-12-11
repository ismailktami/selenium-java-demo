# Formation Selenium - tests end-to-end

Trois projets **séparés**, à utiliser dans cet ordre :

| Dossier | Rôle | Comment l'utiliser |
|---|---|---|
| [`application-shoplab/`](application-shoplab/README.md) | **L'application testée** (une boutique de démonstration) | La démarrer une fois le matin et laisser la fenêtre ouverte : `demarrer-shoplab.bat` ou `./demarrer-shoplab.sh`, puis <http://localhost:8765> |
| [`tests-selenium/`](tests-selenium/README.md) | **Le projet d'automatisation** (Selenium + TestNG + Maven) | L'ouvrir seul dans l'IDE ; c'est ici qu'on écrit les tests |
| [`tests-selenium-cucumber/`](tests-selenium-cucumber/README.md) | **Variante BDD** des mêmes scénarios (Selenium + Cucumber + JUnit 5 + Maven) | L'ouvrir seul dans l'IDE ; scénarios en Gherkin (`.feature`), step definitions qui réutilisent les mêmes Page Objects |

Énoncés des exercices : [`tests-selenium/docs/EXERCICES.md`](tests-selenium/docs/EXERCICES.md).
Pipelines d'intégration continue : `.github/workflows/e2e.yml` et `.github/workflows/e2e-cucumber.yml` (GitHub),
`.gitlab-ci.yml` (GitLab, jobs `e2e:*` et `e2e-cucumber:*`).
# selenium-java-demo
