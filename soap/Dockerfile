# syntax=docker/dockerfile:1
FROM maven:3-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# The cache mount keeps the Maven repository between builds, so dependencies are
# downloaded once instead of on every "docker compose build". The retry count makes
# Maven try again when a download is cut off (a flaky mirror or connection).
RUN --mount=type=cache,target=/root/.m2 mvn -B -Dmaven.wagon.http.retryHandler.count=3 package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/soap-api-1.0.0.jar ./soap-api.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "soap-api.jar"]
