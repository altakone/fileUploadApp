# --- Build ---
FROM eclipse-temurin:27-jdk AS build
WORKDIR /build

# Dependencies are cached until pom.xml changes
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN sh mvnw -B dependency:go-offline

COPY src src
# Tests need a running database, so they are skipped here
RUN sh mvnw -B package -DskipTests

# --- Run ---
FROM eclipse-temurin:27-jre
WORKDIR /app

# Run as a non-root user that owns the upload folder
RUN useradd --system --no-create-home app \
    && mkdir file_dir \
    && chown app file_dir
COPY --from=build /build/target/fileApp-*.jar app.jar

USER app
ENV APP_HOME=/app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
