# UX-01 — Liquid Glass material lab

## Scope

UX-01 prototypes optical material engineering only. The prototype is isolated to `DesignSystemPreview.kt`; it is not connected to navigation and is not applied globally.

## Material model

`LiquidGlass` combines a controlled tint gradient, a translucent inner veil, clipped geometry, directional specular reflection, a rim stroke, and ambient/spot elevation. `Clear`, `Frosted`, `Tinted`, and `Deep` variants are exposed through `GlassVariant`. `Solid Surface` remains the readability-first option for sensitive financial content and inputs.

Interactive instances can pass `onClick`. Pressed state reduces elevation and increases rim/specular contrast. This keeps interaction feedback purposeful without continuous animation or haptics.

## Backdrop diffusion decision

Android 12+ `RenderEffect` was evaluated as a possible implementation path. A public Compose modifier can blur the layer it renders, but that is content blur, not true backdrop capture. The current prototype therefore does not claim to implement backdrop blur and does not add a misleading blur effect. A future implementation may use a maintained capture/rendering solution only after verifying license, API behavior, memory cost, and visual output on representative devices.

## Compatibility and performance

- Uses stable Compose drawing, clipping, gradients, and `graphicsLayer`-backed elevation; minimum API remains 26.
- No new dependency or shader is introduced in UX-01.
- The lab uses a small number of static draw passes. Avoid using large blurred bitmaps or per-frame shader work in production surfaces.
- The fallback remains deterministic on older devices: tint, reflection, rim, and shadow preserve hierarchy without requiring GPU-specific APIs.
- Visual review still requires a preview-capable IDE or physical/emulated device; this environment cannot render Compose previews or run an Android emulator.

## Review checkpoint

The development-only lab renders Clear Glass, Frosted Glass, Tinted Glass, Deep Glass, and Solid Surface over a controlled cool-blue environment. Two refinement passes were made in code: first the layered material/tint structure, then optical rim/reflection and pressed-state treatment. Global application is intentionally deferred until visual review.

