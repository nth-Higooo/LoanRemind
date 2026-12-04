# Project Status

## Current milestone

UX-06 — Strict visual QA checkpoint completed; high-impact back-navigation and edge-to-edge inset defects fixed.

## Completed

- Added root `AGENTS.md` with Android, product-safety, workflow, verification and handoff rules.
- Initialized a single-module Kotlin/Compose Android project with Vietnamese resources and a minimal home screen.
- Added project documentation and privacy-focused `.gitignore` rules.
- Added centralized design tokens, typography and reusable Compose components with synthetic previews.
- Added `docs/DESIGN_SYSTEM.md`.
- Added Navigation Compose with three primary destinations: Trang chủ, Danh bạ and Lịch sử.
- Added secondary Settings route, four-step monthly workflow shells, system-bar-aware scaffold and back navigation.
- Added Vietnamese Home, Contacts, History, Settings and workflow screens with synthetic previews.
- Added `docs/OCR_POC.md` documenting the reproducible OCR evaluation plan and missing-input blocker.
- Added an isolated ML Kit Latin OCR harness returning text, bounding boxes and processing time.
- Added Room entities, foreign keys, indexes, exported schema and DAOs for borrowers, loans, statements, images, extracted records, templates, notifications and send attempts.
- Added monthly statement repository with day-3 deadline default and DataStore-backed workflow session state.
- Added Room instrumentation tests covering duplicate records, multiple loans, period/deadline persistence, missing savings and relationships.
- Added CameraX capture, Android Photo Picker multi-select, private app storage copying, per-image Room metadata/status, thumbnail loading and replace/remove actions.
- Connected the “Chụp bảng kê” workflow step to local OCR processing and the financial review screen.
- Added local image quality processing with EXIF orientation correction, configurable size/lighting/blur heuristics, duplicate detection and independent persistent image states.
- Added a migration for quality messages and content hashes, interrupted-processing recovery, and Vietnamese retake/error messages in the import screen.
- Added `docs/IMAGE_QUALITY.md` documenting the heuristic scope and calibration limitations.
- Added a normalized-coordinate, template-based statement table parser with row grouping, aggregate-row classification, required-field validation, duplicate detection and integer VND parsing.
- Added `StatementOcrService` to run ML Kit on quality-passed images, account for EXIF rotation, reject invalid/duplicate rows and atomically persist reviewable OCR records.
- Updated OCR extraction to read columns 2, 7, 8 and 9 from only the first row, allow missing arrears interest, ignore later detail rows, and persist separate financial values with Room migration v3→v4.
- Applied semantic Premium Liquid Glass tokens, accessible typography, deterministic vector logo, refined shared buttons/cards/navigation, and Home/Android theme styling; no OCR, financial, messaging or navigation behavior was changed.
- Added synthetic instrumentation fixtures covering multiple/aggregate rows, leading-zero loan identifiers, missing interest and duplicate identifiers.
- Added `docs/OCR_EXTRACTION.md` documenting the tested checkpoint and unresolved production-readiness evidence.
- Added the Vietnamese “Kiểm tra tiền thu” screen with period/deadline editing, grouped record cards, exact VND correction fields, zero-versus-missing savings input, autosave and incomplete-record blocking.
- Added DAO updates for period/deadline and review values, plus validation tests for financial input.
- Implemented the “Danh bạ” screen with borrower search, persisted SMS/Zalo mapping editing and future-month reuse messaging.
- Added Android Contact Picker integration without unrestricted contact permission, multiple-number first-selection handling, Vietnamese phone normalization, cancellation-safe behavior and Zalo reference storage.
- Added phone normalization tests.
- Added deterministic message template engine with supported-placeholder validation, Vietnamese VND formatting and d/M deadline formatting.
- Added reusable template editing in Settings and a review/confirmation screen that never sends messages; repeated confirmation is disabled after confirmation.
- Added message template DAO lookup/upsert and message-rendering instrumentation tests.
- Added `SmsGateway`, native `SmsManager` multipart submission, optional subscription selection, runtime permission declaration/request, persistent send-attempt queue states and sent/delivery result receiver.
- Added SMS composer fallback, segment estimator, fake gateway tests and a Vietnamese delivery-progress screen with carrier-charge and unknown-outcome warnings.
- Added assisted Zalo delivery screen showing one confirmed pending recipient at a time, saved message/reference, clipboard copy, chooser/Zalo package hint, manual confirmation and pending-on-return behavior.
- Added notification channel persistence and Room migration v2→v3; only explicit `MANUALLY_CONFIRMED` transitions advance Zalo progress.
- Implemented the “Lịch sử” screen grouped by monthly statement with deadline, SMS submission/delivery, manual Zalo confirmation and unresolved status summaries while preserving stored snapshots.
- Added explicit backup exclusions for private files, database, preferences and external storage, plus an Android Keystore AES-GCM key manager foundation.
- Updated README and added `docs/BUILD_GUIDE.md` and `docs/TEST_PLAN.md` with private APK installation and verification instructions.

