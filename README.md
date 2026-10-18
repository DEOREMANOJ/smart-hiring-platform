# Smart Hiring Platform: Backend

A REST API for a job portal and applicant tracking system. Recruiters post jobs and manage applicants through a hiring workflow. Candidates search jobs, apply, and see how well their skills match each job.

Frontend repo: https://github.com/DEOREMANOJ/hiring-frontend

## Features

**Authentication and security**
- Register and login with JWT (stateless, 24-hour tokens)
- Passwords hashed with BCrypt
- Role-based access control: `CANDIDATE`, `RECRUITER`
- Self-registration as ADMIN is blocked
- CORS limited to the frontend origin

**Candidates**
- Search jobs by keyword, location, and minimum salary, with pagination
- Apply to jobs (duplicate applications blocked by service check and a database unique constraint)
- Track application status
- Save skills and get a **match score** for any job (matched and missing skills)

**Recruiters**
- Post jobs and list their own jobs
- View applicants, only for jobs they own
- Move applicants through a validated workflow:
  `APPLIED -> SHORTLISTED -> INTERVIEW -> OFFERED` (or `REJECTED` at any stage). `OFFERED` and `REJECTED` are final.

## Tech stack

Java 17, Spring Boot, Spring Security, Spring Data JPA (Hibernate), MySQL 8, JWT (jjwt), Bean Validation, Lombok, Maven

## Architecture

```
React  ->  Controller  ->  Service  ->  Repository  ->  MySQL
            (HTTP)       (business     (Spring Data
                          rules)        JPA)
```

- `controller`: HTTP endpoints only
- `service`: business rules (ownership checks, status transitions, match scoring)
- `repository`: database access
- `entity`: JPA tables (`User`, `Job`, `Application`)
- `dto`: request and response objects, so entities and passwords never leak
- `exception`: custom exceptions plus one global `@RestControllerAdvice` handler
- `config`: security configuration and the JWT filter

## Database

```
users (id, name, email, password, role, skills)
jobs (id, title, description, location, salary, skills, recruiter_id -> users, created_at)
applications (id, candidate_id -> users, job_id -> jobs, status, applied_at)
             UNIQUE (candidate_id, job_id)
```

## API endpoints

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a candidate or recruiter |
| POST | `/api/auth/login` | Public | Login, returns a JWT |
| GET | `/api/jobs` | Public | Search jobs (`keyword`, `location`, `minSalary`, `page`, `size`) |
| POST | `/api/jobs` | Recruiter | Post a job |
| GET | `/api/jobs/mine` | Recruiter | List my jobs |
| GET | `/api/jobs/{id}/applicants` | Recruiter (owner) | List applicants of my job |
| GET | `/api/jobs/{id}/match` | Candidate | Skill match score for a job |
| POST | `/api/jobs/{id}/apply` | Candidate | Apply to a job |
| GET | `/api/applications/my` | Candidate | My applications |
| PATCH | `/api/applications/{id}/status` | Recruiter (owner) | Change application status |
| GET | `/api/profile` | Candidate | View my profile |
| PUT | `/api/profile/skills` | Candidate | Save my skills |

Errors use consistent JSON, for example:

```json
{ "status": 400, "message": "Validation failed", "errors": { "email": "Enter a valid email" } }
```

Status codes: 201 created, 400 bad input, 401 not logged in, 403 not allowed, 404 not found, 409 duplicate.

## How the match score works

Skills from the job and the candidate are split by comma, trimmed, and compared case-insensitively. Score = matched job skills / total job skills x 100.
Example: job needs `Java, Spring Boot, Docker`, candidate has `java, spring boot, html`, so the score is 67%, missing `Docker`.

Limitation: matching is exact keyword only. A future upgrade could parse resumes or use an AI API.

## Run locally

Requirements: JDK 17, MySQL 8, Maven (or the included `mvnw`).

1. Create the database:
```sql
   CREATE DATABASE hiring_platform;
```
2. Edit `src/main/resources/application.properties`:
```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/hiring_platform
   spring.datasource.username=root
   spring.datasource.password=YOUR_PASSWORD
   spring.jpa.hibernate.ddl-auto=update
   jwt.secret=put-a-random-secret-of-at-least-32-characters-here
   jwt.expiration-ms=86400000
```
3. Start the app:
```
   mvnw spring-boot:run
```
   The API runs at `http://localhost:8080`.

## What I learned

JWT authentication with a custom filter, ordering of security rules (first match wins), ownership checks, JPA relationships, JPQL queries with optional filters, pagination, and global exception handling.

## Future improvements

Resume PDF upload, email notifications, Redis caching, Docker, admin dashboard, unit and integration tests.