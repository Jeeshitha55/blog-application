# Stage 1: Build the Spring Boot application
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copy Maven configuration
COPY pom.xml .

# Copy source code
COPY src ./src

# Build with automatic retries for temporary Maven download failures
RUN for i in 1 2 3 4 5; do
    echo "Maven build attempt $i";
    mvn -B -ntp clean package -DskipTests && exit 0;
    echo "Build failed. Retrying in $((i * 20)) seconds...";
    sleep $((i * 20));
    done;
    exit 1

# Stage 2: Run the application
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT:-8080} -jar app.jar"]