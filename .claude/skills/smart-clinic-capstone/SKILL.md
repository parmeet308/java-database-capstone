---
name: smart-clinic-capstone
description: Use when building a lab-guided full-stack Spring Boot project (Smart Clinic Management System or a similar Java + MySQL/MongoDB + JS + Docker + GitHub Actions app), one lab or feature at a time.
---

# Lab-guided full-stack Spring Boot projects

Guide a beginner through building a full-stack app step by step: planning, database, backend, frontend, Docker and CI. The method is general; the project details live in `references/`.

## Which reference to read

| Situation | Read |
|---|---|
| Working on the Smart Clinic project (repo `java-database-capstone`) | `references/smart-clinic.md` |
| Something fails (git, tokens, MySQL, Docker, CI, frontend, Spring) | `references/troubleshooting.md` |
| Checking code when Maven/Spring can't be downloaded in Claude's workspace | `references/testing-without-spring.md` |
| Starting a NEW project with this method | `references/new-project-template.md` (copy it to `references/<project>.md` and fill it in) |

## How to work with the user

- The user is a beginner. Use simple English, short sentences, tables and small examples. Explain what each step is, why it matters and how it helps the project.
- One step at a time. Wait for the user's confirmation before moving on, unless they ask Claude to just do it.
- Deliver files as downloadable files and, when short, as copy-paste blocks. Give long terminal commands on ONE line.
- Never ask for tokens or passwords in chat. If the user pastes one, tell them to revoke or regenerate it right away.

## Workflow for every lab or feature

1. **Read the full instructions.** Ask the user to paste the lab if they haven't. Compare it with the actual repo: lab texts often have wrong paths, cut-off code or outdated tool versions. Trust the code and the files over the text, and say what differed.
2. **Explain** the lab in simple words: the goal, the key terms, the steps.
3. **Check the current code first.** Template stubs contain guidance comments; read them and follow them. Find what is already implemented so it isn't rewritten.
4. **Build** the exact files with the exact names, IDs and paths. Keep contracts consistent across layers (the frontend's URLs and JSON keys must match the backend).
5. **Verify before handing over**: compile, unit-test logic, render pages, lint configs (see `references/testing-without-spring.md`). Report what was tested and what only the user's machine can check.
6. **Hand over** with the user's steps: run/build commands, git add/commit/push, and how to confirm on GitHub.
7. **Record lessons** in a short "Skill note" (new rules, errors and fixes), then update the skill.

## Architecture principles (Spring Boot, three tiers)

- Presentation (Thymeleaf pages and/or REST clients) → Application (controllers → services → repositories) → Data (MySQL via JPA, MongoDB via Spring Data Mongo).
- Request flow: UI → Controller → Service → Repository → Database → model binding (`@Entity` / `@Document`) → Response (HTML or JSON).
- Controllers never call repositories directly. Business rules and validation live in services.
- REST responses use consistent maps: `{ "message": ... }`, `{ "error": ... }`, or a named list such as `{ "doctors": [...] }`. Use DTOs to flatten data and hide passwords; mark passwords `@JsonProperty(access = WRITE_ONLY)`.
- Spring Boot 3 / Java 17: `jakarta.*` imports, `HttpStatusCode`, jjwt 0.12 API.

## Git and secrets (every project)

- Commit and push after every lab. "Nothing to commit" doesn't prove a push; check "up to date with origin/main" and the file on github.com.
- If files were changed on the GitHub website, run `git pull` before working locally.
- `.gitignore` is for untracked files (editor folders, helper scripts, stray clones). For a tracked file that holds local secrets, such as `application.properties`, use `git update-index --skip-worktree <file>`.
- Before suggesting `git add .`, check `git status` for secrets, editor folders and nested clones.
- GitHub token setup and Docker Hub login rules are in `references/troubleshooting.md`.

## Scripts

- `scripts/create_issues.py`: turns a `user_stories.md` into GitHub Issues with role labels. Stories need headings like `## Admin Story 1: Log in`, each ending with `---`. Run `--dry-run` first. Needs `GITHUB_TOKEN` with Issues write permission. Works for any project.

## Keeping this skill useful

- After each lab, add new rules to the project reference and new error fixes to `troubleshooting.md`. Keep this file short: details belong in `references/`.
- To reuse the skill for another project: copy `references/new-project-template.md`, fill it in, and point the table above at it. The workflow, troubleshooting, testing methods and scripts carry over unchanged.
