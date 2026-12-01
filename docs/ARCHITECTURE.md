# Architecture

The project starts as one Android application module with pragmatic MVVM and Repository boundaries. UI renders state and emits events; domain owns business rules; data and platform adapters implement domain contracts.

## Package areas

- `core`: shared UI theme, formatting, security and common utilities.
- `data`: future Room persistence and repository implementations.
- `domain`: future models, repository contracts and use cases.
- `document`: future image capture, preprocessing and OCR parsing.
- `messaging`: future SMS and assisted Zalo adapters.
- `feature`: user-facing feature packages.
- `navigation`: future navigation graph.
- `di`: future dependency wiring.

Only `core` and the minimal launch entry point are implemented in Phase 01. Future packages should be added with real functionality rather than placeholder classes.

## Long-term direction

Offline-first local persistence, local OCR, Android SMS APIs and assisted Zalo sharing. No mandatory backend or cloud upload.
