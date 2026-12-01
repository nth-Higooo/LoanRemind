# Design system

Phase 02 establishes a reusable Compose system for an elderly Vietnamese audience. The visual direction is premium banking-inspired: deep navy and ocean blue, clean white surfaces, restrained contrast, generous whitespace and clear hierarchy. It is visual language only; no banking, payment or messaging behavior is included.

## Tokens

`LoanRemindTokens` in `core/ui/theme/Theme.kt` is the source of truth for the palette: deep navy `#102D46`, primary blue `#125C91`, ocean blue `#3989B7`, ice blue `#EAF3FA`, background `#F5F7FA`, surface `#FFFFFF`, primary text `#14283D`, secondary text `#536779`, border `#DCE5ED`, success `#16794B`, warning `#B45309` and error `#B42318`.

Typography uses system Roboto with larger defaults: screen titles 28sp, section titles 20–22sp, body 18sp, secondary text 16sp, financial values 30sp and primary actions 18sp. The theme keeps line heights explicit for readability and supports Android font scaling by avoiding clipped fixed-height text containers.

Use 8dp spacing increments, 16dp button corners, 20dp cards and 48dp minimum touch targets. Primary buttons are 56dp high. Cards use solid surfaces and subtle shape contrast; gradients and animations are intentionally restrained.

## Components

`core/ui/DesignSystem.kt` provides:

- `PrimaryActionButton`, `SecondaryActionButton`
- `ScreenHeader`, `MonthlySummaryCard`, `FinancialAmount`, `BorrowerCard`
- `StatusIndicator`, `ProgressIndicator`, `StepIndicator`
- `NumericInput`, `EmptyState`, `LoadingState`, `ErrorState`
- `ConfirmationDialog`, `AppBottomNavigation`

`DesignSystemPreview.kt` demonstrates all core visual patterns with synthetic data only.

## Accessibility rules

- Keep meaningful labels on navigation icons and avoid icon-only critical actions.
- Use semantic roles/content descriptions for navigation affordances.
- Do not communicate status through color alone; pair color with text.
- Keep body text at least 16sp and use high-contrast palette pairs.
- Never use fixed-height containers around user-visible text when enlargement could clip content.
- Validate TalkBack, large font sizes, small screens and keyboard insets when screens are built.

## Scope boundary

This phase does not define business state, persistence, OCR, camera capture, SMS, Zalo or complete product screens.
