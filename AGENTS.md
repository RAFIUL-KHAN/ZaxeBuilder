# ZaxeBuilder - Architectural Rules & Protected Paths

## 1. Modular Package Structure under `app/src/main/java/com/zaxe/builder/`
- `core/designsystem/`: Liquid Glass theme, Haze 2.2.0 glass tokens, colors, typography.
- `core/rules/`: Core rules injector & protected-path guard.
- `feature/chat/`: Gemini-style clean chat & live agent ticker.
- `feature/projects/`: Project selector, templates & visual diff cards.
- `feature/router/`: Super-Token multi-key pool, viral gateway importer, High/Med/Low effort lock, remote models.json sync.
- `feature/engine/`: Hidden Linux/Termux bridge, live terminal dock, on-demand MCP manager.
- `feature/narrator/`: Live progress observer, mid-task pause & idea injection.
- `feature/build/`: One-tap GitHub Actions build + private repo lock engine.

## 2. Protected Paths & Core Rules Injector
- `core/rules/` ensures that any automated generation or code edits respect project constraints, never overwrite signed keystores, and adhere to strict safety guardrails.
