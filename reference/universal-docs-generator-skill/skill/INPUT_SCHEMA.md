# Input Schema for Gen Documentation Skill

The user can provide input in free text, but this schema helps produce better docs.

```yaml
project:
  name: ""
  summary: ""
  product_type: "web | mobile | api | platform | internal_tool | other"
  goals:
    - ""

business:
  problem: ""
  objectives:
    - id: BO-001
      description: ""
      metric: ""
  rules:
    - id: BR-001
      rule: ""

actors:
  - name: ""
    description: ""
    goals:
      - ""

features:
  - id: F-001
    name: ""
    description: ""
    priority: "Must Have | Should Have | Could Have | Won't Have"

entities:
  - name: ""
    description: ""
    fields:
      - name: id
        type: string
        required: true

flows:
  - id: BF-001
    name: ""
    actors: []
    steps: []

ui:
  screens:
    - id: SCR-001
      name: ""
      actor: ""
      purpose: ""

api:
  style: "REST | GraphQL | gRPC | WebSocket | Hybrid"
  integrations: []

database:
  type: "PostgreSQL | MySQL | MongoDB | SQLite | Other"
  notes: ""

non_functional:
  performance: ""
  security: ""
  availability: ""
  scalability: ""

deployment:
  environments:
    - local
    - staging
    - production
  target: ""

constraints:
  timeline: ""
  budget: ""
  tech_stack: []

out_of_scope:
  - ""
```
