FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY . .
RUN sh gradlew --no-daemon bootJar
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/build/libs/application.jar app.jar
USER 10001
ENTRYPOINT ["java","-jar","app.jar"]
