# Smart Clinic Management System – project reference

Status: built end to end (planning → database → backend → frontend → Docker → CI). The app runs locally and all 4 CI workflows pass.

## Contents
1. Project context
2. Repository and code layout
3. Planning documents
4. Data model
5. Database scripts and sample data
6. Backend (repositories, services, controllers)
7. Frontend
8. API contracts (frontend ↔ backend)
9. Docker
10. GitHub Actions CI
11. Running the app (user's Mac)
12. Links

## 1. Project context
- SmartCare Solutions clinic portal: appointments, patient records, prescriptions.
- Roles: Admin (manage doctors), Doctor (appointments, prescriptions), Patient (browse doctors, book/manage appointments).
- Stack: Spring Boot 3.4.4, Java 17, Thymeleaf (admin/doctor dashboards), REST + JSON (everything else), MySQL (`cms`), MongoDB (`prescriptions`), JWT (jjwt 0.12.6), HTML/CSS/vanilla JS modules, Docker, GitHub Actions.
- Built from the IBM template `ibm-developer-skills-network/okssu-java-database-capstone-template`; the repo must be named `java-database-capstone` and be public.

## 2. Repository and code layout
- GitHub: `parmeet308/java-database-capstone`. Local (Mac): `~/Java learnings/java-database-capstone` (quote the path: it has a space).
- Root: `schema-architecture.md`, `user_stories.md`, `schema-design.md`, `database/`, `app/`, `.github/workflows/`, `.gitignore`.
- Backend: `app/src/main/java/com/project/back_end/` → `models`, `DTO`, `repo`, `services`, `controllers`, `mvc`, `config`.
- Frontend: `app/src/main/resources/static/` (`index.html`, `pages/`, `js/`, `js/components/`, `js/services/`, `js/config/config.js`, `assets/css/`, `assets/images/`) and `templates/admin/adminDashboard.html`, `templates/doctor/doctorDashboard.html`.
- Template stubs are files full of guidance comments. Already complete in the template: `style.css`, `modals.js`, `render.js`, `util.js`, `config.js` (`API_BASE_URL = http://localhost:8080`), `patientRows.js`, `patientServices.js`, `appointmentRecordService.js`, `patientDashboard.*`, `loggedPatient.js`, `ValidationFailed.java`.
- `application.properties`: `api.path=/`, `spring.jpa.hibernate.ddl-auto=update`, `spring.jpa.open-in-view=false`, `jwt.secret=...`, Thymeleaf prefix/suffix/cache=false. The template's MongoDB URI had a stray trailing `"` (removed). The template's `./mvnw` is broken (`.mvn/wrapper` missing), so use `mvn`.

## 3. Planning documents
- `schema-architecture.md`: "Section 1: Architecture summary" (1–2 paragraphs) + "Section 2: Numbered flow of data and control" (exactly 7 steps).
- `user_stories.md` + 17 GitHub Issues (labels `admin` 5, `patient` 6, `doctor` 6). Format: Title (As a…, I want…, so that…), Acceptance Criteria (3), Priority, Story Points, Notes. Headings `## <Role> Story <N>: <Name>` so `scripts/create_issues.py` can read them.
  - Admin: log in, log out, add doctor, delete doctor, stored procedure for appointments per month.
  - Patient: browse doctors without login, sign up, log in, log out, book a 1-hour appointment, view upcoming appointments.
  - Doctor: log in, log out, view calendar, mark unavailability, update profile, view patient details.
- `schema-design.md`: `## MySQL Database Design` (tables admin, doctors, doctor_available_times, patients, appointments with PK/FK/constraints and design decisions) and `## MongoDB Collection Design` (prescriptions example JSON; store IDs, not full objects).

## 4. Data model
| Class | Store | Fields and validations |
|---|---|---|
| `Admin` | MySQL | `Long id` IDENTITY; `username` @NotNull; `password` @NotNull, WRITE_ONLY |
| `Doctor` | MySQL | `name` @Size(3,100); `specialty` @Size(3,50); `email` @Email; `password` @Size(min=6) WRITE_ONLY; `phone` @Pattern(`\d{10}`); `List<String> availableTimes` `@ElementCollection(fetch = EAGER)` ("09:00-10:00") |
| `Patient` | MySQL | `name` @Size(3,100); `email` @Email; `password` @Size(min=6) WRITE_ONLY; `phone` `\d{10}`; `address` @Size(max=255); all @NotNull |
| `Appointment` | MySQL | `@ManyToOne @NotNull Doctor`, `@ManyToOne @NotNull Patient`, `LocalDateTime appointmentTime` @Future, `int status` (0 scheduled, 1 completed); `@Transient` getEndTime (+1h), getAppointmentDate, getAppointmentTimeOnly |
| `Prescription` | MongoDB `@Document("prescriptions")` | `String id`; `patientName` @Size(3,100); `Long appointmentId`; `medication` @Size(3,100); `dosage` @Size(3,20); `doctorNotes` @Size(max=200) |
- Every entity: no-arg constructor, getters/setters. Tables created by Hibernate: `admin`, `appointment`, `doctor`, `doctor_available_times`, `patient`.
- EAGER on `availableTimes` is required because `open-in-view=false` (LazyInitializationException otherwise).

## 5. Database scripts and sample data (`database/`)
- `sample_data.sql`: 25 doctors, 100 time slots, 25 patients, 130 appointments (April–May 2025), 1 admin. Load once: `mysql -u root -p cms < database/sample_data.sql` (after the app has created the tables).
- `prescriptions.js`: 24 prescriptions. Load: `mongosh --file database/prescriptions.js`.
- `stored_procedures.sql` (DELIMITER $$, each dropped first): `GetDailyAppointmentReportByDoctor(report_date)`, `GetDoctorWithMostPatientsByMonth(month, year)`, `GetDoctorWithMostPatientsByYear(year)`. With this data: 2025-04-15 → 3 rows; April 2025 → doctor 2 (31); 2025 → doctor 1 (34).
- Logins: admin `admin`/`admin@1234`; doctor `dr.adams@example.com`/`pass12345`; patient `jane.doe@example.com`/`passJane1`. Passwords are plain text in this project (BCrypt would be the real-world improvement).
- The seed doctor phones (`555-101-2020`) don't match `\d{10}`; that's fine because validation only runs when the app saves data.

## 6. Backend
- **DTOs**: `AppointmentDTO` (flattened doctor/patient fields; computes appointmentDate, appointmentTimeOnly, endTime), `Login` (`identifier` + `password`, `@JsonAlias({"email","username"})`).
- **Repositories**: Admin `findByUsername`; Doctor `findByEmail`, `findByNameLike` (LOWER, case-insensitive), `findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase` (@Query with LOWER), `findBySpecialtyIgnoreCase`; Patient `findByEmail`, `findByEmailOrPhone`; Appointment time-range queries with LEFT JOIN FETCH (+ patient-name variant), `deleteAllByDoctorId` (@Modifying @Transactional), `findByPatientId`, `findByPatient_IdAndStatusOrderByAppointmentTimeAsc`, `filterByDoctorNameAndPatientId[AndStatus]`, `updateStatus`; Prescription (MongoRepository) `findByAppointmentId`.
- **Services**:
  - `TokenService` (@Component): `generateToken` (subject = username for admin, email otherwise; 7 days), `extractIdentifier` (+ `extractEmail` alias), `validateToken(token, role)` checks that the user exists, `getSigningKey` from `jwt.secret`.
  - `Service` (annotated `@org.springframework.stereotype.Service` because of the name clash): `validateToken` (200 + empty map, or 401 + `{error}`), `validateAdmin`, `filterDoctor` (null/""/"null" = no filter), `validateAppointment` (1 ok, 0 slot taken/not offered, -1 no doctor), `validatePatient`, `validatePatientLogin`, `filterPatient`.
  - `DoctorService`: availability = offered slots minus booked start times; save (1 / -1 duplicate email / 0); update; delete (removes appointments first); `validateDoctor`; filter methods (lab spellings such as `filterDoctorByNameAndSpecility`). Time filter accepts `AM`/`PM` or an exact slot `09:00-10:00`.
  - `PatientService`: create; own appointments (token owner check); doctor view of a patient's appointments; past = status 1, future = status 0; filter by doctor name; details → `{patient}`; static `toDTO` helpers.
  - `AppointmentService`: book (loads doctor/patient by id); update (owner only; keeping the same slot is allowed); cancel (owner only); doctor's appointments by date + optional name; `changeStatus`.
  - `PrescriptionService`: save → 201 "Prescription saved"; get → `{prescription: [list]}`.
- **MVC**: `DashboardController` (@Controller) → `/adminDashboard/{token}`, `/doctorDashboard/{token}`: valid token for the role → view; otherwise `redirect:/`.
- **REST controllers** (see section 8 for routes). Saving a prescription also sets the appointment's status to 1.

## 7. Frontend
- Pages: `index.html` (role selection + login modal), `templates/admin/adminDashboard.html` (search, time/specialty filters, doctor cards, Add Doctor modal), `templates/doctor/doctorDashboard.html` (search, Today button, date picker, patient table), patient pages (provided).
- Components: `header.js` (role-based nav; clears the session on `/`; logout, logoutPatient), `footer.js`, `doctorCard.js` (Delete for admin, Book Now for patients).
- Services: `services/index.js` (admin/doctor login → token in localStorage → `selectRole`), `services/doctorServices.js` (getDoctors, deleteDoctor, saveDoctor, filterDoctors), `adminDashboard.js`, `doctorDashboard.js`.
- `openModal` is an ES-module export, not a global. Page modules attach button listeners; modal buttons call globals (`window.adminLoginHandler`, `doctorLoginHandler`, `adminAddDoctor`, `signupPatient`, `loginPatient`).
- Thymeleaf templates use absolute `th:src="@{/js/...}"` (the lab's `../js/services/adminDashboard.js` path was wrong).
- The shared `style.css` loads last; page CSS needs more specific selectors (`.main-content button.dashboard-btn`, `.main-content .filter-wrapper`). Background: `url("../images/defineRole/index.png")`.
- localStorage: `token`, `userRole` (`admin`, `doctor`, `patient`, `loggedPatient`).

## 8. API contracts (frontend ↔ backend)
| Method + path | Who | Body / result |
|---|---|---|
| POST `/admin` | public | {username,password} → {token} / 401 |
| GET `/doctor` | public | {doctors:[...]} |
| POST `/doctor/login` | public | {email,password} → {token} |
| POST `/doctor/{token}` | admin | Doctor → 201 / 409 / 500 {message} |
| PUT `/doctor/{token}` | admin | Doctor → {message} |
| DELETE `/doctor/{id}/{token}` | admin | {message} |
| GET `/doctor/filter/{name}/{time}/{speciality}` | public | {doctors}; "null" = no filter; time AM/PM or 09:00-10:00; case-insensitive |
| GET `/doctor/availability/{user}/{doctorId}/{date}/{token}` | any role | {availability:[...]} |
| GET `/appointments/{date}/{patientName}/{token}` | doctor | {appointments:[AppointmentDTO]} ("null" name = all) |
| POST / PUT `/appointments/{token}` | patient | {doctor:{id},patient:{id},appointmentTime,status} → {message} |
| DELETE `/appointments/{id}/{token}` | patient (owner) | {message} |
| POST `/patient` | public | signup → 201 / 409 {message} |
| POST `/patient/login` | public | {email,password} → {token} |
| GET `/patient/{token}` | patient | {patient} |
| GET `/patient/{id}/{user}/{token}` | patient (own) or doctor | {appointments} (the lab text said /{id}/{token}; the frontend uses /{id}/{user}/{token}) |
| GET `/patient/filter/{condition}/{name}/{token}` | patient | {appointments}; condition past/future/"null" |
| POST `/prescription/{token}` | doctor | Prescription → 201 {message}; sets appointment status 1 |
| GET `/prescription/{appointmentId}/{token}` | doctor | {prescription:[...]} |
| GET `/adminDashboard/{token}`, `/doctorDashboard/{token}` | admin / doctor | Thymeleaf view or redirect:/ |

## 9. Docker (`app/`)
- `Dockerfile`: stage 1 `maven:3.9.9-eclipse-temurin-17 AS builder` (pom.xml → `dependency:go-offline` → src → `mvn -B -q clean package -DskipTests`); stage 2 `eclipse-temurin:17.0.15_6-jre`, non-root user `spring`, copy `back-end-0.0.1-SNAPSHOT.jar` as `app.jar`, `EXPOSE 8080`, `HEALTHCHECK` via bash `</dev/tcp/127.0.0.1/8080` (the image has no curl), exec-form ENTRYPOINT.
- `.dockerignore`: target/, .mvn/, mvnw*, .git/, IDE files.
- `docker-compose.yml` (optional): app + mysql:8.0 (db `cms`, host port 3307) + mongo:6.0 (host port 27018), with healthchecks. Ports avoid clashing with Homebrew's 3306/27017. The Compose databases start empty.
- Run against the Mac's databases: `-e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/cms -e SPRING_DATASOURCE_PASSWORD=... -e SPRING_DATA_MONGODB_URI=mongodb://host.docker.internal:27017/prescriptions`. `docker ps` shows `(healthy)`.
- Docker Hub image: `parmeetkou20/smart-clinic-backend:latest` (username is `parmeetkou20`).

## 10. GitHub Actions CI (`.github/workflows/`, all on push + pull_request)
- `lint-frontend.yml`: Node 20; `npm install -g htmlhint stylelint stylelint-config-standard eslint@8`; htmlhint `static/**/*.html` + `templates/**/*.html`; stylelint with a config written to /tmp; eslint 8 `--no-eslintrc --env browser,es2021 --parser-options=ecmaVersion:2021,sourceType:module` on `static/js/**/*.js`; each `|| true`.
- `lint-backend.yml`: Java 17; Checkstyle 10.21.4 jar from GitHub releases; `-c /google_checks.xml app/src/main/java/com/project/back_end || true`.
- `compile-backend.yml`: Java 17 with `cache: maven`; `working-directory: app`; `mvn -B clean compile` (fails on errors).
- `lint-docker.yml`: `hadolint/hadolint-action@v3.1.0`, `dockerfile: app/Dockerfile`, `failure-threshold: warning`.
- The lab's hint paths (`static/assets/pages`, `static/assets/js`) match 0 files; the real ones are `static/pages`, `static/js`, `templates/`.

## 11. Running the app (user's Mac + VS Code)
1. `brew services list` → `mysql` and `mongodb-community` show "started" (otherwise `brew services start <name>`).
2. Local `application.properties`: `jdbc:mysql://localhost:3306/cms`, the local MySQL password, `mongodb://localhost:27017/prescriptions`. This file is on skip-worktree, so it is never committed.
3. `cd app` → `mvn clean install -DskipTests` → `mvn spring-boot:run` → http://localhost:8080.
4. Doctor dashboard: pick a date in April–May 2025 (e.g. 2025-05-01) to see sample appointments.
5. Quick API checks: `curl http://localhost:8080/doctor`; `curl http://localhost:8080/doctor/filter/null/09:00-10:00/Cardiologist`; patient login → token → `curl -i http://localhost:8080/patient/1/patient/<TOKEN>`.
- Claude can write files in the repo folder through the desktop bridge and read `git status`, but cannot push (no GitHub login there) or reach the user's MySQL/MongoDB.

## 12. Links
- Repo: https://github.com/parmeet308/java-database-capstone
- Issues (user stories): https://github.com/parmeet308/java-database-capstone/issues
- Actions: https://github.com/parmeet308/java-database-capstone/actions
- Docker Hub: https://hub.docker.com/r/parmeetkou20/smart-clinic-backend
