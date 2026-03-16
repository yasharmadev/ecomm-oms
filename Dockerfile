# Use official Maven/Java 21 image to build the app
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Use lightweight base image for running the app
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/ecomm-oms-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
