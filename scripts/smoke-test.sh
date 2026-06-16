#!/usr/bin/env sh
set -eu

BACKEND_BASE_URL="${BACKEND_BASE_URL:-http://localhost:${BACKEND_PORT:-8080}}"
FRONTEND_BASE_URL="${FRONTEND_BASE_URL:-http://localhost:${FRONTEND_PORT:-3000}}"
API_BASE_URL="${API_BASE_URL:-$BACKEND_BASE_URL/api/v1}"

EMAIL="smoke-$(date +%s)@minibank.test"
PASSWORD="Password123"

request_json() {
  method="$1"
  url="$2"
  body="${3:-}"

  if [ -n "$body" ]; then
    curl -fsS -X "$method" "$url" -H "Content-Type: application/json" --data "$body"
  else
    curl -fsS -X "$method" "$url"
  fi
}

request_auth_json() {
  method="$1"
  url="$2"
  body="${3:-}"
  token="$4"

  if [ -n "$body" ]; then
    curl -fsS -X "$method" "$url" -H "Content-Type: application/json" -H "Authorization: Bearer $token" --data "$body"
  else
    curl -fsS -X "$method" "$url" -H "Authorization: Bearer $token"
  fi
}

json_get() {
  key_path="$1"
  python3 -c "import json,sys; data=json.load(sys.stdin); cur=data; [cur := cur[p] for p in '$key_path'.split('.')]; print(cur)"
}

echo "Checking backend health at $BACKEND_BASE_URL/actuator/health"
curl -fsS "$BACKEND_BASE_URL/actuator/health" | grep -q '"status":"UP"'

echo "Checking frontend HTML at $FRONTEND_BASE_URL"
curl -fsSL "$FRONTEND_BASE_URL/login" | grep -qi '<html'

echo "Registering smoke user"
request_json POST "$API_BASE_URL/auth/register" \
  "{\"fullName\":\"Smoke Test\",\"email\":\"$EMAIL\",\"password\":\"$PASSWORD\"}" >/dev/null

echo "Logging in smoke user"
LOGIN_RESPONSE="$(request_json POST "$API_BASE_URL/auth/login" \
  "{\"email\":\"$EMAIL\",\"password\":\"$PASSWORD\"}")"
ACCESS_TOKEN="$(printf '%s' "$LOGIN_RESPONSE" | json_get data.accessToken)"

echo "Creating source and target accounts"
SOURCE_RESPONSE="$(request_auth_json POST "$API_BASE_URL/accounts" '{"accountType":"CHECKING","currency":"VND"}' "$ACCESS_TOKEN")"
TARGET_RESPONSE="$(request_auth_json POST "$API_BASE_URL/accounts" '{"accountType":"SAVINGS","currency":"VND"}' "$ACCESS_TOKEN")"
SOURCE_ID="$(printf '%s' "$SOURCE_RESPONSE" | json_get data.accountId)"
TARGET_ID="$(printf '%s' "$TARGET_RESPONSE" | json_get data.accountId)"

echo "Depositing and transferring funds"
request_auth_json POST "$API_BASE_URL/accounts/$SOURCE_ID/deposit" '{"amount":100000}' "$ACCESS_TOKEN" >/dev/null
request_auth_json POST "$API_BASE_URL/accounts/$SOURCE_ID/withdraw" '{"amount":10000}' "$ACCESS_TOKEN" >/dev/null
curl -fsS -X POST "$API_BASE_URL/transactions/transfer" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ACCESS_TOKEN" \
  -H "X-Idempotency-Key: smoke-$(date +%s)" \
  --data "{\"fromAccountId\":\"$SOURCE_ID\",\"toAccountId\":\"$TARGET_ID\",\"amount\":5000}" >/dev/null

echo "Checking transaction history"
HISTORY_RESPONSE="$(request_auth_json GET "$API_BASE_URL/accounts/$SOURCE_ID/transactions" "" "$ACCESS_TOKEN")"
printf '%s' "$HISTORY_RESPONSE" | grep -q 'TRANSFER_DEBIT'
printf '%s' "$HISTORY_RESPONSE" | grep -q 'WITHDRAW'
printf '%s' "$HISTORY_RESPONSE" | grep -q 'DEPOSIT'

echo "Smoke test passed"
