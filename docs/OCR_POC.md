# Offline OCR proof of concept

## Source analysis

The supplied image is a photographed Vietnamese financial statement. It is rotated approximately 90 degrees, with perspective and lighting variation from the surrounding fabric. The page contains a monthly table with a visible period header (`Tháng 12, năm 2026`) and columns for borrower name, loan identifier, loan amounts, interest and related totals. The target field is column 9 (`Tiền lãi`). The table includes individual borrower rows and a final aggregate-style row.

Real names, loan identifiers and financial values from the attachment are intentionally not reproduced in this repository or logs.

## Harness

`document/ocr/MlKitOcrEngine.kt` uses the bundled Google ML Kit Latin Text Recognition model from `com.google.mlkit:text-recognition` and returns line-element text, bounding boxes and elapsed processing time. `StatementOcrService` now runs this engine for quality-passed imported images, applies the stored EXIF orientation to coordinate dimensions, parses structural rows and persists only individual rows that pass required-field validation. OCR values remain `OCR_PENDING` until the user reviews them.

The attached image remains outside the repository. Use a local `content://` or `file://` URI in a debug/instrumentation harness and keep all source images under the ignored `ocr-fixtures/` path.

## Reproducible evaluation procedure

1. Use the original image plus anonymized clear, rotated, blurry and cropped variants.
2. Run `MlKitOcrEngine.recognize()` for each variant and export text/bounding boxes to a local, untracked result file.
3. Normalize orientation before recognition and compare with recognition without correction.
4. Cluster returned elements into rows by vertical center and columns by horizontal center; inspect merged and aggregate rows separately.
5. Compare against manually verified ground truth for month/year, borrower names, loan identifiers, exact column 9 interest and row type.
6. Record per-field matches/mismatches and processing time. Do not report percentages until each test is actually executed.
7. Consider Tesseract Vietnamese only if measured ML Kit failures justify a second engine.

## Current execution result

The source image was visually inspected, but an Android emulator/device is not accessible from the current ADB session (`ADB server didn't ACK` / smartsocket permission failure). The workflow is now wired, but recognition accuracy, rotated/blurry/cropped comparisons, bounding-box reconstruction and processing-time measurements still require a connected device and anonymized fixtures. No accuracy result or engine recommendation is claimed.

## Risks and mitigations

- Diacritics and low-resolution digits may be misrecognized: require human review of every required field.
- Rotation/perspective and handwritten or overprinted cells may shift boxes: correct orientation and reject low-quality pages before parsing.
- Column 9 can be confused with nearby columns or totals: use structural coordinates plus row/column validation, never text alone.
- Aggregate rows can be double-counted: classify row type and preserve provenance before any financial calculation.
