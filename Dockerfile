FROM eclipse-temurin:25-jdk

WORKDIR /app
COPY target/*.jar app.jar

ENTRYPOINT ["sh", "-c", "java -Dspring.mongodb.uri=$MONGODB_URI -jar app.jar"]