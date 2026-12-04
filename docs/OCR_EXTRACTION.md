# OCR extraction checkpoint

Phase 08 adds `StatementTableParser`, a template-based parser that groups OCR elements by normalized vertical coordinates and assigns fields by normalized column ranges. It preserves row references and source bounding boxes, reads borrower name (column 2), optional arrears interest (column 7), monthly interest (column 8), and total (column 9), and parses only the first individual row per image. Later rows are treated as detail rows for the same borrower and are not persisted as separate OCR records.

The parser is tested with synthetic anonymized OCR blocks and is connected through `StatementOcrService` to the import and financial-review workflow. Each quality-passed image is recognized locally, parsed, and persisted atomically for the statement; only the first row is required to have a name, monthly interest and total. Arrears interest may be absent. The attached statement has not produced an executed ML Kit result in this environment, so no extraction accuracy, processing time, Vietnamese-diacritic accuracy, or production-engine reliability is claimed.

Remaining validation must cover rotated/blurry/cropped samples, merged cells, page sequencing, mixed months, exact column 9 values, and aggregate reconciliation on a connected device. Any unresolved required field must block downstream review.
