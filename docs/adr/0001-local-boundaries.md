# ADR 0001 — Package boundaries and a local-first semester

**Accepted for the initial scaffold, 16 December 2026.** One Maven learner project keeps Day 1 dependency setup small. Use package boundaries under `src/main/java/org/tradinglab` for common, exchange, bank, concurrency, storage, connectivity, application, resilience, benchmarks, platform, operations and assessment. Reference is a separate Maven project with the same exercise API and test fixtures.

The course starts with one instrument and one writer. Optional modules contain dependency-heavy Spring, QuickFIX/J, Kafka and Disruptor work, and can be run independently. External frameworks enter through adapters. This keeps Maven CI fast at startup and leaves a buildable lane for each phase.

Trade-offs include larger source trees for the independent reference and fixture duplication. The structural checker detects fixture drift. Revisit build-module separation when a component needs independent deployment or dependency isolation that the opt-in projects do not provide.
