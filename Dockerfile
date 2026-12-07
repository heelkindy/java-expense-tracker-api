
# ==========================================
# Stage 1: Build application
# ==========================================
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Cache Maven dependencies
COPY pom.xml .

RUN mvn -B dependency:go-offline

# Copy application source code
COPY src ./src

# Build executable Spring Boot JAR
RUN mvn -B clean package -DskipTests


# ==========================================
# Stage 2: Runtime
# ==========================================
FROM eclipse-temurin:21-jre-jammy AS runtime

WORKDIR /app

# Create non-root application user
RUN groupadd --gid 10001 springapp \
    && useradd --uid 10001 \
       --gid springapp \
       --no-create-home \
       --shell /usr/sbin/nologin \
       springapp

# Copy only the executable JAR
COPY --from=build /app/target/*.jar /app/app.jar

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

# Run application without root privileges
USER 10001:10001

ENV PORT=8080

EXPOSE 8080

HEALTHCHECK --interval=30s \
            --timeout=5s \
            --start-period=60s \
            --retries=3 \
    CMD curl --fail --silent --show-error \
        "http://127.0.0.1:${PORT}/readyz" \
        || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
