# Register And Login Activity

```mermaid
flowchart TD
    Start(["Start"]) --> EnterRegistration["Enter registration data"]
    EnterRegistration --> ValidateRegistration{"Registration valid?"}
    ValidateRegistration -->|No| ShowRegistrationError["Show validation error"]
    ShowRegistrationError --> EnterRegistration
    ValidateRegistration -->|Yes| CreateUser["Create user with hashed password"]
    CreateUser --> EnterLogin["Enter login credentials"]
    EnterLogin --> ValidateLogin{"Credentials valid?"}
    ValidateLogin -->|No| ShowLoginError["Show invalid credentials"]
    ShowLoginError --> EnterLogin
    ValidateLogin -->|Yes| IssueJwt["Issue JWT access token"]
    IssueJwt --> Dashboard["Open dashboard"]
    Dashboard --> End(["End"])
```
