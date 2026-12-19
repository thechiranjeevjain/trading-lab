# Networking, delivery and observability

## From laptop to ready service

**Simple picture.** Packing the right tools into a box, opening it, and completing a job are three different checks. A green build tells you one part of that story.

**From first principles.** A JAR packages the application and its runtime boundary. An image fixes the filesystem and runtime used to start a container. A container adds resource and process isolation. A Kubernetes Service routes to eligible endpoints, and a readiness probe determines whether an instance should receive traffic. Startup, liveness and readiness answer different questions. The smoke test verifies a named route and scenario. [Kubernetes probe behavior](https://kubernetes.io/docs/concepts/configuration/liveness-readiness-startup-probes/)

```mermaid
flowchart LR
    S["Source and dependency pins"] --> B["Compile and run selected tests"]
    B --> J["Package tested JAR"]
    J --> I["Build pinned runtime image"]
    I --> C["Start container with scoped config"]
    C --> R{"Readiness passes?"}
    R -- "Yes" --> H["Exercise the actual route"]
    R -- "No" --> E["Inspect probe, endpoint and startup evidence"]
    H --> A["Record smoke result at exact revision"]
```

**Try to disprove it.** A port can accept TCP while the application fails its business health check. Compare a bound port, probe and order or diagnostics response on your owned local service. When a CI transfer fails, identify the stage. The Maven Wrapper distribution fetch, dependency POM resolution and the running application's network calls are separate paths. [Day 31 Linux](../../curriculum/day-31/README.md) · [Day 34 Docker](../../curriculum/day-34/README.md) · [Day 37 CI](../../curriculum/day-37/README.md)

## Observability and cloud boundaries

**Simple picture.** A speedometer shows how quickly things are happening. A logbook describes individual events. A trip record joins events on one route. Compare all three before explaining a slowdown.

```mermaid
flowchart LR
    O["Synthetic request with a correlation ID"] --> M["Metrics show aggregate behavior"]
    O --> L["Logs record individual events"]
    O --> T["Trace spans show the request path"]
    M --> H["Hypothesis and a falsifying check"]
    L --> H
    T --> H
    H --> D["Human decision and recorded evidence"]
```

**From first principles.** Set the baseline, observation interval and load before explaining a change. For a p99 spike, compare queue waiting, service, network and commit timing in the same window. Missing telemetry stays unknown. IAM controls identity and actions. VPC rules and service routing control reachability. Storage durability and app recovery have their own checks. Mock AWS proves lab contract behavior against synthetic inputs. A live deployment has separately authorized checks. [Day 33 observability](../../curriculum/day-33/README.md) · [Day 38 AWS and IaC](../../curriculum/day-38/README.md) · [Platform runbook](../runbooks/PLATFORM.md)
