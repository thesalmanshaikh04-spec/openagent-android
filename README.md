# OpenAgent Android

A production-grade, fully open-source Android AI assistant app. No login, no cloud account, no developer backend. All data stays local on device. Connect directly to your own LLM, search, voice, and MCP APIs.

## Core Principles

- **No login required** — open the app and start chatting
- **No developer server** — your data never touches our infrastructure
- **User-controlled providers** — plug in OpenAI, Anthropic, Gemini, Ollama, or any compatible API
- **Fully local** — chats, files, workspaces, settings all stored on device
- **Open source** — clean modular codebase, GitHub-ready

## Features

| Area | Description |
|------|-------------|
| **Chat** | Multi-session conversations with streaming responses, markdown rendering, code blocks, edit/retry/branch, file attachments |
| **Voice** | Push-to-talk and continuous mode with STT/TTS abstraction, barge-in support |
| **Research** | Deep research pipeline: search → fetch → extract → chunk → rank → summarize → cite |
| **Workspaces** | Isolated projects with separate chats, notes, files, prompts, schedules, and tool permissions |
| **Files** | Import PDF/TXT/MD/DOCX/CSV/JSON/images, extract text, chunk, ask questions |
| **Tools** | Built-in calculator, notes, file search, web search, web fetch, scheduling |
| **MCP** | Connect MCP servers, discover tools, approve per-workspace |
| **Scheduler** | Recurring background jobs via WorkManager (summaries, research, prompts, MCP calls) |

## Supported Providers

### LLM
OpenAI-compatible, Anthropic Claude, Google Gemini, Ollama Remote, Custom REST

### Search
Tavily, Brave Search, SerpAPI, SearxNG, Custom

### Speech
Android Local STT/TTS, Whisper API, Deepgram STT, Cloud TTS

## Tech Stack

- **Kotlin** + **Jetpack Compose** + **Material 3**
- **MVVM + Clean Architecture** + **Unidirectional Data Flow**
- **Hilt** (DI), **Room** (database), **DataStore** (preferences)
- **WorkManager** (scheduler), **OkHttp/Retrofit** (networking)
- **kotlinx.serialization**, **Coroutines + Flow**
- **Android Keystore** for local secret encryption

## Project Structure

```
openagent-android/
  app/                        # Application module
  core/
    common/                   # Base classes, Result wrapper, dispatchers
    designsystem/             # Theme, typography, reusable components
    model/                    # Shared domain models
    database/                 # Room entities, DAOs, migrations
    datastore/                # Preferences, settings
    network/                  # OkHttp/Retrofit base, SSE, interceptors
    security/                 # Keystore encryption, secret management
    markdown/                 # Markdown rendering
    files/                    # File import, text extraction, chunking
    ai/                       # AI provider interfaces & DTOs
    tools/                    # Tool registry & built-in tools
    mcp/                      # MCP client module
    testing/                  # Test utilities, fakes
  feature/
    onboarding/               # Welcome, privacy, quick setup
    home/                     # Dashboard
    chat/                     # Chat list & detail
    voice/                    # Voice assistant
    research/                 # Deep research
    workspace/                # Workspace management
    files/                    # File viewer
    scheduler/                # Job scheduling
    settings/                 # All settings screens
  provider/
    api/                      # Provider interface definitions
    openai/                   # OpenAI-compatible adapter
    anthropic/                # Claude adapter
    gemini/                   # Gemini adapter
    ollama/                   # Ollama remote adapter
    custom/                   # Custom REST adapter
  search/
    api/                      # Search interface
    tavily/ brave/ serpapi/ searxng/ custom/
  speech/
    api/                      # Speech interface
    local/ deepgram/ whisper/ tts_local/ tts_cloud/
```

## Architecture

- **UI Layer**: Composables, ViewModels, UI models, events, state
- **Domain Layer**: Use cases and policies
- **Data Layer**: Repositories, DAOs, APIs, mappers
- **Provider modules** never called directly by UI
- Every screen handles: loading, empty, success, error, offline, permission-denied states

## Security

- API keys encrypted locally via Android Keystore-backed AES
- No analytics SDK, no crash reporter, no tracking
- No cleartext HTTP by default
- Sensitive fields redacted from logs
- `android:allowBackup="false"`

## Getting Started

### Prerequisites
- Android Studio Hedgehog or later
- JDK 17+
- Android SDK 34+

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

## License

Open source — license TBD.
