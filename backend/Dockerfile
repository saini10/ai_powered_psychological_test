#  OpenJDK image
FROM openjdk:17-jdk-slim

# Working directory inside the container
WORKDIR /app

COPY target/*.jar app.jar

EXPOSE 8080

# Run the JAR file
ENTRYPOINT ["java", "-jar", "app.jar"]
