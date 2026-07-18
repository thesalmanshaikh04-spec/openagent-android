# OpenAgent Android — Play Store Release Guide

Step-by-step guide to cut a release and ship it to Google Play.

---

## 1. Pre-release checklist

Before tagging a release, confirm:

- [ ] `./gradlew clean assembleDebug` — green
- [ ] `./gradlew testDebugUnitTest` — green (currently 127 tests)
- [ ] `./gradlew :app:lintDebug` — 0 errors
- [ ] `./gradlew :app:assembleRelease` — green (R8 + resource shrink)
- [ ] `./gradlew :app:bundleRelease` — green (produces `.aab`)
- [ ] Version bumped in `app/build.gradle.kts` (`versionCode` + `versionName`)
- [ ] `CHANGELOG` section in README.md updated
- [ ] On-device smoke test of every feature in [`QA.md`](QA.md) §"On-device test matrix"
- [ ] DB migration tested on a v1-installed device (if schema changed)

---

## 2. Version bump

Edit `app/build.gradle.kts`:

```kotlin
defaultConfig {
    applicationId = "com.tanvirts.turja.openagent"
    minSdk = 26
    targetSdk = 35
    versionCode = 3          // bump by 1 every release
    versionName = "2.0.1"    // semantic version
    ...
}
```

Convention:
- **Patch** (`2.0.0` → `2.0.1`): bug fixes only
- **Minor** (`2.0.0` → `2.1.0`): new features, backwards-compatible
- **Major** (`2.0.0` → `3.0.0`): breaking changes (DB wipe, UI overhaul)

---

## 3. Generate upload keystore (one-time)

Play App Signing uses **two keys**:
1. **App signing key** — held by Google, never leaves their infrastructure. Used to sign the APKs users actually download.
2. **Upload key** — held by you, used to sign the AABs you upload. Can be regenerated if lost (Play support can re-associate).

### Generate the upload key

```bash
# Use Android Studio's bundled keytool
"$JAVA_HOME/bin/keytool" -genkeypair -v \
  -keystore openagent-upload.jks \
  -keyalg RSA -keysize 4096 -validity 10000 \
  -alias openagent-upload \
  -dname "CN=OpenAgent, OU=Mobile, O=TanvirTurja, L=City, ST=State, C=US" \
  -storepass 'YOUR_STORE_PASSWORD' \
  -keypass 'YOUR_KEY_PASSWORD'
```

> Use the same password for both store and key to keep config simple. Generate a strong random password and store it in a password manager (1Password / Bitwarden / KeePass).

### Create `keystore.properties` (gitignored)

Place at the **repository root** (next to `settings.gradle.kts`):

```properties
storePassword=YOUR_STORE_PASSWORD
keyPassword=YOUR_KEY_PASSWORD
keyAlias=openagent-upload
storeFile=../openagent-upload.jks
```

> `storeFile` is relative to the `app/` module directory, so `../` points to repo root.

### Verify keystore is gitignored

`.gitignore` already includes:
```
*.jks
*.keystore
keystore.properties
```

Run `git status` — neither `openagent-upload.jks` nor `keystore.properties` should appear.

---

## 4. Build the release AAB

Play requires **Android App Bundle** (`.aab`), not APK.

```bash
export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"

./gradlew :app:bundleRelease
```

Output: `app/build/outputs/bundle/release/app-release.aab`

If `keystore.properties` is missing or wrong, the build still succeeds but produces an **unsigned** bundle (`app-release-unsigned.aab`). Play Console will reject unsigned uploads.

### Verify the AAB is signed

```bash
"$JAVA_HOME/bin/jarsigner" -verify -verbose -certs app/build/outputs/bundle/release/app-release.aab
```

Look for "jar verified" at the bottom.

---

## 5. Opt in to Play App Signing (one-time, first upload)

On your first AAB upload, Play Console will prompt:
> "Play App Signing — Enroll"

