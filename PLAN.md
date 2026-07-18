# OpenAgent Android — Odysseus Feature Port Plan

**Created:** 2026-07-18
**Source:** Odysseus (Python) at `odysseus/` (READ-ONLY)
**Scope:** Port features that fit the local-first, no-login, pluggable-provider core idea.
**Style:** One phase at a time → build → device test → commit. Each phase is independently shippable.

---

## Build & test commands (Windows)

```bash
# Build (use Git Bash or WSL)
JAVA_HOME="/c/Program Files/Android/Android Studio/jbr" ./gradlew assembleDebug

# APK location
app/build/outputs/apk/debug/app-debug.apk

# Install on device
/c/Users/tanvi/AppData/Local/Android/Sdk/platform-tools/adb.exe install -r \
  "app/build/outputs/apk/debug/app-debug.apk"

# Logcat (filter to app)
adb logcat -s MainActivity:D OpenAgent:D ResearchVM:D SearchProvider:D

# Unit tests
JAVA_HOME="/c/Program Files/Android/Android Studio/jbr" ./gradlew testDebugUnitTest
```

If `./gradlew` is unreachable, build via Android Studio → Build → Make Project.

---

## Phase dependency graph

```
Phase 0 (baseline check)
   ↓
Phase 1 (DuckDuckGo provider)   ←─── standalone, ships value alone
   ↓
Phase 2 (ranking + dedup + SafeSearch)
   ↓
Phase 3 (HTML content fetcher consolidation)
   ↓
Phase 4 (deep research engine)  ←─── the headline feature
   ↓                ↘
Phase 5 (tools)    Phase 6 (MCP)   ←─── parallel-safe
   ↓                ↓
Phase 7 (markdown renderer)        ←─── standalone
   ↓
Phase 8 (research report UI)
   ↓
Phase 9 (debug & QA pass)
   ↓
Phase 10 (Play Store release)
```

---

# Phase 0 — Baseline verification

**Goal:** Confirm the app builds and runs before any changes.

| Step | Action |
|---|---|
| 0.1 | `git status` clean, on `main` |
| 0.2 | `git checkout -b feat/odysseus-port` |
| 0.3 | Run `./gradlew assembleDebug` — capture baseline build time |
| 0.4 | Install debug APK on device, launch app, confirm chat works |
| 0.5 | Note current `versionCode=1`, `versionName=1.0.0` in `app/build.gradle.kts:18-19` |

**Exit gate:** Build green, app launches, one chat message round-trips.
**Commit:** none (just baseline).

---

# Phase 1 — DuckDuckGo search provider

**Goal:** Zero-config free search on first launch. No API key, no signup.
**Source ref:** `odysseus/services/search/providers.py:356-450`

## 1.1 New module `:search:duckduckgo`

| File | Purpose |
|---|---|
| `settings.gradle.kts` | Add `include(":search:duckduckgo")` |
| `search/duckduckgo/build.gradle.kts` | Mirror `search/searxng/build.gradle.kts` (deps: search-api, core-network, okhttp, jsoup, hilt, serialization) |
| `app/build.gradle.kts` | Add `implementation(project(":search:duckduckgo"))` |

## 1.2 Implementation files

| File (under `search/duckduckgo/src/main/java/.../duckduckgo/`) | Responsibility |
|---|---|
| `DuckDuckGoSearchProvider.kt` | Implements `SearchProvider`. Uses Jsoup to scrape `https://html.duckduckgo.com/html/?q=<query>&kp=<safe>`. Mozilla UA. Selectors `.result`, `.result__a` (title+href), `.result__snippet`. |
| `DuckDuckGoRedirectResolver.kt` | Pure util. `resolveRedirect(raw): String` unwraps `/l/?uddg=<real-url>`. Strict host check via `isDuckDuckGoHost(host)` — reject lookalikes like `duckduckgo.com.evil.com`. Port from `providers.py:358-381` verbatim. |
| `api/DuckDuckGoApiService.kt` | OkHttp GET wrapper. Injects UA + optional proxy. Returns raw HTML string. |
| `mapper/DuckDuckGoMapper.kt` | `Document` → `SearchResponse` mapping. Resolve redirects on every result URL. |
| `dto/DuckDuckGoDtos.kt` | (Minimal — most parsing done via Jsoup direct selectors.) |
| `di/DuckDuckGoModule.kt` | `@Module`, provides `@Singleton DuckDuckGoSearchProvider`, dedicated `OkHttpClient` (10s connect, 20s read, Mozilla UA interceptor). |
| `qualifier/DuckDuckGoQualifiers.kt` | `@DuckDuckGoClient`, `@DuckDuckGoJson` qualifiers. |

## 1.3 SafeSearch param mapping

```
strict   → kp=1
moderate → kp=-1
off      → kp=-2
```

## 1.4 Wire into delegator

| File | Change |
|---|---|
| `app/.../di/DelegatingSearchProvider.kt` | Inject `DuckDuckGoSearchProvider`. Add `"duckduckgo" -> ddg` arm. **Change the `else` branch from `tavily` to `duckduckgo`** so first-launch users without configured providers get free search. |
| `app/.../di/AppProviderModule.kt` | No change (delegator already bound). |
| `feature/onboarding/` (provider picker screen) | Add a "DuckDuckGo (Free, no key)" option as the **first** choice, preselected. |
| `feature/settings/` (provider list) | Add DDG row, mark as "Free", no edit screen needed. |

## 1.5 Verification

- `./gradlew assembleDebug` green
- Install, fresh launch, **do not configure any provider** → type a research query → DDG returns results
- Verify a known DDG redirect URL (e.g. `https://duckduckgo.com/l/?uddg=https%3A%2F%2Fexample.com`) resolves to `https://example.com`
- Verify lookalike host `https://duckduckgo.com.evil.com/l/?uddg=...` is NOT unwrapped
- Toggle SafeSearch in settings, confirm `kp` param changes (log OkHttp `HttpLoggingInterceptor.BASIC`)

