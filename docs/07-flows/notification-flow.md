# Notification Flow

Notifications are not a Phase 1 user-facing feature.

## Current Behavior

| Event | Current Handling |
|---|---|
| Transfer completed | Backend contains event publishing/listener infrastructure, but user notification delivery is not documented as a release feature |
| Deposit/withdraw completed | Transaction response is returned synchronously |

## Future Scope

- Email or in-app notifications for transfer completion.
- Audit notifications for suspicious activity.
- Retry/dead-letter handling if asynchronous messaging is introduced.

