# AGENTS.md — LoanRemind

These instructions apply to the entire Android project.

## 0. Session scope and workflow

- Implement only the phase explicitly requested by the user. Never proceed automatically to a later phase.
- Keep each session focused on a small, independently verifiable scope. Do not implement future features, speculative abstractions, unrelated refactors or unnecessary dependencies.
- Before implementation, provide a short scope and expected-changes list in the progress update.
- If the task becomes too large, stop at a coherent checkpoint and document remaining work.
- Before starting: read `AGENTS.md`, `docs/PROJECT_STATUS.md`, only the relevant requirements/architecture sections, `git status`, and targeted source files. Exclude generated files, build outputs, Gradle caches, binaries and unrelated modules.
- Before ending: run relevant checks, fix regressions introduced by the session, update `docs/PROJECT_STATUS.md`, and report completed work, changed files, verification, blockers and pending tasks. Suggest a Git commit message. Do not commit or push unless explicitly requested.
- Stop after the requested phase and wait for the next instruction.

## 1. Mission and priorities
Build a reliable, offline-first native Android assistant for monthly loan-interest and savings reminders to approximately 100 borrowers. Users are primarily elderly Vietnamese speakers. This is not a banking, payment, or repayment-management system.

Priority: financial correctness and recipient safety > privacy > reliability > accessibility > maintainability > visual polish > speed of implementation. Minimize token and tool usage without skipping evidence or verification.

## 2. Context-efficient working protocol
- Read this file once per working context; follow applicable nested AGENTS.md instructions. Do not repeatedly reload unchanged files unless context is lost or changes are suspected.
- Start with `git status --short`, the current task, and relevant documentation. Inspect the repository layout only when needed. Preserve existing user changes.
- Locate symbols with `rg -n`, `rg --files`, IDE references, or targeted Git diffs. Read matching functions and surrounding lines, then their direct callers, contracts, and tests as necessary. Do not recursively dump the repository or read every source file by default.
- Exclude generated output, `.git`, `.gradle`, `build`, binaries, caches, OCR model assets and large fixtures from routine searches. Never dump secrets or real financial records.
- Reuse findings already available in the current context. Read changed sections rather than entire unchanged files. Expand scope when evidence reveals cross-module dependencies, migrations, security risks, or unclear behavior.
- For small tasks, implement directly after targeted inspection. For complex tasks, maintain a short plan with acceptance criteria and verification steps. Avoid repeating the plan in every response.
- Prefer targeted patches over rewriting files. Avoid unrelated refactors, formatting churn, speculative features and duplicate implementations.
- Run focused tests first; broaden verification according to risk. Inspect concise failure output before requesting full logs. Do not repeat identical failing commands without a changed hypothesis.
- Never optimize token usage by guessing APIs, skipping critical checks, suppressing errors or inventing test results.
- Ask only when a material business rule, destructive action, or security decision cannot safely be resolved. Otherwise proceed with documented reversible assumptions.

## 3. Progressive documentation and task routing
Use the following proposed documentation paths if present. Create missing documents incrementally when relevant; never pretend they already exist. Keep this file compact and stable.

| Task | Read first | Inspect next |
|---|---|---|
| Business rules | `docs/REQUIREMENTS.md` | relevant domain use cases and tests |
| Architecture/data | `docs/ARCHITECTURE.md` | relevant entities, DAOs, repositories, migrations |
| OCR/import | `docs/OCR_POC.md` | `document/`, parser tests, anonymized fixtures |
| UI/accessibility | `docs/DESIGN_SYSTEM.md` | target feature and shared components |
| SMS/Zalo | `docs/KNOWN_LIMITATIONS.md` | `messaging/`, permissions, dispatch tests |
| Build/test | `docs/BUILD_GUIDE.md`, `docs/TEST_PLAN.md` | relevant Gradle files and tests |
| Resume work | `docs/PROJECT_STATUS.md` | current diff and referenced files |

`PROJECT_STATUS.md` should be a short rolling handoff (target <= 60 lines): current milestone, completed work, next action, key paths, verified commands/results, blockers and unresolved decisions. Update only after meaningful changes; replace stale entries instead of appending transcripts. Treat it as a navigation aid, not proof of current code behavior. Verify critical claims against source/tests. Record durable decisions in the relevant domain document, not duplicated across files. If docs and implementation conflict, identify the discrepancy; do not silently change financial rules.

## 4. Technology and architecture
Default stack: Kotlin, Jetpack Compose, Material 3, Navigation Compose, Coroutines/Flow, MVVM + Repository, Room, DataStore, Hilt, CameraX, Android Photo Picker, OpenCV as needed, bundled ML Kit Latin OCR; evaluate Tesseract Vietnamese OCR if accuracy is inadequate. Use Android Contact Picker, SmsManager, Android intents/share sheet, Android Keystore and WorkManager only where appropriate.
- No mandatory backend, account registration, cloud OCR, paid API, analytics or ads. SMS carrier charges still apply.
- Proposed minSdk 26; verify dependency and device compatibility. Use stable compatible versions, Gradle Kotlin DSL and version catalog. Do not upgrade dependencies unrelated to the task.
- Prefer one app module with feature-oriented packages until a real need for modularization arises. Adapt to existing conventions; do not restructure a working project merely to match this guide.

