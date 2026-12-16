# Validation

The repository supplies two independent build commands and explicit acceptance commands. The final validation record below is updated from command output. See [scope](SCOPE.md) for behavior boundaries.

```powershell
.\mvnw.cmd -B clean verify
java -jar target/trading-lab.jar smoke
.\mvnw.cmd -B -f reference/pom.xml clean verify
.\mvnw.cmd -B -f reference/adapters/pom.xml verify
py -3 scripts/check_course.py
```

The aggregate learner exercise profile is intended to fail on the starter. Use `.\scripts\lesson.ps1 01` to run Day 1 in isolation. For coverage of all intended failures, run `.\mvnw.cmd -B -Pexercises test` followed by `py -3 scripts/check_course.py --expected-red`.
