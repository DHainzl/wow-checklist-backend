FROM eclipse-temurin:25-jre
#VOLUME /tmp
#ARG JAR_FILE
# curl is needed for the healthcheck, the base image doesn't include it
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*
COPY target/wow-checklist-backend-*.jar app.jar
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD curl -fsS "http://localhost:${SERVER_PORT:-8080}/healthz/liveness" || exit 1
ENTRYPOINT ["java","-Djava.security.egd=file:/dev/./urandom","-jar","/app.jar"]
