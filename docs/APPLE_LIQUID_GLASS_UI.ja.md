# Reweath — Apple Liquid Glass adaptation (UI pass 1)

## Scope

Native Android Jetpack Compose implementation. The reference Swift files identify iOS 26 sample behavior; this is an iOS 27-inspired direction based on verified Apple Liquid Glass guidance, not an assertion of iOS 27 pixel parity or private Apple rendering constants. Preserve weather APIs, data, existing navigation actions, settings, localization, and restored sky rendering. No Swift code or Apple proprietary assets are imported.

## Sources and application

All eight GetStream examples were read. Their intent informs the following mapping (not a claim of exact Apple framework equivalence).

| Reference | Application | Status |
| --- | --- | --- |
| [Jello](https://github.com/GetStream/awesome-liquid-glass/blob/main/SwiftFiles/LiquidGlassJello.swift) | Responsive control sizes and press feedback; bounded spring scale, no delayed artificial bounce | Implemented for existing toolbar click modifier; sample uses standard controls, not a custom jello shader |
| [TabBar](https://github.com/GetStream/awesome-liquid-glass/blob/main/SwiftFiles/LiquidGlassTabBar.swift) | Clear navigation/selection separation; hourly selection remains inside content, not a tab bar | Selection simplified; no new tab destinations |
| [HContainer](https://github.com/GetStream/awesome-liquid-glass/blob/main/SwiftFiles/LiquidGlassHContainer.swift) | Single grouped capsule with shared backdrop | Implemented in existing toolbar |
| [Menu](https://github.com/GetStream/awesome-liquid-glass/blob/main/SwiftFiles/LiquidGlassMenu.swift) | Existing city search and saved-city overlays use readable standard material | Border and tint simplified; no new menu system |
| [RoundedFloating](https://github.com/GetStream/awesome-liquid-glass/blob/main/SwiftFiles/LiquidGlassRoundedFloating.swift) | Independent round settings control | Implemented; no actual metaball union yet |
| [CustomGlassEffect](https://github.com/GetStream/awesome-liquid-glass/blob/main/SwiftFiles/CustomGlassEffect.swift) | Shared backdrop and existing keyboard/navigation insets | Existing insets preserved; shallow navigation lens |
| [PlayButton](https://github.com/GetStream/awesome-liquid-glass/blob/main/SwiftFiles/LiquidGlassPlayButton.swift) | Radar playback icon transitions | Next pass; no radar changes in this commit |
| [ToolbarItems](https://github.com/GetStream/awesome-liquid-glass/blob/main/SwiftFiles/LiquidGlassToolbarItems.swift) | Related actions in one capsule, independent settings button | Implemented for phone home toolbar |

Apple official references:

- [HIG: Materials](https://developer.apple.com/design/human-interface-guidelines/materials) — separate functional glass from content.
- [HIG: Color](https://developer.apple.com/design/human-interface-guidelines/color) — use restrained emphasis, adapt to content.
- [HIG: Toolbars](https://developer.apple.com/design/human-interface-guidelines/toolbars) — group related actions, avoid crowding.
- [HIG: Tab bars](https://developer.apple.com/design/human-interface-guidelines/tab-bars) — navigation, not arbitrary actions.
- [HIG: Search fields](https://developer.apple.com/design/human-interface-guidelines/search-fields) — search in the existing toolbar suits location lookup.
- [Adopting Liquid Glass](https://developer.apple.com/documentation/technologyoverviews/adopting-liquid-glass) — accessibility and restraint.
- [Applying Liquid Glass to custom views](https://developer.apple.com/documentation/swiftui/applying-liquid-glass-to-custom-views) — shared geometry and transitions.
- [Meet Liquid Glass, WWDC25](https://developer.apple.com/videos/play/wwdc2025/219/) — lensing and interaction.
- [Landmarks sample](https://developer.apple.com/documentation/swiftui/landmarks-building-an-app-with-liquid-glass) — grouped toolbar and geometry-based transitions.

## Android-specific tokens and behavior

- 24dp forecast card radius, 16dp screen inset; 56dp floating toolbar height, 48dp compact control, 4dp inset, 8dp spacing between control groups.
- Standard content uses Haze diffusion when enabled and available. Only navigation opts in to lensing on API 33+ with registered backdrop. Keep the existing frosted-glass toggle and opacity preference. Tints are deliberately restrained. No weather-gradient changes.
- The toolbar uses one animated progress value to calculate complementary inner widths, bounded by the measured space. Its original three modes and callbacks are retained. Tap feedback follows actual press state.
- Hourly cells have no individual opaque tile; selected cells use a subtle neutral fill with selection semantics. Forecast text and numerical data remain unchanged. Weekly graph, temperatures and precipitation colors remain configurable.
- Header expands to 288dp and collapses to 78dp, synchronized with the home scroll spacer. 104sp hero temperature retained, secondary text reduced. These are Reweath design values, not Apple measurements.

## Verification and next steps

CI: architecture verification, build both flavors, regression tests and lint. New regression test for role selection. On-device validation still required: contrast on bright and dark skies, reduced motion, large font, RTL, small screens, tablet, IME, TalkBack, menu selection, scroll and radar playback. Current phase does not implement actual shape union, global tab navigation, or iOS-specific SF Symbols. Continue with detail, radar playback and settings after visual/device review.

## Phase 3.2 / 3.3 — coordinated interaction and cross-screen design

- Shared toolbar width budget: settings slot, gap and main surface use one animated progress; no independently overshooting width. Search and city-list overlays are bounded by available height. Continuous rounded capsule geometry and neutral tint animate across modes; the renderer supports rounded-rectangle SDF only, so this is coordinated geometric merging/separation, not native SwiftUI metaball union.
- Radar playback: fixed-size 160ms play/pause symbol crossfade, gentle grouped-control emphasis, neutral layer/time/recenter buttons, and 48dp preview playback target. The map uses a readable standard surface instead of pretending to refract a native map surface. Existing timestamps, legends, map layers and sources are retained.
- Shared 48dp circular back control for weather detail, hourly, weekly, wind, settings and language selection. Consistent content radius/spacing and restrained typography, grouped settings rows, compact icon treatments and small-screen sheet scrolling. Tablet rail and drawer use neutral materials; existing selection accent remains.
- Preserve atmospheric renderers, weather gradients, preferences, weather data and module graph. Device-specific rear displays, Daydream, widgets, system dialogs and configurable bento shapes retain their specialized layouts.
- Regression checks: width-budget invariants across 606 width/progress combinations plus endpoint and invalid-input tests. Android CI and real-device accessibility/contrast/IME and animation checks remain required. Phase 3.4 can add a true arbitrary-shape SDF union renderer only after GPU validation.
- Official design sources: [Materials](https://developer.apple.com/design/human-interface-guidelines/materials), [Toolbars](https://developer.apple.com/design/human-interface-guidelines/toolbars), [Layout](https://developer.apple.com/design/human-interface-guidelines/layout), [Color](https://developer.apple.com/design/human-interface-guidelines/color), [Liquid Glass](https://developer.apple.com/documentation/TechnologyOverviews/liquid-glass).
