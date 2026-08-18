FROM gradle:8.8-jdk21 AS build

WORKDIR /home/gradle/src

COPY --chown=gradle:gradle . .

RUN gradle bootJar --no-daemon

FROM eclipse-temurin:21.0.2_13-jre-jammy

EXPOSE 9000

COPY --from=build /home/gradle/src/build/libs/*.jar /app.jar

RUN apt-get update \
    && apt-get install --yes --no-install-recommends curl \
    && useradd --system --uid 10001 --no-create-home agendify \
    && rm -rf /var/lib/apt/lists/*
USER 10001

ENTRYPOINT ["java", "-jar", "/app.jar"]
