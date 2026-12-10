# INFO5100 Lab 10 - Course Certification Platform

A Java Swing desktop application backed by MySQL (running in Docker) and accessed through JDBC.
It models two cooperating enterprises that need each other to certify students:

| Enterprise | What it contributes |
|---|---|
| **Northeastern University** (School) | Owns the students, reviews applications, issues the official certificates |
| **TechSkills Institute** (Institute) | Owns the courses and the instructors who teach and assess them |

The university has students but no certification capability; the institute has the training capability but no students.
Neither enterprise can deliver a certificate alone, so every certificate depends on work passing between them.

## Roles

Four roles, two ordinary users and two administrators. Each role gets its own window with its own tabs.

| Role | Enterprise | Type | Username / Password |
|---|---|---|---|
| Student (Alice Student) | University | Ordinary | `student1` / `123` |
| School Admin (Bob SchoolAdmin) | University | Admin | `schooladmin` / `123` |
| Instructor (Carol Instructor) | Institute | Ordinary | `instructor1` / `123` |
| Institute Admin (Dave InstituteAdmin) | Institute | Admin | `instadmin` / `123` |

## Work request flow

Four work requests move through the system. Two of them cross the enterprise boundary.

| # | Request type | From | To | Cross-enterprise |
|---|---|---|---|---|
| 1 | `CERTIFICATION_APPLICATION` | Student | School Admin | No |
| 2 | `SEAT_REQUEST` | School Admin | Institute Admin | **Yes** |
| 3 | `CLASS_ASSIGNMENT` | Institute Admin | Instructor | No |
| 4 | `RESULT_SUBMISSION` | Instructor | School Admin | **Yes** |

After request 4 the School Admin issues a certificate (or declines the result) and the student sees it under *My Certificates*.
Each request carries a status (`PENDING`, `APPROVED`, `REJECTED`, `COMPLETED`) and a `student_id`, so one student can be traced across all four requests.

```
Student --(1)--> School Admin --(2)--> Institute Admin --(3)--> Instructor
                      ^                                              |
                      +----------------------(4)---------------------+
School Admin issues certificate --> Student
```

## Features by role

- **Student**: browse courses, apply for certification (duplicate applications are blocked), track request status, view certificates.
- **School Admin**: approve or reject student applications (approving sends the seat request to the institute), review instructor results, issue certificates or decline.
- **Institute Admin**: full CRUD on courses (create / update / delete with input validation), approve seat requests and assign an instructor.
- **Instructor**: see assigned classes and submit a PASS / FAIL result to the student's school.

## Tech stack

- Java 17+ (developed on Java 21), Swing
- MySQL 8.0 in Docker
- JDBC with `mysql-connector-j` 8.4.0 (the jar is committed under `lib/`, no Maven needed)
- Git with feature branches

## OOP design

- `User` is an abstract class with four subclasses: `Student`, `SchoolAdmin`, `Instructor`, `InstituteAdmin`.
- `Administrator` is an interface implemented by both admin classes.
- `UserFactory` and `DashboardFactory` create the right user object and the right window for each role.
- `BaseDashboardFrame` is an abstract template; each role overrides `createContentPanel()`.
- DAO classes (`UserDAO`, `CourseDAO`, `WorkRequestDAO`, `CertificateDAO`) isolate all SQL; every query uses `PreparedStatement`.

Diagrams are in [`docs/`](docs): class diagrams (`class_diagram_model.png`, `class_diagram_architecture.png`) and the use case diagram (`use_case_diagram.png`).

## Prerequisites

- Docker Desktop (running)
- JDK 17 or newer (`java -version`)
- Git

## Setup and run

All commands are run from the project root. Windows PowerShell shown first, macOS/Linux alternatives below.

**1. Start MySQL**
```
docker compose up -d
```
Wait about 20 seconds for MySQL to finish starting.

**2. Create the schema, load demo data, apply the migration** (run each once, in this order)
```
Get-Content db\schema.sql | docker exec -i lab10-mysql mysql -uroot -proot123
Get-Content db\seed.sql | docker exec -i lab10-mysql mysql -uroot -proot123
Get-Content db\migration_01_student_id.sql | docker exec -i lab10-mysql mysql -uroot -proot123
```

**3. Compile**
```
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
```

**4. Run**
```
java -cp "out;lib\*" edu.neu.info5100.Main
```

Log in with any account from the table above.

**macOS / Linux**
```
cat db/schema.sql | docker exec -i lab10-mysql mysql -uroot -proot123
cat db/seed.sql | docker exec -i lab10-mysql mysql -uroot -proot123
cat db/migration_01_student_id.sql | docker exec -i lab10-mysql mysql -uroot -proot123
javac -d out $(find src -name "*.java")
java -cp "out:lib/*" edu.neu.info5100.Main
```

