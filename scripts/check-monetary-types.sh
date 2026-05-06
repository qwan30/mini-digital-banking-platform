#!/usr/bin/env bash
# T1.9.2 — Scan production code for float/double usage in monetary contexts.
# This script fails CI if any production .java file uses float or double for amounts.
# Run: bash scripts/check-monetary-types.sh

set -e

echo "=== T1.9.2: Checking for float/double in production code ==="

VIOLATIONS=0

# Search for float/double declarations in production Java sources (exclude tests and scripts)
while IFS= read -r file; do
    # Skip test files
    if [[ "$file" == *"/test/"* ]]; then
        continue
    fi

    matches=$(grep -nE '\b(float|double)\b' "$file" 2>/dev/null || true)
    if [ -n "$matches" ]; then
        # Exclude known safe patterns: method signature 'doubleValue()' etc.
        filtered=$(echo "$matches" | grep -vE '(doubleValue|floatValue|Double\.parseDouble|Float\.parseFloat|//.*float|//.*double)' || true)
        if [ -n "$filtered" ]; then
            echo "VIOLATION in $file:"
            echo "$filtered"
            VIOLATIONS=$((VIOLATIONS + 1))
        fi
    fi
done < <(find app/backend -name '*.java' -path '*/main/*')

if [ "$VIOLATIONS" -gt 0 ]; then
    echo ""
    echo "FAIL: $VIOLATIONS file(s) contain float/double usage."
    echo "Use BigDecimal for all monetary values."
    exit 1
else
    echo "PASS: No float/double usage found in production code."
    exit 0
fi
