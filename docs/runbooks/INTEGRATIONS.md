# Local adapters and transport recipes

All endpoints are synthetic and local. These optional projects live under `reference/adapters`. Build them after attempting the learner exercise. Spring Boot 3.5.16 is separate from the owner thread, QuickFIX/J uses FIX 4.4, and Kafka uses the single broker profile.

## Maven assembly and process trace

Open the [Day 24 Maven lab](../../connectivity/messaging/maven-lab/README.md) to work through the BOM, runtime dependency, service provider, and packaged-JAR trace. After your attempt, compare with the separate reference reactor.

```powershell
.\mvnw.cmd -B -f reference/maven-lab/pom.xml clean verify
```

The Failsafe tests launch the executable producer and consumer as child JVMs with loopback networking. They verify the synchronous approval thread, the separate publisher thread, matching event IDs across PIDs, and silence after a risk rejection.

## Spring and HTTP

```bash
./mvnw -B -f reference/adapters/pom.xml -pl spring -am package
java -jar reference/adapters/spring/target/tradinglab-spring-1.0.0-SNAPSHOT.jar
```

In another shell:

```bash
curl -fsS http://127.0.0.1:8081/health
curl -i -H 'Idempotency-Key: day24-1' -H 'Content-Type: application/json' \
  --data '{"id":"day24-1","symbol":"EUR/USD","side":"BUY","ticks":110025,"units":10}' \
  http://127.0.0.1:8081/orders
```

