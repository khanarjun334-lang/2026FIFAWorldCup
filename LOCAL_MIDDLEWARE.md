# 2026FIFAWorldCup Local Middleware

Last updated: 2026-06-16

This file records the local Docker middleware prepared for the 2026 FIFA World Cup project on Windows + WSL + Docker Desktop. These resources are for local development and verification only. Do not reuse these credentials in shared, staging, or production environments.

## Naming And Isolation

- Docker network: `worldCup`
- Container prefix: `worldCup-*`
- Volume prefix: `worldCup-*`
- Project labels: `project=2026FIFAWorldCup`, `group=worldCup`
- Existing non-project containers such as `cp_redis`, `cp_rabbitmq`, `cp_nacos`, `kafka`, and `milvus-*` were not reused or started.
- Docker Compose project names only accept lowercase values, so these containers were created with native Docker commands to preserve the requested `worldCup` name.

## Running Services

| Service | Container | Image | Host access | Docker network access | Volume | Account |
| --- | --- | --- | --- | --- | --- | --- |
| MySQL 8 | `worldCup-mysql8` | `mysql:8.0.36` | `localhost:13306` | `mysql8:3306` | `worldCup-mysql-data` | `worldcup` / `worldcup`, root password `worldcup-root` |
| Redis 7 | `worldCup-redis7` | `redis:7-alpine` | `localhost:16379` | `redis7:6379` | `worldCup-redis-data` | password `worldcup-redis` |
| RabbitMQ | `worldCup-rabbitmq` | `rabbitmq:3.13-management-alpine` | AMQP `localhost:15674`, management UI `http://localhost:15673` | `rabbitmq:5672`, UI `rabbitmq:15672` | `worldCup-rabbitmq-data` | `worldcup` / `worldcup` |
| MinIO | `worldCup-minio` | `minio/minio:RELEASE.2023-03-20T20-16-18Z` | S3 API `http://localhost:19000`, console `http://localhost:19001` | `minio:9000`, console `minio:9001` | `worldCup-minio-data` | access key `worldcup`, secret key `worldcup-minio` |

MinIO buckets initialized:

- `worldcup-evidence`
- `worldcup-public-assets`
- `worldcup-snapshots`

MySQL migration verification:

- Flyway image: `flyway/flyway:10-alpine`
- Migration path: `backend/src/main/resources/db/migration`
- Latest verified migration version: `13`
- Latest verified table check: `publication_snapshots`

## Local Application Settings

Use these values when wiring local profiles or temporary environment variables:

```properties
DB_URL=jdbc:mysql://localhost:13306/worldcup?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC
DB_USERNAME=worldcup
DB_PASSWORD=worldcup

REDIS_HOST=localhost
REDIS_PORT=16379
REDIS_PASSWORD=worldcup-redis

RABBITMQ_HOST=localhost
RABBITMQ_PORT=15674
RABBITMQ_USERNAME=worldcup
RABBITMQ_PASSWORD=worldcup
RABBITMQ_MANAGEMENT_URL=http://localhost:15673

MINIO_ENDPOINT=http://localhost:19000
MINIO_ACCESS_KEY=worldcup
MINIO_SECRET_KEY=worldcup-minio
MINIO_BUCKET_EVIDENCE=worldcup-evidence
MINIO_BUCKET_PUBLIC_ASSETS=worldcup-public-assets
MINIO_BUCKET_SNAPSHOTS=worldcup-snapshots
```

## Operations

List project containers:

```powershell
docker ps -a --filter label=group=worldCup
```

Start all local project middleware:

```powershell
docker start worldCup-mysql8 worldCup-redis7 worldCup-rabbitmq worldCup-minio
```

Stop all local project middleware:

```powershell
docker stop worldCup-mysql8 worldCup-redis7 worldCup-rabbitmq worldCup-minio
```

Check health:

```powershell
docker exec worldCup-mysql8 mysql -uworldcup -pworldcup -D worldcup -e "SELECT version, success FROM flyway_schema_history ORDER BY installed_rank DESC LIMIT 1;"
docker exec worldCup-redis7 redis-cli -a worldcup-redis ping
docker exec worldCup-rabbitmq rabbitmq-diagnostics -q ping
curl.exe -s -o NUL -w "%{http_code}" http://127.0.0.1:19000/minio/health/live
```

List MinIO buckets:

```powershell
docker run --rm --network worldCup --entrypoint /bin/sh minio/mc:latest -c 'mc alias set local http://minio:9000 worldcup worldcup-minio && mc ls local'
```

Run Flyway migrations against local MySQL:

```powershell
docker run --rm --network worldCup -v ${PWD}\backend\src\main\resources\db\migration:/flyway/sql:ro flyway/flyway:10-alpine -url="jdbc:mysql://worldCup-mysql8:3306/worldcup?allowPublicKeyRetrieval=true&useSSL=false" -user=worldcup -password=worldcup -connectRetries=60 migrate
```

## Middleware Audit

| Middleware | Status | Reason |
| --- | --- | --- |
| MySQL 8 | Deployed and required | Current backend migrations and runtime target MySQL 8. |
| Redis 7 | Deployed and expected | Architecture documents reserve Redis for public API cache, hot publication snapshots, and rate limiting counters. |
| MinIO | Deployed and expected | Architecture documents require S3-compatible storage for images, snapshots, posters, and evidence attachments; MinIO is the local/private deployment choice. |
| RabbitMQ | Deployed as reserve | User requested MQ preparation. Current v1.0 backend documents do not require MQ; use only when async jobs/events are explicitly designed. |
| Kafka | Not deployed | Reserved for later event streaming. Current v1.0 documents say not to introduce Kafka/RabbitMQ as hard backend dependencies. |
| Elasticsearch | Not deployed | Reserved for later search capability. Current public search can stay database-backed until requirements justify ES. |
| Nacos / Spring Cloud | Not deployed | Current backend plan explicitly avoids introducing Spring Cloud/Nacos for v1.0. |
| Zipkin / tracing stack | Not deployed | Useful after distributed services exist; not needed for the current monolith-oriented local stack. |
| PostgreSQL / Milvus / Hadoop | Not deployed | Existing local containers belong to other experiments/projects and are outside this project's current architecture. |

## Notes

- Testcontainers verification is still blocked on this Windows + Docker Desktop environment because the Docker Desktop named-pipe proxy rejects the Testcontainers connection. Use the manual Flyway command above for isolated migration verification until the Testcontainers Docker provider issue is resolved.
- RabbitMQ is intentionally documented as reserve capacity. Do not add application-level MQ dependencies just because the local container exists.
- Keep all future project-specific middleware under the `worldCup` network and `worldCup-*` naming scheme.
