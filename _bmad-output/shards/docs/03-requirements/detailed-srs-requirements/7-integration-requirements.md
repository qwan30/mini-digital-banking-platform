# 7. Integration Requirements

| System               | Direction       | Protocol       | Data                                     | Frequency         |
|----------------------|-----------------|----------------|------------------------------------------|-------------------|
| PostgreSQL / MySQL   | Read / Write    | JDBC (JPA)     | All domain entities                      | Per request       |
| Kafka (Phase 2)      | Outbound publish | Kafka producer | `TransferCompletedEvent` (JSON)          | Per transfer      |
| Kafka (Phase 2)      | Inbound consume | Kafka consumer | `TransferCompletedEvent` (JSON)          | Event-driven      |
| Docker Registry      | CI push         | Docker daemon  | Application image                        | Per CI build      |
| GitHub Actions       | CI trigger      | GitHub webhook | Source code → build → test → image push  | Per git push/PR   |
| AWS EC2 (Phase 3)    | Outbound deploy | SSH / Docker   | Application container                    | Per release       |
| AWS RDS (Phase 3)    | Read / Write    | JDBC           | Production database                      | Per request       |
| Swagger / OpenAPI    | Inbound read    | HTTP           | API documentation                        | On-demand         |

---
