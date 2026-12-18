# Troubleshooting – errors met while building and their fixes

## Contents
1. Git and GitHub
2. GitHub tokens and the issues script
3. Terminal (zsh on Mac)
4. MySQL and MongoDB
5. Spring Boot and Maven
6. Frontend
7. Docker and Docker Hub
8. GitHub Actions CI

## 1. Git and GitHub
| Symptom | Cause / fix |
|---|---|
| "nothing to commit" but the file isn't on GitHub | Committed but not pushed: `git status` says "ahead of origin/main" → `git push` |
| A file edited on the GitHub website isn't in VS Code | Run `git pull` (pull brings GitHub → local; push sends local → GitHub) |
| `git status` shows `.vscode/`, helper scripts, a nested repo folder | Add them to `.gitignore`; never commit a nested clone |
| A tracked file with a local password shows as modified | `git update-index --skip-worktree <file>` (undo: `--no-skip-worktree`) |
| "Where is blob?" | `blob/main/...` in a GitHub URL means "a file"; `tree/main/...` means "a folder". It isn't a folder in the project |
| Git asks for a password when pushing | Use a personal access token, not the GitHub password |

## 2. GitHub tokens and the issues script
- Fine-grained token (`github_pat_...`): Repository access **Only select repositories** → the repo; permissions **Issues: Read and write**, **Contents: Read and write**. "Public repositories" is read-only and causes 403. Edits apply after clicking Update; there's no need to re-export.
- Classic token (`ghp_...`): tick the `repo` scope.
- The token is shown once. Never paste it in chat; if pasted, revoke or regenerate it immediately.
- `export GITHUB_TOKEN=...` lasts only in that terminal window. Paste the token once, with no spaces around `=`. Check with `echo ${GITHUB_TOKEN:0:4}`.
- 403 diagnosis: `curl -si -X POST -H "Authorization: Bearer $GITHUB_TOKEN" https://api.github.com/repos/<user>/<repo>/labels -d '{"name":"x","color":"d73a4a"}' | grep -iE "HTTP/|x-accepted-github-permissions|message"`. `issues=write` in the header means the Issues permission is missing. 201/422 means the token works.
- Claude writing to the repo: connecting GitHub in claude.ai isn't enough. Writes fail with `403 Resource not accessible by integration` unless the Claude GitHub App is installed on the repo. The user running the script locally always works.
- `can't open file 'create_issues.py'`: the script is in ~/Downloads, so `cp ~/Downloads/create_issues.py .` or recreate it with `cat > file <<'EOF' ... EOF`.
- 401 wrong/expired token · 404 wrong user/repo · 410 Issues disabled (Settings → General → Features).

