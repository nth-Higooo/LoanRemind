# OCR extraction checkpoint

Phase 08 adds `StatementTableParser`, a template-based parser that groups OCR elements by normalized vertical coordinates and assigns fields by normalized column ranges. It preserves row references and source bounding boxes, identifies aggregate rows, parses integer VND values, and reports missing required fields and duplicate loan identifiers.

The parser is currently tested with synthetic anonymized OCR blocks only. The attached statement has not produced an executed ML Kit result in this environment, so no extraction accuracy, processing time, Vietnamese-diacritic accuracy, or production-engine reliability is claimed. The parser is not connected to persistence or the financial workflow until real OCR output and manually verified ground truth are available.

Remaining validation must cover rotated/blurry/cropped samples, merged cells, page sequencing, mixed months, exact column 9 values, and aggregate reconciliation on a connected device. Any unresolved required field must block downstream review.