Choose **"Use Play App Signing"**. Google will:
1. Generate or reuse the app signing key on their infrastructure
2. Sign the APKs users download with that key
3. Display your **app signing key certificate** (SHA-256) for the Play Console

> If you ever lose the upload key, you can request a reset via Play Console →
> Release → Setup → App integrity → "Request upload key reset". With Play App
> Signing, this does NOT require users to reinstall.

---

## 6. Privacy Policy (required by Play Data Safety form)

Host the privacy policy at a public URL. Options:

### Option A: GitHub Pages (free, recommended)

1. Create `docs/PRIVACY.md` in the repo (already done — see [`docs/PRIVACY.md`](docs/PRIVACY.md))
2. Convert to HTML and host via GitHub Pages:
   - Settings → Pages → Source: `main` branch, `/docs` folder
   - URL becomes: `https://tanvirturja.github.io/openagent-android/PRIVACY/` (or similar)
3. Or use a Jekyll theme — the markdown renders as HTML automatically

### Option B: Custom domain

Host at `https://yourdomain.com/openagent-privacy.html`. Update the Play Console "Privacy Policy" field.

### Required Play Console field

In Play Console → App content → Privacy Policy, paste the URL. The page must:
- Be publicly reachable (no login wall)
- Explicitly describe data collection, sharing, security practices
- Provide a contact email

See [`docs/PRIVACY.md`](docs/PRIVACY.md) for the full policy text.

---

## 7. Data Safety form (Play Console)

App content → Data safety → Start filling.

For OpenAgent, every data category is **"No"** with the exception of two subtle cases. Here's the precise mapping:

| Data category | Collected by developer? | Notes |
|---|---|---|
| Personal info (name, email, address) | **No** | |
| Financial info | **No** | |
| Health & fitness | **No** | |
| Messages | **No** | User chats are stored on-device only, never transmitted to the developer. They DO leave the device when sent to a user-configured third-party LLM, but that's outside the developer's data handling. |
| Photos & videos | **No** | |
| Files & docs | **No** | Same as Messages — local-only, not collected by developer. |
| Calendar | **No** | |
| Contacts | **No** | |
| App activity (search history, etc.) | **No** | On-device only; not sent to developer. |
| Web browsing history | **No** | Search queries go directly to DuckDuckGo or the user's configured search provider; the developer does not collect them. |
| App info & performance (crash logs, diagnostics) | **No** | No crash reporter or analytics SDK included. |
| Device or other IDs | **No** | |

**Important:** Play's exact wording matters. If a question asks "does this data leave the device?" the answer for messages/search queries is technically **yes** (sent to the user's configured provider). The honest framing:

> This app transmits user-entered text (chat messages, search queries, voice
> audio) directly to the LLM / search / speech / MCP providers configured by
> the user. The developer of this app does not operate any server and does
> not collect, transmit, or store any user data. All user content remains on
> the user's device except for the calls the user explicitly makes to their
> own configured third-party APIs.

Add this as a note in the "Data security" / "Practices" section of the form.

---

## 8. Content rating (IARC questionnaire)

App content → Content rating → Start questionnaire.

| Question | Answer |
|---|---|
| Does your app contain cartoon violence? | No |
| Does your app contain realistic violence? | No |
| Does your app contain sexual content? | No |
| Does your app contain profanity or crude humor? | No |
| Does your app contain user-generated content that is not moderated? | **Yes** (LLM output can produce any text) |
| Does your app allow users to interact with each other? | No |
| Does your app share user location? | No |
| ... | (everything else: No) |

Expected rating: **Teen** (for uncontrolled user-generated content from LLM). Confirm by submitting.

---

## 9. Target API level

Play Console requires `targetSdk` within 1 year of the latest Android release.

| Property | Current value | Play requirement (as of 2026-07) |
|---|---|---|
| `targetSdk` | 35 (Android 15) | ✓ Compliant |
| `compileSdk` | 35 | ✓ |

