# Storage, corruption and recovery labs

[Durability and restore diagrams](../learning/DURABILITY.md) · [Election and fencing diagrams](../learning/FAILOVER.md).

Use a directory owned by this lab. The core reference runner refuses nonempty capstone workspaces. Keep service logs in another directory. Record primary acknowledgements, contiguous replay watermark, checksum, elapsed time and the error case you forced.

## Reference demo after an attempt

```bash
./scripts/demo.sh reference
java -jar reference/target/trading-lab.jar seeded 42 5
```

Or use PowerShell:

```powershell
.\mvnw.cmd -B -f reference/pom.xml package
$labRun = Join-Path (Join-Path (Get-Location) '.lab-state') ([guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $labRun -Force | Out-Null
java -jar reference/target/trading-lab.jar capstone $labRun
```

It prints quote ID, client price, hedge fill units, restored bank inventory and journal event count. Keep the reference closed during first attempts. Day 41's learner command tests your own components. The reference is one fixed synthetic scenario where IOC behavior is unnecessary: known resting liquidity exactly covers the hedge. The design discussion for general hedge routing must handle partial fill, no liquidity and clear retry semantics.

## Venue crash and retry

Start with the [Day 41 learner exercise](../../curriculum/day-41/README.md#assignment-and-acceptance). Its test launches a loopback gateway in a child JVM, waits until the forced command-and-receipt frame is recorded, then kills that child before it replies. The restarted gateway reads the same log. A retry must return the same receipt, preserve both balances and the fill count, and leave the log bytes identical.

After your attempt, run the corresponding reference scenarios.

```powershell
.\mvnw.cmd -q -f reference/pom.xml '-Dtest=Day41ExerciseTest#orderFlow*' test
```

The test workspace, journal, and child processes belong to the test harness. The recovery guarantee here is for a process restart with its local journal still available.

## Primary/standby failover with etcd

Start a disposable single-member etcd on loopback from the repository root. Use the same Compose project name for start and stop.

```bash
docker compose -p tradinglab-day41 -f infrastructure/docker/compose.yaml --profile etcd up -d --wait etcd
./mvnw -B -Pexercises,etcd -Dtest=Day41FailoverExerciseTest test
docker compose -p tradinglab-day41 -f infrastructure/docker/compose.yaml --profile etcd stop etcd
```

```powershell
docker compose -p tradinglab-day41 -f infrastructure/docker/compose.yaml --profile etcd up -d --wait etcd
.\mvnw.cmd -B '-Pexercises,etcd' '-Dtest=Day41FailoverExerciseTest' test
docker compose -p tradinglab-day41 -f infrastructure/docker/compose.yaml --profile etcd stop etcd
```

During H1, narrow the Maven test selector to `-Dtest=Day41FailoverExerciseTest#competingClaimsCannotReplaceTheCurrentEpoch` to test election by itself. Run the full class in H2 once the local order flow and fenced append are ready.

The learner command starts red until the [Day 41 order flow and fencing methods](../../curriculum/day-41/README.md#primarystandby-with-etcd) are complete. After the attempt, add `-f reference/pom.xml` to the Maven command to run with the separate solution. A healthy native etcd instance on a different local port can also be used with `-Dday41Etcd=http://127.0.0.1:<port>`.

The harness starts separate primary and standby JVMs, owns the child processes and uses a fresh `day41-*` key prefix per test. It kills one primary after etcd commits and before TCP acknowledgment, waits for lease expiry, and retries on the promoted standby. The expected receipt is `RECEIPT 1 7 110004 5` and the expected state is `STATE 1 1 1449980 5 550020 15`. The second test revokes the live writer's lease, waits for promotion, then delivers order 8 to the former primary's TCP port while sequence 2 is still unused. It expects `FENCED`, unchanged committed records and balances, and then order 9 committed at sequence 2 by the new primary.

The clustered mode keeps the existing order frames under etcd keys and uses only that journal for recovery. The local WAL can feed the file-backed Kafka exercise. The [clustered Kafka exercise](INTEGRATIONS.md#day-41-etcd-primary-crash-and-kafka-replay) reads the etcd journal directly. The five-second lease is a lab setting. Takeover latency also includes detection, election and replay. One etcd member demonstrates gateway-process failover. To study storage quorum loss, use a multi-member etcd environment and add partition and recovery tests. Each clustered commit incurs an etcd round trip on the order owner's critical path. [etcd API guarantees](https://etcd.io/docs/v3.6/learning/api_guarantees/)

## Disposable failure cases

Use the printed path as `run` in Bash. The script writes a uniquely suffixed copy beside the fixture and refuses an existing copy. Record byte comparison and replay result.

```bash
python3 scripts/fault.py tail "$run/orders.wal"
python3 scripts/fault.py corrupt "$run/orders.wal"
java -jar reference/target/trading-lab.jar inspect "$run/orders.wal"
java -jar reference/target/trading-lab.jar restore "$run"
cmp "$run/orders.wal" "$run/recovered-from-manifest.wal"
java -jar reference/target/trading-lab.jar inspect "$run/orders.wal.tail.copy"
java -jar reference/target/trading-lab.jar inspect "$run/orders.wal.corrupt.copy"
./mvnw -q -f reference/pom.xml -Dtest=Day18ExerciseTest,Day19ExerciseTest,Day22ExerciseTest test
```

A short final frame yields a truncated flag with a contiguous valid prefix. A full corrupted frame raises an error. The targeted suite also proves append-after-truncation, safe atomic snapshot publication, and preservation of old restored output on integrity failure. These are file mutations and process-level checks. Power-loss behavior, directory fsync, multi-writer atomicity, versioned format migration and hardware write caches require explicit treatment beyond this reference. [FileChannel](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/channels/FileChannel.html)

## Replication and restart

Copy only the first complete forced frame into a named disposable secondary file using a tool that writes a new file, or begin from an empty path. In separate shell invocations:

```bash
java -jar reference/target/trading-lab.jar inspect "$run/orders.wal"
java -jar reference/target/trading-lab.jar replicate "$run/orders.wal" "$run/secondary.wal"
java -jar reference/target/trading-lab.jar replicate "$run/orders.wal" "$run/secondary.wal"
java -jar reference/target/trading-lab.jar inspect "$run/secondary.wal"
cmp "$run/orders.wal" "$run/secondary.wal"
```

The CLI is pull/restart exercise over lab-owned files. Simulate a disconnect by withholding the copy while an owned primary appends. Measure recovery to verified bytes, and acknowledged events missing at each point. Compare the exercise fencing model with a production lease/epoch authority that the resource itself enforces.

## Filesystem rules

Operate on immutable input or independently captured snapshot data in a private disposable directory. Restore paths live outside the chunk store. The reference handles atomic moves on supported filesystems and rejects symlink chunk reads; it assumes an owned stable directory. An independent backup needs its own failure domain and a verified restore. The local chunk store does not enforce hostile multi-user sandboxing, directory durability or authenticated manifests. Keep those guarantees explicit in any extension.
