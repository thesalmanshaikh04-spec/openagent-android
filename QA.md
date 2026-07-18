# OpenAgent Android — QA & Release Checklist

**Last updated:** 2026-07-18 (Phase 9)
**App version:** `versionCode=1`, `versionName="1.0.0"` (to be bumped in Phase 10)

---

## Build & test commands (Windows / Git Bash)

```bash
# Java home (required — no system java)
export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"

# Clean + full build
./gradlew clean assembleDebug

# Run every unit test in every module
./gradlew testDebugUnitTest

# Run lint (writes HTML report at app/build/reports/lint-results-debug.html)
./gradlew :app:lintDebug

# Install on connected device
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Run instrumented tests (requires emulator/device)
./gradlew connectedDebugAndroidTest

# Release bundle (after signing config is set up)
./gradlew bundleRelease
```

---

## Current state (as of Phase 9)

### Build health
- ✅ `./gradlew clean assembleDebug` — green
- ✅ `./gradlew testDebugUnitTest` — green (127 tests)
- ✅ `./gradlew :app:lintDebug` — green, 0 errors, 66 warnings (most cosmetic)
- ✅ APK builds at `app/build/outputs/apk/debug/app-debug.apk`

### Test count by module
| Module | Tests |
|---|---|
| `:search:duckduckgo` | 22 (DDG redirect resolver + HTML mapper) |
| `:search:ranking` | 30 (ranker + URL normalizer + 4 scoring components) |
| `:core:network` | 31 (SSRF guard + structured-data extractor) |
| `:core:markdown` | 37 (parser + inline formatter + heading extractor) |
| `:core:mcp` | 7 (schema sanitizer) |
| **Total** | **127** |

Plus 1 instrumented migration test in `:core:database` (requires device).

### Lint warnings triage
- 56 × `Obsolete Gradle Dependency` — cosmetic, AGP 8.7.3 → 9.x available. Defer.
- 6 × `Obsolete Android Gradle Plugin Version` — same root cause as above.
- 1 × `SelectedPhotoAccess` — fixed in Phase 9 by adding `READ_MEDIA_VISUAL_USER_SELECTED`.
- 1 × `DataExtractionRules` — fixed in Phase 9 by adding `data_extraction_rules.xml`.
- 1 × `ObsoleteSdkInt` — pre-existing, low priority.
- 1 × `UnusedResources` — pre-existing, low priority.

---

## On-device test matrix (Phase 9 manual checklist)

Run each scenario on a physical device. Mark pass/fail with notes.

### Search
- [ ] First launch with no provider configured → DuckDuckGo works out-of-box
- [ ] Search "latest AI news" → AP/Reuters/BBC bubble up; Yahoo/MSN sink
- [ ] Same search twice → no duplicate URLs in result list
- [ ] Toggle SafeSearch in settings; confirm `kp`/`safesearch` param changes in logs
- [ ] Disable network → search returns graceful error, no crash
- [ ] Switch providers live (Tavily → Brave → SearXng → back) → no restart needed

### HTML fetcher
- [ ] Fetch a public page (`https://example.com`) → title, content, OG image extracted
- [ ] Attempt fetch of `http://10.0.0.1` → blocked, no network call, error surfaced
- [ ] Attempt fetch of `http://localhost:8080` → blocked
- [ ] Attempt fetch of `http://169.254.169.254` → blocked (cloud metadata)
- [ ] 5+ hop redirect chain terminates cleanly
- [ ] JS-heavy SPA returns at least a title

### Research pipeline
- [ ] Simple factual query (1 search round) → completes
- [ ] Complex multi-faceted query → completes, sources accumulate
- [ ] Cancel mid-run → state persists, partial sources visible on re-open
- [ ] Kill app mid-research → reopen → summary restored from DB
- [ ] Provider returns 0 results → fallback message shown
- [ ] Long final report scrolls smoothly (no jank)

### Research UI (Phase 8)
- [ ] Completed session shows hero header with gradient + source count
- [ ] Summary renders with markdown (bold, lists, code blocks, headings, links)
- [ ] Tap a link in summary → opens in browser
- [ ] Share button in top bar → opens share sheet
- [ ] Shared markdown pastes cleanly into Gmail / Telegram
- [ ] Rotate device during render → layout adapts

### Tools
- [ ] "Create a note titled X with body Y" → note created
- [ ] "Update that note's body to Z" → updated
- [ ] "Delete it" → deleted
- [ ] "Read the file named ABC" → returns parsed text
- [ ] "Schedule a daily summary at 9am" → job created with interval=DAILY
- [ ] "Pause that schedule" → enabled=false
- [ ] "Research top Python frameworks" → research session created + link in chat

### MCP (when a server is configured)
- [ ] Connect to a WS MCP server → tools list populates
- [ ] Connect to 2 servers → both connect, tools aggregated with `serverId__name` namespacing
- [ ] Kill server process → app detects via ping within ~90s, attempts reconnect
- [ ] Bad URL → graceful error, no crash

### Markdown renderer
- [ ] Headings (h1-h6) render at correct sizes
- [ ] Bold (`**x**`) and italic (`*x*`) render correctly
- [ ] Strikethrough (`~~x~~`) renders
- [ ] Inline code (` `code` `) renders monospace with tinted background
- [ ] Code block (```lang ... ```) renders with horizontal scroll
- [ ] Block quote (`>`) renders with left bar
- [ ] Ordered + unordered lists render with proper indentation
- [ ] Links are clickable, open browser
- [ ] Autolinks (`<https://...>`) work
- [ ] Horizontal rule (`---`) renders
- [ ] Malformed markdown doesn't crash