**Commit:** `feat(search): add DuckDuckGo provider as free default`

---

# Phase 2 — Search ranking, deduplication, SafeSearch plumbing

**Goal:** Better result quality across all providers + safe-search consistency.
**Source ref:** `odysseus/services/search/ranking.py`

## 2.1 New ranking module

| File | Responsibility |
|---|---|
| `search/ranking/build.gradle.kts` | New module. Deps: `search:api`, kotlinx-coroutines. **Pure JVM, no Android deps** → enables unit testing without Robolectric. |
| `settings.gradle.kts` | `include(":search:ranking")` |
| `search/ranking/.../SearchRanker.kt` | `object SearchRanker { fun rank(query, results): List<SearchResult> }` |
| `search/ranking/.../scoring/TitleScore.kt` | Word-boundary match score. |
| `search/ranking/.../scoring/SnippetScore.kt` | Length + term-hit blend. |
| `search/ranking/.../scoring/DomainAuthorityScore.kt` | Trusted-news set, `.edu`/`.gov`=1.0, `.org`=0.7, else 0.4. |
| `search/ranking/.../scoring/RecencyScore.kt` | ≤7d=1.0, ≥30d=0.0, linear between. |
| `search/ranking/.../scoring/NewsQualityAdjustment.kt` | Boost trusted news, penalize Yahoo/MSN, penalize off-topic sports. |
| `search/ranking/.../dedup/UrlNormalizer.kt` | Lowercase host, strip `www.`, drop fragment, sort query params, strip trailing slash. |
| `search/ranking/.../dedup/ResultDeduplicator.kt` | `distinctBy { normalize(it.url) }`, keep highest-scored. |

## 2.2 Weighted score formula (port from `ranking.py:154-161`)

```
score = 2.0 * titleScore
      + 1.0 * snippetScore
      + 1.5 * domainScore
      + 1.0 * recencyScore
      + newsQualityAdjustment
```

## 2.3 SafeSearch in the request model

| File | Change |
|---|---|
| `search/api/.../model/SearchModels.kt` | Add `enum class SafeSearch { STRICT, MODERATE, OFF }`. Add field to `SearchRequest`: `safeSearch: SafeSearch = STRICT`. |
| `search/tavily/.../TavilyApiService.kt` | Tavily has no native safe-search → silently ignore (document in KDoc). |
| `search/brave/.../BraveApiService.kt` | Add `@Query("safesearch") safe: String?` param. Map STRICT→`strict`, MODERATE→`moderate`, OFF→`off`. |
| `search/serpapi/.../SerpApiService.kt` | Add `@Query("safe") safe: String?`. Map to `active`/null. |
| `search/searxng/.../SearXngApiService.kt` | Add `@Query("safesearch") safe: String`. Map to `2`/`1`/`0`. |
| `search/custom/...` | Pass-through as a config field. |
| `search/duckduckgo/` | Already wired in Phase 1. |
| All provider `*Mapper.kt` | Pass `request.safeSearch` into the API call. |
| `core/datastore` | Add `defaultSafeSearch: SafeSearch = STRICT` to `UserPreferences`. |
| `feature/settings/` | Add SafeSearch dropdown to search settings screen. |

## 2.4 Apply ranking in the delegator

`DelegatingSearchProvider.search()`:
```kotlin
override suspend fun search(request: SearchRequest): SearchResponse {
    val raw = delegate().search(request)
    val ranked = SearchRanker.rank(request.query, raw.results)
    val deduped = ResultDeduplicator.dedupe(ranked)
    return raw.copy(results = deduped)
}
```

## 2.5 Unit tests (no device needed)

| File | Covers |
|---|---|
| `search/ranking/src/test/.../SearchRankerTest.kt` | Title/snippet/domain/recency each in isolation |
| `.../UrlNormalizerTest.kt` | Trailing slash, `www.`, fragment, query-param order |
| `.../ResultDeduplicatorTest.kt` | Same URL after normalize = collapsed |
| `.../NewsQualityAdjustmentTest.kt` | Trusted boost, low-value penalty |

**Run:** `./gradlew :search:ranking:test`

## 2.6 Verification

- All ranking unit tests green
- Full `./gradlew assembleDebug` green
- Device: search "latest AI news" → AP/Reuters/BBC bubble up, Yahoo/MSN sink
- Device: same search twice → no duplicate URLs in result list

**Commit:** `feat(search): add ranking, dedup, SafeSearch plumbing`

---

# Phase 3 — HTML content fetcher consolidation

**Goal:** Kill the 4 copy-pasted Jsoup scrapers, add Odysseus's extraction extras.
**Source ref:** `odysseus/services/search/content.py:1-412`

## 3.1 New shared fetcher

| File | Responsibility |
|---|---|
| `core/network/src/main/java/.../network/html/HtmlContentFetcher.kt` | Public interface: `suspend fun fetch(url, maxChars, includeLinks, extractMeta): HtmlPageContent` |
| `core/network/.../html/HtmlPageContent.kt` | Data class: `title, content, links, metaDescription, metaKeywords, ogImage, lists, tables, codeBlocks, jsFrameworkDetected` |
| `core/network/.../html/DefaultHtmlContentFetcher.kt` | OkHttp + Jsoup impl. Inject `OkHttpClient` (configurable per-call timeout). |
| `core/network/.../html/SsrfGuard.kt` | `fun isPublic(url): Boolean`. Block private IPs (`10.0.0.0/8`, `172.16.0.0/12`, `192.168.0.0/16`, `127.0.0.0/8`, `169.254.0.0/16`, `::1/128`, `fc00::/7`, `fe80::/10`), `localhost`, `.local`, `.internal`, `.lan`, `.intranet`, `metadata.google.internal`. Resolve hostname via `InetAddress.getAllByName` and check each. |
| `core/network/.../html/MetaExtractor.kt` | Pull `<meta name="description">`, `<meta name="keywords">`, `og:image`, `twitter:image`, `<meta name="thumbnail">`. |
| `core/network/.../html/StructuredDataExtractor.kt` | `<ul>/<ol>` → list-of-lists; `<table>` → row-of-cells; `<pre>/<code>` → code blocks; JS-framework hint via script src + `data-reactroot`/`ng-app`. |
| `core/network/.../di/HtmlFetcherModule.kt` | Hilt provider. |