**Reset the demo data** (clears requests and certificates, restores the two seed courses)
```
Get-Content db\reset.sql | docker exec -i lab10-mysql mysql -uroot -proot123
```

Database connection: `localhost:3306`, database `certification_db`, user `root`, password `root123`.
The same connection works in MySQL Workbench (host `127.0.0.1`).

## Suggested walkthrough

1. `student1` -> *My Requests* -> choose a course -> **Apply for Certification**
2. `schooladmin` -> *Student Requests* -> **Approve & Request Seat**
3. `instadmin` -> *Seat Requests* -> choose Carol -> **Approve & Assign Instructor**
4. `instructor1` -> *Assigned Classes* -> result PASS -> **Submit Result to School**
5. `schooladmin` -> *Results & Certificates* -> **Issue Certificate**
6. `student1` -> *My Certificates*

## Project structure

```
.
|-- docker-compose.yml          MySQL container definition
|-- db/                         schema, seed data, migration, reset script
|-- lib/                        MySQL JDBC driver
|-- docs/                       class diagrams and use case diagram
|-- screenshots/                application and MySQL Workbench screenshots
`-- src/main/java/edu/neu/info5100/
    |-- Main.java
    |-- db/                     DBConnection
    |-- model/                  User hierarchy, Course, WorkRequest, Certificate, enums, factories
    |-- dao/                    UserDAO, CourseDAO, WorkRequestDAO, CertificateDAO
    `-- ui/                     LoginFrame, role dashboards and panels
```

## Screenshots

Application screens and MySQL Workbench CRUD evidence are stored in [`screenshots/`](screenshots).

## Git workflow

Work was done on feature branches and merged into `main`:
`feature/database`, `feature/model`, `feature/login-roles`, `feature/crud`, `feature/work-request`, `fix/validation`, `docs/*`.

## Known limitations

- Passwords are stored in plain text to keep the lab simple; a real system would hash them.
- User account management (create / edit / delete users) is not part of the UI; users come from the seed data.

## Screenshots

All screenshots are stored in the [`screenshots/`](screenshots) folder.

### Application screens (full certification workflow)

| # | Screen | File |
|---|--------|------|
| 1 | Login | [01-login.png](screenshots/01-login.png) |
| 2 | Student: browse courses | [02-student-browse-courses.png](screenshots/02-student-browse-courses.png) |
| 3 | Student: application submitted (PENDING) | [03-student-applied.png](screenshots/03-student-applied.png) |
| 4 | School admin: student requests | [04-school-admin-requests.png](screenshots/04-school-admin-requests.png) |
| 5 | School admin: approve, seat request sent | [05-school-admin-approved.png](screenshots/05-school-admin-approved.png) |
| 6 | Institute admin: seat requests | [06-institute-seat-requests.png](screenshots/06-institute-seat-requests.png) |
| 7 | Institute admin: class assigned | [07-institute-class-assigned.png](screenshots/07-institute-class-assigned.png) |
| 8 | Instructor: assigned classes | [08-instructor-assigned-classes.png](screenshots/08-instructor-assigned-classes.png) |
| 9 | Instructor: result submitted | [09-instructor-result-submitted.png](screenshots/09-instructor-result-submitted.png) |
| 10 | School admin: results and certificates | [10-school-admin-results.png](screenshots/10-school-admin-results.png) |
| 11 | School admin: certificate issued | [11-school-admin-certificate-issued.png](screenshots/11-school-admin-certificate-issued.png) |
| 12 | Student: certificate received | [12-student-certificate.png](screenshots/12-student-certificate.png) |
| 13 | Institute admin: manage courses | [13-institute-manage-courses.png](screenshots/13-institute-manage-courses.png) |
| 14 | Error handling: duplicate application | [14-error-duplicate-application.png](screenshots/14-error-duplicate-application.png) |

### Database CRUD in MySQL Workbench

| Operation | File |
|-----------|------|
| Schema (5 tables) | [wb-01-show-tables.png](screenshots/wb-01-show-tables.png) |
| Read: users | [wb-02-users.png](screenshots/wb-02-users.png) |
| Read: courses (before) | [wb-03-courses-before.png](screenshots/wb-03-courses-before.png) |
| Create: new course | [wb-04-courses-create.png](screenshots/wb-04-courses-create.png) |
| Update: course credits | [wb-05-courses-update.png](screenshots/wb-05-courses-update.png) |
| Delete: course | [wb-06-courses-delete.png](screenshots/wb-06-courses-delete.png) |
| Read: work requests (with `student_id`) | [wb-07-work-requests.png](screenshots/wb-07-work-requests.png) |
| Read: issued certificate | [wb-08-certificates.png](screenshots/wb-08-certificates.png) |
