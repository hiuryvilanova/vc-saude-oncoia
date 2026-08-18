FROM maven:3.9.11-eclipse-temurin-21-alpine AS build
WORKDIR /src
COPY pom.xml .
COPY src src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN apk add --no-cache curl && addgroup -S oncoia && adduser -S oncoia -G oncoia
COPY --from=build /src/target/core-api-0.1.0-SNAPSHOT.jar app.jar
USER oncoia
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