Repeat identical input, then change units without changing the key. The expected outcomes are 202 with the same receipt and 409 respectively. Missing key or invalid record returns 400. The controller publishes work through the in-process single-writer engine. Receipt cache is process-local. The embedded HTTP test covers health and these input cases. [Spring Boot servlet applications](https://docs.spring.io/spring-boot/3.5/reference/web/servlet.html)

`POST /quotes` accepts `{"client":"lab","side":"BUY","units":10}` and returns the issued quote with ID, ticks and expiry. It uses a separate in-process owner and a fixed synthetic market-data sample for the adapter exercise.

## FIX, TCP and UDP

See the [native connectivity labs](NATIVE_CONNECTIVITY.md) for synthetic OUCH over loopback TCP, ITCH replay and Aeron IPC.

```bash
./mvnw -B -f reference/adapters/pom.xml -pl fix -am test
```

The reference loopback fixture starts an acceptor and initiator in one JVM with separate FIX 4.4 CompIDs. It waits for Logon, sends a synthetic NewOrderSingle and checks ExecutionReport, then repeats the client action ID. The transport session is valid both times; application dedup reports the repeated action separately. Use logs or Java debug breakpoints to inspect MsgSeqNum and event order. It is an in-memory FIX learning session. Real counterparties require rules of engagement, authentication, reconnect/resend planning, session persistence and accepted dictionaries. [QuickFIX/J](https://github.com/quickfix-j/quickfixj)

For Linux TCP/UDP introspection, use the [socket fixture](../../scripts/socket_lab.py) with `python3 scripts/socket_lab.py`. Observe the port/owner with `ss -ltn` during a deliberately held local run using `--hold 10`. A successful loopback datagram does not prove reliable delivery. Compare FIN/EOF and application framing on TCP with UDP message boundaries.

## Kafka and PostgreSQL

```bash
docker compose -f infrastructure/docker/compose.yaml --profile kafka up -d
docker compose -f infrastructure/docker/compose.yaml --profile kafka exec kafka /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server kafka:29092 --create --if-not-exists --topic tradinglab-inventory --partitions 1 --replication-factor 1
./mvnw -B -f reference/adapters/pom.xml -pl kafka -am install
./scripts/demo.sh reference
```

Use the path from the demo as `run`. The capstone journal supplies the committed synthetic projection events. The runner sends each event twice to demonstrate business dedup, starts the consumer from zero and reports duplicate count and position. The reference reads a fresh, un-compacted lab topic with offsets starting at zero and a single partition. For runnable recovery practice, exercise pause/restart and compare end offset and in-process next offset. For durable group offsets and PostgreSQL, persist offsets and projection together or replay using stable IDs; the runnable schema below covers only the business dedup transaction.

```bash
./mvnw -q -f reference/adapters/kafka/pom.xml exec:java -Dexec.mainClass=org.tradinglab.adapter.kafka.LocalKafka "-Dexec.args=publish $run/orders.wal"
./mvnw -q -f reference/adapters/kafka/pom.xml exec:java -Dexec.mainClass=org.tradinglab.adapter.kafka.LocalKafka -Dexec.args=read
docker compose -f infrastructure/docker/compose.yaml --profile kafka exec kafka /opt/kafka/bin/kafka-get-offsets.sh \
  --bootstrap-server kafka:29092 --topic tradinglab-inventory
docker compose -f infrastructure/docker/compose.yaml --profile kafka down
```

Expected after the first publish in a clean topic: four records, two business duplicate records, zero net base units. A stop/restart preserves broker records on the named volume. In the optional `db` profile start only PostgreSQL and call `SELECT apply_inventory_event('e1','EUR/USD',10);` twice using `psql` in the container. The function returns true then false, projection remains 10. A changed body must conflict. [Apache Kafka Docker](https://kafka.apache.org/41/getting-started/docker/)

## Kafka order replay lab

The optional Maven module connects a [Day 41 committed receipt](../../curriculum/day-41/README.md) to the [Day 24 event consumer](../../connectivity/messaging/maven-lab/README.md). The publisher opens the stopped gateway's journal, takes committed receipts in sequence, and sends version 1 order events to one Kafka partition. It uses the supplied source ID plus the original command ID as the Kafka key. Keep that source ID stable for the life of the journal.

### Day 26 learner commands

From the repository root, start with the [inbox exercise](../../connectivity/messaging/maven-lab/kafka-bridge/src/main/java/org/tradinglab/mavenlab/kafka/OrderInbox.java) and [its test](../../connectivity/messaging/maven-lab/kafka-bridge/src/test/java/org/tradinglab/mavenlab/kafka/OrderInboxTest.java).

```powershell
.\mvnw.cmd -B -f connectivity/messaging/maven-lab/pom.xml -Porder-kafka -pl kafka-bridge -am test
docker compose -f infrastructure/docker/compose.yaml --profile kafka up -d kafka
.\mvnw.cmd -B -f connectivity/messaging/maven-lab/pom.xml -Porder-kafka -pl kafka-bridge -am verify '-DorderKafkaBroker=127.0.0.1:9092'
```

Use `./mvnw` in Bash. The integration test creates a fresh topic on the disposable loopback broker and sends the same Day 24 event twice. It stops the consumer process immediately after its first durable save, then replays both offsets. Record `nextOffset=2 duplicates=2 effects=1 units=5` on restart. A fresh inbox rebuilds the same bytes and shows one duplicate. The test can run on Day 26 with a wire fixture and your own inbox implementation.

### Day 41 committed order test

Add `'-DorderKafkaDay41=true'` to the learner `verify` command after completing both exercises. The additional test submits a synthetic order to the Day 41 engine, retries it, and publishes that journal in two separate processes. It checks both offsets, the same receipt ID in the Day 24 handler, the unchanged source journal, and the recovered destination bytes. After your attempt, run the same command with `-f reference/maven-lab/pom.xml` to use the separate solutions.

For a manual trace, create a fresh one-partition topic named `tradinglab-orders-demo` with the Kafka CLI. Stop the gateway before opening its lab directory for publication. Use an existing empty directory as the inbox. Run the publisher twice with the same source ID, then run the consumer.

```powershell
$jar = 'connectivity/messaging/maven-lab/kafka-bridge/target/order-kafka-bridge.jar'
java -jar $jar publish 127.0.0.1:9092 tradinglab-orders-demo $exchangeDir day41
java -jar $jar publish 127.0.0.1:9092 tradinglab-orders-demo $exchangeDir day41
java -jar $jar consume 127.0.0.1:9092 tradinglab-orders-demo $inboxDir normal
```

This lab uses a single local journal owner and a non-compacted topic retained from offset zero. Give each topic its own inbox directory and one consumer owner. Each run replays from the beginning and atomically persists applied events. A post-save crash can lose console output while preserving the durable effect. Broker checkpoints, multiple consumer instances, and replicated recovery are separate design concerns. [Kafka consumer positioning](https://kafka.apache.org/41/javadoc/org/apache/kafka/clients/consumer/KafkaConsumer.html)

### Day 41 etcd primary crash and Kafka replay

Start both services for this track and enable the `etcd` Maven profile alongside `order-kafka`. The profile aligns Netty and SLF4J where the bridge packages the Kafka and etcd clients into one runnable JAR. The extra integration case needs the learner's [Day 41 failover flow](../../curriculum/day-41/README.md#primarystandby-with-etcd) and the [Day 26 inbox](#day-26-learner-commands).

```powershell
docker compose -p tradinglab-day41-replay -f infrastructure/docker/compose.yaml --profile etcd --profile kafka up -d --wait etcd kafka
.\mvnw.cmd -B -f connectivity/messaging/maven-lab/pom.xml '-Porder-kafka,etcd' -pl kafka-bridge -am clean verify '-DorderKafkaBroker=127.0.0.1:9092' '-DorderKafkaEtcd=true' '-Dit.test=OrderKafkaReplayIT#replaysEtcdAfterPrimaryDeathIntoOneDay24Effect'
```

Use `./mvnw` in Bash and use `-f reference/maven-lab/pom.xml` after your attempt for the separate reference implementation. Supply `-Dday41Etcd=http://127.0.0.1:<port>` to use a different local etcd listener. For a manual trace after building with both profiles, use a fresh one-partition topic and an existing empty inbox directory. The namespace below is the one supplied to your Day 41 gateways.

```powershell
$jar = 'connectivity/messaging/maven-lab/kafka-bridge/target/order-kafka-bridge.jar'
java -cp $jar org.tradinglab.mavenlab.kafka.EtcdOrderPublisher 127.0.0.1:9092 tradinglab-orders-demo http://127.0.0.1:2379 day41-demo day41-etcd
java -jar $jar consume 127.0.0.1:9092 tradinglab-orders-demo $inboxDir normal
java -cp $jar org.tradinglab.mavenlab.kafka.EtcdOrderPublisher 127.0.0.1:9092 tradinglab-orders-demo http://127.0.0.1:2379 day41-demo day41-etcd
java -jar $jar consume 127.0.0.1:9092 tradinglab-orders-demo $inboxDir normal
docker compose -p tradinglab-day41-replay -f infrastructure/docker/compose.yaml --profile etcd --profile kafka stop etcd kafka
```

The publisher reads a linearizable snapshot of the committed order prefix and reuses the gateway's replay validation. It reads alongside a running primary and does not claim a lease or write to etcd. Give each journal a stable source ID within its topic and keep it across runs. A healthy retry can publish the same prefix twice. Kafka's producer idempotence covers a producer session, and the inbox handles repeat sends across processes. [etcd KV guarantees](https://etcd.io/docs/v3.6/learning/api_guarantees/), [Kafka producer API](https://kafka.apache.org/41/javadoc/org/apache/kafka/clients/producer/KafkaProducer.html)

The first consumer run logs one `CONSUME id=day41-etcd-7 units=5` and persists one row. After the second publish, restarting the consumer replays offsets 0 and 1 and reports `REPLAY nextOffset=2 duplicates=2 effects=1 units=5`. The inbox bytes remain identical and the replay invokes the Day 24 handler zero times. This is a bounded prefix export with consumer-side deduplication. An ongoing relay would need a durable export position and a retry policy for partially published batches.

## Spring AI and local Ollama

Use the local Ollama HTTP API. Start with the deterministic `/triage`. If a local instance on 127.0.0.1:11434 already has `qwen2.5:0.5b`, opt into one synthetic comparison:

```bash
java -jar reference/adapters/spring/target/tradinglab-spring-1.0.0-SNAPSHOT.jar --tradinglab.local-model=true
curl -fsS http://127.0.0.1:8081/triage
curl --max-time 30 -fsS http://127.0.0.1:8081/triage/local-model
```

The app never auto-pulls a model. A local model is optional. Keep it loopback-only. Only the fixed synthetic evidence map reaches this route. Spring AI uses text generation here, while the [operations runbook](AGENT.md) exposes the deterministic MCP read tools separately. The optional model receives no remediation tools. [Spring AI MCP reference](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-server-boot-starter-docs.html)
