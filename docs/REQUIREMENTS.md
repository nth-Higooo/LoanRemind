# Requirements

## Product

Nhắc thu tiền is an Android-only, offline-first assistant for monthly loan-interest and savings reminders for approximately 100 borrowers. The primary users are Vietnamese-speaking older adults.

## Phase 01 scope

- Establish a buildable native Android foundation.
- Use Kotlin, Jetpack Compose, Material 3, Gradle Kotlin DSL and a version catalog.
- Support Android API 26 and above.
- Provide Vietnamese application resources and a minimal launch screen.

## Product constraints

- No mandatory backend, account, paid service, analytics or ads.
- Never fabricate OCR or financial values.
- Financial amounts use integer VND values.
- No automatic sending; any future message action requires explicit confirmation.
- Protect personal and financial information and never commit real borrower data.

## Out of scope for Phase 01

OCR, database entities, camera, SMS, Zalo, borrower workflows and complete UI.
