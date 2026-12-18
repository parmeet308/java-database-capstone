# Verifying work when Maven/Spring can't be downloaded

Claude's workspace may block Maven Central, Docker and some tool downloads. Use these checks before handing code over, then ask the user to run the real build on their machine (`cd app` → `mvn clean compile`, then `mvn spring-boot:run`).

## 1. Compile Java against stub classes
- Create tiny stand-ins for only the APIs the code uses, e.g.:
  - Annotations (`@Entity`, `@Id`, `@GeneratedValue`, `@ManyToOne`, `@ElementCollection(fetch)`, `@Transient`, `@NotNull`, `@Size`, `@Email`, `@Pattern`, `@Future`, `@Valid`, `@JsonProperty(access)`, `@JsonAlias`, `@Document`, `@RestController`, `@Controller`, `@RequestMapping`, `@GetMapping`/`@PostMapping`/`@PutMapping`/`@DeleteMapping`, `@PathVariable`, `@RequestBody`, `@Service`, `@Component`, `@Repository`, `@Autowired`, `@Value`, `@Transactional(readOnly)`, `@Modifying`, `@Query`, `@Param`) as `@Retention(RUNTIME) @interface` with the attributes used.
  - Types: `HttpStatus` (enum implementing `HttpStatusCode` with `is2xxSuccessful()`), `ResponseEntity<T>` (constructor `(T, HttpStatusCode)`, `getBody()`, `getStatusCode()`, static `ok`), `JpaRepository<T,ID>` / `MongoRepository<T,ID>` (findById, existsById, deleteById, findAll, save, delete), jjwt 0.12 surface (`Jwts.builder().subject().issuedAt().expiration().signWith().compact()`, `Jwts.parser().verifyWith().build().parseSignedClaims().getPayload().getSubject()`, `Keys.hmacShaKeyFor`).
- `javac -Xlint:all -d out $(find stubs -name '*.java') $(find src -name '*.java')`. Aim for 0 errors and 0 warnings.
- This catches typos, missing imports, wrong types and signature mismatches. It doesn't prove Spring wiring or JPQL validity, so say so.

## 2. Unit-test business logic with in-memory repositories
- Implement repository interfaces with `java.lang.reflect.Proxy`: a handler maps method names to lambdas over in-memory lists (findAll, findById, save with id generation, delete, plus custom finders).
- Subclass `TokenService` to issue fake tokens like `tok:<identifier>` (override `generateToken` and `extractIdentifier`).
- Seed real sample rows (doctors, patients, slots) and assert: logins right/wrong, role checks, every filter combination, booking + double booking, availability after booking, DTO fields, ownership checks on update/cancel, status changes, delete cascades. Print PASS/FAIL per check and a total.

## 3. Test the frontend in a real browser (Playwright)
- Copy the static folder to a temp dir; render Thymeleaf templates for preview by turning `th:src="@{/x}"` / `th:href` into `src="/x"`.
- Serve with `python3 -m http.server`, or better, a small Python mock API on port 8080 that serves the static files, the templates, and the endpoints from the API contract with realistic JSON (and logs each request).
- Script full flows: wrong login → alert; right login → dashboard; search; filters; add; delete (accept confirm dialogs); doctor date picker; empty states.
- Screenshot desktop (1280px) and mobile (390px); collect `pageerror` and console errors. Only expected errors (e.g. the 401 from the wrong-password test) should remain.
- For a module that isn't written yet, preview with temporary stub modules (export the names the page imports), only in the temp folder.

## 4. Check config files
- YAML: `python3 -c "import yaml; yaml.safe_load(open(f))"` for each workflow/compose file; check `on:` holds push and pull_request (PyYAML parses `on` as `True`).
- Shell scripts: `bash -n script.sh`.
- Glob paths in CI: count matches on the real repo before trusting them.
- Download URLs used in CI (e.g. a Checkstyle jar): check with `curl -sIL -o /dev/null -w "%{http_code}"`.
- Dockerfile without hadolint: review by hand for pinned tags, multi-stage, non-root `USER`, exec-form `ENTRYPOINT`, `.dockerignore`, no secrets; real linting runs in CI.

## 5. Check things on GitHub from the workspace
- Public pages: `curl -s -o /dev/null -w '%{http_code}' <url>` (expect 200).
- Actions runs: `gh api repos/<user>/<repo>/actions/runs --jq '.workflow_runs[:4][] | "\(.name) | \(.status) | \(.conclusion)"'`.
- Issue count: `gh api 'repos/<user>/<repo>/issues?state=all&per_page=100' --jq length`.
