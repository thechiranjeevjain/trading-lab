FROM eclipse-temurin:21.0.12_8-jdk-jammy@sha256:c7d5863b5dd8f26b90c64f1d80cc2b0e5a5e4642f8db9955a370d348edd8f438 AS build
WORKDIR /src
# Maven Wrapper uses the checksum-pinned ZIP when unzip is installed.
RUN apt-get update \
    && apt-get install --yes --no-install-recommends unzip \
    && rm -rf /var/lib/apt/lists/*
COPY .mvn .mvn
COPY mvnw ./
COPY reference/pom.xml reference/pom.xml
COPY reference/src reference/src
RUN ./mvnw -B -f reference/pom.xml package

FROM eclipse-temurin:21.0.12_8-jre-jammy@sha256:61d6c7b34d36aee3f45d043101259f97f3c6d428dc2a6f75513789983c5e254f
RUN groupadd --gid 10001 tradinglab \
    && useradd --uid 10001 --gid tradinglab --no-create-home tradinglab \
    && mkdir -p /data /opt/capstone \
    && chown tradinglab:tradinglab /data
WORKDIR /opt/capstone
COPY --from=build /src/reference/target/trading-lab.jar app.jar
USER 10001:10001
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=50.0"
CMD ["sh","-eu","-c","run=$(mktemp -d /data/run.XXXXXXXX); printf 'capstone state: %s\\n' \"$run\"; exec java -jar app.jar capstone \"$run\""]
