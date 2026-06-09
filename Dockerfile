# ── Étape 1 : compilation ──────────────────────────────────────────────────
# On utilise une image Maven avec JDK 21 pour compiler et packager l'application.
# Bonne pratique : on copie d'abord le pom.xml seul pour profiter du cache
# Docker (les dépendances ne sont re-téléchargées que si le pom change).
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN ./mvnw dependency:go-offline -q

COPY src ./src
RUN ./mvnw package -DskipTests -q

# ── Étape 2 : image d'exécution ────────────────────────────────────────────
# Image JRE allégée (pas de JDK) pour réduire la taille finale de l'image.
FROM eclipse-temurin:21-jre

WORKDIR /app

# Copie uniquement le JAR produit à l'étape précédente
COPY --from=build /app/target/*.jar app.jar

# Port exposé par Spring Boot
EXPOSE 8080

# Le profil prod est activé via la variable d'environnement SPRING_PROFILES_ACTIVE.
# Les credentials MySQL sont passés via DB_URL, DB_USERNAME, DB_PASSWORD.
ENTRYPOINT ["java", "-jar", "app.jar"]
