# Kafka Roadmap Intent

Kafka should be introduced to demonstrate measurable event-driven behavior, not just to add a tool. The future Kafka milestone should define:

- Event model, starting with `TransferCompletedEvent`.
- Producer/consumer ownership.
- Outbox strategy for reliable delivery.
- Retry, duplicate, and poison-message behavior.
- Metrics before and after the event-driven split, such as request latency, decoupled notification reliability, throughput under load, or recovery behavior.
