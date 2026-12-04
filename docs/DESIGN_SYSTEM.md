# Design system

Phase 02 establishes a reusable Compose system for an elderly Vietnamese audience. The visual direction is premium banking-inspired: deep navy and ocean blue, clean white surfaces, restrained contrast, generous whitespace and clear hierarchy. It is visual language only; no banking, payment or messaging behavior is included.

## Tokens

`LoanRemindTokens` in `core/ui/theme/Theme.kt` is the source of truth for the palette: deep navy `#102D46`, primary blue `#125C91`, ocean blue `#3989B7`, ice blue `#EAF3FA`, background `#F5F7FA`, surface `#FFFFFF`, primary text `#14283D`, secondary text `#536779`, border `#DCE5ED`, success `#16794B`, warning `#B45309` and error `#B42318`.

Typography uses system Roboto with larger defaults: screen titles 28sp, section titles 20–22sp, body 18sp, secondary text 16sp, financial values 30sp and primary actions 18sp. The theme keeps line heights explicit for readability and supports Android font scaling by avoiding clipped fixed-height text containers.

Use 8dp spacing increments, 16dp button corners, 20dp cards and 48dp minimum touch targets. Primary buttons are 56dp high. Choose materials by function: solid surfaces for sensitive financial content and message previews, clear glass for lightweight controls, frosted glass for navigation and feedback, tinted glass for contextual summaries, and deep glass only for the main focal summary. Gradients and animations are intentionally restrained.

## Components

`core/ui/DesignSystem.kt` provides:

- `PrimaryActionButton`, `SecondaryActionButton`
- `GlassIconButton`, `SearchField`, `DateSelector`, `SelectionControl`
- `ScreenHeader`, `MonthlySummaryCard`, `FinancialAmount`, `BorrowerCard`
- `MessagePreviewSurface`, `FeedbackSurface`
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

## Figma parity and Compose implementation

The shared Compose system now follows the editable Figma source at `https://www.figma.com/design/4r69B28oj1iuqFlBRyh3T4`:

- Background: pale sea-glass `#E8F4F5`; cards use `#F8FCFB` with controlled alpha so adjacent surfaces remain distinguishable.
- Focal surfaces: deep teal `#2C6874`; primary actions: `#138B8D`; success/warning states use mint/orange surfaces with text labels, never color alone.
- `LiquidGlass` adds layered optical wash, directional edge highlight, pressed elevation and controlled opacity. It is an API-compatible Compose fallback: it does not claim backdrop diffusion where the platform cannot provide it.
- Shared buttons, icon buttons, cards, message previews, review cards, feedback surfaces and bottom navigation now use the same material family and minimum 48dp interaction targets.
- Press feedback uses short shared animation tokens (`120ms` press, `220ms` surface response, `320ms` screen response). Motion remains limited to key surfaces and should be disabled/reduced for an accessibility-aware reduced-motion preference when that preference is wired into the app shell.
- The Android implementation uses Be Vietnam Pro-compatible sizing/line-height constraints but currently falls back to the platform sans family because no bundled font asset is present in the repository.

The Figma design includes native GLASS/refraction and an animated specular sweep. Compose currently reproduces the optical hierarchy with layered highlights, edge strokes, elevation and pressed-state animation; true system backdrop diffusion remains a platform-dependent follow-up and must not be approximated by blurring foreground content.
