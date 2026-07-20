# Build stage
FROM gradle:9.5-jdk21 AS build
WORKDIR /app

# Copie des fichiers de configuration et du code source
COPY build.gradle.kts settings.gradle.kts ./
COPY src ./src

# Utilisation du binaire gradle pré-installé (évite le téléchargement réseau du wrapper)
RUN gradle clean bootJar --no-daemon

# Runtime stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /deploy
COPY --from=build /app/build/libs/*.jar /deploy/app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/deploy/app.jar"]