# Whitebox platform

Monorepo with a **Spring Boot** backend (PostgreSQL + Flyway), a **React + Vite** frontend, and **Docker Compose** for full-stack runs. The original white-box lab classes remain under `com.testable` for JaCoCo / SpotBugs exercises.

Once Maven is available locally you can run the commands below directly.

### PowerShell and Maven `-D` flags

When wrapping Maven in `docker run` or piping commands, quote JVM/plugin flags so `.skip=true` is not parsed as a separate token:

```powershell
docker run --rm -v "${PWD}:/w" -w /w maven:3.9-eclipse-temurin-17-alpine sh -c "mvn -pl backend -am verify -Dspotbugs.skip=true"
```

White-box lab code under `com.testable` plus **`com.testable.branchlab.BranchCoverageLab`**: ~30+ bytecode branches using **different shapes** (null + switch, ladders, char classes, nested booleans, discrete switch int, sign checks, loop+break, weekday switch, IPv4 ladder, compound zone predicates). See `BranchCoverageLabTest` for intentional coverage gaps.

## Layout

| Path | Purpose |
|------|---------|
| `pom.xml` | Maven aggregator (`whitebox-platform`) |
| `backend/` | Spring Boot API, JPA entities, Flyway migrations (`src/main/resources/db/migration/`) |
| `frontend/` | React SPA (`npm run dev` / production nginx build) |
| `docker/backend.Dockerfile` | Multi-stage Maven → JRE image |
| `docker-compose.yml` | Postgres + backend + frontend |

## Database migrations

Versioned SQL is under:

`backend/src/main/resources/db/migration/`

- **V1** — core tables: `customers`, `products`, `orders`, `order_lines`
- **V2** — seed customer + products
- **V3** — `products.active` flag + partial index

Runtime validation uses `spring.jpa.hibernate.ddl-auto: validate` so the schema must stay aligned with entities.

## Local development

### Prerequisites

- JDK **17+**, Maven **3.9+**
- Node **20+** (frontend)
- PostgreSQL **16** (or use Docker only for the DB)

### Backend

```bash
# start Postgres locally with db/user/pass whitebox, then:
cd backend
mvn spring-boot:run
```

Defaults match `application.yml` (`jdbc:postgresql://localhost:5432/whitebox`).

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Vite proxies `/api` → `http://localhost:8080`.

### Quality tooling (backend module)

```bash
cd backend   # or: mvn -pl backend -am verify from repo root
mvn clean test jacoco:report spotbugs:spotbugs
```

- JaCoCo XML: `backend/target/site/jacoco/jacoco.xml`
- SpotBugs XML: `backend/target/spotbugsXml.xml`

## Docker Compose (full stack)

From the repository root:

```bash
docker compose build --no-cache
docker compose up
```

- UI: **http://localhost** (nginx serves static assets and proxies `/api` to the backend)
- API directly: **http://localhost:8080**
- Postgres: **localhost:5432** (`whitebox` / `whitebox` / `whitebox`)

Rebuild a single service:

```bash
docker compose build backend && docker compose up -d backend
```

## API sketch

| Method | Path | Description |
|--------|------|--------------|
| GET | `/api/health` | Liveness |
| GET | `/api/products` | Active catalog |
| POST | `/api/orders` | Place order (`customerEmail`, `customerFullName?`, `lines[{sku,qty}]`) |

Example:

```bash
curl -s http://localhost:8080/api/products | jq
curl -s -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customerEmail":"demo@test.com","lines":[{"sku":"SKU-001","qty":2}]}' | jq
```
