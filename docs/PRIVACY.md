---
layout: default
title: Privacy Policy
permalink: /PRIVACY/
---

<div class="main-content">

# OpenAgent Android — Privacy Policy

**Last updated:** July 18, 2026  
**Effective date:** July 18, 2026

This privacy policy describes how OpenAgent ("the app", "we", "us") handles data. By installing or using OpenAgent, you agree to the practices described here.

> **The short version:** OpenAgent is a local-first app. We do not operate any server. We do not collect, transmit, or store any of your data. Everything you do in the app stays on your device unless you explicitly send it to a third-party provider that you have configured.

---

## 1. Who we are

OpenAgent is an open-source Android application developed by TanvirTurja and published on Google Play under the package name `com.tanvirts.turja.openagent`.

- **Source code:** https://github.com/TanvirTurja/openagent-android
- **License:** see the `LICENSE` file in the repository
- **Contact:** open an issue at https://github.com/TanvirTurja/openagent-android/issues

---

## 2. The core principle: local-first

OpenAgent is built around a single design principle: **your data never leaves your device unless you explicitly send it to a third-party service you have configured yourself.**

Concretely:
- The developer of OpenAgent operates **no backend server**.
- OpenAgent does **not** include any analytics SDK, crash reporter, telemetry, or tracking library.
- OpenAgent does **not** upload your chats, research, files, notes, audio, search history, or settings to any server controlled by the developer.
- All data you create in the app is stored locally on your Android device using standard Android storage APIs.

---

## 3. What data is stored on your device

| Data type | Where stored | Example |
|---|---|---|
| Chat conversations | App's private database | Your message history with the LLM |
| Research sessions | App's private database | Queries, sources, synthesized summaries |
| Notes & files | App's private storage | Text notes, imported PDFs (parsed text only) |
| Voice sessions | App's private storage | Transcripts (audio is not retained unless you save explicitly) |
| Workspace metadata | App's private database | Workspace names, schedules, tool permissions |
| **API keys** | Android Keystore (AES-GCM encrypted) | Your OpenAI / Anthropic / search provider keys |
| App preferences | Android DataStore | Theme, language, SafeSearch, active provider |

None of this data is ever transmitted to the developer.

### Backups are disabled

OpenAgent opts out of both Google cloud backup and Android device-to-device transfer via `android:allowBackup="false"` and the `data_extraction_rules.xml` resource. Your data will not be included in Google One backups, will not be restored on a new device from a backup, and will not migrate via Android's device transfer feature. This is intentional — even with encryption, we do not want user content (including API keys) to leave the device via backup channels.

**Consequence:** if you uninstall OpenAgent or factory-reset your device, **all data is permanently lost**. There is no recovery mechanism.

---

## 4. What data leaves your device (and to whom)

OpenAgent makes outbound network calls **only** to the third-party providers you explicitly configure in Settings. The app does not decide where to send data — you do.

### 4.1 LLM providers

When you send a chat message, the message text (plus any attachments, file content, or tool outputs included in the conversation) is sent to the LLM provider you have configured:

| Provider | Recipient | Their privacy policy |
|---|---|---|
| OpenAI (and OpenAI-compatible) | OpenAI / your custom endpoint | https://openai.com/privacy |
| Anthropic Claude | Anthropic | https://www.anthropic.com/legal/privacy |
| Google Gemini | Google | https://policies.google.com/privacy |
| Ollama (remote) | Your Ollama server | Your server's policy |
| Custom REST | Your custom endpoint | Your endpoint's policy |

The content sent includes the full conversation history required for the model to respond coherently. OpenAgent does not redact or filter this content before transmission.

### 4.2 Search providers

When you perform a research query or trigger a web search tool, the query is sent to your configured search provider:

| Provider | Recipient | Their privacy policy |
|---|---|---|
| **DuckDuckGo (default)** | DuckDuckGo | https://duckduckgo.com/privacy |
| Tavily | Tavily | https://tavily.com/privacy |
| Brave Search | Brave | https://brave.com/privacy/browser/ |
| SerpApi | SerpApi | https://serpapi.com/privacy-policy |
| SearXNG | Your SearXNG instance | Your instance's policy |
| Custom | Your custom endpoint | Your endpoint's policy |

When OpenAgent fetches the full content of a webpage from a search result URL, your device connects **directly to that webpage's server**. The webpage owner sees your IP address and request metadata. OpenAgent does not proxy these requests.

### 4.3 Speech providers

When you use voice features, audio data is sent to your configured STT/TTS provider:

| Provider | Recipient | Their privacy policy |
|---|---|---|
| Android local STT/TTS | Stays on-device | (No third party) |
| Whisper API | OpenAI | https://openai.com/privacy |
| Deepgram | Deepgram | https://deepgram.com/privacy |
| Cloud TTS | Your configured provider | Provider's policy |

### 4.4 MCP (Model Context Protocol) servers

If you configure MCP servers in Settings, OpenAgent connects to them via WebSocket (and Streamable HTTP in future versions) and exchanges JSON-RPC messages. The content of these messages depends on which tools the MCP server exposes — it may include chat context, file contents, or arbitrary arguments.

