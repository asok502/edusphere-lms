# EduSphere

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen?logo=spring)
![Angular](https://img.shields.io/badge/Angular-21-red?logo=angular)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?logo=postgresql)
![License](https://img.shields.io/badge/license-MIT-lightgrey)
![CI](https://img.shields.io/badge/CI-GitHub%20Actions-blue?logo=githubactions)

A full-stack online learning management system. Instructors publish courses made up of lessons and quizzes, students browse the catalog, enroll, track progress, take quizzes, and leave reviews. Built as a portfolio project to demonstrate a realistic, production-shaped Spring Data JPA backend paired with a standalone-component Angular frontend (built against Angular 21, the latest CLI available at the time — all standalone APIs, functional guards/interceptors, etc. work identically back to Angular 18).

**Live Demo:** https://edusphere-frontend-osod.onrender.com (API: https://edusphere-backend-pe80.onrender.com/swagger-ui.html)

> Hosted on Render's free tier — the backend spins down after 15 minutes idle, so the first request after a while can take ~30-50s to wake it up.

---

## Features

- JWT-based authentication with role-based access control (Student / Instructor / Admin)
- Course catalog with category filtering, free-text search, and pagination
- Lesson authoring for instructors, lesson viewer for students
- Enrollment flow with progress tracking and completion state
- Quiz engine — server-side scoring, no answer leakage to the client before submission
- Course reviews (ratings + comments), restricted to enrolled students
- Instructor dashboard with per-course stats (enrollments, average rating, revenue estimate) rendered as charts
- Consistent JSON error contract across the whole API
- Seeded demo data so the app looks populated out of the box

## Architecture

```
                          ┌───────────────────────────┐
                          │        Angular 18          │
                          │  (standalone components)   │
                          │                             │
                          │  core/   features/  shared/ │
                          └──────────────┬──────────────┘
                                         │ HTTPS (JWT bearer)
                                         │ /api/*
                          ┌──────────────▼──────────────┐
                          │       Spring Boot 3.2        │
                          │                               │
                          │  controller → service → repo │
                          │  security (JWT filter chain) │
                          │  dto / mapper (no entity leak)│
                          └──────────────┬──────────────┘
                                         │ Spring Data JPA / Hibernate
                          ┌──────────────▼──────────────┐
                          │   H2 (dev)  /  PostgreSQL     │
                          │        (prod)                │
                          └───────────────────────────────┘
```

Request flow: the Angular app attaches a JWT via an `HttpInterceptor`, hits the `/api` base path, which nginx (in the containerized/prod setup) proxies through to the backend. Controllers stay thin, delegating to services; services talk to `JpaRepository` interfaces; entities never serialize directly over the wire — every response goes through a DTO/mapper so bidirectional JPA relationships don't blow up Jackson with infinite recursion.

## Tech Stack

**Backend:** Spring Boot 3.2 (Web, Data JPA, Security, Validation), Hibernate ORM, JWT (jjwt), BCrypt, springdoc-openapi (Swagger UI), H2 (dev) / PostgreSQL (prod), JUnit 5 + Mockito + AssertJ, Maven.

**Frontend:** Angular 21 (standalone components, no NgModules), Angular Router, Reactive Forms, HttpClient with functional interceptors, Chart.js for dashboard charts, SCSS.

**Infra:** Docker (multistage builds for both services), docker-compose for one-command local stack, nginx serving the Angular build and reverse-proxying `/api`, GitHub Actions CI, Render Blueprint for deployment.

## Screenshots

> _Placeholder — screenshots of the landing page, course catalog, course detail, student dashboard, and instructor dashboard will go here once the app is deployed._

| Landing | Catalog | Course Detail | Instructor Dashboard |
|---|---|---|---|
| _coming soon_ | _coming soon_ | _coming soon_ | _coming soon_ |

## Project Structure

```
edusphere/
├── backend/            Spring Boot API (Maven)
├── frontend/           Angular 18 app
├── docker-compose.yml  backend + frontend + postgres
├── render.yaml         Render Blueprint (backend + managed Postgres)
└── .github/workflows/  CI (Maven build/test + Angular build)
```

## Local Setup

### Option A — Docker (recommended, one command)

Requires Docker Desktop.

```bash
docker compose up --build
```

- Frontend: http://localhost:4200
- Backend API: http://localhost:8082/api (mapped from the container's internal port 8080)
- Swagger UI: http://localhost:8082/swagger-ui.html
- Postgres: localhost:5432 (db `edusphere`, user `edusphere`, password `edusphere_pw`)

### Option B — Run each service manually

**Backend** (Java 17, Maven; runs on port 8082 with the `dev` profile and an in-memory H2 database):

```bash
cd backend
mvn spring-boot:run
```

Swagger UI: http://localhost:8082/swagger-ui.html · H2 console: http://localhost:8082/h2-console

**Frontend** (Node 20+; proxies `/api` to the backend on port 8082):

```bash
cd frontend
npm install
npm start -- --proxy-config proxy.conf.json
```

Visit http://localhost:4200.

## Demo Logins

Seeded automatically on first backend startup against an empty database:

| Role | Email | Password |
|---|---|---|
| Admin | `admin@edusphere.com` | `Admin@123` |
| Instructor | `instructor1@edusphere.com` | `Instructor@123` |
| Student | `student1@edusphere.com` | `Student@123` |

(Additional instructor and student accounts are seeded too — see `DataSeeder` in the backend source for the full list.)

## API Overview

Base path: `/api`. All responses are JSON; errors follow `{ timestamp, status, error, message, path }`.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/register` | Create an account |
| POST | `/auth/login` | Authenticate, returns JWT |
| GET | `/courses` | Browse published courses (category, search, pagination) |
| GET | `/courses/{id}` | Course detail (lessons, rating, enrollment count) |
| POST | `/courses` | Create a course (instructor) |
| POST | `/courses/{id}/lessons` | Add a lesson (instructor, course owner) |
| POST | `/courses/{id}/enroll` | Enroll in a course (student) |
| GET | `/students/me/enrollments` | My enrollments + progress |
| PATCH | `/enrollments/{id}/progress` | Update progress / mark complete |
| GET | `/courses/{id}/quiz` | Get quiz + questions for a course |
| POST | `/quizzes/{id}/submit` | Submit answers, get back a score |
| GET | `/courses/{id}/reviews` | List reviews for a course |
| POST | `/courses/{id}/reviews` | Leave a review (enrolled students only) |
| GET | `/instructors/me/courses` | My courses (instructor) |
| GET | `/instructors/me/dashboard` | Per-course stats for charts (instructor) |

Full interactive docs are available via Swagger UI at `/swagger-ui.html` once the backend is running.

## Notes on Production Config

`ddl-auto=update` is used for both dev and prod in this project for simplicity — fine for a portfolio/demo deployment, but a real production system would use Flyway (or `ddl-auto=validate` with a committed `schema.sql`) so schema changes are explicit, reviewed, and reversible rather than inferred by Hibernate at boot.

## Running Tests

```bash
cd backend
mvn clean test
```

Covers duplicate-enrollment rejection, quiz scoring correctness, a repository-level `@DataJpaTest`, and a controller-level `@WebMvcTest`.

Frontend unit tests are not currently wired up — the default Vitest scaffold hit an unrelated npm dependency-resolution bug in this environment and was removed rather than left broken. Re-adding Karma/Jasmine or a working Vitest setup is a reasonable follow-up (`// TODO` left in the codebase isn't needed here since it's a project-level gap, noted here instead).

## License

MIT
