# JVM, JMH and Disruptor lab

[Java and latency diagrams](../learning/JVM.md).

Day 17's [ITCH decoder benchmark](../runbooks/NATIVE_CONNECTIVITY.md#measure-before-and-after) compares copying and direct reads using the learner's own implementation. The handoff benchmark below covers a different workload and can use the same study block.

Build opt-in adapters after finishing the corresponding exercise. JMH 1.37 and Disruptor 4.0.0 use the Java 21 wrapper build.

```bash
./mvnw -B -f reference/adapters/pom.xml -pl benchmarks -am package
java -jar reference/adapters/benchmarks/target/latency-lab.jar HandoffBenchmark -bm sample -rf json -rff ./target/jmh-sample.json
java -jar reference/adapters/benchmarks/target/latency-lab.jar HandoffBenchmark -bm thrpt -rf json -rff ./target/jmh-throughput.json
```

Use `-p mode=queue,disruptor` for the scoped comparison. The benchmark measures completed operations with one outstanding item per JMH thread. Monitor executes inline. Queue, SPSC and Disruptor resolve a future after worker receipt and therefore include scheduling and future cost. SPSC parks while idle. The sample-time mode reports latency distribution and throughput mode reports completed operations per unit time. A short run is a smoke test, and a one-in-flight benchmark does not characterize loaded tails. [JMH project](https://github.com/openjdk/jmh) · [Disruptor releases](https://github.com/LMAX-Exchange/disruptor/releases)

For JFR first choose a scratch directory such as `.lab-state`. Run bounded pressure for 30 seconds. Use the printed PID in another terminal while it is still alive.

```bash
mkdir -p .lab-state
java -Xms64m -Xmx128m -XX:StartFlightRecording=filename=.lab-state/diagnostic.jfr,dumponexit=true,settings=profile -cp reference/adapters/benchmarks/target/latency-lab.jar org.tradinglab.adapter.bench.DiagnosticLoad 30
jcmd YOUR_LAB_PID Thread.print
jstack YOUR_LAB_PID
jfr summary .lab-state/diagnostic.jfr
```

Capture date, hardware, OS/WSL, Java build, heap, workload, fork counts, warmups, run time, p50/p95/p99, operations/s, allocation and observed stalls. Bound log volume. Describe outliers and environmental load. Compare transport completion at the same boundary and save raw outputs privately. For Linux tooling, `ps -T -p PID`, `ls -l /proc/PID/fd` and `ss -ltn` give local basics. Use `strace` or `perf` only when available and authorized for your owned process. [JDK diagnostic tools](https://docs.oracle.com/en/java/javase/21/troubleshoot/diagnostic-tools.html)
