FROM maven:3-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/soap-api-1.0.0.jar ./soap-api.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "soap-api.jar"]
