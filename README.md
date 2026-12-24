# University Management System (UMS)

A complete, industry-standard **Java 21 + Spring Boot 3.4 + Spring Security + JWT + JPA/Hibernate + MySQL 8** backend built with clean layered architecture, Flyway migrations, MapStruct DTO mapping, Swagger/OpenAPI, PDF report card generation, audit logs, and automated tests.

## Project Location
`university-management-system/`

## Tech Stack
- **Java 21**, **Spring Boot 3.4.5**, **Maven**
- **Spring Security 6** + **JWT (JJWT 0.12.6)** (Access + Refresh Token rotation)
- **Spring Data JPA / Hibernate 6.6** (`open-in-view=false`, `@EntityGraph` to avoid N+1)
- **MySQL 8** + **Flyway** (`V1__initial_schema.sql`, `V2__seed_initial_data.sql`)
- **MapStruct 1.6.3** + **Lombok**
- **Bean Validation**, **Global `@RestControllerAdvice`**
- **OpenPDF 2.0.3** (PDF report card generation)
- **SpringDoc OpenAPI / Swagger UI 2.8.6**
- **JUnit 5 + MockMvc + H2** tests

## Roles & Access Control
| Role | Access |
| :--- | :--- |
| `SUPER_ADMIN` | Full access, create/list admins (`/api/super-admin/**`), university settings, audit logs |
| `ADMIN` | Students, faculty, departments, courses, sessions, semesters, enrollments, faculty assignments, timetable, announcements, analytics (`/api/admin/**`) |
| `FACULTY` | Assigned courses, enrolled students, attendance, marks + history, assignments & evaluations, timetable, announcements (`/api/faculty/**`) |
| `STUDENT` | Self-registration, profile, available catalog, enrollment, own attendance & percentage, marks, semester results, PDF report card, timetable, assignments & submissions, announcements (`/api/student/**`) |

## Quick Start

### 1. Initialize MySQL Database
```bash
mysql -u root -p < scripts/init_database.sql
```
Default dev DB credentials (update in `src/main/resources/application.properties`):
- DB: `ums_db`
- User: `root`
- Password: `your_mysql_password`

### 2. Run the Backend
```bash
mvn spring-boot:run
```
Flyway automatically creates all 21 normalized tables and seeds the 4 roles, 5 departments, academic session `2026-2027`, semesters 1 & 2, and default university settings.

On first startup, `DataBootstrapConfig` creates the default **SUPER_ADMIN**:
- **Email:** `superadmin@university.edu`
- **Password:** `SuperAdmin@123` *(change via `SUPER_ADMIN_PASSWORD` env var in production)*

### 3. Explore APIs & HTML Dashboard
- **HTML Controller Dashboard (All APIs):** `http://localhost:8007/`
- **Swagger UI:** `http://localhost:8007/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8007/v3/api-docs`
- **Actuator Health:** `http://localhost:8007/actuator/health`
- **Postman Collection:** `postman/UMS_API.postman_collection.json`

### 4. Run Tests
```bash
mvn test
```

## Key Features Implemented
- Normalized MySQL schema with explicit join entities (`Enrollment`, `FacultyCourse`)
- Soft delete + JPA auditing (`createdAt`, `updatedAt`, `createdBy`, `updatedBy`)
- Course capacity enforcement & duplicate enrollment prevention
- Duplicate attendance prevention + automatic attendance percentage calculation
- Marks calculation (internal + assignment + mid-sem + final -> total, percentage, grade, PASS/FAIL) with `marks_history` audit trail
- Assignment & submission file uploads with extension validation
- Timetable conflict detection for both **faculty** and **classroom**
- Refresh token rotation, logout revocation, change password, forgot/reset password workflow
- PDF semester report card generation (`/api/student/results/pdf`)
