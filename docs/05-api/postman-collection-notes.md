# Postman Collection Notes

The current Postman collection lives at:

- `docs/05-api/postman/MiniBank.postman_collection.json`

## Recommended Variables

| Variable | Example |
|---|---|
| `baseUrl` | `http://localhost:8080/api/v1` |
| `accessToken` | JWT returned by login |
| `refreshToken` | Rotating opaque token returned by login/refresh |
| `adminAccessToken` | JWT for a user with `ROLE_ADMIN`; set manually before admin requests |
| `accountId` | Account UUID returned by create/list |
| `receiverAccountId` | Destination account UUID |
| `idempotencyKey` | UUID string generated per transfer attempt |

## Smoke Flow

1. Register.
2. Login and save `accessToken` plus `refreshToken`.
3. Optionally refresh and verify the collection stores the rotated token pair.
4. Create account with `accountType` and `currency`.
5. Deposit.
6. Withdraw.
7. Create or identify destination account.
8. Transfer with `X-Idempotency-Key`.
9. Re-send transfer with the same key and verify the stored transfer data is replayed.
10. Check transaction history as a list envelope without pagination metadata.
11. Set `adminAccessToken` manually and run admin list/status requests.
12. Logout with the current `refreshToken`.

## Known Limits

- The collection includes admin user/account/status requests, but there is no implemented admin audit-log read endpoint yet.
- Deposit and withdraw do not require idempotency keys; transfer remains the idempotent money-movement endpoint.
