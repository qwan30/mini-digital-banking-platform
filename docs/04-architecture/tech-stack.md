# Technology Stack

| Layer | Technology | Version / Notes |
|---|---|---|
| Backend language | Java | Maven compiler release 17 |
| Backend framework | Spring Boot | 3.3.5 |
| Security | Spring Security, JJWT | JWT bearer authentication |
| Database | PostgreSQL | 15 alpine in Docker |
| Migration | Flyway | Classpath migrations |
| ORM | Spring Data JPA / Hibernate | `ddl-auto: validate` |
| Tests | JUnit, Mockito, Testcontainers, Maven Surefire/Failsafe | Unit and integration coverage |
| Frontend framework | Next.js | 16.2.4 |
| Frontend runtime | React | 19.2.4 |
| Frontend state/data | TanStack Query, Zustand, React Hook Form, Zod | API data, auth state, form validation |
| Frontend UI | Tailwind CSS, shadcn/base UI, lucide-react | Component and icon system |
| E2E | Playwright | `npm run test:e2e` |
| CI/CD | GitHub Actions | Backend, frontend, Docker workflows |
| Containerization | Docker, Docker Compose | Local full-stack runtime |

