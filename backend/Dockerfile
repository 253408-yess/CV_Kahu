# Etapa 1: compilación del JAR con Gradle y JDK 17
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app

COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle ./gradle
RUN chmod +x gradlew && ./gradlew dependencies --no-daemon || true

COPY src ./src
RUN ./gradlew bootJar --no-daemon -x test

# Etapa 2: imagen ligera de ejecución con JRE 17
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN addgroup -S kahu && adduser -S kahu -G kahu
COPY --from=build /app/build/libs/*.jar app.jar
RUN chown kahu:kahu app.jar
USER kahu

EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
