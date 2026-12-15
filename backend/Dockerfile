# --- Build stage ---
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# Cache dependencies separately from source so a code-only change doesn't re-download the world.
COPY pom.xml .
RUN mvn -q dependency:go-offline

COPY src ./src
RUN mvn clean package -DskipTests

# --- Runtime stage ---
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN addgroup -S edusphere && adduser -S edusphere -G edusphere
COPY --from=build /build/target/edusphere-backend.jar app.jar
RUN chown edusphere:edusphere app.jar
USER edusphere

EXPOSE 8082

# Override via -e SPRING_PROFILES_ACTIVE=prod (plus DATABASE_URL/DB_USERNAME/DB_PASSWORD/JWT_SECRET/CORS_ORIGIN).
ENV SPRING_PROFILES_ACTIVE=dev

ENTRYPOINT ["java", "-jar", "app.jar"]
