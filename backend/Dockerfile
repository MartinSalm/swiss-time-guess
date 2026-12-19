FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /workspace

COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN ./mvnw -q dependency:go-offline

COPY src src
RUN ./mvnw -q package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /workspace/target/swiss-time-guess-*.jar app.jar

# Numeric, because Kubernetes can only check runAsNonRoot against a user id.
USER 10001

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
