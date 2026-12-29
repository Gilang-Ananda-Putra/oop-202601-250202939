# Tahap 1: membangun jar (core + api) dengan Maven
FROM maven:3-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY core/pom.xml core/pom.xml
COPY api/pom.xml api/pom.xml
COPY core/src core/src
COPY api/src api/src
RUN mvn -q -pl api -am package -DskipTests

# Tahap 2: image kecil, hanya JRE dan jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /src/api/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]