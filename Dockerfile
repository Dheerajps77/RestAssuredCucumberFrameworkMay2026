# ──────────────────────────────────────────────────────────────────────────
# Stage 1: Build the project and download all dependencies
# ──────────────────────────────────────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /app

# Copy only POM first to cache dependency layer
COPY pom.xml .
RUN mvn dependency:resolve -q

# Copy configuration and source files
COPY src ./src
COPY testng.xml .

# Compile (do NOT run tests during build)
RUN mvn clean test-compile -q -DskipTests

# ──────────────────────────────────────────────────────────────────────────
# Stage 2: Lean runtime image that runs the tests
# ──────────────────────────────────────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-17

LABEL maintainer="Automation Team"
LABEL description="REST Assured Cucumber API Automation Framework"
LABEL version="1.0"

WORKDIR /app

# Copy entire built project from builder
COPY --from=builder /app /app

# Create directories for reports
RUN mkdir -p reports/extent-reports \
    reports/screenshots \
    target/logs \
    target/allure-results && \
    chmod -R 777 reports target

# ──────────────────────────────────────────────────────────────────────────
# Environment variables defaults (can be overridden at runtime)
# NOTE: Sensitive credentials should be passed via --env-file or -e flags
# ──────────────────────────────────────────────────────────────────────────
ENV ENVIRONMENT=QA
ENV THREAD_COUNT=4
ENV TAGS=""

# Logging
ENV LOG_LEVEL=INFO

# Timeout configurations (in milliseconds)
ENV REQUEST_TIMEOUT=30000
ENV RESPONSE_TIMEOUT=30000
ENV CONNECTION_TIMEOUT=10000

# Retry configuration
ENV RETRY_MAX_ATTEMPTS=3
ENV RETRY_INITIAL_WAIT_MS=1000
ENV RETRY_BACKOFF_MULTIPLIER=2.0

# ──────────────────────────────────────────────────────────────────────────
# SECURITY NOTE:
# Sensitive credentials should NOT be hardcoded in this Dockerfile.
# Instead, pass them at runtime using one of these methods:
#
# 1. Using .env file:
#    docker run --env-file .env -v $(pwd)/reports:/app/reports restassured-framework
#
# 2. Using individual -e flags:
#    docker run -e AUTH_BEARER_TOKEN="token" \
#               -e AUTH_CLIENT_ID="id" \
#               -e AUTH_CLIENT_SECRET="secret" \
#               -v $(pwd)/reports:/app/reports \
#               restassured-framework
#
# 3. Using docker-compose.yml with env_file
# ──────────────────────────────────────────────────────────────────────────

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=5s --retries=3 \
    CMD mvn --version || exit 1

# Default command: run all tests
# Can be overridden with command-line arguments
ENTRYPOINT ["mvn", "clean", "test"]

# Default arguments (can be overridden)
CMD ["-Denv=QA", "-DthreadCount=4", "-q"]
