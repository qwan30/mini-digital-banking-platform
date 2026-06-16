# Required State Set

| State | Required Behavior |
|---|---|
| Default | Screen renders with available data and primary action enabled only when valid. |
| Loading | Data-fetching controls show non-blocking loading state or skeleton. |
| Empty | Empty accounts, transactions, or admin queues show clear next action. |
| Validation Error | Field-level error is shown before API submit when possible. |
| API Error | Server error is shown without losing user input. |
| Unauthorized | User is redirected or shown a session-required state. |
| Forbidden | Ownership or admin permission failure is shown as access denied. |
| Success | Completed action shows confirmation and refreshed data. |
| Disabled | Buttons cannot submit duplicate or invalid requests. |
| Session Expired | User can return to login without stale protected UI state. |
