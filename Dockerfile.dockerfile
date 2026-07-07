FROM openjdk:21-jdk-slim
WORKDIR /app
COPY target/student-management-system-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]