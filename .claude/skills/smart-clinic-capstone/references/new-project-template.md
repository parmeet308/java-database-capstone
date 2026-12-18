# New project reference – template

Copy this file to `references/<project-name>.md`, fill it in as the project progresses, and add a row for it in the table at the top of SKILL.md. Keep the same section order as `smart-clinic.md` so either file is easy to scan.

## 1. Project context
- Scenario and goal:
- Roles and what each can do:
- Stack (versions): Spring Boot __, Java __, databases __, frontend __, auth __, Docker, CI __
- Template or starter repo (if any) and required repo name:

## 2. Repository and code layout
- GitHub repo:            Local folder:
- Backend packages:
- Frontend folders:
- Files already complete in the template (don't rewrite):
- Config notes (application.properties keys, ports, known template bugs):

## 3. Planning documents
- Architecture document (sections, exact headings):
- User stories (file + GitHub Issues; heading format `## <Role> Story <N>: <Name>` for scripts/create_issues.py):
- Schema design document:

## 4. Data model
| Class | Store | Fields and validations |
|---|---|---|

## 5. Database scripts and sample data
- Scripts and how to load them (once):
- Sample logins:
- Stored procedures / reports and expected results:

## 6. Backend
- DTOs:
- Repositories:
- Services (return codes, rules):
- Controllers / MVC:

## 7. Frontend
- Pages and components:
- Services (API calls):
- Gotchas found:

## 8. API contracts (frontend ↔ backend)
| Method + path | Who | Body / result |
|---|---|---|

## 9. Docker
- Dockerfile stages, base images, jar name, health check:
- How to run against local databases:
- Registry image name (exact username):

## 10. CI
- Workflows and what each checks:
- Correct paths for linters:

## 11. Running the app
1. Start databases:
2. Local config (never commit secrets):
3. Build and run:
4. Quick checks (curl):

## 12. Links
- Repo:
- Issues:
- Actions:
- Registry:
