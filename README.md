
# Seismic Platform

An event-driven microservice platform for ingesting, storing, and analyzing earthquake events (USGS).

This project is designed as a **learning / portfolio system**, with a strong focus on:
- event-driven architecture
- idempotent message processing
- robustness (retry, DLQ)
- clear separation of responsibilities between services

---

## Architecture (High-Level)

```
+-----------+
|  USGS API |
+-----------+
       |
       v
+----------------+
| ingest-service |
+----------------+
       |
       v
+--------------------------------+
| RabbitMQ (fanout exchange)      |
| exchange: seismic.events        |
+--------------------------------+
       |                |
       |                |
       v                v
+--------------------+  +---------------------+
| event-store-service|  | analytics-service   |
+--------------------+  +---------------------+
       |                         |
       v                         v
+--------------------+  +---------------------+
| PostgreSQL         |  | MongoDB             |
| (raw events, truth)|  | (read projections)  |
+--------------------+  +---------------------+
                                |
                                v
                        +------------------+
                        | api-service      |
                        | (read-only REST) |
                        +------------------+
```

---

## Services

### ingest-service
**Responsibility**
- Periodically polls the USGS GeoJSON API
- Parses earthquake events
- Performs in-memory deduplication
- Publishes events to RabbitMQ

**Technologies**
- Spring Boot
- WebClient (Spring WebFlux)
- RabbitMQ
- Jackson

**Health endpoint**
```

GET /actuator/health

```

---

### event-store-service
**Responsibility**
- Consumes raw seismic events
- Persists events reliably
- Guarantees idempotency (`UNIQUE(event_id)`)
- Handles retry and Dead Letter Queue (DLQ)

**Storage**
- PostgreSQL (with PostGIS enabled)

**Key characteristics**
- At-least-once delivery
- Idempotent consumers
- DLQ for invalid or poison messages

---

### analytics-service
**Responsibility**
- Consumes the same events as event-store
- Builds read-optimized projections
- Prepares data for fast queries

**Storage**
- MongoDB

---

### api-service
**Responsibility**
- Read-only REST API
- Does NOT consume RabbitMQ
- Reads data exclusively from MongoDB projections

---

## Infrastructure

### RabbitMQ
- Fanout exchange: `seismic.events`
- One queue per consumer
- Dead Letter Queues for failed messages

Management UI:
```

[http://localhost:15672](http://localhost:15672)
username: guest
password: guest

```

---

### PostgreSQL
- Source of truth for raw events
- Database-level idempotency
- Prepared for spatial queries (PostGIS)

---

### MongoDB
- Read-optimized projections
- Fast queries for analytics and API
- No transactional responsibility

---

## Repository Structure

```

seismic-platform/
├── docker-compose.yml
├── infra/
│   └── postgres/
│       └── init/
│           └── 01-init.sql
├── services/
│   ├── ingest-service/
│   ├── event-store-service/
│   ├── analytics-service/
│   └── api-service/
└── README.md

````

---

## Running the system (clean start)

⚠️ This removes all stored data

```bash
docker compose down -v
docker compose up -d
````

---

## Verifying system health

### Service health

```bash
curl http://localhost:<PORT>/actuator/health
```

### RabbitMQ

* Open `http://localhost:15672`
* Verify exchanges, queues, and DLQs

### PostgreSQL

```bash
docker compose exec postgres psql -U seismic -d seismic
```

```sql
SELECT count(*) FROM seismic_events;
```

### MongoDB

```bash
docker compose exec mongodb mongosh
```

```js
use seismic_analytics
show collections
```

---

## Design Rationale

* **Fanout exchange** → one event, multiple consumers
* **PostgreSQL as source of truth**
* **MongoDB for read models**
* **Database-level idempotency**
* **Retry + DLQ for robustness**
* **Clear service responsibility boundaries**

---

## What this project demonstrates

* Event-driven microservices
* At-least-once delivery semantics
* Idempotent consumers
* RabbitMQ topology (exchange, queue, DLQ)
* PostgreSQL vs MongoDB responsibility split
* Production-grade patterns (not CRUD demos)

---

## Possible Next Steps

* Materialized views in PostgreSQL
* Outbox pattern
* API pagination and filtering
* Time-window deduplication for USGS edge cases
* Metrics (Micrometer + Prometheus)