For new apps: targetSdk must be within 1 year of latest at submission.
For existing apps: 31 Aug deadline each year. Plan an annual bump.

---

## 10. Store listing assets

Prepare these before submission:

| Asset | Spec | Tool |
|---|---|---|
| App icon | 512×512 PNG, 32-bit, no alpha | Android Studio Image Asset Studio |
| Feature graphic | 1024×500 PNG/JPG | Any image editor |
| Phone screenshots | 2-8 shots, 320-3840 px, 16:9 or 9:16 | `adb exec-out screencapture -p > shot.png` |
| Short description | ≤ 80 chars | — |
| Full description | ≤ 4000 chars | — |
| App category | Tools or Productivity | — |
| Tags | AI, Chatbot, Productivity, Privacy | — |

### Suggested short description
> Local-first AI chat with Deep Research, MCP, voice. BYO API key.

### Suggested full description (paste into Play Console)

```
OpenAgent is a fully open-source, local-first AI assistant. No login, no
cloud account, no developer backend — all data stays on your device.

PLUG IN YOUR OWN PROVIDERS
• LLM: OpenAI, Anthropic Claude, Google Gemini, Ollama, or any
  OpenAI-compatible REST endpoint
• Search: DuckDuckGo (free, no key — default!), Tavily, Brave, SerpAPI,
  SearxNG, or custom
• Speech: Android local STT/TTS, Whisper, Deepgram, cloud TTS

WORKS OUT OF THE BOX
DuckDuckGo search requires no API key — start researching immediately on
first launch. Add other providers from Settings whenever you want.

DEEP RESEARCH
Plan → Search → Fetch → Extract → Synthesize pipeline with ranking,
deduplication, SafeSearch, and SSRF protection. Browse sources with full
extracted content. Share the synthesized report via Android's share sheet.

CHAT
Streaming responses, full markdown rendering (headings, lists, code blocks,
links, blockquotes), tool execution, edit/retry/branch, file attachments.

18 BUILT-IN TOOLS + MCP
Calculator, datetime, web search, web fetch, notes CRUD, file read/write,
schedule CRUD, workspace search, trigger_research, plus Model Context
Protocol (MCP) client for connecting to external tool servers (protocol
2025-06-18, multi-server, heartbeat auto-reconnect).

VOICE
Push-to-talk and continuous modes with real-time waveform, STT → LLM → TTS
pipeline, barge-in support.

WORKSPACES & FILES
Isolated projects, file browser with PDF/DOCX/TXT/MD/CSV/JSON import,
chunked text extraction, note editor with tags.

PRIVACY FIRST
• No analytics, telemetry, or crash reporters
• API keys encrypted via Android Keystore (AES-GCM)
• All user data on-device, never sent to the developer
• Backup explicitly disabled — your data never leaves your device
• Webpage fetches blocked from private IPs / cloud metadata (SSRF guard)
• DuckDuckGo as default search (no key, no tracking)

100% OPEN SOURCE
GitHub: https://github.com/TanvirTurja/openagent-android
License: see LICENSE

OpenAgent is not affiliated with OpenAI, Anthropic, Google, DuckDuckGo, or
any other provider. All trademarks belong to their respective owners.
```

---

## 11. Upload & rollout

### Step 1: Upload to internal testing

Play Console → Release → Internal testing → Create new release:
1. Upload `app-release.aab`
2. Release name: `2.0.0 (build 2)`
3. Release notes: paste the changelog
4. Review and roll out

### Step 2: Pre-launch report

Play runs automated tests on 12+ reference devices. Wait ~30 minutes, then check:
Play Console → Testing → Pre-launch report

Fix every crash/ANR shown. Common gotchas:
- API key missing on test devices → expected, suppress in pre-launch config
- Screenshot diffs flagged → expected for non-deterministic UI, dismiss

### Step 3: Closed testing (optional, recommended)

