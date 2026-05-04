## Stage 1: dependency resolve + compile + package (skip tests for faster image builds)
FROM maven:3.9-eclipse-temurin-17-alpine AS builder
WORKDIR /w

COPY pom.xml .
COPY backend/pom.xml backend/
COPY backend/src backend/src

RUN mvn -q -pl backend -am package -DskipTests

## Stage 2: runtime JRE only
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=builder /w/backend/target/*.jar /app/app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
