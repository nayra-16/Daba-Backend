# =========================================================
# daba-backend/Dockerfile
# Spring Boot 3.5 / Java 17 / Maven multi-stage build
# =========================================================

# ---- Build stage ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Cache dependencies first (only re-downloaded when pom.xml changes)
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Copy sources and build the jar (skip tests for faster image builds)
COPY src ./src
RUN mvn -B clean package -DskipTests

# ---- Runtime stage ----
FROM eclipse-temurin:17-jre-jammy AS runtime
WORKDIR /app

# Run as a non-root user
RUN groupadd -r spring && useradd -r -g spring spring

COPY --from=build /app/target/*.jar app.jar

RUN chown spring:spring app.jar
USER spring

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
