# Prerequisites and dependency notes

| Area | Pinned tool or release | Notes |
|---|---|---|
| Day 1 | Java 21; Maven 3.9.16 and Wrapper 3.3.4; JUnit Jupiter 5.13.4 | Windows validation uses Temurin 21.0.12+8. Maven distribution checksum is pinned. JUnit licenses EPL-2.0. |
| Java adapters | Spring Boot 3.5.16, Spring AI 1.1.2, QuickFIX/J 2.3.2, Apache Kafka 4.1.2 | Opt-in Maven reactor. Spring and Kafka Apache-2.0; QuickFIX/J upstream QuickFIX license. |
| Local IPC | Aeron 1.49.2 | Opt-in `aeron-ipc` Maven profile. The lab uses an embedded media driver and a temporary mapped directory. Aeron is Apache-2.0. |
| Measurements | JMH 1.37 and LMAX Disruptor 4.0.0 | JMH GPLv2 with Classpath Exception and included upstream notices; Disruptor Apache-2.0. |
| Local platform | Compose CLI 5.3.1, kind 0.32.0, kubectl 1.36.1, Helm 4.2.3 | Docker Engine/Desktop is user-installed. Compatible host tools are verified at time of use. Docker Desktop terms apply if selected. |
| Images | Eclipse Temurin 21.0.12+8, Kafka 4.1.2, PostgreSQL 17.6, Prometheus 3.5.0, Grafana 12.1.1, Python 3.12.12 | Tags are explicit in recipes. Kind node image additionally uses its release digest. Grafana upstream AGPLv3. PostgreSQL PostgreSQL License. |
| AWS mock | OpenTofu 1.11.2, AWS provider 6.28.0, Moto 5.1.17, boto3 1.42.19 | OpenTofu/provider MPL-2.0, Moto Apache-2.0. Actual cloud service governed by AWS terms and account permissions. |
| MCP and models | MCP protocol 2025-11-25, optional Ollama `qwen2.5:0.5b` | Server requires only Python stdlib. Model is separately licensed and local, pulled manually when authorized. |
| CI | GitHub checkout 4.3.0, setup-java 4.8.0 | Workflow template installs dependencies. Hosting requires separate approval. |

Major-version pins are deliberate for Java SDK and the OCI/JRE tag fixes the build used by Docker. Refresh images and dependencies for any prolonged or shared deployment, using upstream release notes and tested compatibility. Original code contains no employer assets. See the [upstream reading map](READINGS.md) and tools' own license and notices when distributing derivative binaries.
