FROM maven:3.9-eclipse-temurin-17 AS builder
COPY ./pom.xml ./pom.xml
COPY ./src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre
COPY --from=builder /target/communication-service-0.0.1-SNAPSHOT.jar /app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
