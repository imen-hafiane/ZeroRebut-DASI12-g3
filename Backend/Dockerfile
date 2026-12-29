# Image commune à tous les services Spring Boot. Le service est choisi par l'argument MODULE :
#   docker build --build-arg MODULE=ms-stocks -t zerorebut/ms-stocks Backend
FROM maven:3.9-eclipse-temurin-17 AS build
ARG MODULE
WORKDIR /app
COPY ${MODULE}/pom.xml ./
COPY ${MODULE}/src ./src
# Le cache Maven est partagé entre les services : les dépendances ne sont téléchargées qu'une fois
RUN --mount=type=cache,target=/root/.m2,sharing=locked mvn -B -ntp -DskipTests package

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
USER nobody
ENTRYPOINT ["java", "-jar", "app.jar"]
