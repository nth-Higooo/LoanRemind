# Project Status

## Current milestone

Phase 06 — Multi-image Document Import.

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
- Connected the “Chụp bảng kê” workflow step to the import screen; OCR and image quality validation remain out of scope.

## Verification

- Environment verified with JDK 17, Gradle 8.10.2 and Android SDK 35. The Gradle Wrapper was generated in the working tree.
- Source changes reviewed; no camera, OCR, database, contact mapping or messaging implementation was added.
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

## Next action

Run `connectedDebugAndroidTest` when ADB/device access is available, then wait for the next explicitly requested phase. Do not begin Phase 07.

## Blockers / decisions

- Lint warnings remain for target/dependency update suggestions, deprecated backup attribute, missing app icon, and non-blocking Compose API guidance.
- Room instrumentation tests are compiled but not executed because ADB/device access is unavailable.
- Camera permission, real capture, Photo Picker behavior, restart persistence and large-batch memory behavior require device/emulator verification.
- OCR reliability, ML Kit accuracy, coordinate reconstruction, orientation handling and Tesseract comparison remain unverified.