## Verification

- Environment verified with JDK 17, Gradle 8.10.2 and Android SDK 35. The Gradle Wrapper was generated in the working tree.
- Source changes reviewed; OCR workflow implementation added while camera, SMS and Zalo device integrations remain unverified.
- `./gradlew :app:assembleDebug --console=plain --no-daemon`: BUILD SUCCESSFUL after ML Kit harness integration.
- `./gradlew :app:testDebugUnitTest --console=plain --no-daemon`: BUILD SUCCESSFUL; no unit tests exist yet.
- `./gradlew :app:lintDebug --console=plain --no-daemon`: BUILD SUCCESSFUL; 0 errors, 19 warnings.
- Phase 04 OCR execution remains unmeasured because emulator/device access through ADB is unavailable; Phase 05 does not expand OCR scope.
- `./gradlew :app:assembleDebug --console=plain --no-daemon`: BUILD SUCCESSFUL.
- `./gradlew :app:assembleDebugAndroidTest --console=plain --no-daemon`: BUILD SUCCESSFUL; instrumentation tests compile.
- `./gradlew :app:testDebugUnitTest --console=plain --no-daemon`: BUILD SUCCESSFUL; no JVM unit tests exist.
- `./gradlew :app:lintDebug --console=plain --no-daemon`: BUILD SUCCESSFUL; 0 errors, 43 warnings.
- `./gradlew :app:assembleDebug --console=plain --no-daemon`: BUILD SUCCESSFUL after Phase 06 fixes.
- `./gradlew :app:testDebugUnitTest --console=plain --no-daemon`: BUILD SUCCESSFUL; no JVM unit tests exist.
- `./gradlew :app:lintDebug --console=plain --no-daemon`: BUILD SUCCESSFUL; 0 errors, 58 warnings.
- `./gradlew :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug --console=plain --no-daemon`: BUILD SUCCESSFUL; parser and instrumentation sources compile.
- `./gradlew :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug --console=plain --no-daemon`: BUILD SUCCESSFUL after Phase 09 changes.
- `./gradlew :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug --console=plain --no-daemon`: BUILD SUCCESSFUL after Phase 10 changes.
- `./gradlew :app:assembleDebug --console=plain --no-daemon`: BUILD SUCCESSFUL after Phase 07 changes.
- `./gradlew :app:assembleDebugAndroidTest --console=plain --no-daemon`: BUILD SUCCESSFUL; validator instrumentation tests compile.
- `./gradlew :app:testDebugUnitTest :app:lintDebug --console=plain --no-daemon`: BUILD SUCCESSFUL; JVM unit-test task has no tests, lint has no errors.
- `./gradlew :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug --console=plain --no-daemon`: BUILD SUCCESSFUL after Phase 11 changes.
- `./gradlew :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug --console=plain --no-daemon`: initial Phase 12 build exposed a new manifest lint error; added optional telephony feature declaration.
- `./gradlew :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug --console=plain --no-daemon`: BUILD SUCCESSFUL after Phase 13 changes.
- `./gradlew :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug --console=plain --no-daemon`: BUILD SUCCESSFUL after Phase 14 changes.
- Phase 15 final verification is recorded below after the final commands complete.
- `./gradlew :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:assembleDebug :app:lintDebug --console=plain --no-daemon`: BUILD SUCCESSFUL; JVM unit-test task reports `NO-SOURCE`, instrumentation APK compiled, debug APK and lint completed.
- Verified APK: `app/build/outputs/apk/debug/app-debug.apk` (63,354,880 bytes).
- `gradle :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug --console=plain --no-daemon`: BUILD SUCCESSFUL after OCR workflow integration.
- `gradle :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug --console=plain --no-daemon`: BUILD SUCCESSFUL after UI-01→UI-05 redesign.
- Current-session verification could not start: wrapper cache is read-only and system Gradle cannot open its daemon socket in the sandbox; `git diff --check` passes.
- UX-01 added an isolated Material Lab preview and documented the no-false-backdrop-blur decision in `docs/UX_01_LIQUID_GLASS.md`.
- UX-02 consolidated function-specific components and state previews; see `docs/UX_02_COMPONENT_LIBRARY.md`.
- UX-03 added Room-backed current-month state mapping and Home state previews; see `docs/UX_03_HOME_EXPERIENCE.md`.
- UX-04A improved document-import hierarchy, validation gating, recovery messaging, touch targets, and state previews; OCR/quality business logic remains unchanged.
- UX-05A improved recipient mapping hierarchy, message preview readability, confirmation wording, and persisted confirmation recovery; SMS/Zalo behavior remains unchanged.
- UX-06 reviewed representative UI surfaces, fixed the fallback back icon and floating navigation inset handling, and documented render/QA limitations in `docs/UX_06_VISUAL_QA.md`.
- UX-06 refinement pass removed repeated gradient-card treatment, replaced stock transparent navigation with a custom selected-state composition, and standardized control icons; no business behavior changed.

