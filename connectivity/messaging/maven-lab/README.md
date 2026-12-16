# Day 24 Maven wiring and order trace

**Goal.** Assemble an executable order app from libraries. Prove which call stays inside the producer JVM and which event crosses into a separate JVM.

| Module | Role |
|---|---|
| [`bom`](bom/pom.xml) | Version management for lab artifacts |
| [`core`](core/pom.xml) | Order, risk interface, and versioned event contract |
| [`risk-plugin`](risk-plugin/pom.xml) | Quantity limit implementation and service provider registration |
| [`runtime`](runtime/pom.xml) | Inline policy call and asynchronous handoff |
| [`runnable`](runnable/pom.xml) | Assembles the producer and packages `order-runnable.jar` |
| [`consumer`](consumer/pom.xml) | Packages `order-consumer.jar`, a separate loopback event receiver |

The POMs use learner-specific artifact versions. The runnable module lists the consumer with test scope so the reactor builds its JAR before Failsafe starts both processes.

### Practice within H1

1. Draw the dependency graph from the [reactor POM](pom.xml) and the [runnable POM](runnable/pom.xml). Which of these projects should produce executable JARs? Which module owns the interface both the runtime and risk plugin need?
2. From `G:\trading-lab`, run the command below. The starter packages JARs and fails the process tests because the runnable JAR has no risk provider. Read the first subprocess error.

   ```powershell
   .\mvnw.cmd -B -f connectivity/messaging/maven-lab/pom.xml clean verify
   ```

   In Bash use `./mvnw` with the same arguments.

3. Manage the risk-plugin artifact in the [BOM](bom/pom.xml), then declare it as a versionless runtime dependency in the [runnable POM](runnable/pom.xml). Package again. Inspect the runnable JAR for the risk implementation and the provider file under `META-INF/services`. Explain why building a module in the reactor did not include it in the runnable JAR.

   ```powershell
   .\mvnw.cmd -B -f connectivity/messaging/maven-lab/pom.xml -pl runnable -am package dependency:tree '-Dincludes=org.tradinglab.mavenlab'
   jar tf connectivity/messaging/maven-lab/runnable/target/order-runnable.jar | Select-String 'QuantityLimit|META-INF/services|MANIFEST.MF'
   ```

4. Implement `submit` in [OrderRuntime.java](runtime/src/main/java/org/tradinglab/mavenlab/runtime/OrderRuntime.java). Invoke the policy on the caller. Reject a breach before scheduling work. Send an accepted event using the supplied executor, and let the returned future report publication success or failure. Run the first command again.
5. Read the [packaged-JAR tests](runnable/src/test/java/org/tradinglab/mavenlab/runnable/OrderTraceIT.java) and record the Failsafe output under `runnable/target/failsafe-reports`. In the approved trace, `SUBMIT` and `SYNC_RISK` share a PID and thread. `ASYNC_SEND` uses the publisher thread in that PID, and `CONSUME` has the same order ID and a different PID. The breach trace must show a rejection with no send.

After packaging, you can also run the two JARs in separate terminals. Start the consumer first and substitute its printed `READY` port for `12345` in the second command.

```powershell
java -jar connectivity/messaging/maven-lab/consumer/target/order-consumer.jar
java -jar connectivity/messaging/maven-lab/runnable/target/order-runnable.jar 12345 lab-7 5
```

The producer waits for the publisher to finish so the trace is visible. The consumer receives one synthetic event over loopback TCP. [Day 26](../../../curriculum/day-26/README.md) covers broker delivery and replay.
