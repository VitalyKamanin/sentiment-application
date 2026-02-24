FROM maven:3.9.1-eclipse-temurin-17-alpine AS builder

WORKDIR /app
COPY pom.xml .
COPY src ./src

RUN mkdir -p /root/.m2 && \
    echo '<settings><mirrors><mirror><id>mvn-mirror</id><url>https://mvn-mirror.gitverse.ru</url><mirrorOf>*</mirrorOf></mirror></mirrors></settings>' > /root/.m2/settings.xml

RUN mvn clean package -DskipTests

RUN apk add --no-cache binutils

RUN $JAVA_HOME/bin/jlink \
    --output /custom-runtime \
    --add-modules java.base,java.logging,java.net.http,java.management,jdk.httpserver \
    --strip-debug \
    --compress=2 \
    --no-header-files \
    --no-man-pages

FROM alpine:3.17

COPY --from=builder /custom-runtime /custom-runtime
COPY --from=builder /app/target/*.jar ./app.jar

ENTRYPOINT ["/custom-runtime/bin/java", "-jar", "app.jar"]