## Next action

Run the documented device/emulator visual QA matrix when ADB access is available. No new functionality was introduced in UX-06.

The Figma-to-Compose visual migration is now applied across the shared app surfaces and existing workflow screens. The app uses the Figma palette, LiquidGlass fallback material, optical edge highlights, pressed-state motion, centered icon controls and function-specific cards/buttons without changing OCR, financial, recipient, SMS, Zalo or navigation business rules.

Verification for this migration: `GRADLE_USER_HOME=/tmp/loanremind-gradle ./gradlew :app:assembleDebug --console=plain --no-daemon` and `GRADLE_USER_HOME=/tmp/loanremind-gradle ./gradlew :app:lintDebug --console=plain --no-daemon` both passed. Device/emulator screenshot QA remains pending because ADB access is unavailable.

## Blockers / decisions

- Lint warnings remain for target/dependency update suggestions, deprecated backup attribute, missing app icon, and non-blocking Compose API guidance.
- Room instrumentation tests are compiled but not executed because ADB/device access is unavailable.
- Camera permission, real capture, Photo Picker behavior, restart persistence and large-batch memory behavior require device/emulator verification.
- Quality thresholds are not calibrated against representative samples; perspective/glare/crop detection remains conservative and heuristic.
- ML Kit has not been executed against the attached statement because ADB/device access is unavailable. Extraction accuracy, engine selection, Vietnamese OCR reliability and end-to-end structural acceptance remain unverified.
- OCR persistence and workflow integration are implemented, but the normalized column template requires calibration against anonymized real-form samples.
- The review screen now receives persisted OCR records; every record remains subject to manual correction and savings entry before progression.
- Real Contact Picker behavior, multiple-number chooser presentation and contact changes require device verification; the picker callback currently uses the first returned phone number and does not request broad contact access.
- End-to-end notification generation from verified OCR records remains blocked by the unresolved Phase 08 OCR persistence/recipient association checkpoint; the review screen intentionally shows an empty safe state rather than fabricating messages.
- Native SMS, carrier delivery reports, dual-SIM selection and restart behavior require physical-device verification. Google Play SMS permission eligibility is not assumed; private APK distribution remains the target.
- Zalo package/share behavior and clipboard return flow require verification on a physical Android device. The app does not assume a conversation can be opened and does not independently verify delivery.
- Room records are still plaintext at rest; the Keystore AES-GCM helper is only a foundation and is not yet wired into Room. A maintained SQLCipher/Room encryption choice and migration plan require a separate security-focused task.
- Portable password-based encrypted backup/restore and optional biometric/device-credential app lock were not implemented in this phase; they remain explicit follow-up work.
- Full end-to-end workflow, accessibility, process-death recovery, real SMS and Zalo behavior were not device-verified in this environment; this APK is not declared production-ready.
