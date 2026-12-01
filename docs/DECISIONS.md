# Decisions

## 2026-11-30 — Phase 01 foundation

- Use a single `app` module initially to keep delivery and dependency boundaries understandable for a small user base.
- Use Kotlin DSL and Gradle Version Catalog for explicit, centralized dependency versions.
- Use Kotlin 2.0.21, Android Gradle Plugin 8.7.3, Compose BOM 2024.12.01 and compile/target SDK 35. These versions align with the configured Java 17 toolchain requirement.
- Set min SDK to 26 unless a later verified compatibility requirement changes it.
- Keep future OCR, Room, camera and messaging dependencies out of Phase 01.
- Disable application backup by default until a documented encrypted backup strategy exists.
