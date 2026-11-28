# syntax=docker/dockerfile:1.7

ARG JAVA_VERSION=17

FROM maven:3.9.9-eclipse-temurin-${JAVA_VERSION} AS build

ARG SERVICE_DIR
WORKDIR /workspace
COPY docker/maven-settings.xml /root/.m2/settings.xml
COPY ${SERVICE_DIR}/pom.xml pom.xml
COPY ${SERVICE_DIR}/src src
RUN --mount=type=cache,id=maven-repository,target=/root/.m2/repository,sharing=locked \
    for attempt in 1 2 3; do \
        if mvn -B -DskipTests package > /tmp/maven-build.log 2>&1; then \
            cat /tmp/maven-build.log; \
            cp target/*.jar app.jar; \
            exit 0; \
        fi; \
        cat /tmp/maven-build.log; \
        if ! grep -q '429' /tmp/maven-build.log || [ "$attempt" -eq 3 ]; then \
            exit 1; \
        fi; \
        delay=$((attempt * 20)); \
        echo "Maven Central returned HTTP 429; retrying in ${delay}s (attempt ${attempt}/3)."; \
        sleep "$delay"; \
    done

FROM eclipse-temurin:${JAVA_VERSION}-jre

ARG SERVER_PORT
WORKDIR /app
COPY --from=build --chown=10001:10001 /workspace/app.jar app.jar
USER 10001:10001
EXPOSE ${SERVER_PORT}
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
