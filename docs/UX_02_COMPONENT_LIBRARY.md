# UX-02 — Premium shared component library

UX-02 consolidates shared Compose components without changing feature-screen layout or business contracts.

## Material assignment

| Component | Material | Rationale |
| --- | --- | --- |
| Floating navigation | Frosted Glass | Persistent but visually quiet surface over the app environment |
| Primary action | Solid primary | Highest clarity and dependable touch target |
| Secondary action | Outlined solid | Recovery/secondary action without competing with the primary |
| Icon button, date selector | Clear Glass | Lightweight controls with optical affordance |
| Contextual summary | Tinted/Deep Glass | Hierarchy and focal importance |
| Financial input, message preview | Solid Surface | Sharp text, maximum contrast, no decorative diffusion |
| Feedback/loading/error | Frosted Glass | Temporary status layer with readable accent and text |

## Interaction and accessibility

`LiquidGlass` supplies pressed elevation/rim changes when used as an interactive surface. Standard Material buttons retain their native pressed, disabled, and ripple semantics. Selection controls expose a large row target and pair state with labels; no state relies on color alone. Search/date controls retain 48dp-or-greater touch targets and body text sizing from the base system.

## State coverage

`ComponentLibraryStatesPreview` covers normal, pressed-capable, selected, disabled, loading, warning, success, and error states. `LiquidGlassMaterialLabPreview` remains the material-only visual checkpoint from UX-01.

## Review boundary

The library is ready for screen-level review but this session does not redesign or migrate every feature screen. No new dependency, shader, data source, or business behavior was added.

