# ------------------------------------
# Stage 1: Builder (Used to compile the Java source and create the executable JAR)
# ------------------------------------
FROM eclipse-temurin:21-jdk-alpine AS builder

# Set the working directory inside the container
WORKDIR /app

# Copy the Maven wrapper and project files
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Copy source code and build the JAR
COPY src src

# Run the Maven build command. -DskipTests is crucial for fast Docker builds.
# The executable JAR will be created in target/
RUN ./mvnw clean package -DskipTests


# ------------------------------------
# Stage 2: Runner (Minimal JRE image for running the JAR securely)
# ------------------------------------
FROM eclipse-temurin:21-jre-alpine AS runner

# Set the execution environment timezone for consistent behavior (e.g., SAST/UTC)
# Setting the timezone helps with any lingering time discrepancies across environments.
ENV TZ=Africa/Johannesburg
ENV SPRING_PROFILES_ACTIVE=prod

# Create a non-root user for security best practices
RUN adduser -D springuser
USER springuser

# Set the working directory for the final execution
WORKDIR /app

# Copy the final executable JAR from the 'builder' stage
# This assumes your Maven artifact naming convention is standard (e.g., app-version.jar)
COPY --from=builder /app/target/*.jar app.jar

# Expose the default Spring Boot port
EXPOSE 8080

# Command to run the application (starts the Spring Boot application)
ENTRYPOINT ["java", "-jar", "app.jar"]