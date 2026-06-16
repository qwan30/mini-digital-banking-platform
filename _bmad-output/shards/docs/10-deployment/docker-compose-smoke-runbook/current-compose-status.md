# Current Compose Status

`docker compose config --quiet` passes from the repository root. Docker reports that the top-level `version` key is obsolete and ignored. Full `docker compose up --build` smoke is not accepted as completed until the frontend production build and backend full test gate are green.
