FROM eclipse-temurin:25-jre@sha256:dfc3c9a1ed9f76349636383b3d207457dbf79738a392d6318a02a4f893931658

WORKDIR /app

COPY target/taskflow-1.2.0-SNAPSHOT.jar /app/taskflow.jar

ENTRYPOINT ["java", "-jar", "/app/taskflow.jar"]
