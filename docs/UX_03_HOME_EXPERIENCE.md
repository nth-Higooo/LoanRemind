# UX-03 — Home as the primary brand experience

## Scope

UX-03 redesigns only the Home screen. Navigation, workflow routes, persistence, and financial rules are unchanged.

## State mapping

The navigation layer observes the existing Room monthly-statements flow for the current `YearMonth`. Home uses the persisted deadline and statement status when available; if no statement exists, it shows the existing day-3 default without creating data.

| Observed state | Focal message | Primary action | Progress |
| --- | --- | --- | --- |
| No current statement | Kỳ thu tiếp theo | Bắt đầu kỳ thu | 0/4 |
| DRAFT | Kỳ thu đang thực hiện | Tiếp tục kỳ thu | 1/4 |
| REVIEWED | Kỳ thu đang thực hiện | Tiếp tục kỳ thu | 2/4 |
| READY | Kỳ thu đang thực hiện | Tiếp tục kỳ thu | 3/4 |
| CONFIRMED | Kỳ thu đang thực hiện | Tiếp tục kỳ thu | 4/4 |

Statuses not represented by the current repository remain neutral rather than being guessed. Image-level OCR issues and contact-level mapping counts are not surfaced because Home does not currently receive those aggregates; adding them is deferred rather than fabricating attention signals.

## Composition decisions

- One deep-glass focal surface owns the month, deadline, explanation, and primary action.
- Progress is shown once as a compact 4-step system plus one plain-language label.
- A feedback surface appears only for the meaningful empty/current-work state.
- Settings remains a secondary icon action; redundant summary cards and duplicate “start” sections were removed.
- Large type, explicit labels, and non-color status text preserve elderly-user readability.

## Review states

`HomeScreenPreview` covers the no-statement state and `HomeScreenDraftPreview` covers a persisted draft. The other status mappings are deterministic in `HomeUiState.progressStep` and should be visually reviewed in the same preview after state fixtures are expanded.

