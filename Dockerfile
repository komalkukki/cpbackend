# Use Java OpenJDK 17 (lightweight Alpine)
FROM openjdk:17-jdk-alpine

# Working directory inside container
WORKDIR /app

# Copy generated jar from target folder
COPY target/cpbackend-0.0.1-SNAPSHOT.jar app.jar

# Expose port 8080
EXPOSE 8080

# Start the Spring Boot app
ENTRYPOINT ["java", "-jar", "app.jar"]