# Reference code

Read code here only after an independent attempt, an assessment, or your explicit request to see the solution. This is a separate Maven build; its implementation is excluded from learner compilation. The same 45 suites are copied to this project. The coverage and assumptions are in [scope](../SCOPE.md) and the [reference walkthrough](EXPLANATIONS.md).

From the main repository:

```bash
./mvnw -B -f reference/pom.xml clean verify
./mvnw -q -f reference/pom.xml -Dtest=Day01ExerciseTest test
./scripts/demo.sh reference
./mvnw -B -f reference/adapters/pom.xml clean verify
```

Use `.\mvnw.cmd` for the same arguments in PowerShell. The adapter reactor builds reference plus opt-in Spring, Kafka codec, FIX loopback and JMH projects. Live sampling with Kafka, containers, or a model requires the corresponding local service. See the [integration recipes](../docs/runbooks/INTEGRATIONS.md).