## 3.2 Refactor providers to use it

| File | Change |
|---|---|
| `search/brave/.../BraveSearchProvider.kt:33-81` | Replace inline Jsoup block with `htmlContentFetcher.fetch(...)`. |
| `search/serpapi/.../SerpApiSearchProvider.kt:35-83` | Same. |
| `search/searxng/.../SearXngSearchProvider.kt:31-79` | Same. |
| `search/custom/.../CustomSearchProvider.kt:78-126` | Same; keep API-extract fallback. |
| `search/tavily/.../TavilySearchProvider.kt` | Keep native Extract API as primary; fall back to `HtmlContentFetcher` on API failure. |
| `search/duckduckgo/.../DuckDuckGoSearchProvider.kt` | Use `HtmlContentFetcher` for `fetch()` (DDG doesn't offer content extraction). |
| Each provider's `build.gradle.kts` | Add `implementation(project(":core:network"))` (most already have it). |

## 3.3 SSRF guard enforcement

`DefaultHtmlContentFetcher.fetch()`:
```kotlin
if (!ssrfGuard.isPublic(url)) {
    return HtmlPageContent(error = "Blocked private/internal URL")
}
```
Follow up to 5 redirects, re-checking `isPublic` on each `Location`.

## 3.4 Verification

- Unit test `SsrfGuardTest`: `http://10.0.0.1`, `http://localhost`, `http://169.254.169.254` → blocked; `https://example.com` → allowed.
- Unit test `HtmlContentFetcherTest` against a local fixture HTML (Jsoup `parse(File)`) covering meta/og/lists/tables/code.
- `./gradlew assembleDebug` green
- Device: fetch a known page (e.g. `https://example.com`) → title, content, OG image extracted; click "Open image" loads
- Device: attempt fetch of `http://10.0.0.1` → blocked, no crash
- Confirm Tavily Extract API still primary; force a 500 from it (mock) → falls back to HTML fetcher cleanly

**Commit:** `refactor(search): consolidate HTML fetching, add SSRF guard + structured extraction`

---

# Phase 4 — Deep research engine (headline feature)

**Goal:** Iterative Plan → Think → Search → Extract → Synthesize → Decide → Final loop.
**Source ref:** `odysseus/src/deep_research.py:1-917`

## 4.1 New module `:core:research`

| File | Responsibility |
|---|---|
| `core/research/build.gradle.kts` | Deps: `core:common`, `core:database`, `core:ai` (or `provider:api`), `search:api`, `search:ranking`, kotlinx-coroutines, kotlinx-serialization. **Pure Kotlin, no Compose.** |
| `settings.gradle.kts` | `include(":core:research")` |
| `app/build.gradle.kts` | `implementation(project(":core:research"))` |

## 4.2 Domain & data layer

| File | Responsibility |
|---|---|
| `core/research/.../model/ResearchPlan.kt` | `data class ResearchPlan(subQuestions: List<String>, keyTopics: List<String>, successCriteria: String)` |
| `core/research/.../model/ResearchCategory.kt` | `enum class ResearchCategory { PRODUCT, COMPARISON, HOWTO, FACTCHECK, GENERAL }` |
| `core/research/.../model/ResearchFinding.kt` | `data class ResearchFinding(url, title, snippet, extractedText, score, round)` |
| `core/research/.../model/ResearchConfig.kt` | `data class ResearchConfig(maxRounds=8, maxTimeSec=300, minRounds=2, maxEmptyRounds=2, maxUrlsPerRound=3, maxContentChars=15000, extractionConcurrency=3)` |
| `core/research/.../repository/ResearchRepository.kt` | Interface: session/source CRUD, persist findings, persist evolving report + final summary. |
| `core/research/.../repository/ResearchRepositoryImpl.kt` | Wraps `ResearchSessionDao` + `ResearchSourceDao` + new `ResearchFindingDao`. |

## 4.3 Database migration (v1 → v2)

| File | Change |
|---|---|
| `core/database/.../entity/ResearchSessionEntity.kt` | Add `summary: String? = null`, `finalReportMarkdown: String? = null`, `category: String? = null`, `researchPlanJson: String? = null`, `totalRounds: Int = 0`, `totalFindings: Int = 0`. |
| `core/database/.../entity/ResearchSourceEntity.kt` | **Rename `extractedTextPath` → `extractedText`** (String?, stores actual content not URI). Add `ogImageUrl: String? = null`, `round: Int = 0`, `fetchedAt: Long? = null`. |
| `core/database/.../entity/ResearchFindingEntity.kt` | New entity. Fields: `id, researchSessionId, url, title, snippet, extractedText, score, round, createdAt`. FK cascade. |
| `core/database/.../dao/ResearchFindingDao.kt` | `insert`, `observeBySession`, `getBySession`, `deleteBySession`. |
| `core/database/.../dao/ResearchSourceDao.kt` | Add `updateExtractedText(id, extractedText, ogImageUrl, fetchedAt)`. Remove old `setExtractedText(id, path, ...)`. |
| `core/database/.../dao/ResearchSessionDao.kt` | Add `updateSummary(id, summary, finalReportMarkdown, category, totalRounds, totalFindings)`. |
| `core/database/.../AppDatabase.kt` | Bump `version = 2`. Add `ResearchFindingEntity::class` to entities. Add `researchFindingDao()` abstract. |
| `core/database/.../migration/Migration1to2.kt` | `object MIGRATION_1_2 : Migration(1, 2)`. ALTER TABLE add new columns with defaults; CREATE TABLE `research_findings`; rename column `extracted_text_path` → `extracted_text` (SQLite requires table rebuild — use the standard 12-step pattern). |
| `app/.../di/DatabaseModule.kt` | `.addMigrations(MIGRATION_1_2)`. |

## 4.4 LLM prompts (port verbatim)

| File | Source ref |
|---|---|
| `core/research/.../prompt/ResearchPrompts.kt` | `RESEARCH_PLAN_PROMPT`, `QUERY_GEN_PROMPT`, `SYNTHESIZE_PROMPT`, `STOP_PROMPT`, `FINAL_REPORT_PROMPT`, `CATEGORY_PROMPTS` map. Port from `deep_research.py:40-175`. |
| `core/research/.../prompt/CurrentDateContext.kt` | `fun currentDateContext(): String` — system-local date for query grounding. |

## 4.5 The engine

| File | Responsibility |
|---|---|
| `core/research/.../engine/DeepResearcher.kt` | The orchestrator. Public API: `suspend fun research(question, priorReport, priorFindings, priorUrls, onProgress): ResearchResult`. Holds mutable state: `queriesUsed, urlsFetched, roundCount, providersUsed, findings, evolvingReport, researchPlan, category`. Has `cancel()`. |
| `core/research/.../engine/PlanningPhase.kt` | `suspend fun createPlan(question): ResearchPlan` — LLM call + JSON parse. |
| `core/research/.../engine/QueryGenerationPhase.kt` | `suspend fun generateQueries(question, report, roundNum): List<String>` — round-specific instruction, dedupe vs `queriesUsed`. |
| `core/research/.../engine/SearchAndExtractPhase.kt` | `suspend fun searchAndExtract(queries, question): List<ResearchFinding>` — for each query call `SearchProvider.search`, take top-N URLs not in `urlsFetched`, concurrent `SearchProvider.fetch` with `extractionConcurrency` cap, store findings. |
| `core/research/.../engine/SynthesisPhase.kt` | `suspend fun synthesize(question, findings, currentReport): String` — LLM call. |
| `core/research/.../engine/StopDecisionPhase.kt` | `suspend fun shouldStop(question, report, roundNum): Boolean` — LLM call, parse YES/NO. |
| `core/research/.../engine/FinalReportPhase.kt` | `suspend fun finalReport(question, report): String` — long-form, category-specific format. |
| `core/research/.../engine/CategoryClassifier.kt` | `suspend fun classify(question): ResearchCategory` — fast LLM call. |
| `core/research/.../engine/ResearchProgress.kt` | Sealed class: `Planning, Searching(round, queries, queryPreview, totalSources), Reading(round, newSources, totalSources, totalFindings), Analyzing, Writing, Warning(message), Error(message)`. |
| `core/research/.../engine/ResearchException.kt` | Custom exceptions. |

## 4.6 Use cases

| File | Responsibility |
|---|---|
| `core/research/.../usecase/StartResearchUseCase.kt` | Creates session row, kicks off engine on `CoroutineScope`, returns sessionId. |
| `core/research/.../usecase/ObserveResearchUseCase.kt` | Returns `Flow<ResearchSessionUiState>` combining session + sources + findings + progress. |
| `core/research/.../usecase/CancelResearchUseCase.kt` | Calls `DeepResearcher.cancel()`. |
| `core/research/.../usecase/ToggleSourceUseCase.kt` | Select/deselect a source for re-synthesis. |
| `core/research/.../usecase/ReSynthesizeUseCase.kt` | Re-run synthesis from existing findings without re-searching. |

## 4.7 Refactor the ViewModel

| File | Change |
|---|---|
| `feature/research/.../ResearchSessionViewModel.kt` | Strip out `executeResearch`, `synthesizeSummary`. Inject `StartResearchUseCase`, `ObserveResearchUseCase`, etc. UI state now driven by `observeResearch(sessionId)`. Map `ResearchProgress` → stepper UI state. |

## 4.8 Wire dead enum states

In `core/common/.../ResearchSession.kt`:
- `GENERATING_QUERIES` → set during `createPlan` + `generateQueries`
- `EXTRACTING` → set during `SearchAndExtractPhase` (between SEARCHING and SYNTHESIZING)

Update `ResearchComponents.kt` stepper to show 7 steps: QUEUED → GENERATING_QUERIES → SEARCHING → EXTRACTING → SYNTHESIZING → WRITING → COMPLETE.

## 4.9 Cancellation semantics

- `DeepResearcher.cancel()` sets `_cancelled = true` (volatile)
- Each phase checks `if (cancelled) break` at top of loop iteration
- All state persisted at the end of each round so cancel-mid-round still saves progress
- ViewModel exposes `Cancel` button while `status != COMPLETE && status != ERROR`

## 4.10 Verification

- Unit test `DeepResearcherTest` with fake `LlmProvider` + fake `SearchProvider` returning canned responses → asserts 3 rounds, stop decision, final report
- Unit test `SearchAndExtractPhaseTest` — concurrency cap respected, `urlsFetched` grows monotonically
- Unit test `Migration1to2Test` (Room's `MigrationTestHelper`)
- `./gradlew assembleDebug` green
- Device: research "best mechanical keyboards under $100" → multiple rounds visible in stepper, sources accumulate, final report is markdown with sections
- Device: cancel mid-run → state persists, can re-open session and see partial findings
- Device: kill app mid-research → reopen → session shows last-persisted state

**Commit:** `feat(research): iterative deep research engine with Plan-Think-Search-Extract-Synthesize-Decide loop`

---

# Phase 5 — Tool registry extensions

**Goal:** Fill CRUD gaps, add `trigger_research`.
**Source ref:** `odysseus/src/tool_schemas.py`, `odysseus/src/tool_implementations.py`

## 5.1 New tools

| File | Tool name | Behavior |
|---|---|---|
| `core/tools/.../builtin/NoteUpdateTool.kt` | `note_update` | Update note body/title/tags by ID. |
| `core/tools/.../builtin/NoteDeleteTool.kt` | `note_delete` | Delete note by ID. |
| `core/tools/.../builtin/FileReadTool.kt` | `file_read` | Read file content by ID (uses existing `FileDao` + `FileChunkDao`). |
| `core/tools/.../builtin/FileWriteTool.kt` | `file_write` | Write to a note (reuse `NoteCreateTool` path) OR save a new draft document. Constrain to workspace-scoped files only. |
| `core/tools/.../builtin/ScheduleUpdateTool.kt` | `schedule_update` | Update job enable/disable/cron. |
| `core/tools/.../builtin/ScheduleDeleteTool.kt` | `schedule_delete` | Delete job by ID. |
| `core/tools/.../builtin/TriggerResearchTool.kt` | `trigger_research` | Calls `StartResearchUseCase` with the given topic. Returns `[topic](#research-<sessionId>)` markdown link. Depends on Phase 4. |

## 5.2 Multibinding

Each new tool gets a `@Binds @IntoSet` entry in `di/ToolsModule.kt`.

## 5.3 Verification

- All new tool `definition()` outputs valid JSON Schema (unit test)
- Device: chat with active provider → ask "create a note titled X with body Y" → note created; "update that note's body to Z" → updated; "delete it" → deleted
- Device: "research top 10 Python web frameworks" → research session starts, link appears in chat

**Commit:** `feat(tools): add note/file/schedule CRUD + trigger_research tool`

---

# Phase 6 — MCP upgrades

**Goal:** Modernize the MCP client: newer protocol, multi-server, resilience.
**Source ref:** `odysseus/src/mcp_manager.py:1-672`

## 6.1 Bump protocol version

| File | Change |
|---|---|
| `core/mcp/.../McpWebSocketClient.kt:288` | `PROTOCOL_VERSION = "2025-06-18"` (newest stable). |

## 6.2 Streamable HTTP transport

| File | Responsibility |
|---|---|
| `core/mcp/.../MpHttpClient.kt` | New impl of `McpClient`. Uses OkHttp with `Content-Type: application/json` POST for requests, `text/event-stream` listener for server→client messages. Supports both single-response and streaming. |
| `core/mcp/.../transport/McpTransport.kt` | Sealed interface: `WebSocket`, `StreamableHttp`. Selected per server config. |
| `core/database/.../entity/McpServerEntity.kt` | Add `transport: String = "WEBSOCKET"` (WEBSOCKET | STREAMABLE_HTTP). |
| `feature/settings/.../McpServerEditViewModel.kt` | Transport picker. |

## 6.3 Multi-server manager

| File | Responsibility |
|---|---|
| `core/mcp/.../McpManager.kt` | `@Singleton`. Holds `Map<serverId, McpClient>`. Methods: `connect(server)`, `disconnect(serverId)`, `disconnectAll()`, `listAllTools(): Map<serverId, List<McpToolInfo>>`, `callTool(serverId, request)`. |
| `core/mcp/.../McpAggregator.kt` | Combines tools from all connected servers into one flat list with `serverId__toolName` namespacing. |
| `app/.../di/McpModule.kt` | Bind `McpManager` as singleton, replace direct `McpClient` injection sites with manager calls. |

## 6.4 Resilience

| File | Responsibility |
|---|---|
| `core/mcp/.../McpHeartbeat.kt` | Coroutine loop: every 30s call `ping` on each connected client; on failure trigger reconnect with exponential backoff (1s, 2s, 4s, 8s, max 60s, max 5 attempts). |
| `core/mcp/.../McpReconnectStrategy.kt` | Encapsulates backoff state per server. |

## 6.5 Protocol additions

| Method | File |
|---|---|
| `ping` | `McpWebSocketClient.kt` + `McpHttpClient.kt` |
| `prompts/list`, `prompts/get` | New `McpPromptInfo`, `McpPrompt` models + methods on `McpClient` |
| Server notifications (`notifications/tools/list_changed`, `notifications/resources/*`, `notifications/progress`) | `handleMessage` dispatch table |

## 6.6 Schema sanitization

| File | Responsibility |
|---|---|
| `core/mcp/.../McpSchemaSanitizer.kt` | Port `_format_mcp_params` + `_sanitize_schema_token` from `mcp_manager.py:42-90`. Caps: 12 params, 40 chars/token, 300 chars total. |
| `core/mcp/.../McpToolClassification.kt` | Port `mcp_tool_is_readonly` from `mcp_manager.py:103-128` — read annotations first, fall back to verb-prefix heuristic, fail closed. |

## 6.7 Verification

- Unit test `McpSchemaSanitizerTest` — 12-param cap, char cap, control-char stripping
- Unit test `McpToolClassificationTest` — readOnlyHint honored, `list_*`/`get_*` heuristic, destructive fails closed
- `./gradlew assembleDebug` green
- Device: configure 2 MCP servers (WS + HTTP if available) → both connect, tools aggregate
- Device: kill one server process → app detects via ping, attempts reconnect with backoff (visible in logs), other server unaffected
- Device: change a tool list on a connected server → `tools/list_changed` notification refreshes local cache

**Commit:** `feat(mcp): protocol bump, multi-server, streamable HTTP, heartbeat, prompts`

---

# Phase 7 — Compose markdown renderer

**Goal:** Fill the empty `:core:markdown` module.
**Why:** Required for chat polish (Phase 8 uses it heavily).

## 7.1 Approach

Use **`org.jetbrains:markdown`** (already in `gradle/libs.versions.toml:25` as `markdown = "0.7.3"`) for AST parsing. Write a custom Compose renderer walking the AST — no third-party renderer dep, full styling control.

## 7.2 Files

| File | Responsibility |
|---|---|
| `core/markdown/build.gradle.kts` | Already has Compose + `libs.markdown`. Add `implementation(project(":core:designsystem"))`. |
| `core/markdown/.../MarkdownText.kt` | Public composable: `@Composable fun MarkdownText(markdown: String, modifier: Modifier = Modifier, onLinkClick: ((String) -> Unit)? = null, style: MarkdownStyle = MarkdownStyle.default())` |
| `core/markdown/.../MarkdownStyle.kt` | Data class with typography (h1-h6, body, code), colors (link, code background, blockquote bar), spacing. Default wired to `MaterialTheme.typography`. |
| `core/markdown/.../renderer/MarkdownAstWalker.kt` | Walks `org.intellij.markdown.ast.visitors` AST. Dispatches node types to renderer functions. |
| `core/markdown/.../renderer/BlockRenderer.kt` | Headings (`#`), paragraphs, lists (ordered/unordered nested), code blocks (fenced + indented), blockquotes, tables (GFM), horizontal rules, images (with Coil). |
| `core/markdown/.../renderer/InlineRenderer.kt` | Bold, italic, strikethrough, inline code, links, autolinks, images. Uses `AnnotatedString`. |
| `core/markdown/.../renderer/CodeBlock.kt` | Monospaced + horizontal scroll + (optional) syntax highlighting via a tiny built-in tokenizer for Kotlin/Python/JSON/Shell. Copy button. |
| `core/markdown/.../link/LinkHandler.kt` | Default impl opens external links via `CustomTabsIntent` or `ACTION_VIEW`. |
| `core/markdown/.../preview/MarkdownPreview.kt` | `@Preview` samples for each block type. |

## 7.3 Replace MessageBubble rendering

| File | Change |
|---|---|
| `core/designsystem/.../component/MessageBubble.kt:112-116` | Replace plain `Text(annotatedString)` with `MarkdownText(message.content)`. Wire `onLinkClick` to open in browser. |

## 7.4 Verification

- Unit test `MarkdownAstWalkerTest` — fixture `.md` files parse to expected node counts
- Screenshot test (Compose `CaptureComposable`) for each block type
- Device: chat reply with markdown (bold, list, code block, link) → renders correctly, links open browser, code blocks scroll horizontally
- Device: malformed markdown doesn't crash

**Commit:** `feat(markdown): Compose markdown renderer in :core:markdown`

---

# Phase 8 — Research report UI

**Goal:** Editorial-quality report view. Animated phase stepper. Share.
**Source ref:** `odysseus/src/visual_report.py:1-1918`

## 8.1 Motion tokens

| File | Responsibility |
|---|---|
| `core/designsystem/.../theme/Motion.kt` | `object OpenAgentMotion { durations, easings }`. Standardize `tween(200/300/500)` everywhere. |

## 8.2 New components

| File | Responsibility |
|---|---|
| `core/designsystem/.../component/AnimatedPhaseStepper.kt` | Uses `AnimatedContent` to transition between phase states. Replaces the static stepper in `ResearchComponents.kt:352-358`. |
| `core/designsystem/.../component/CollapsibleCard.kt` | Expandable section (used for Sources). |
| `core/designsystem/.../component/SectionHeader.kt` | h2/h3 visual treatment with optional anchor icon. |
| `core/designsystem/.../component/HeroHeader.kt` | Gradient background + optional OG image + title + meta (rounds, sources, duration). |
| `core/designsystem/.../component/TableOfContents.kt` | Generated from h2/h3 list. Sticky on tablet/desktop; collapsible drawer on phone. |

## 8.3 Report screen

| File | Responsibility |
|---|---|
| `feature/research/.../ResearchReportScreen.kt` | New screen. Receives `sessionId`. Renders hero + TOC + `MarkdownText(finalReportMarkdown)` + collapsible Sources. |
| `feature/research/.../ResearchReportViewModel.kt` | Loads session + sources + findings. Extracts headings from `finalReportMarkdown` for TOC. |
| `feature/research/.../ResearchRoute.kt` | Add `@Serializable data class ResearchReportRoute(val sessionId: String)`. |
| `feature/research/.../navigation/ResearchNavigation.kt` | Register new route. Add `navigateToResearchReport(sessionId)`. |
| `feature/research/.../ResearchSessionScreen.kt` | Add "View full report" button when `status == COMPLETE`. |

## 8.4 Heading extraction (port from `visual_report.py:103-142`)

`core/markdown/.../renderer/HeadingExtractor.kt`:
```kotlin
fun extractHeadings(markdown: String): List<Heading>
data class Heading(val level: Int, val text: String, val slug: String)
```
Slug: lowercase, non-alphanumeric → `-`, dedupe with `-N` suffix.

## 8.5 Share

| File | Change |
|---|---|
| `feature/research/.../ResearchReportScreen.kt` | Top-bar action: `Intent.ACTION_SEND` with `type = "text/plain"`, extra `EXTRA_TEXT` = final markdown. Optional: also offer "Share as HTML" via `Html.toHtml`. |

## 8.6 OG image inline rendering

The report markdown emitted by Phase 4's `FINAL_REPORT_PROMPT` should reference OG images. The engine stores `ogImageUrl` on each finding (Phase 3 fetcher extracts it, Phase 4 stores it). In the synthesis prompt, instruct the LLM to inline `![title](ogImageUrl)` between sections — the markdown renderer (Phase 7) renders via Coil.

## 8.7 Verification

- Screenshot tests for HeroHeader, AnimatedPhaseStepper, CollapsibleCard
- Device: complete a research session → tap "View full report" → hero + TOC + rendered markdown + collapsible sources all visible
- Device: tap a TOC entry → scrolls to that heading
- Device: tap Share → share sheet opens, markdown pastes cleanly into Gmail/Telegram
- Device: rotate phone → layout adapts, no jank

**Commit:** `feat(research): editorial report UI with TOC, hero, animated stepper, share`

---

# Phase 9 — Debug & QA pass

**Goal:** Stress-test, profile, fix regressions.

## 9.1 Build hygiene

```bash
JAVA_HOME="/c/Program Files/Android/Android Studio/jbr" ./gradlew clean assembleDebug
JAVA_HOME="/c/Program Files/Android/Android Studio/jbr" ./gradlew testDebugUnitTest
JAVA_HOME="/c/Program Files/Android/Android Studio/jbr" ./gradlew lintDebug
```

Fix every `lintDebug` error. Warnings triaged into separate issues.

## 9.2 On-device test matrix

| Area | Test cases |
|---|---|
| **Search** | DDG with no provider configured; switch providers live; SafeSearch strict vs off; offline → graceful error |
| **Ranking** | News query boosts trusted sources; same query 2× → no dups; very long query doesn't OOM |
| **HTML fetch** | Public page works; private IP blocked; redirect chain (5+ hops) terminates; JS-heavy SPA returns at least title |
| **Deep research** | Simple factual query (1-2 rounds); complex multi-faceted (5+ rounds); cancel mid-run; kill app mid-run → resume shows partial; provider returns 0 results → fallback message; very long final report scrolls smoothly |
| **Tools** | Each new tool happy path; permission denied; bad arguments → tool error surfaced |
| **MCP** | 1 server connected; 2 servers connected; server drops → reconnect; bad URL → graceful |
| **Markdown** | Headings, lists, nested lists, tables, code (Kotlin/Python/JSON), blockquotes, links, images, malformed input |
| **Report UI** | Hero with/without OG image; TOC with 0/3/10+ entries; share to multiple targets; rotate during render |
| **DB migration** | Install v1 APK, add data, install v2 APK → data preserved, new columns populated |
| **Performance** | Cold start < 2s; research session scroll 60fps; markdown render of 10k-char report < 500ms |

## 9.3 Profiling

| Tool | What to check |
|---|---|
| Android Studio Profiler → CPU | Research round-trip: where does time go? Aim for ≤ 30% in JSON parse. |
| Android Studio Profiler → Memory | Leak after starting + cancelling 5 research sessions. |
| Android Studio Profiler → Network | Confirm DDG requests are HTTPS, no plaintext leaks. |
| `adb shell dumpsys meminfo com.tanvirts.turja.openagent` | Heap after 30 min use. |
| StrictMode (dev only) | No disk/network on main thread. |

## 9.4 Debug playbook (look here first when something breaks)

| Symptom | First place to look |
|---|---|
| Build fails with `Unresolved reference` | `settings.gradle.kts` include; module `build.gradle.kts` deps; namespace mismatch |
| Hilt graph fails | New `@Inject constructor` not bound? Check the corresponding `di/*Module.kt` for `@Binds` or `@Provides`. |
| Room migration crash | `Migration1to2` schema mismatch — run `MigrationTestHelper` to diff exported schemas in `core/database/schemas/`. |
| DDG returns 0 results | Check OkHttp `HttpLoggingInterceptor.BASIC` logs. Likely: HTML structure changed (revisit selectors), rate-limited (429 → back off), geo-blocked. |
| DDG redirect not unwrapped | `DuckDuckGoRedirectResolver.isDuckDuckGoHost` — confirm exact host match. |
| Ranking makes results worse | Disable ranking temporarily (`SearchRanker.rank` → identity) and A/B. Check trusted-domains list isn't stale. |
| SSRF blocks legit URL | `SsrfGuard.isPublic` — DNS may resolve to a CDN edge that looks private. Log resolved IPs. |
| Research engine loops forever | `maxRounds`, `maxTimeSec` caps. Check `shouldStop` LLM response parsing — should accept "YES — ..." not just "YES". |
| Research synthesis ignores content | Confirm `SearchAndExtractPhase` stores `extractedText` and `SynthesisPhase` reads it. The bug from old code (`ResearchSessionViewModel.kt:259-265`) must not return. |
| MCP server won't reconnect | Check `McpHeartbeat` is started in `AppInitializer`. Backoff state per-server, not global. |
| Markdown renderer crashes on input | Wrap top-level call in try/catch returning plain `Text(markdown)`. Add fuzz test (10k random strings). |
| Animation jank in phase stepper | `AnimatedContent` needs `ContentTransform` with matching `targetState`. Avoid heavy work in composition. |
| Migration wipes user data | Always test on a v1-installed device BEFORE shipping. Keep `fallbackToDestructiveMigration()` OFF in release builds. |
| OOM on large research report | `MarkdownText` should lazy-render large documents (chunk by heading). Cap inline image dimensions. |

## 9.5 Update memory bank

After Phase 9, store: `progress` (mark features complete), `architecture_decisions` (deep research pattern, MCP multi-server pattern), `bug_research_*` for any non-trivial bugs found.

**Commit:** `chore: post-port QA pass + memory bank refresh`

---

# Phase 10 — Play Store release

**Goal:** Ship v2.0.0 with all features.

## 10.1 Versioning

| File | Change |
|---|---|
| `app/build.gradle.kts:18-19` | `versionCode = 2`, `versionName = "2.0.0"` |

## 10.2 ProGuard / R8

| File | Change |
|---|---|
| `app/proguard-rules.pro` | Add keep rules for: kotlinx.serialization DTOs (`@Serializable` classes in `core/research`, `core/mcp`, `search/duckduckgo`), Room entities, Hilt entry points (auto), Jsoup `org.jsoup.nodes.*` reflectively-accessed members. |
| Build | `./gradlew assembleRelease` — confirm no minification errors. |

## 10.3 App signing

| Step | Action |
|---|---|
| 1 | Generate or load existing upload keystore (do NOT commit it). |
| 2 | Configure `signingConfigs` in `app/build.gradle.kts` reading from `keystore.properties` (gitignored). |
| 3 | Use Play App Signing — upload key signs the bundle, Google manages the app signing key. |
| 4 | Build AAB: `./gradlew bundleRelease` → `app/build/outputs/bundle/release/app-release.aab`. |

## 10.4 Privacy policy (REQUIRED for Play Data Safety form)

Because the app now:
- Fetches URLs the user pastes (could include query strings with PII)
- Calls DuckDuckGo (third party) by default
- Stores all chats/research/files locally on-device

Policy must state:
- **No account, no telemetry, no crash reporting.** (Confirm: no `firebase-analytics`, no `sentry`, etc. — grep `gradle/libs.versions.toml`.)
- All user data (chats, research, files, notes, API keys) stored on-device with AES-GCM encryption for secrets.
- Network calls go directly to user-configured providers (LLM/search/speech/MCP). Provider privacy policies apply.
- DuckDuckGo default search → link to `https://duckduckgo.com/privacy`.
- No data sold or shared with third parties.

Host at `https://<your-domain>/openagent-privacy.html` (or GitHub Pages). Required URL field in Play Console.

## 10.5 Data safety form (Play Console)

| Data type | Collected? | Notes |
|---|---|---|
| Personal info (name, email, address) | NO | |
| Financial info | NO | |
| Health & fitness | NO | |
| Messages | NO * | User chats are stored on-device only, never transmitted to *us*. Mark as "No" — the form asks about data collected by the app/developer, not data the user sends to their own configured third-party APIs. |
| Photos & videos | NO | |
| Files & docs | NO * | Same as messages — locally stored, not collected by developer. |
| Calendar | NO | |
| Contacts | NO | |
| App activity (search history, etc.) | NO * | On-device only. |
| App info & performance (crash logs) | NO | No crash reporter. |
| Device or other IDs | NO | |
| Web history | NO * | DDG queries are sent directly to DuckDuckGo; we do not collect or store them server-side. |

For the starred rows: Play sometimes wants these declared if the data *leaves the device at all*. Read the form's exact wording — if it asks "does the app transmit X off-device", answer YES for search queries (sent to DDG/user's LLM) and clarify in the note that transmission is to user-configured endpoints, not to us.

## 10.6 Content rating

Fill the IARC questionnaire. Most answers NO → "Everyone" rating. Answer YES only for: "User-generated content that is not moderated" (chats with LLM can produce any text) → may get "Teen" for "Uncontrolled user-generated content". Disclose accurately.

## 10.7 Target API level

Play requires `targetSdk` within 1 year of latest. Current `targetSdk = 35` (Android 15) — compliant as of 2026. Confirm still in date at ship time.

## 10.8 Store listing assets

| Asset | Spec |
|---|---|
| App icon | 512×512 PNG, 32-bit, no alpha |
| Feature graphic | 1024×500 PNG/JPG |
| Phone screenshots | 2-8 shots, min 320px, max 3840px, aspect 16:9 or 9:16 |
| Phone short description | 80 chars max |
| Phone full description | 4000 chars max — mention multi-provider LLM, deep research, free DDG search, MCP, on-device storage |
| App category | Productivity or Tools |

## 10.9 Pre-launch report

Use Play Console's automated test track. Upload AAB to internal testing → wait for Pre-launch report → fix any crashes/ANRs on the 12 reference devices before production.

## 10.10 Rollout

| Track | Audience |
|---|---|
| Internal testing | Just you |
| Closed testing | 10-100 trusted testers (opt-in link) |
| Open testing | Anyone with link |
| Production | Staged: 10% → 50% → 100% over a week; watch ANR/crash dashboard daily |

## 10.11 Post-release monitoring

Since there's no crash reporter in-app, watch:
- Play Console crash/ANR dashboard (Play pulls from system reports)
- User reviews
- GitHub issues (link from store listing)

If crash volume justifies it, add an **opt-in** crash reporter in a future release (e.g. self-hosted Sentry, ACRA-with-custom-endpoint). Keep it OFF by default to honor the no-telemetry promise.

**Commit:** `chore(release): v2.0.0 — Odysseus port: DDG, deep research, MCP upgrades, markdown, report UI`

**Tag:** `git tag -a v2.0.0 -m "..."` → `git push origin v2.0.0`

---

# Summary

| Phase | Headline | New modules | DB migration? | Sessions |
|---|---|---|---|---|
| 0 | Baseline | — | — | 0.5 |
| 1 | DuckDuckGo provider | `:search:duckduckgo` | no | 1 |
| 2 | Ranking + dedup + SafeSearch | `:search:ranking` | no | 1.5 |
| 3 | HTML fetcher consolidation | — (extends `:core:network`) | no | 1 |
| 4 | Deep research engine | `:core:research` | **yes** (v1→v2) | 3-4 |
| 5 | Tool registry extensions | — (extends `:core:tools`) | no | 1 |
| 6 | MCP upgrades | — (extends `:core:mcp`) | **yes** (v2→v3) | 2 |
| 7 | Markdown renderer | fills `:core:markdown` | no | 1.5 |
| 8 | Research report UI | — (extends `:feature:research` + `:core:designsystem`) | no | 1.5 |
| 9 | Debug & QA | — | no | 1.5 |
| 10 | Play Store release | — | no | 1 |

**Total: ~15 sessions, 2 DB migrations, 4 new modules.**

Each phase is independently shippable. Stop after any phase and the app still works.

---

# Rollback strategy

Every phase ends with a single git commit. To roll back a phase:

```bash
git revert <phase-commit-sha>
./gradlew clean assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

For DB-migration phases (4, 6): if migration is broken on a user device, ship a hotfix that bumps the version back and uses `fallbackToDestructiveMigrationOnDowngrade()` (acceptable emergency measure; document in release notes). Prevent this by testing Phase 9.3 thoroughly.
