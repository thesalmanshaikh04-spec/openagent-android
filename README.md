
<div align="center">

<img src="logo.png" width="160" alt="OpenAgent logo" />

# OpenAgent

### Local-first AI assistant for Android

[![License: MIT](https://img.shields.io/badge/License-MIT-8D6B94.svg?style=flat-square)](LICENSE)
[![Version](https://img.shields.io/badge/version-2.0.0-B185A7.svg?style=flat-square)](#changelog)
[![Platform](https://img.shields.io/badge/platform-Android%2015+-C3A29E.svg?style=flat-square)](#build-configuration)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF.svg?style=flat-square)](#tech-stack)
[![Privacy](https://img.shields.io/badge/privacy-local--first-7A9B7E.svg?style=flat-square)](docs/PRIVACY.md)

</div>

---

> **No login. No cloud account. No telemetry.** All data stays on your device. Plug in your own LLM, search, voice, and MCP APIs — your conversations never touch a server you don't control.

**Current version: 2.0.0** — see the [Changelog](#changelog).

---

## Get started

| Want to… | Link |
|---|---|
| 📥 **Build from source** | See [Getting Started](#getting-started) below |
| 🔒 **Read the privacy policy** | https://tanvirturja.github.io/openagent-android/PRIVACY/ |
| 📦 **Install debug APK** | `adb install -r app/build/outputs/apk/debug/app-debug.apk` |
| 🚀 **Cut a Play Store release** | [RELEASE.md](RELEASE.md) |
| 🧪 **Run the test suite** | [Testing](#testing) — 127 unit tests |
| 🎨 **Audit the design system** | [Atelier Editorial palette](#design--atelier-editorial) below |

---

## Core principles

- **No login required** — open the app and start chatting
- **No developer server** — your data never touches our infrastructure
- **User-controlled providers** — plug in OpenAI, Anthropic, Gemini, Ollama, or any compatible API
- **Fully local** — chats, files, workspaces, settings all stored on device
- **Open source** — clean modular codebase, MIT licensed, designed for auditability

---

## What's new in 2.0.0

- **🎨 New "Atelier Editorial" design** — warm mauve-on-cream palette replaces the cold dark-tech look. Even the dark theme is warm (deep aubergine, no cold blues). [See below](#design--atelier-editorial).
- **🔍 Free out-of-the-box search** — DuckDuckGo provider works with zero configuration, no API key required. Default fallback for first-launch users.
- **🏆 Result ranking & deduplication** — title-match, snippet quality, domain authority, recency, and news-quality scoring across every search provider. Same-page-from-different-URLs collisions are collapsed.
- **🛡️ SafeSearch** — user-level preference plumbed through SearXng, Brave, SerpApi, and DuckDuckGo.
- **🔒 SSRF guard** — all webpage fetches blocked from hitting private IPs, loopback, link-local addresses, cloud metadata endpoints (`169.254.169.254`, `metadata.google.internal`), and internal TLDs (`.local`, `.internal`, `.lan`, `.intranet`). Redirect chains re-checked at every hop.
- **📰 Structured content extraction** — OG images, lists, tables, code blocks, JS-framework hints, meta description/keywords parsed from every fetched page.
- **🔬 Deep research bug fixes** — synthesized summaries now persist across process death; real fetched page content is stored and fed into the LLM synthesis prompt (previously discarded in favor of a fake URI); dead enum states (`GENERATING_QUERIES`, `EXTRACTING`) now wired into the pipeline.
- **🔧 18 built-in tools** (up from 11) — added `note_update`, `note_delete`, `file_read`, `file_write`, `schedule_update`, `schedule_delete`, and `trigger_research`.
- **🔌 MCP protocol bump** — `2024-11-05` → `2025-06-18` (newest stable). Multi-server connection manager, `ping` heartbeat with exponential backoff reconnect, `prompts/list` + `prompts/get` support, tool-schema sanitization (12 params / 40 chars / 300 total chars cap).
- **📝 Compose markdown renderer** — full support for headings, bold/italic/strikethrough, inline code, fenced code blocks, blockquotes, ordered/unordered lists, links, autolinks, horizontal rules, with backslash escapes. Custom `MarkdownText` composable in `:core:markdown`.
- **📊 Research report UI** — gradient hero header with source-count metrics, animated phase stepper, share via Android `ACTION_SEND` (drops markdown-formatted report into any app).
- **🔐 Data safety** — Android 14+ `READ_MEDIA_VISUAL_USER_SELECTED` permission; explicit `data_extraction_rules.xml` excluding all data from cloud backup and device transfer.

---

## Design — Atelier Editorial

OpenAgent wears a warm, sophisticated palette built around five brand hues. The aesthetic is **"Atelier Editorial"** — like reading a beautifully printed book in a sunlit library. Every surface feels like fine paper; every accent feels considered.

| Hex | Name | Role |
|---|---|---|
| `#8D6B94` | **Deep Mauve** | Primary brand, CTAs, hero accents |
| `#B185A7` | Medium Mauve | Gradient partner, secondary actions |
| `#C3A29E` | Taupe | Warm neutral bridge, tertiary surfaces |
| `#E8DBC5` | Cream | Elevated cards, paper-like surfaces |
| `#FFF4E9` | Paper | The canvas — app background |

Plus derived supporting colors:

| Hex | Name | Role |
|---|---|---|
| `#2D1F33` | Ink Aubergine | Primary text (warm dark, not cold black) |
| `#1F1521` | Midnight Aubergine | Dark-theme background (warm dark, no cold blues) |
| `#7A9B7E` | Sage Leaf | Success states (complements mauve) |
| `#C5654D` | Terracotta | Error states (warm red) |
| `#D4A574` | Amber | Warning states |

**Typography:** Outfit (geometric sans) tuned for editorial feel — aggressive negative letter-spacing on display sizes (-0.5sp), dramatic weight contrast (ExtraBold display vs Normal body), generous line heights on cream backgrounds. JetBrains Mono for code.

The full palette, typography, motion tokens, and gradient brushes live in [`core/designsystem/src/main/java/.../theme/`](core/designsystem/src/main/java/com/tanvirts/turja/openagent/core/designsystem/theme/).

---

## Features

### Chat
Multi-session conversations with streaming responses, full markdown rendering (headings, bold, lists, code blocks, links, blockquotes), edit/retry/branch, file attachments, tool execution, conversation search/filter/pin.

### Voice
Push-to-talk and continuous modes with STT/TTS abstraction, real-time waveform visualization (mauve-on-deep-mauve), barge-in support, session management.

### Research
Deep research pipeline: search → fetch → extract → chunk → rank → summarize → cite. Animated progress stepper, source selection with full content viewer, re-research and re-synthesize, hero header + shareable markdown report via Android share sheet.

### Workspaces
Isolated projects with separate chats, notes, files, prompts, schedules, and tool permissions. File browser with MIME-colored icons, note editor with tags, document viewer with chunked content.

### File Management
Cross-workspace file browser with search, filter, delete. Import via system document picker supporting PDF/TXT/MD/DOCX/CSV/JSON/images — extract text, chunk, and ask questions.

### Tools & MCP
**18 built-in tools** (calculator, datetime, web search, web fetch, notes CRUD, file read/write, schedule CRUD, workspace search, trigger_research). **MCP client** connects to multiple external tool servers via WebSocket JSON-RPC 2.0 (protocol `2025-06-18`) with multi-server aggregation, heartbeat-driven auto-reconnect, prompts support, and per-workspace permission controls.

### Scheduler
Recurring background jobs via WorkManager — automated summaries, research runs, prompt execution, and MCP calls with run history and status tracking.

### Settings
Centralized hub for appearance, chat, voice, search (incl. SafeSearch), and research preferences. Provider profile CRUD, MCP server management with inline toggle/delete.

## Screens

| Screen | Description |
|--------|-------------|
| **Onboarding** | 5-step guided setup — provider selection, API key, model config |
| **Home Dashboard** | Greeting, quick actions, recent chats, workspaces overview, provider status |
| **Chat** | Conversation list with search/filter → streaming chat detail with tool calls |
| **Voice** | Session list → real-time STT with live waveform → LLM streaming → TTS playback |
| **Research** | Session list → pipeline with animated progress → hero header → markdown report → source viewer |
| **Workspace** | File browser, note editor, document viewer |
| **Files** | Cross-workspace file browser with import |
| **Scheduler** | Job list with search/filter → job detail with run history |
| **Settings** | Preferences hub, provider profiles, MCP servers, SafeSearch |

## Supported Providers

### LLM
OpenAI-compatible, Anthropic Claude, Google Gemini, Ollama Remote, Custom REST

### Search
**DuckDuckGo (Free, no key — default)**, Tavily, Brave Search, SerpAPI, SearxNG, Custom

### Speech
Android Local STT/TTS, Whisper API, Deepgram STT, Cloud TTS

## Tech Stack

| Category | Technology |
|----------|------------|
| Language | Kotlin 2.0.21 |
| UI | Jetpack Compose + Material 3 (Outfit + JetBrains Mono) |
| Architecture | MVVM + Clean Architecture + Unidirectional Data Flow |
| DI | Hilt 2.53.1 |
| Database | Room 2.6.1 (19 entities, v2 schema) |
| Preferences | DataStore Preferences 1.1.1 |
| Navigation | Navigation Compose 2.8.5 (type-safe routes) |
| Networking | OkHttp 4.12.0 / Retrofit 2.11.0 / SSE |
| Serialization | kotlinx.serialization 1.7.3 |
| Async | Coroutines 1.9.0 + Flow |
| Images | Coil 2.7.0 |
| Media | Media3/ExoPlayer 1.5.1 |
| Background | WorkManager 2.10.0 |
| Lifecycle | Lifecycle 2.8.7 |
| Parsing | Jsoup 1.18.1, exp4j 0.4.8 |
| Markdown | JetBrains Markdown 0.7.3 + custom Compose renderer |
| Security | Android Keystore (AES-GCM encryption) |

## Project Structure

```
openagent-android/                   (45 modules)
  app/                               # Application module — DI wiring, NavHost, bottom nav

  core/
    common/                          # Base classes, Result wrapper, dispatchers
    designsystem/                    # Theme, typography, motion tokens, reusable components
    model/                           # Shared domain models
    database/                        # Room entities, DAOs, migrations (v1→v2)
    datastore/                       # Preferences, settings (incl. SafeSearch)
    network/                         # OkHttp/Retrofit base, SSE, interceptors, HtmlContentFetcher, SsrfGuard
    security/                        # Keystore encryption, secret management
    markdown/                        # Compose markdown renderer + heading extractor
    files/                           # File import, text extraction, chunking
    ai/                              # AI provider interfaces & DTOs
    tools/                           # Tool registry & 18 built-in tools
    mcp/                             # MCP client (protocol 2025-06-18), manager, heartbeat, sanitizer
    testing/                         # Test utilities, fakes

  feature/
    onboarding/                      # Welcome, privacy, quick setup
    home/                            # Dashboard
    chat/                            # Chat list & detail
    voice/                           # Voice assistant
    research/                        # Deep research + hero header + report UI + source viewer
    workspace/                       # Workspace management
    files/                           # Cross-workspace file browser & import
    scheduler/                       # Job scheduling
    settings/                        # All settings screens

  provider/
    api/                             # Provider interface definitions
    openai/                          # OpenAI-compatible adapter
    anthropic/                       # Claude adapter
    gemini/                          # Gemini adapter
    ollama/                          # Ollama remote adapter
    custom/                          # Custom REST adapter

  search/
    api/                             # Search interface + SafeSearch enum
    tavily/                          # Tavily adapter
    brave/                           # Brave Search adapter
    serpapi/                         # SerpAPI adapter
    searxng/                         # SearxNG adapter
    custom/                          # Custom search adapter
    duckduckgo/                      # Free DDG provider (default fallback)
    ranking/                         # Pure-JVM ranker, dedup, scoring components

  speech/
    api/                             # Speech interface
    local/                           # Android local STT/TTS
    deepgram/                        # Deepgram STT
    whisper/                         # Whisper API
    tts_local/                       # Local TTS engine
    tts_cloud/                       # Cloud TTS
```

## Architecture

```
┌─────────────────────────────────────────────────────────┐
│  UI Layer — Composables, ViewModels, UI State/Events    │
├─────────────────────────────────────────────────────────┤
│  Domain Layer — Use Cases, Policies, Tool Registry      │
├─────────────────────────────────────────────────────────┤
│  Data Layer — Repositories, DAOs, APIs, Mappers         │
├─────────────────────────────────────────────────────────┤
│  Provider Layer — Pluggable LLM, Search, Speech backends│
└─────────────────────────────────────────────────────────┘

Delegating Provider Pattern:
  AppProviderModule binds interfaces to delegating implementations
  → DelegatingSearchProvider applies SearchRanker + dedup + SafeSearch
  → DelegatingSttProvider, DelegatingTtsProvider
  → LlmProviderFactory caches active provider, maps to concrete adapter
  → Runtime switching via DataStore preferences
```

- Provider modules are never called directly by UI
- Every screen handles: loading, empty, success, error, offline, permission-denied states
- Job-managed Flow observation for lifecycle-safe reactive data in ViewModels
- Bottom navigation with 5 tabs (Home, Chat, Voice, Research, Settings) and animated show/hide

## Testing

127 unit tests + 1 instrumented migration test across:

| Module | Tests | Covers |
|---|---|---|
| `:search:duckduckgo` | 22 | DDG redirect resolver, HTML mapper |
| `:search:ranking` | 30 | Ranker, URL normalizer, 4 scoring components |
| `:core:network` | 31 | SSRF guard, structured-data extractor |
| `:core:markdown` | 37 | Parser, inline formatter, heading extractor |
| `:core:mcp` | 7 | Schema sanitizer |
| `:core:database` | 1 (instrumented) | v1→v2 migration |

```bash
./gradlew testDebugUnitTest              # all unit tests
./gradlew connectedDebugAndroidTest      # instrumented (requires device)
```

## Security

- API keys encrypted locally via Android Keystore-backed AES-GCM
- No analytics SDK, no crash reporter, no tracking
- No cleartext HTTP by default (`network_security_config.xml`)
- Sensitive fields redacted from logs
- `android:allowBackup="false"` + `data_extraction_rules.xml` excluding all domains from cloud backup and device transfer
- Webpage fetches blocked from private IPs, loopback, link-local, cloud metadata endpoints (SSRF guard)
- DuckDuckGo redirect unwrapping uses strict host check to defeat lookalike-domain attacks

## Privacy

OpenAgent is **local-first**. The app:

- Stores all user data (chats, research, files, notes, API keys) on-device
- Encrypts API keys with AES-GCM via Android Keystore
- Makes network calls **only** to user-configured providers (LLM / search / speech / MCP)
- Uses DuckDuckGo as the default search provider (no key required) — see [DuckDuckGo's privacy policy](https://duckduckgo.com/privacy)
- Does **not** collect, transmit, or sell any user data to the developer
- Does **not** include any analytics, telemetry, or crash reporting SDK
- Does **not** back up any data to Google cloud backup or device-to-device transfer

Full privacy policy: [`docs/PRIVACY.md`](docs/PRIVACY.md)

## Getting Started

### Prerequisites
- Android Studio Ladybug or later
- JDK 17+
- Android SDK 35+

### Build from source
```bash
git clone https://github.com/TanvirTurja/openagent-android.git
cd openagent-android

# Debug build (no signing required)
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Release build (see RELEASE.md for signing setup)
./gradlew assembleRelease
./gradlew bundleRelease    # generates Play Store .aab
```

> **Windows note:** if `./gradlew` fails with `UnsupportedClassVersionError`, set `JAVA_HOME` to Android Studio's bundled JDK:
> ```bash
> export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"
> ```

## Build Configuration

| Property | Value |
|----------|-------|
| Application ID | `com.tanvirts.turja.openagent` |
| Version | 2.0.0 (versionCode 2) |
| minSdk | 26 (Android 8.0) |
| targetSdk | 35 (Android 15) |
| compileSdk | 35 |
| Gradle | 8.11.1 |
| AGP | 8.7.3 |
| Kotlin | 2.0.21 |
| KSP | 2.0.21-1.0.28 |
| Compose BOM | 2024.12.01 |

## Documentation

| Doc | What it covers |
|---|---|
| [**Privacy Policy**](https://tanvirturja.github.io/openagent-android/PRIVACY/) | 🌐 Live HTML — what data stays on device, what leaves to your providers, security practices |
| [`docs/PRIVACY.md`](docs/PRIVACY.md) | Markdown source of the privacy policy |
| [`PLAN.md`](PLAN.md) | 10-phase Odysseus port roadmap (reference) |
| [`QA.md`](QA.md) | Release QA checklist + 50+ item on-device test matrix + debug playbook |
| [`RELEASE.md`](RELEASE.md) | Step-by-step Play Store release guide (keystore, AAB, signing, rollout) |
| [`LICENSE`](LICENSE) | MIT License |

## Changelog

### v2.0.0 (2026-07-18)
- DuckDuckGo free search provider (zero-config default)
- Search ranking, deduplication, SafeSearch plumbing across all providers
- SSRF guard + structured content extraction in shared `HtmlContentFetcher`
- Deep research bug fixes (summary persists, real fetched content used in synthesis)
- 7 new built-in tools (notes/files/schedules CRUD + trigger_research)
- MCP protocol bump to 2025-06-18 + multi-server manager + heartbeat + prompts
- Compose markdown renderer (fills `:core:markdown`)
- Research report UI (hero header, animated stepper, share via ACTION_SEND)
- Android 14+ photo access permission + explicit backup exclusion rules
- Expanded ProGuard keep rules
- 127 unit tests across 5 modules

### v1.0.0
- Initial release: chat, voice, research, workspaces, files, scheduler, settings
- 27 type-safe navigation routes across 9 feature graphs
- 5 LLM provider adapters, 5 search adapters, 4 speech adapters
- 11 built-in tools + MCP client (protocol 2024-11-05)
- Room v1 schema (18 entities)

## License

Released under the **MIT License** — see [`LICENSE`](LICENSE). Open source, free to use, modify, and distribute. Attribution appreciated but not required.