```text
app/src/main/java/<application-package>/
  core/          # common, design system, formatting, security
  domain/        # models, repository contracts, use cases
  data/          # Room entities, DAOs, migrations, implementations
  document/      # camera, preprocessing, quality, OCR, table parser
  messaging/     # templates, SMS, Zalo adapters
  feature/       # home, import, review, mapping, preview, sending,
                 # contacts, history, settings
  navigation/
  di/
app/src/test/     # deterministic business and parser tests
app/src/androidTest/ # database, UI and platform integration tests
```

Dependency direction: UI -> domain contracts/use cases; data and platform adapters implement contracts; domain must not depend on Compose, Room or Android platform APIs. Wire implementations through DI. Keep platform-specific code at boundaries. Use Room as persistent source of truth, immutable UI state and StateFlow; collect lifecycle-aware. Composables render state and emit events, not financial calculations, OCR or SMS side effects. Use structured concurrency and appropriate dispatchers; never block the main thread. Persist important transitions transactionally.

## 5. Clean code standards
- Prefer small cohesive functions, descriptive names, explicit types at boundaries, immutable data and exhaustive sealed states. Avoid god classes, needless wrappers and premature abstraction.
- Follow Kotlin conventions and existing formatter/linter. Use English identifiers and Vietnamese user-facing string resources. Comments explain why, invariants and non-obvious constraints, not obvious syntax.
- Centralize formatting, validation, state transitions, design tokens and error mapping. Reuse existing components before creating new ones.
- Avoid magic numbers, force unwraps, swallowed exceptions, unbounded retries, GlobalScope and hidden side effects. Preserve coroutine cancellation. Represent failures explicitly.
- Use `Long` integer VND amounts with checked arithmetic; never Float/Double for money. Keep identifiers as strings, including leading zeros. Use YearMonth/LocalDate for period/deadline.
- No mock implementations in production paths. No hardcoded borrower data. No destructive Room migrations. Add migrations and tests when schemas change.

## 6. Non-negotiable business invariants
- Monthly period comes from the statement and is user-correctable. Default deadline is day 3 of that month, editable and shared by all recipients. Update unsent drafts when it changes; preserve sent snapshots.
- Import multiple camera/gallery images per period. Track each independently. Correct orientation and perspective where possible. Reject unreadable, incomplete, wrong-period or structurally invalid pages; request targeted retake/replacement, preserving successful pages. Detect duplicates and page gaps when metadata permits.
- Extract borrower name (column 2), loan program (3), loan identifier (4), interest (9). Distinguish individual loan rows from aggregate rows; never double-count totals or confuse column 9 with handwritten column 10. Preserve source provenance and original OCR values. Never invent missing values.
- Use structural table parsing, not fixed pixel positions alone. Quality scores are not proof of correctness. Require human review of all required data; unresolved required pages block sending.
- Preserve each loan separately. Savings contribution is manually entered; distinguish zero from missing. Do not silently reuse prior amounts or duplicate savings across loans.
- Rounding and multi-loan savings allocation/message grouping are unresolved business decisions. Preserve exact interest by default; block ambiguous multi-loan message generation until an explicit rule or allocation is confirmed. Do not infer rounding from examples.
- Match returning borrowers by confirmed stable loan identifiers and supporting identity information. Names alone are insufficient; ambiguous matches require confirmation. Store SMS phone selection via contact picker or recognizable Zalo reference and reuse confirmed mappings.
- Default reusable template: `Tb thu tiền lãi vay t{month} là {interest} + {deposit} gửi. Hạn chót {deadline} cảm ơn.` Support optional name and loan-program placeholders. Format VND with Vietnamese separators and deadline as d/M. Validate placeholders and show actual message/recipient before sending.
- Explicit monthly confirmation is mandatory. Freeze recipient, content and relevant financial values in a confirmed snapshot. Changes require renewed confirmation. Prevent duplicate records and sends using stable keys, unique constraints and atomic transitions.
- Never add payment collection, repayment tracking, debt calculations or unrelated banking features without explicit scope approval.

## 7. Delivery safety and platform limits
SMS: use personal SIM via SmsManager only when authorized and supported; handle dual SIM, permissions, multipart segments, carrier charges, limits and failures. Provide system SMS composer fallback. Persist dispatch attempts before sending and reconcile callbacks. Distinguish submitted, delivered, failed and unknown outcomes. Do not automatically retry unknown or partially sent multipart messages. Exactly-once external delivery cannot be guaranteed; prioritize avoiding duplicate sends. No unattended new monthly dispatch. Use private APK distribution initially; Google Play SMS permission eligibility is not assumed.

