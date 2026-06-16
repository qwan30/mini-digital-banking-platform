# Rules

1. Create a new `V<N>__description.sql` file for every schema change.
2. Never edit an applied migration in shared environments.
3. Keep schema names aligned with domain and API docs.
4. Add constraints for business-critical invariants where possible.
5. Update [db-schema.md](db-schema.md), [data-dictionary.md](data-dictionary.md), and tests with every schema change.
