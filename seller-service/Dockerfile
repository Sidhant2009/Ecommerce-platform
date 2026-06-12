FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/seller-service-1.0.0.jar app.jar
EXPOSE 8094
ENTRYPOINT ["java", "-jar", "app.jar"]
