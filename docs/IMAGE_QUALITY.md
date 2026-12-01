# Image quality validation

Phase 07 adds a local, heuristic gate before OCR. Each statement image is processed independently and can be `ADDED`, `PROCESSING`, `QUALITY_PASSED`, `RETAKE_REQUIRED`, `DUPLICATE` or `INVALID`.

The current validator applies EXIF rotation, a conservative minimum-size check, average luminance checks and approximate Laplacian variance for blur. A SHA-256 hash of a normalized 16×16 grayscale image detects likely duplicates within one monthly statement. Replacement clears only the replaced image's quality fields; other images are preserved.

The thresholds are configurable in `ImageQualityThresholds` and are initial defaults, not a readability guarantee. They have not been calibrated against a representative device/sample set because the OCR proof of concept has not been executable on a connected device. Perspective correction, robust document-boundary detection, glare analysis and production-grade deskewing are intentionally not claimed in this phase. OpenCV was not added without measured evidence that its extra dependency is justified.

The pipeline resets interrupted `PROCESSING` records to `ADDED` on the next session processing pass. Quality acceptance remains separate from OCR and table-structure acceptance.
