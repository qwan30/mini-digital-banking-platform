# Create Account Activity

```mermaid
flowchart TD
    Start(["Start"]) --> Authenticated{"JWT valid?"}
    Authenticated -->|No| LoginRequired["Return unauthorized"]
    Authenticated -->|Yes| SelectType["Select target account type"]
    SelectType --> ValidateTarget{"Type and currency allowed?"}
    ValidateTarget -->|No| ValidationError["Return validation error"]
    ValidateTarget -->|Yes| GenerateNumber["Generate unique account number"]
    GenerateNumber --> Duplicate{"Number already exists?"}
    Duplicate -->|Yes| GenerateNumber
    Duplicate -->|No| CreateAccount["Create active account with zero balance"]
    CreateAccount --> ReturnAccount["Return account response"]
    ReturnAccount --> End(["End"])
```