Promote to Closed testing with 10-100 trusted testers:
Play Console → Release → Closed testing → Manage → Promote from internal

Share the opt-in link with testers. Collect feedback for 1-2 weeks.

### Step 4: Open testing (optional)

Promote to Open testing (anyone with the opt-in link):
Play Console → Release → Open testing → Promote from closed

### Step 5: Production

Play Console → Release → Production → Create new release:
1. Promote from open testing (or upload a fresh AAB)
2. **Staged rollout**: start at 10%
3. Watch crash/ANR dashboard daily for 3-7 days
4. Bump to 50%, then 100%

---

## 12. Tag the release

Once production rollout starts:

```bash
git tag -a v2.0.0 -m "v2.0.0

- DuckDuckGo free search provider (zero-config default)
- Search ranking, deduplication, SafeSearch plumbing
- SSRF guard + structured content extraction
- Deep research bug fixes (summary persists, real content used)
- 7 new built-in tools (notes/files/schedules CRUD + trigger_research)
- MCP protocol 2025-06-18 + multi-server + heartbeat + prompts
- Compose markdown renderer
- Research report UI (hero, animated stepper, share)
- 127 unit tests across 5 modules"

git push origin v2.0.0
```

GitHub will create a Release page at `https://github.com/TanvirTurja/openagent-android/releases/tag/v2.0.0`.

---

## 13. Post-release monitoring

Since OpenAgent has no in-app analytics, watch:
- **Play Console → Android vitals**: crash rate, ANR rate
- **Play Console → User feedback**: reviews
- **GitHub → Issues**: bug reports

If crash rate exceeds 1.09% (Play's "bad behaviour" threshold) on a release:
1. Identify the top crash from Play vitals stack traces
2. Cut a patch (`2.0.1`, `versionCode 3`) ASAP
3. Roll out to 100% immediately to stop the bleed

If a serious regression is found mid-rollout:
1. **Halt rollout** in Play Console (Production → Manage → Halt)
2. Either revert to previous version (Play keeps last 10 production releases) or ship a hotfix
3. Users who already updated stay on the buggy version — only a new release can fix them

---

## 14. Rollback

To roll back to a previous production version:

Play Console → Release → Production → Manage → **Release from previous rollout**

Play keeps the last 10 production releases available for rollback. The app
signing key must be the same (Play App Signing handles this automatically).

For DB migration issues:
- Additive migrations are safe to roll back (new columns become ignored on v1)
- Destructive migrations require a fresh migration script — write a v3→v2
  migration or use `fallbackToDestructiveMigrationOnDowngrade()` in extreme cases

---

## Appendix A: Common errors

| Error | Cause | Fix |
|---|---|---|
| `keystore.properties not found` | You haven't created it | Follow §3 |
| ` jarsigner: jar is unsigned` | `keystore.properties` exists but credentials are wrong | Verify the `storePassword`/`keyPassword` |
| Play Console rejects AAB as unsigned | Signing config didn't apply | Confirm `signingConfig = signingConfigs.findByName("release")` is in `buildTypes.release` |
| Play Console "Upload key differs" | You regenerated the keystore without requesting a reset | Request upload key reset via Play Console → App integrity |
| `versionCode already exists` | You forgot to bump | Edit `app/build.gradle.kts`, rebuild AAB |
| Pre-launch report crash on API key screen | Test devices don't have your key | Expected — suppress in pre-launch config |
| AAB > 150 MB | Bundle is too large | Enable resource shrinking (already on); split per-ABI if needed |

---

## Appendix B: Build sizes (v2.0.0)

| Artifact | Size |
|---|---|
| Debug APK | 21 MB |
| Release APK (unsigned) | 2.7 MB |
| Release AAB (signed) | ~5-8 MB expected |
| Per-ABI split APKs from AAB | ~3-4 MB each |

Release APK is 87% smaller than debug thanks to R8 + resource shrinking.
