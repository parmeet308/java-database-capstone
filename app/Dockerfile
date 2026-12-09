# Smart Clinic Management System – Spring Boot backend
# Multi-stage build: stage 1 builds the jar with Maven, stage 2 runs it on a small JRE image.

# ---------- Stage 1: build ----------
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /app

# Download dependencies first (cached as long as pom.xml doesn't change)
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Then copy the source and build the jar (tests run in CI, so skip them here)
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ---------- Stage 2: run ----------
# Pinned JRE version (no Maven, no JDK, no source code in the final image)
FROM eclipse-temurin:17.0.15_6-jre
WORKDIR /app

# Run as a non-root user for security
RUN groupadd --system spring && useradd --system --gid spring --no-create-home spring

COPY --from=builder --chown=spring:spring /app/target/back-end-0.0.1-SNAPSHOT.jar app.jar
USER spring

EXPOSE 8080

# Health check: healthy once the app accepts connections on port 8080
# (uses bash's built-in /dev/tcp, so no extra tools are installed in the image)
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD ["bash", "-c", "</dev/tcp/127.0.0.1/8080 || exit 1"]

ENTRYPOINT ["java", "-jar", "app.jar"]
