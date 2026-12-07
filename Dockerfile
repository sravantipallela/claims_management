# syntax=docker/dockerfile:1
#
# Multi-stage build for the Claims Management API.
#   Stage 1 (build): Java 25 JDK + Maven compile the app into a jar.
#   Stage 2 (run):   small Java 25 JRE image with only the app, run as a non-root user.
#
# Tests are not run here (they need PostgreSQL); run them with:
#   docker compose run --rm dev mvn clean verify

# ---------- Stage 1: build ----------
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /build

# Download dependencies first so this layer is cached until pom.xml changes.
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q package -DskipTests \
 && cp target/claims-management-*.jar app.jar \
 # Split the jar into layers (libraries change rarely, app code often) for faster rebuilds and pulls.
 && java -Djarmode=tools -jar app.jar extract --layers --launcher --destination extracted

# ---------- Stage 2: run ----------
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

RUN addgroup -S app && adduser -S -G app app

COPY --from=build --chown=app:app /build/extracted/dependencies/ ./
COPY --from=build --chown=app:app /build/extracted/spring-boot-loader/ ./
COPY --from=build --chown=app:app /build/extracted/snapshot-dependencies/ ./
COPY --from=build --chown=app:app /build/extracted/application/ ./

USER app

# Low-memory JVM settings, tuned for small containers such as Render's 512 MB free tier:
#   MaxRAMPercentage=75     heap may use up to 75% of the container's memory limit
#   UseSerialGC             smallest-footprint garbage collector, fine for a single small app
#   UseCompactObjectHeaders Java 25: smaller object headers, so less heap per object
#   Xss512k                 smaller thread stacks
#   TieredStopAtLevel=1     faster startup and less JIT memory, at some peak-throughput cost
# Override any of these by setting JAVA_TOOL_OPTIONS at deploy time.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC -XX:+UseCompactObjectHeaders -Xss512k -XX:TieredStopAtLevel=1" \
    SPRING_PROFILES_ACTIVE=prod

# The app listens on $PORT if set (Render sets it), otherwise 8080.
EXPOSE 8080

ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
