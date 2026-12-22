# ZaxeBuilder (`com.zaxe.builder`) - Core Rules & Design System

## 1. Zero AI-Slop Policy
- **No Cheap Neon Purple Gradients**: Strictly forbid generic `#6200ee` or saturated neon gradients. Our visual identity is rooted in deep obsidian, titanium slate, frosted glass, and ultra-refined amber/emerald/cyan micro-accents.
- **No Fake/Mock Data Without Purpose**: Every component must be structurally sound and production-ready.
- **No Robotic Copy**: UI copy must sound like professional native developer tools (e.g. Xcode, JetBrains, GitHub Mobile).
- **Edge-to-Edge & Haptics**: Full edge-to-edge support (`enableEdgeToEdge()`), system bar transparency, and crisp haptic feedback (`HapticFeedbackType`) on every interactive touch.

## 2. Real Liquid Glass Engine (`chrisbanes/haze` 2.2.0)
- Use `dev.chrisbanes.haze:haze:2.2.0`, `haze-blur`, `haze-glass`, and `haze-glass-material3`.
- Apply `hazeGlass` with `ContinuousRoundedCornerShape`, subtle `rimHighlight`, and `hazeGlassContainer` for all floating headers, cards, navigation rails, and bottom sheets.

## 3. Anti-Crash Rules
- **Foreground Services**: Always call `ServiceCompat.startForeground(...)` immediately inside any Foreground Service `onStartCommand` (within 5 seconds on Android 12+) to prevent `ForegroundServiceDidNotStartInTimeException`.
- **String Safety**: Always bounds-check string slicing, substring indices, and regex captures to prevent `StringIndexOutOfBoundsException`.
- **Coroutines & Lifecycle**: Always scope background jobs properly with `viewModelScope` or structured concurrency with appropriate dispatchers (`Dispatchers.IO`).
