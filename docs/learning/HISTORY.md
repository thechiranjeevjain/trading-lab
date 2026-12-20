# Technology and TradingLab chronology

Use the dates to connect a capability to the problem it addressed. They identify a public launch, paper, specification or project milestone with the source stated. Several ideas had earlier predecessors. TradingLab brings selected ideas together for study.

```mermaid
timeline
    title Selected milestones behind TradingLab
    section Markets and foundations
        1971 : Nasdaq electronic quotations
        1981 : TCP RFC 793
        1992 : ARIES recovery paper : FIX effort starts
        1995 : First public Java demonstration : Public FIX specification
        2004 : Revised Java Memory Model
    section Storage and platforms
        2006 : Amazon S3 launches
        2011 : Kafka log processing paper
        2013 : Docker public demonstration
        2014 : Raft paper : Kubernetes project begins
        2015 : Kubernetes 1.0
    section Models and tooling
        2017 : Transformer paper
        2019 : OpenTelemetry project forms
        2024 : Model Context Protocol announced
```

## Public milestones and why they matter

| Date | Milestone and category | Relevance to TradingLab |
|---|---|---|
| 8 Feb 1971 | Nasdaq starts as an electronic equities quotation system. [Museum of American Finance Nasdaq anniversary release](https://www.moaf.org/news/press-releases/2021-02-08-museum-of-american-finance-and-heritage-werks-partner-on-digital-exhibit-to-celebrate-nasdaqs-50th-anniversary) | Start with dissemination of quotes, then reason separately about execution and matching. [Markets](MARKETS.md) |
| Sep 1981 | RFC 793 documents TCP. RFC 9293 is its later consolidated specification. [RFC 793](https://www.rfc-editor.org/info/rfc793/) · [RFC 9293](https://www.rfc-editor.org/rfc/rfc9293.html) | An ordered byte stream still needs application framing and a business acknowledgment. [Messaging](MESSAGING.md) |
| 1992 | IBM researchers publish the ARIES recovery method using write-ahead logging. [IBM research record](https://research.ibm.com/publications/aries-a-transaction-recovery-method-supporting-fine-granularity-locking-and-partial-rollbacks-using-write-ahead-logging) | The lab uses the shared idea of durable history before recovery. It implements a much smaller append-only journal. [Durability](DURABILITY.md) |
| 1992 and 1995 | The FIX effort begins, and its first public specification follows in 1995. [FIX Trading Community standards introduction](https://www.fixtrading.org/wp-content/uploads/download-manager-files/FIX-Latest-as-of-EP276-Introduction.pdf) · [FIX history](https://fixtrading.org/the-long-journey-to-frictionless-electronic-trading/) | Standard messages and session rules make separate trading firms' systems interoperable. [Day 25](../../curriculum/day-25/README.md) |
| 23 May 1995 | First public demonstration of Java technology. [Oracle Java introduction](https://download.oracle.com/javaee/6/firstcup/doc/firstcup.pdf) | Separates the language's public debut from later JVM and concurrency changes. [JVM](JVM.md) |
| 30 Sep 2004 | Final release of JSR 133, the revision to Java's memory model and thread specification. [JCP timeline](https://www.jcp.org/en/jsr/detail?id=133&showPrint=) | Publication through a defined happens-before edge matters in the SPSC and single-writer labs. [JVM](JVM.md) |
| 14 Mar 2006 | Amazon S3 launches as an object storage service. [AWS launch announcement](https://aws.amazon.com/blogs/aws/amazon_s3/) | An object store makes a distinct backup destination possible. A restore test still has to establish the actual recovery point and time. [Durability](DURABILITY.md) |
| 2011 | LinkedIn's Kafka work is presented as a distributed system for streaming and log processing. [Engineering announcement and conference reference](https://www.linkedin.com/blog/engineering/open-source/project-kafka-distributed-publish-subscribe-messaging-system-reaches-v06) | A durable partition position, a domain event ID and a consumer-side effect serve different purposes. [Messaging](MESSAGING.md) |
| Mar 2013 | Docker is publicly demonstrated at PyCon. [Docker history](https://www.docker.com/blog/docker-nine-years-young/) | Separate the package from the runtime image, the running process and its verification. [Platform](PLATFORM.md) |
| 2014 | Ongaro and Ousterhout present Raft at USENIX ATC. [USENIX original paper](https://www.usenix.org/conference/atc14/technical-sessions/presentation/ongaro) | Separate election, replication and safety when reasoning about an authoritative log. [Failover](FAILOVER.md) |
| Jun 2014 and Jul 2015 | Kubernetes's first public commit and the later 1.0 release are separate milestones. [Kubernetes project history](https://kubernetes.io/blog/2024/06/06/10-years-of-kubernetes/) | Containers and orchestration solve different problems. Readiness, rollout and repair belong to the latter. [Platform](PLATFORM.md) |
| 2017 | The Transformer architecture is presented in *Attention Is All You Need*. [Original paper record](https://arxiv.org/abs/1706.03762) | Model capabilities and application harness controls are separate layers in the AI lab. [AI](AI.md) |
| 2019 | OpenTracing and OpenCensus merge to form OpenTelemetry. [OpenTelemetry project history](https://opentelemetry.io/blog/2023/sunsetting-opencensus/) | Metrics, logs and traces can share instrumentation and correlation context. [Platform](PLATFORM.md) |
| 25 Nov 2024 | Anthropic announces MCP as an open protocol for connecting AI applications to tools and data. [MCP announcement](https://www.anthropic.com/news/model-context-protocol) | The lab exposes narrow read-only tools. The protocol supplies an interface and human-defined permissions determine authority. [AI](AI.md) |

## TradingLab build chronology

| Revision or scope | Observed milestone |
|---|---|
| `20e06b9` | Feature folders reorganized around venue, bank, connectivity, resilience and infrastructure. [Repository commit](https://github.com/thechiranjeevjain/trading-lab/commit/20e06b9) |
| `e26438b` and `56d7545` | Local durable order retry added, followed by the Maven lab's synchronous plugin and separate async JVM. [Durable flow](https://github.com/thechiranjeevjain/trading-lab/commit/e26438b) · [Maven assembly](https://github.com/thechiranjeevjain/trading-lab/commit/56d7545) |
| `776ae0b` and `7c0b863` | File-backed receipts connected to Kafka, then etcd election and storage-level fencing added as a clustered path. [Kafka bridge](https://github.com/thechiranjeevjain/trading-lab/commit/776ae0b) · [etcd failover](https://github.com/thechiranjeevjain/trading-lab/commit/7c0b863) |
| `7fae028`, verified at `7d193a7` | Clustered crash, Kafka replay and one durable read-model effect verified in the full workflow. [Bridge commit](https://github.com/thechiranjeevjain/trading-lab/commit/7fae028) · [Passing run](https://github.com/thechiranjeevjain/trading-lab/actions/runs/50219839126) |
| Local work, 18 December 2026 IST | Four engineering roles, one overlay activity per lesson, a 48-competency checklist and paired productivity tracking validated locally. [Harness validation](../../VALIDATION.md#tradinglab-20-harness-and-evidence-dashboard) |

Compare the chronological build list with [the engineering journal](../engineering-journal/README.md) to see which attempts failed and why the final checks were chosen.
