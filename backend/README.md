# Backend (`backend`)

Spring Boot service for the platform (REST API, JPA, Flyway). The original white-box lab code remains under `com.testable`; **`com.testable.branchlab.BranchCoverageLab`** adds ~30+ **distinct** bytecode branch shapes for JaCoCo (see repo root README).

## Metrics pipeline

From repo root:

```bash
mvn -pl backend -am clean test jacoco:report spotbugs:spotbugs
```

JaCoCo: `backend/target/site/jacoco/jacoco.xml` · SpotBugs: `backend/target/spotbugsXml.xml`

Lab-specific pitfalls are summarized in the root README (“Design notes” in earlier LAB README merged there intentionally).
