ARG JAVA_VERSION=17

FROM maven:3.9.9-eclipse-temurin-${JAVA_VERSION} AS build

ARG SERVICE_DIR
WORKDIR /workspace
COPY ${SERVICE_DIR}/pom.xml pom.xml
COPY ${SERVICE_DIR}/src src
RUN mvn -B -DskipTests package \
    && cp target/*.jar app.jar

FROM eclipse-temurin:${JAVA_VERSION}-jre

ARG SERVER_PORT
WORKDIR /app
COPY --from=build --chown=10001:10001 /workspace/app.jar app.jar
USER 10001:10001
EXPOSE ${SERVER_PORT}
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
