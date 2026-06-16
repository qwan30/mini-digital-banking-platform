# Review Notes

- Backend CI sets up PostgreSQL service.
- The integration test step currently contains `|| true`; review whether this should fail the workflow before release.
- Frontend CI runs `npm ci`, lint, type check, build, and Vitest. Current local evidence shows lint and production build are failing.
- Backend local evidence shows `mvn test -B -pl domain,application,controller` passes, while full `mvn test -B` fails in the `start` module.
- Docker workflow pushes to `ghcr.io/${{ github.repository }}`.
