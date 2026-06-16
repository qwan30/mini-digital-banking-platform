# 9. Observability & Health Checks

## 9.1 Health Endpoint

```bash
GET /actuator/health
# → {"status":"UP","components":{"db":{"status":"UP"}}}

GET /actuator/info
# → {"app":{"name":"mini-digital-bank","version":"1.0.0"}}
```

## 9.2 Structured Log Format

Every log line is JSON, parseable by any log aggregator (CloudWatch, ELK, Grafana Loki):

```json
{
  "timestamp":     "2026-05-01T10:20:35.412+07:00",
  "level":         "INFO",
  "correlationId": "req-abc123def456",
  "logger":        "c.m.transaction.TransactionService",
  "message":       "Transfer completed",
  "transferId":    "txg_c3d4e5f6",
  "amount":        "100000.00",
  "durationMs":    47
}
```

## 9.3 Key Log Events to Instrument

| Event                           | Level | Fields                                                    |
|---------------------------------|-------|-----------------------------------------------------------|
| Request received                | INFO  | correlationId, method, path                               |
| Request completed               | INFO  | correlationId, status, durationMs                         |
| Transfer initiated              | INFO  | correlationId, fromAccountId, toAccountId, amount         |
| Transfer completed              | INFO  | correlationId, transferId, durationMs                     |
| Transfer failed (business rule) | WARN  | correlationId, errorCode, reason                          |
| Idempotency replay              | INFO  | correlationId, idempotencyKey, originalTxId               |
| Kafka publish failed            | WARN  | correlationId, transferId, kafkaError (non-blocking)      |
| Unhandled exception             | ERROR | correlationId, exceptionClass, stackTrace                 |

## 9.4 CorrelationId MDC Filter

```java
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final String HEADER = "X-Correlation-Id";
    private static final String MDC_KEY = "correlationId";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {
        String correlationId = Optional
            .ofNullable(request.getHeader(HEADER))
            .filter(h -> !h.isBlank())
            .orElse("req-" + UUID.randomUUID().toString().substring(0, 12));

        MDC.put(MDC_KEY, correlationId);
        response.setHeader(HEADER, correlationId);

        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(MDC_KEY);
        }
    }
}
```

---
