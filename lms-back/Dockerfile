# KAN-45: API image. Stage 1 builds the jar with the Maven wrapper (tests run in CI, not here);
# stage 2 runs it on a Java 21 runtime as a non-root user.
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN sh mvnw -B -q dependency:go-offline
COPY src src
RUN sh mvnw -B -q -DskipTests package && cp target/lms-back-*.jar app.jar

FROM eclipse-temurin:21-jre
# curl for the Docker Compose health check.
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
RUN useradd --system --create-home app && mkdir /data && chown app /data
WORKDIR /app
COPY --from=build /app/app.jar app.jar
USER app
# The SQLite database file lives in /data, a Docker volume (proposal Section 10, NFR-06).
ENV SPRING_DATASOURCE_URL=jdbc:sqlite:/data/app.db
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
