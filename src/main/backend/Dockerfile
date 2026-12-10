FROM eclipse-temurin:27-jdk
LABEL authors="Hugo Pérez Sosa"

WORKDIR /app

COPY control-presencia-1.0-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]