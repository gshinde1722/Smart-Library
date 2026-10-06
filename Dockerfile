# ============================================================
# SMART LIBRARY — PRODUCTION MULTI-STAGE DOCKERFILE
# Multi-stage build: Maven 3.9 + Java 21 Build -> Java 21 JRE Runtime
# ============================================================

# ------------------------------------------------------------
# Stage 1: Build Stage (Maven + OpenJDK 21)
# ------------------------------------------------------------
FROM maven:3.9.6-eclipse-temurin-21 AS builder

WORKDIR /build

# Copy Maven POM file
COPY backend/pom.xml backend/pom.xml

# Pre-fetch dependencies to leverage Docker layer caching
RUN mvn -f backend/pom.xml dependency:resolve -B || true

# Copy backend source code (Java sources and static frontend assets)
COPY backend/src backend/src

# Build production executable JAR (skips tests during image build)
RUN mvn clean package -DskipTests -f backend/pom.xml

# ------------------------------------------------------------
# Stage 2: Runtime Stage (Lightweight Eclipse Temurin 21 JRE)
# ------------------------------------------------------------
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Create a dedicated non-root user and group for security
RUN groupadd -r appgroup && useradd -r -g appgroup appuser

# Copy the exact compiled JAR from builder stage
COPY --from=builder /build/backend/target/smart-library-backend-1.0.0.jar /app/smart-library-backend-1.0.0.jar

# Set ownership
RUN chown -R appuser:appgroup /app

# Switch to non-root user
USER appuser

# Expose Spring Boot web port
EXPOSE 8080

# Execute the Spring Boot standalone application
ENTRYPOINT ["java", "-jar", "/app/smart-library-backend-1.0.0.jar"]
