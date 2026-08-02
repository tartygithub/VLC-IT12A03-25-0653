# ==========================================================
# Stage 1: Build the Spring Boot Application
# ==========================================================
FROM maven:3.8.8-eclipse-temurin-17-alpine AS builder
WORKDIR /build

# Copy Maven descriptor and dependencies cache layer
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy project source and package the artifact
COPY src ./src
RUN mvn clean package -DskipTests

# ==========================================================
# Stage 2: Minimal Runtime Environment
# ==========================================================
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Create a non-privileged system group and user for security compliance
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Copy compiled executable JAR from build stage
COPY --from=builder /build/target/excelapp-1.0.0.jar app.jar

# Adjust ownership of runtime directory
RUN chown -R appuser:appgroup /app

# Switch to the non-root user
USER appuser

# Expose Spring Boot's default port
EXPOSE 8080

# Environment defaults (can be overridden at runtime)
ENV SPRING_PROFILES_ACTIVE=local

# Health check to ensure application is alive
HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
  CMD wget --quiet --tries=1 --spider http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
