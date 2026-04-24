# OpenAgent Android

A production-grade, fully open-source Android AI assistant app. No login, no cloud account, no developer backend. All data stays local on device. Connect directly to your own LLM, search, voice, and MCP APIs.

## Core Principles

- **No login required** — open the app and start chatting
- **No developer server** — your data never touches our infrastructure
- **User-controlled providers** — plug in OpenAI, Anthropic, Gemini, Ollama, or any compatible API
- **Fully local** — chats, files, workspaces, settings all stored on device
- **Open source** — clean modular codebase, GitHub-ready

## Features

### Chat
Multi-session conversations with streaming responses, markdown rendering, code blocks, edit/retry/branch, file attachments, tool execution, and conversation search/filter/pin.

### Voice
Push-to-talk and continuous mode with STT/TTS abstraction, real-time waveform visualization, barge-in support, and session management.

### Research
Deep research pipeline: search → fetch → extract → chunk → rank → summarize → cite. 4-phase animated progress, source selection with content viewer, re-research and re-synthesize capabilities.

### Workspaces
Isolated projects with separate chats, notes, files, prompts, schedules, and tool permissions. File browser with MIME-colored icons, note editor with tags, document viewer with chunked content.

### File Management
Cross-workspace file browser with search, filter, and delete. Import via system document picker supporting PDF/TXT/MD/DOCX/CSV/JSON/images — extract text, chunk, and ask questions.

### Tools & MCP
11 built-in tools (calculator, datetime, search, file ops, scheduling, notes). MCP client connects to external tool servers via WebSocket JSON-RPC 2.0 with per-workspace permission controls.

### Scheduler
Recurring background jobs via WorkManager — automated summaries, research runs, prompt execution, and MCP calls with run history and status tracking.

### Settings
Centralized hub for appearance, chat, voice, and research preferences. Provider profile CRUD, MCP server management with inline toggle/delete.

## Screens

| Screen | Description |
|--------|-------------|
| **Onboarding** | 5-step guided setup — provider selection, API key, model config |
| **Home Dashboard** | Greeting, quick actions, recent chats, workspaces overview, provider status |
| **Chat** | Conversation list with search/filter → streaming chat detail with tool calls |
| **Voice** | Session list → real-time STT with live waveform → LLM streaming → TTS playback |
| **Research** | Session list → 4-phase pipeline with animated progress → source viewer |
| **Workspace** | File browser, note editor, document viewer |
| **Files** | Cross-workspace file browser with import |
| **Scheduler** | Job list with search/filter → job detail with run history |
| **Settings** | Preferences hub, provider profiles, MCP servers |

## Supported Providers

### LLM
OpenAI-compatible, Anthropic Claude, Google Gemini, Ollama Remote, Custom REST

### Search
Tavily, Brave Search, SerpAPI, SearxNG, Custom

### Speech
Android Local STT/TTS, Whisper API, Deepgram STT, Cloud TTS

## Tech Stack

| Category | Technology |
|----------|------------|
| Language | Kotlin 2.0.21 |
| UI | Jetpack Compose + Material 3 (Outfit + JetBrains Mono) |
| Architecture | MVVM + Clean Architecture + Unidirectional Data Flow |
| DI | Hilt 2.53.1 |
| Database | Room 2.6.1 |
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
| Markdown | JetBrains Markdown 0.25.0 |
| Security | Android Keystore (AES-GCM encryption) |

## Project Structure

```
openagent-android/                   (40 modules)
  app/                               # Application module — DI wiring, NavHost, bottom nav

  core/
    common/                          # Base classes, Result wrapper, dispatchers
    designsystem/                    # Theme, typography, reusable components
    model/                           # Shared domain models
    database/                        # Room entities, DAOs, migrations
    datastore/                       # Preferences, settings
    network/                         # OkHttp/Retrofit base, SSE, interceptors
    security/                        # Keystore encryption, secret management
    markdown/                        # Markdown rendering
    files/                           # File import, text extraction, chunking
    ai/                              # AI provider interfaces & DTOs
    tools/                           # Tool registry & built-in tools
    mcp/                             # MCP client module
    testing/                         # Test utilities, fakes

  feature/
    onboarding/                      # Welcome, privacy, quick setup
    home/                            # Dashboard
    chat/                            # Chat list & detail
    voice/                           # Voice assistant
    research/                        # Deep research + source viewer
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
    api/                             # Search interface
    tavily/                          # Tavily adapter
    brave/                           # Brave Search adapter
    serpapi/                         # SerpAPI adapter
    searxng/                         # SearxNG adapter
    custom/                          # Custom search adapter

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
  → DelegatingSearchProvider, DelegatingSttProvider, DelegatingTtsProvider
  → LlmProviderFactory caches active provider, maps to concrete adapter
  → Runtime switching via DataStore preferences
```

- Provider modules are never called directly by UI
- Every screen handles: loading, empty, success, error, offline, permission-denied states
- Job-managed Flow observation for lifecycle-safe reactive data in ViewModels
- Bottom navigation with 5 tabs (Home, Chat, Voice, Research, Settings) and animated show/hide

## Navigation

27 type-safe routes across 9 feature graphs:

```
OnboardingRoute → HomeRoute
HomeRoute → Chat / Voice / Research / Workspace / Files / Settings / Scheduler
ConversationListRoute → ChatDetailRoute(conversationId)
VoiceChatRoute → VoiceSessionRoute(conversationId)
ResearchListRoute → ResearchSessionRoute(sessionId) → SourceViewerRoute(sourceId)
WorkspaceDetailRoute(workspaceId) → NoteEditor / DocumentViewer
SchedulerListRoute → SchedulerDetailRoute(jobId)
SettingsHubRoute → ProviderList → ProviderEdit / McpServerList → McpServerEdit
FileListRoute → FileImportRoute(workspaceId)
```

## Security

- API keys encrypted locally via Android Keystore-backed AES-GCM
- No analytics SDK, no crash reporter, no tracking
- No cleartext HTTP by default
- Sensitive fields redacted from logs
- `android:allowBackup="false"`

## Getting Started

### Prerequisites
- Android Studio Hedgehog or later
- JDK 17+
- Android SDK 35+

### Build
```bash
git clone https://github.com/TanvirTurja/openagent-android.git
cd openagent-android
./gradlew assembleDebug
```

### Run Tests
```bash
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

## Build Configuration

| Property | Value |
|----------|-------|
| Application ID | `com.tanvirts.turja.openagent` |
| Version | 1.0.0 |
| minSdk | 26 |
| targetSdk | 35 |
| compileSdk | 35 |
| Gradle | 8.11.1 |
| AGP | 8.5.2 |
| Kotlin | 2.0.21 |
| KSP | 2.0.21-1.0.28 |
| Compose BOM | 2024.12.01 |

## License

Open source — license TBD.
