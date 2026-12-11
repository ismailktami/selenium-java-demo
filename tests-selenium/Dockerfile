# ---------------------------------------------------------------------------
# Image CI pour les tests E2E Selenium : Maven + JDK 21 + Chrome + Firefox,
# tous deux pilotés en mode headless (pas de serveur d'affichage dans le conteneur).
#
# Build :
#   docker build -t selenium-e2e-tests -f tests-selenium/Dockerfile tests-selenium
#
# Exécution (navigateur et environnement variabilisés) :
#   docker run --rm --network host \
#       -e E2E_BROWSER=chrome -e E2E_HEADLESS=true -e E2E_ENV=qa \
#       selenium-e2e-tests
#
# --network host : les tests doivent atteindre l'application testée (ShopLab),
# démarrée sur l'hôte ou dans un autre conteneur. À adapter selon l'infra CI
# (sur GitHub Actions, utiliser plutôt des "services" ou démarrer ShopLab
# dans la même image / le même job).
# ---------------------------------------------------------------------------
FROM maven:3.9-eclipse-temurin-21

# Chrome (dépôt officiel Google) + Firefox (dépôt Debian) + utilitaires nécessaires
# en mode headless dans un conteneur root (pas de /dev/shm généreux, pas de sandbox).
RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        wget gnupg ca-certificates curl \
    && wget -q -O /tmp/google-chrome.deb \
        https://dl.google.com/linux/direct/google-chrome-stable_current_amd64.deb \
    && apt-get install -y --no-install-recommends /tmp/google-chrome.deb \
    && rm /tmp/google-chrome.deb \
    && apt-get install -y --no-install-recommends firefox-esr \
    && rm -rf /var/lib/apt/lists/*

ENV CI=true \
    MAVEN_OPTS="-Dmaven.repo.local=/root/.m2/repository"

WORKDIR /workspace

# Couche de dépendances mise en cache séparément du code source
COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline

COPY . .

# Navigateur, environnement et suite restent variabilisés à l'exécution.
ENTRYPOINT ["mvn", "-B", "-ntp", "test"]
CMD ["-Dsuite=ci", "-Dbrowser=chrome", "-Dheadless=true", "-Denv=local"]