### DB migration
- [ ] Install v1 APK, add data (chats, research, notes)
- [ ] Install v2 APK over it → data preserved
- [ ] New columns (summary, extracted_text, og_image_url) populated correctly
- [ ] `research_findings` table exists and is empty until iterative engine lands

---

## Performance benchmarks

Run on a mid-range device (Pixel 6a class). Targets:

| Metric | Target | How to measure |
|---|---|---|
| Cold start | < 2.0s | `adb shell am start -W -n com.tanvirts.turja.openagent/.MainActivity` |
| Research session scroll | 60fps | Android Studio Profiler → CPU |
| Markdown render 10k chars | < 500ms | Wrap `MarkdownText` in `trace("md_render")` |
| Heap after 30min use | < 200MB | `adb shell dumpsys meminfo com.tanvirts.turja.openagent` |
| APK size (debug) | < 25MB | `ls -lh app/build/outputs/apk/debug/app-debug.apk` |
| APK size (release AAB) | < 15MB | After `bundleRelease` + R8 |

### StrictMode (dev only)
Add to `OpenAgentApp.onCreate()` during dev to catch main-thread disk/network:
```kotlin
if (BuildConfig.DEBUG) {
    StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.Builder()
        .detectDiskReads().detectDiskWrites().detectNetwork()
        .penaltyLog().build())
    StrictMode.setVmPolicy(StrictMode.VmPolicy.Builder()
        .detectLeakedSqlLiteObjects().detectLeakedClosableObjects()
        .penaltyLog().build())
}
```

---

## Debug playbook (look here first when something breaks)

| Symptom | First place to look |
|---|---|
| Build fails with `Unresolved reference` | `settings.gradle.kts` include + module `build.gradle.kts` deps + namespace |
| Hilt graph fails | New `@Inject constructor` not bound? Check `di/*Module.kt` for `@Binds` or `@Provides` |
| Room migration crash | Run `MigrationTestHelper` to diff exported schemas in `core/database/schemas/` |
| DDG returns 0 results | Check OkHttp `HttpLoggingInterceptor.BASIC` logs. Likely: HTML structure changed (revisit selectors), rate-limited (429 → back off), geo-blocked |
| DDG redirect not unwrapped | `DuckDuckGoRedirectResolver.isDuckDuckGoHost` — confirm exact host match |
| Ranking makes results worse | Disable ranking temporarily (`SearchRanker.rank` → identity) and A/B. Check trusted-domains list isn't stale |
| SSRF blocks legit URL | `SsrfGuard.isPublic` — DNS may resolve to a CDN edge that looks private. Log resolved IPs |
| Research engine loops forever | `maxRounds`, `maxTimeSec` caps. Check `shouldStop` LLM response parsing — should accept "YES — ..." not just "YES" |
| Research synthesis ignores content | Confirm `SearchAndExtractPhase` stores `extractedText` and `SynthesisPhase` reads it (Phase 4 bug fix) |
| MCP server won't reconnect | Check `McpHeartbeat` is started. Backoff state per-server, not global |
| Markdown renderer crashes on input | Wrap top-level call in try/catch returning plain `Text(markdown)`. Add fuzz test |
| Animation jank in phase stepper | `AnimatedContent` needs `ContentTransform` with matching `targetState` |
| Migration wipes user data | Always test on a v1-installed device BEFORE shipping. Keep `fallbackToDestructiveMigration()` as last resort only |
| OOM on large research report | `MarkdownText` should lazy-render large documents (chunk by heading). Cap inline image dimensions |

---

## Known issues / tech debt

- **MCP server configs not persisted** — McpManager holds connections in-memory; user must re-connect after app restart. Fix: Phase 6b DB migration v2→v3 adds `transport` field to McpServerEntity.
- **HTTP MCP transport stubbed** — Both `WEBSOCKET` and `STREAMABLE_HTTP` route through McpWebSocketClient. Real HTTP impl deferred to Phase 6b.
- **MarkdownText + TableOfContents not composed** — TOC needs scroll-to-heading wiring (Phase 8b).
- **IterResearch multi-round engine deferred** — Phase 4b is the biggest remaining feature. Current pipeline is single-shot.
- **`./gradlew` requires explicit `JAVA_HOME`** — no system Java installed. Document in README.

---

## Release pre-flight (Phase 10 sequence)

1. Bump `versionCode=2`, `versionName="2.0.0"` in `app/build.gradle.kts`
2. Update `proguard-rules.pro` keep rules for:
   - `@Serializable` classes in `:core:research`, `:core:mcp`, `:search:duckduckgo`
   - Room entities
   - Jsoup reflective members
3. Generate / load upload keystore (gitignored `keystore.properties`)
4. Configure `signingConfigs` in `app/build.gradle.kts`
5. `./gradlew bundleRelease` → `app/build/outputs/bundle/release/app-release.aab`
6. Write privacy policy (host on GitHub Pages or your domain)
7. Fill Play Console Data Safety form (see PLAN.md §10.5)
8. Fill IARC content rating questionnaire
9. Upload AAB to internal testing track
10. Wait for Pre-launch report (12 reference devices)
11. Fix any crashes/ANRs surfaced
12. Promote to closed testing → open testing → production (staged 10% → 50% → 100%)
13. Tag release: `git tag -a v2.0.0 -m "..."`
