# Storage, corruption and recovery labs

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
