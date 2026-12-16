FROM eclipse-temurin:21.0.12_8-jdk-jammy@sha256:c7d5863b5dd8f26b90c64f1d80cc2b0e5a5e4642f8db9955a370d348edd8f438 AS build
WORKDIR /src
# Maven Wrapper uses the checksum-pinned ZIP when unzip is installed.
RUN apt-get update \
    && apt-get install --yes --no-install-recommends unzip \
    && rm -rf /var/lib/apt/lists/*
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY common common
COPY exchange exchange
COPY bank bank
COPY connectivity connectivity
COPY resilience resilience
COPY benchmarks benchmarks
COPY operations-agent/src operations-agent/src
COPY infrastructure/docker/src infrastructure/docker/src
COPY infrastructure/kubernetes/src infrastructure/kubernetes/src
COPY infrastructure/aws/src infrastructure/aws/src
COPY infrastructure/monitoring/src infrastructure/monitoring/src
COPY curriculum/src curriculum/src
RUN ./mvnw -B package

FROM eclipse-temurin:21.0.12_8-jre-jammy@sha256:61d6c7b34d36aee3f45d043101259f97f3c6d428dc2a6f75513789983c5e254f AS runtime-base
RUN groupadd --gid 10001 tradinglab \
    && useradd --uid 10001 --gid tradinglab --no-create-home tradinglab \
    && mkdir -p /var/lib/tradinglab /opt/tradinglab \
    && chown tradinglab:tradinglab /var/lib/tradinglab
WORKDIR /opt/tradinglab
USER 10001:10001
ENV TRADINGLAB_BIND=0.0.0.0 TRADINGLAB_PORT=8080 JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=50.0"
EXPOSE 8080
STOPSIGNAL SIGTERM
ENTRYPOINT ["java","-jar","app.jar"]
CMD ["serve"]

FROM runtime-base AS prebuilt
COPY --from=app-artifact /trading-lab.jar app.jar

FROM runtime-base AS runtime
COPY --from=build /src/target/trading-lab.jar app.jar