## 3. Terminal (zsh on Mac)
| Symptom | Fix |
|---|---|
| `dquote>` / `quote>` prompt | A multi-line command was pasted line by line. Ctrl + C, then paste a one-line version |
| `cd: too many arguments` | Two commands joined on one line, or `\` used in paths. Mac paths use `/`; quote paths with spaces |
| Still inside `app/` after a failed build | `cd app && mvn ... && cd ..` stops at the failure. Put `cd` on its own line |
| `zsh: command not found: LICENSE` | A stray `*` was pasted; zsh expanded it to file names. Harmless |
| A shell command typed at `mysql>` | `mysql>` accepts SQL only. Ctrl + C or `\c`, then `exit` to return to the shell |
| Lab says "Cloud IDE" but the user works on a Mac | Translate the steps: Homebrew databases on localhost, VS Code terminal, no "Launch Application" button |

## 4. MySQL and MongoDB
- Start and check: `brew services list`; `brew services start mysql`; `brew services start mongodb-community`.
- Open MySQL: `mysql -u root -p` (press Enter if there's no password). Mongo shell: `mongosh`.
- `Can't connect to local MySQL server` → `brew services restart mysql`. `ECONNREFUSED 27017` → `brew services restart mongodb-community`.
- Sample data loaded twice (counts doubled): `SET FOREIGN_KEY_CHECKS=0; TRUNCATE TABLE <each table>; SET FOREIGN_KEY_CHECKS=1;` then reload once. TRUNCATE resets IDs, which matters because seed rows reference IDs.
- Text pasted from lab pages often has cut-off line ends (`VALU`, `'555-101-20`). Load data from complete script files, not from the paste.
- Run SQL from the shell and save the output: `mysql -u root -p cms -t -e "<SQL>;" | tee file.txt`.
- `DELIMITER $$` is needed to create procedures in the mysql client (it's a client command, not SQL). `mysql < file.sql` and `source file.sql` handle it.

## 5. Spring Boot and Maven
| Symptom | Cause / fix |
|---|---|
| `./mvnw: ... maven-wrapper.properties: No such file` | The template's wrapper is broken. Use `mvn` (`brew install maven`) |
| Login says "Invalid credentials!" for correct passwords | The endpoint doesn't exist yet (404). The frontend shows the same message for any failure |
| `LazyInitializationException` when returning doctors | `open-in-view=false` + lazy `@ElementCollection` → use `fetch = FetchType.EAGER` (or map to DTOs inside a transaction) |
| Frontend sends `{email,password}` but the DTO has `identifier` | `@JsonAlias({"email","username"})` on the field |
| Class named `Service` clashes with `@Service` | Use `@org.springframework.stereotype.Service` |
| Filters return nothing for "dentist" vs "Dentist" | Case-insensitive queries (`LOWER(...)`, `IgnoreCase`) |
| Empty path filters | The frontend sends the string `"null"`; treat null, "" and "null" as "no filter" |
| `ResponseEntity.getStatusCode()` type errors | Spring 6 returns `HttpStatusCode`; convert `Map<String,String>` bodies with `new HashMap<>(body)` |
| Port 8080 already in use | Stop the other app (`mvn spring-boot:run` or the Docker container) first |

## 6. Frontend
- The shared stylesheet loaded last overrides page CSS → use more specific selectors.
- Module exports (e.g. `openModal`) aren't global; inline `onclick` can only call `window.*` functions.
- In Thymeleaf use `th:src="@{/path}"` (absolute); relative paths break under `/adminDashboard/{token}`.
- A Thymeleaf page needs a valid token, so test it via login, not by opening the template file directly.

## 7. Docker and Docker Hub
| Symptom | Cause / fix |
|---|---|
| App in the container can't reach MySQL/Mongo on the Mac | In a container, `localhost` is the container; use `host.docker.internal` via `-e SPRING_*` env vars |
| `push access denied ... insufficient_scope` after "Login Succeeded" | The tag prefix ≠ the logged-in username, or the token is Read-only. Check with `docker info \| grep Username` (or `docker login`, which prints `[Username: ...]`), re-tag `<exact-username>/image:latest`, push |
| `incorrect username or password` | Accounts made with "Continue with GitHub" have no Docker password: use `docker login` (browser flow, no `-u`) or a Read & Write access token |
| `docker logout` keychain warning | Harmless |
| Health check needs curl | Slim JRE images may lack curl; use `bash -c '</dev/tcp/127.0.0.1/8080'` |
| Compose databases clash with local ones | Map different host ports (3307, 27018) |
- Docker Hub and GitHub are separate accounts; the emails don't need to match.
- `docker scan` was replaced by `docker scout quickview <image>`.

## 8. GitHub Actions CI
- Lint globs copied from instructions may match 0 files; check the paths (`ls` with globstar) before trusting a green run.
- ESLint 9 and Stylelint refuse to run without a config: pin `eslint@8` with CLI options, and write a minimal stylelint config in the step.
- `|| true` reports lint warnings without failing; the compile job should fail on errors.
- Hadolint: `hadolint/hadolint-action@v3.1.0` with `dockerfile:` and `failure-threshold:`.
- Runs take 1–2 minutes; the Maven compile is the slowest. Check status from a terminal with `gh api repos/<user>/<repo>/actions/runs --jq '.workflow_runs[:4][] | "\(.name) | \(.status) | \(.conclusion)"'`.
