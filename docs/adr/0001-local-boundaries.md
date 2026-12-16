# ADR 0001 — Package boundaries and a local-first semester

**Accepted for the initial scaffold, 16 December 2026.** One Maven learner project keeps Day 1 dependency setup small.

**Layout updated 17 December 2026.** Each learner component has a `src/main/java` source folder under its domain directory, with the original Java package names. The root POM adds those directories to the same learner build and uses `curriculum/src/test/java` for its acceptance suites. The [repository layout](../../README.md#repository-layout) maps components to folders. Reference is a separate Maven project with the same exercise APIs and test fixtures.

The course starts with one instrument and one writer. Optional modules contain dependency-heavy Spring, QuickFIX/J, Kafka and Disruptor work, and can be run independently. External frameworks enter through adapters. This keeps Maven CI fast at startup and leaves a buildable lane for each phase.

Trade-offs include larger source trees for the independent reference and fixture duplication. The structural checker detects fixture drift. Revisit build-module separation when a component needs independent deployment or dependency isolation that the opt-in projects do not provide.
