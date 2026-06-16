# Target Admin Account Status Activity

```mermaid
flowchart TD
    Start(["Start"]) --> VerifyAdmin{"ADMIN authority?"}
    VerifyAdmin -->|No| Forbidden["Return forbidden"]
    VerifyAdmin -->|Yes| HasReason{"Reason provided?"}
    HasReason -->|No| ValidationError["Return validation error"]
    HasReason -->|Yes| LoadAccount["Load account FOR UPDATE"]
    LoadAccount --> AllowedTransition{"Transition allowed?"}
    AllowedTransition -->|No| Conflict["Return business conflict"]
    AllowedTransition -->|Yes| UpdateStatus["Update account status"]
    UpdateStatus --> WriteAudit["Write audit_log row"]
    WriteAudit --> ReturnAccount["Return account response"]
    ReturnAccount --> End(["End"])
```
