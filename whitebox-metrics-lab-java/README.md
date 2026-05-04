# whitebox-metrics-lab-java

Small Maven module used to exercise **JaCoCo** and **SpotBugs** in a white-box testing / quality gate pipeline.

## Build and reports

Run:

```bash
mvn clean test jacoco:report spotbugs:spotbugs
```

Report outputs:

| Tool | Path | Typical consumer |
|------|------|------------------|
| JaCoCo | `target/site/jacoco/jacoco.xml` | Coverage parsers |
| SpotBugs | `target/spotbugsXml.xml` | Static analysis parsers |

The JaCoCo plugin is configured to emit **XML** and **HTML** under `target/site/jacoco/`. `spotbugs:spotbugs` is used (not `check`) so findings do not fail the build.

## Design notes

- **Eight** top-level production classes live under `com.testable` (nested types such as `OrderService.Order` add extra rows in JaCoCo / SpotBugs summaries).
- **Five** intentional weaknesses are seeded in source:
  - **`PaymentProcessor.refund`**: dereference before the redundant null check (`RCN_REDUNDANT_NULLCHECK_WOULD_HAVE_BEEN_A_NPE`).
  - **`UserAuthService.resetPassword`**: `BufferedReader` from `Files.newBufferedReader` never closed (`OS_OPEN_STREAM`).
  - **`OrderService.placeOrder`**: `int total = qty * unitPrice` overflow hazard (not always emitted as a SpotBugs warning; kept as logical defect).
  - **`ReportGenerator.formatOutput`**: `IllegalArgumentException` allocated but not thrown (`RV_EXCEPTION_NOT_THROWN`; javac rejects a real `return` after `throw`).
  - **`NotificationService.validateRecipient`**: `String.toLowerCase()` without `Locale` (`DM_CONVERT_CASE`).
- Tests deliberately omit several branches (for example **CRYPTO**, **SLACK**, **PDF/XML** formatting, **LFU/FIFO** eviction, **`cancelOrder` when `SHIPPED`**, **`reorder` loop**) so JaCoCo branch coverage is realistic but not complete.

## Requirements

- JDK **17+**
- Maven **3.9+**
