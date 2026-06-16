# UI Contract Rules

- Forms should validate with Zod schemas before API submission.
- Protected routes require auth state.
- Money fields must preserve decimal precision and avoid unsafe numeric formatting.
- Error states must expose server error messages in user-safe language.
- Screen behavior must align with [../05-api/api-ui-contract-matrix.md](../05-api/api-ui-contract-matrix.md).
- Wireframes and component behavior are specified in [wireframe-spec.md](wireframe-spec.md).
- Mocked UI examples must be labeled separately from real API behavior.
