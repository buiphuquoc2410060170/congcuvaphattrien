# syntax=docker/dockerfile:1

FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /build

COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw \
    && (./mvnw -B dependency:go-offline || (sleep 5 && ./mvnw -B dependency:go-offline) || (sleep 10 && ./mvnw -B dependency:go-offline))

COPY src src
RUN ./mvnw -B package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S app && adduser -S app -G app \
    && mkdir -p /app/data \
    && chown -R app:app /app

COPY --from=builder --chown=app:app /build/target/warehouse-*.jar /app/app.jar

USER app
VOLUME ["/app/data"]
EXPOSE 8080

ENTRYPOINT ["java", "-Xms128m", "-Xmx256m", "-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1", "-Djava.net.preferIPv4Stack=true", "-Djava.security.egd=file:/dev/urandom", "-jar", "/app/app.jar"]

