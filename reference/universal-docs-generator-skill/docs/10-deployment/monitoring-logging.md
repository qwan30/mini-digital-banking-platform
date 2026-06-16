# Monitoring and Logging

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Monitoring Goals
- Detect downtime
- Detect high error rates
- Detect performance degradation
- Support incident investigation

## Metrics
| Metric | Threshold | Alert Channel | Owner |
|---|---:|---|---|
| Uptime | TBD | TBD | TBD |
| API error rate | TBD | TBD | TBD |
| API latency p95 | TBD | TBD | TBD |

## Logs
| Log Type | Source | Retention | Sensitive Data Policy |
|---|---|---|---|
| Application logs | Backend | TBD | Do not log secrets |
| Access logs | Proxy/API gateway | TBD | Mask personal data if needed |

## Alert Runbook Links
- `docs/11-operations/incident-response.md`
- `docs/11-operations/troubleshooting.md`


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
