FROM eclipse-temurin:17-jdk-alpine AS build
ARG MODULE=ms-collecte
WORKDIR /app
COPY ${MODULE}/ ./
RUN chmod +x mvnw && ./mvnw -B -DskipTests package
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENTRYPOINT ["java","-jar","app.jar"]
