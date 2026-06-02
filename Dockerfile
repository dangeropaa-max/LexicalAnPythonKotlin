
FROM openjdk:11-jdk-slim AS builder

WORKDIR /build

RUN apt-get update && \
    apt-get install -y wget unzip && \
    wget https://github.com/JetBrains/kotlin/releases/download/v1.9.0/kotlin-compiler-1.9.0.zip && \
    unzip kotlin-compiler-1.9.0.zip -d /opt && \
    rm kotlin-compiler-1.9.0.zip && \
    ln -s /opt/kotlinc/bin/kotlinc /usr/local/bin/kotlinc && \
    apt-get remove -y wget unzip && \
    apt-get autoremove -y

COPY src/main/kotlin/ ./src/main/kotlin/

RUN kotlinc src/main/kotlin/lexer/*.kt \
             src/main/kotlin/analyzer/*.kt \
             src/main/kotlin/error/*.kt \
             src/main/kotlin/utils/*.kt \
             src/main/kotlin/Main.kt \
             -include-runtime -d analyzer.jar

FROM openjdk:11-jre-slim

WORKDIR /app

COPY --from=builder /build/analyzer.jar .

ENTRYPOINT ["java", "-jar", "analyzer.jar"]