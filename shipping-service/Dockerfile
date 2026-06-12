FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/shipping-service-1.0.0.jar app.jar
EXPOSE 8092
ENTRYPOINT ["java", "-jar", "app.jar"]