Zalo: assisted personal-account workflow only. Show one recipient and message, copy/open Zalo or supported share interface, then require explicit manual confirmation. Provide clipboard-only fallback. Never claim opening Zalo means sending or delivery. No unofficial APIs, credential extraction, accessibility automation, root or platform restriction bypass. Verify intent behavior on a real device.

Use fake adapters in automated tests. Never send actual SMS/Zalo messages during development or testing without explicit authorization for the exact test recipients and content. Do not mark device/carrier integration verified without real evidence.

## 8. UI and accessibility
Maintain three main destinations: Trang chủ, Danh bạ, Lịch sử; Settings is secondary. Monthly workflow: Chụp bảng kê -> Kiểm tra tiền thu -> Kiểm tra tin nhắn -> Gửi thông báo. Show mapping only when needed. Preserve existing functional screens; one dominant action per screen, clear secondary recovery actions, autosave and resume. Use LazyColumn for long lists; avoid dense spreadsheets and unnecessary dashboards.

Premium banking-inspired, not a banking clone. Reference image guides visual style only. Centralize theme tokens: navy `#102D46`, primary `#125C91`, ocean `#3989B7`, ice `#EAF3FA`, background `#F5F7FA`, white surface, text `#14283D`, secondary `#536779`, border `#DCE5ED`. Restrained gradient on monthly summary, subtle elevation, generous whitespace, solid primary actions. No unrelated credit cards or charts.

Vietnamese UI, Roboto or Vietnamese-compatible bundled font; body ~18sp, secondary >=16sp, titles 26–30sp, financial values 26–32sp. Buttons >=56dp, touch targets >=48dp. Support font scaling, TalkBack, contrast, keyboard/system insets and small screens. No color-only statuses, swipe-only actions, technical jargon or clipped text. Verify loading, empty, error, retake and recovery states. Do not sacrifice readability for glass effects or decorative polish.

## 9. Privacy and security
Keep financial records and images in private app storage; no cloud upload by default. Use Keystore-backed authenticated encryption for sensitive data, and document key lifecycle and backup recovery. Room alone is not encryption. Disable/configure automatic cloud backup and sensitive logs. Use synthetic/anonymized fixtures; never commit real statements, names, phone numbers, credentials or signing keys. Request minimal permissions just in time. Do not expose financial content in notifications. Explicitly confirm destructive deletion or restore operations. Avoid logging raw OCR, message content or recipients.

## 10. Verification and definition of done
Select tests based on impact. Suggested commands (verify actual tasks and variants first):
```sh
./gradlew :app:testDebugUnitTest --console=plain
./gradlew :app:assembleDebug --console=plain
./gradlew :app:lintDebug --console=plain
# Only with a suitable connected device/emulator:
./gradlew :app:connectedDebugAndroidTest --console=plain
```
Use `gradlew.bat` on Windows when needed. Prefer `--tests` for focused JVM tests. Run broader build/lint/regression checks for shared components, dependency, schema, permission or release changes. Do not run expensive full suites repeatedly for trivial edits. Never remove tests or weaken assertions to make a build pass.

Critical regression coverage: merged cells and aggregate rows; Vietnamese names and column 9; unreadable/missing/duplicate pages; replacement preserving other pages; exact VND arithmetic; zero vs missing; multiple loans; ambiguous contacts; deadline changes; immutable sent snapshots; duplicate taps; process death; SMS failures/unknown outcomes; manual Zalo confirmation; large font and keyboard behavior. Calibrate OCR on anonymized real-form samples. Test actual SMS/Zalo/device behavior separately with authorization.

Before completion: inspect `git diff --stat` and relevant diffs; confirm scope, invariants, permissions, migrations and tests. Report exact commands and outcomes, including failures or unrun checks. A successful compile is not proof of OCR accuracy or real delivery. Do not claim completion of blocked acceptance criteria. Do not commit, push, deploy or publish unless requested.

## 11. Communication and handoff
Respond concisely in the user's language (Vietnamese by default). For implementation tasks, report: outcome, important changed paths, verification, remaining risks/decisions and next action if needed. Do not paste entire files already written to disk or repeat unchanged architecture. Use short progress updates only when useful. Update the rolling handoff for meaningful milestones. Keep business decisions explicit and distinguish observed facts from assumptions.
## Design and UI/UX Workflow

For tasks involving UI/UX, visual design, styling,
component development or interface redesign:

- Use $ui-ux-pro-max for design intelligence,
  UX analysis and design system recommendations.
- Use $premium-ui-design for visual direction,
  typography, accessibility and implementation quality.
- Use additional relevant skills only when necessary.
- Follow the existing project design system.
- Inspect only relevant files and components.
- Do not modify unrelated business logic.
- Do not introduce unnecessary dependencies.
- Implement changes in small, verifiable stages.
- Perform visual validation before marking UI tasks complete.

For non-UI tasks, do not load design skills unless needed.

If a required skill is unavailable, report the missing
skill and continue using the project design guidelines.