**You are responsible for reviewing the privacy practices of any MCP server you connect to.**

### 4.5 Summary: third-party recipients

OpenAgent itself does not transmit user data to any party other than the user-configured providers listed above. Each of those providers has their own privacy policy that governs what they do with the data once received. **OpenAgent is not responsible for the data handling practices of third-party providers.**

---

## 5. Permissions requested by OpenAgent

| Permission | Why required |
|---|---|
| `INTERNET` | Make outbound calls to user-configured LLM / search / speech / MCP providers |
| `RECORD_AUDIO` | Voice features (push-to-talk, continuous mode) — audio is processed by your configured STT provider |
| `READ_EXTERNAL_STORAGE` (maxSdk=32) | Import files on Android 12 and below |
| `READ_MEDIA_IMAGES` | Import image files |
| `READ_MEDIA_AUDIO` | Import audio files |
| `READ_MEDIA_VISUAL_USER_SELECTED` | Android 14+ partial photo library access — user explicitly selects which photos to import |
| `POST_NOTIFICATIONS` | Show research / scheduler completion notifications |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_MICROPHONE` | Keep voice recording alive when app goes to background |
| `VIBRATE` | Haptic feedback for UI events |
| `WAKE_LOCK` | Keep CPU awake during long research jobs |

**Permissions OpenAgent does NOT request:**
- Location (neither coarse nor fine)
- Contacts
- Camera
- Calendar
- Call log
- SMS
- Phone state
- Bluetooth
- Any `READ_WRITE_*` storage permission beyond file import

---

## 6. Security measures

- **API keys** are stored encrypted using AES-GCM via the Android Keystore. The Keystore is hardware-backed on devices that support it (StrongBox or TEE).
- **No cleartext HTTP** — `network_security_config.xml` blocks plaintext traffic by default.
- **SSRF protection** — webpage fetches are blocked from hitting private IPs (RFC 1918), loopback, link-local addresses, cloud metadata endpoints (`169.254.169.254`, `metadata.google.internal`), and internal-looking TLDs (`.local`, `.internal`, `.lan`, `.intranet`).
- **DuckDuckGo redirect resolution** uses a strict host check so lookalike domains (e.g. `duckduckgo.com.evil.com`) cannot trick the app into following malicious redirects.
- **Logs** redact sensitive fields (API keys, auth tokens) before output.

---

## 7. Children's privacy

OpenAgent is rated **Teen** on Google Play (per the IARC content rating questionnaire) because LLM output is user-generated and not pre-moderated. The app is not directed at children under 13, and we do not knowingly collect any personal information from children. If you believe a child has provided personal information to a third-party provider through OpenAgent, contact that provider directly — OpenAgent itself does not collect any data.

---

## 8. International users

OpenAgent does not perform geolocation, does not localize data storage by region, and does not transfer data across borders (because it does not collect or transmit data to the developer). The only cross-border data transfers that occur are the explicit calls **you** make to your configured third-party providers, which may have servers in any country. Review each provider's privacy policy for their data transfer practices.

---

## 9. Your rights

Because OpenAgent does not collect any of your data, traditional data-subject rights (access, rectification, erasure, portability) are exercised by managing the data directly on your device:

- **Access:** All data is visible in the app's UI (chats, files, research, settings)
- **Rectification:** Edit notes, delete messages, change settings directly in the app
- **Erasure:** Clear app data from Android Settings → Apps → OpenAgent → Storage → Clear Data, or uninstall the app
- **Portability:** Export notes via the in-app share sheet; export research reports via the share button

For data held by your configured third-party providers (e.g. your OpenAI conversation history on OpenAI's servers), exercise your rights directly with that provider under their privacy policy.

---

## 10. Changes to this policy

If we materially change this privacy policy, we will:
1. Update the "Last updated" date at the top
2. Update the in-app privacy policy link (in Onboarding and Settings)
3. Notify users via the next app update's release notes on Google Play

Material changes do not apply retroactively to data already on your device (which we do not have access to in any case).

---

## 11. Open source

OpenAgent is 100% open source. You can audit every line of code that handles your data at:
**https://github.com/TanvirTurja/openagent-android**

If you believe the app behaves in a way that contradicts this policy, please open an issue with reproduction steps. We take discrepancies between documented and actual behavior seriously.

---

## 12. Contact

- **Bug reports & privacy concerns:** https://github.com/TanvirTurja/openagent-android/issues
- **Security disclosures:** open a private security advisory on GitHub (Security tab → Report a vulnerability)

We do not provide a direct email for privacy inquiries because we do not operate any server or service that processes user data. All concerns are tracked publicly via GitHub issues unless they involve a security vulnerability (in which case use the private advisory flow).

---

*This privacy policy is provided as markdown for transparency. The rendered version is hosted at [https://tanvirturja.github.io/openagent-android/PRIVACY/](https://tanvirturja.github.io/openagent-android/PRIVACY/).*

</div>
