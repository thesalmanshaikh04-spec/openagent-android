---
layout: default
title: Privacy Policy
permalink: /PRIVACY/
description: "OpenAgent collects nothing. Everything stays on your device unless you send it to a provider you configured. Full policy, plain English, no legalese."
---

<div class="doc-hero">
  <span class="doc-eyebrow">Legal</span>
  <h1 class="doc-title">Privacy Policy</h1>
  <p class="doc-meta">
    Last updated <strong>July 18, 2026</strong>
    <span class="sep">·</span> Effective <strong>July 18, 2026</strong>
    <span class="sep">·</span>
    <a href="https://github.com/TanvirTurja/openagent-android/blob/main/docs/PRIVACY.md">View source on GitHub</a>
  </p>
</div>

<div class="tldr">
  <div class="tldr-card">
    <h2>The short version</h2>
    <ul>
      <li>
        <span class="label">What we collect</span>
        <span class="value"><strong>Nothing.</strong> No analytics, no crash reports, no telemetry, no advertising IDs.</span>
      </li>
      <li>
        <span class="label">Where data lives</span>
        <span class="value"><strong>On your device.</strong> Chats, files, research, notes, voice transcripts, settings — all local.</span>
      </li>
      <li>
        <span class="label">What leaves</span>
        <span class="value">Only what <strong>you</strong> send, only to providers <strong>you</strong> configured (LLM / search / speech / MCP).</span>
      </li>
      <li>
        <span class="label">Backups</span>
        <span class="value"><strong>Disabled.</strong> Your data will not appear in Google One or device-to-device transfer.</span>
      </li>
      <li>
        <span class="label">The developer's server</span>
        <span class="value"><strong>Does not exist.</strong> There is no backend this app talks to that the developer operates.</span>
      </li>
    </ul>
  </div>
</div>

<div class="doc-layout">

  <aside class="doc-toc" aria-label="On this page">
    <h2>On this page</h2>
    <ul>
      <li><a class="toc-link" href="#who-we-are">1. Who we are</a></li>
      <li><a class="toc-link" href="#stored">2. What's stored</a></li>
      <li><a class="toc-link" href="#leaves">3. What leaves</a></li>
      <li><a class="toc-link" href="#permissions">4. Permissions</a></li>
      <li><a class="toc-link" href="#security">5. Security</a></li>
      <li><a class="toc-link" href="#backups">6. Backups &amp; uninstall</a></li>
      <li><a class="toc-link" href="#rights">7. Your rights</a></li>
      <li><a class="toc-link" href="#children">8. Children</a></li>
      <li><a class="toc-link" href="#international">9. International</a></li>
      <li><a class="toc-link" href="#changes">10. Changes</a></li>
      <li><a class="toc-link" href="#contact">11. Contact</a></li>
    </ul>
  </aside>

  <div class="prose" markdown="1">

This policy describes how OpenAgent ("the app") handles data. By installing or using OpenAgent, you agree to the practices described here. Throughout this policy, **"the developer"** refers to the single maintainer of the project, TanvirTurja. **"We"** is used as a shorthand for the developer + the app.

The app is published on Google Play under the package name `com.tanvirts.turja.openagent`.

## 1. Who we are {#who-we-are}

OpenAgent is an open-source Android application developed and maintained by **TanvirTurja**.

- **Source code:** [github.com/TanvirTurja/openagent-android](https://github.com/TanvirTurja/openagent-android)
- **License:** [MIT](https://github.com/TanvirTurja/openagent-android/blob/main/LICENSE)
- **Bug reports & privacy concerns:** [open a GitHub issue](https://github.com/TanvirTurja/openagent-android/issues)
- **Security disclosures:** GitHub Security tab → "Report a vulnerability" (private advisory)

OpenAgent is not affiliated with OpenAI, Anthropic, Google, DuckDuckGo, Brave, Tavily, Deepgram, or any other provider. All trademarks belong to their respective owners.

## 2. What's stored on your device {#stored}

OpenAgent is built around a single design principle: **your data never leaves your device unless you explicitly send it to a third-party service you have configured yourself.**

| Data type | Where stored | Notes |
|---|---|---|
| Chat conversations | App's private Room database | Message history with the LLM |
| Research sessions | App's private Room database | Queries, sources, synthesized summaries |
| Notes & files | App's private storage | Text notes; imported PDFs are stored as extracted text only |
| Voice sessions | App's private storage | Transcripts; raw audio is held in cache only during a session and discarded after transcription |
| Workspace metadata | App's private Room database | Workspace names, schedules, tool permissions |
| **API keys** | Android Keystore (AES-GCM encrypted) | OpenAI / Anthropic / search / speech keys — never plaintext |
| App preferences | Android DataStore | Theme, language, SafeSearch, active provider |

None of this data is ever transmitted to the developer.

## 3. What leaves your device (and to whom) {#leaves}

OpenAgent makes outbound network calls **only** to the third-party providers you explicitly configure in Settings. The app does not decide where to send data — you do.

### 3.1 LLM providers

When you send a chat message, the message text (plus any attachments, file content, or tool outputs in the conversation) is sent to the LLM provider you have configured:

| Provider | Recipient | Their privacy policy |
|---|---|---|
| OpenAI (and OpenAI-compatible) | OpenAI / your custom endpoint | [openai.com/privacy](https://openai.com/privacy) |
| Anthropic Claude | Anthropic | [anthropic.com/legal/privacy](https://www.anthropic.com/legal/privacy) |
| Google Gemini | Google | [policies.google.com/privacy](https://policies.google.com/privacy) |
| Ollama (remote) | Your Ollama server | Your server's policy |
| Custom REST | Your custom endpoint | Your endpoint's policy |

The content sent includes the full conversation history required for the model to respond coherently. OpenAgent does not redact or filter this content before transmission.

### 3.2 Search providers

When you perform a research query or trigger a web search tool, the query is sent to your configured search provider:

| Provider | Recipient | Their privacy policy |
|---|---|---|
| **DuckDuckGo (default)** | DuckDuckGo | [duckduckgo.com/privacy](https://duckduckgo.com/privacy) |
| Tavily | Tavily | [tavily.com/privacy](https://tavily.com/privacy) |
| Brave Search | Brave | [brave.com/privacy/browser](https://brave.com/privacy/browser/) |
| SerpApi | SerpApi | [serpapi.com/privacy-policy](https://serpapi.com/privacy-policy) |
| SearXNG | Your SearXNG instance | Your instance's policy |
| Custom | Your custom endpoint | Your endpoint's policy |

When OpenAgent fetches the full content of a webpage from a search result URL, your device connects **directly to that webpage's server**. The webpage owner sees your IP address and request metadata. OpenAgent does not proxy these requests.

### 3.3 Speech providers

When you use voice features, audio data is sent to your configured STT/TTS provider:

| Provider | Recipient | Their privacy policy |
|---|---|---|
| Android local STT/TTS | Stays on-device | (No third party) |
| Whisper API | OpenAI | [openai.com/privacy](https://openai.com/privacy) |
| Deepgram | Deepgram | [deepgram.com/privacy](https://deepgram.com/privacy) |
| Cloud TTS | Your configured provider | Provider's policy |

### 3.4 MCP servers

If you configure MCP (Model Context Protocol) servers in Settings, OpenAgent connects to them via WebSocket and exchanges JSON-RPC messages. (A Streamable-HTTP transport is in development; until then, both transport modes route through the WebSocket client.) The content of these messages depends on which tools the MCP server exposes — it may include chat context, file contents, or arbitrary arguments.

**You are responsible for reviewing the privacy practices of any MCP server you connect to.**

### 3.5 Summary

OpenAgent itself does not transmit user data to any party other than the user-configured providers listed above. Each provider has their own privacy policy governing what they do with the data once received. **OpenAgent is not responsible for the data handling practices of third-party providers.**

## 4. Permissions requested by OpenAgent {#permissions}

| Permission | Why required |
|---|---|
| `INTERNET` | Outbound calls to user-configured LLM / search / speech / MCP providers |
| `RECORD_AUDIO` | Voice features (push-to-talk, continuous mode) |
| `READ_EXTERNAL_STORAGE` (maxSdk=32) | Import files on Android 12 and below |
| `READ_MEDIA_IMAGES` | Import image files |
| `READ_MEDIA_AUDIO` | Import audio files |
| `READ_MEDIA_VISUAL_USER_SELECTED` | Android 14+ partial photo library access |
| `POST_NOTIFICATIONS` | Research / scheduler completion notifications |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_MICROPHONE` | Keep voice recording alive in background |
| `VIBRATE` | Haptic feedback for UI events |
| `WAKE_LOCK` | Keep CPU awake during long research jobs |

**Permissions OpenAgent does NOT request:** Location, Contacts, Camera, Calendar, Call log, SMS, Phone state, Bluetooth, or any storage permission beyond file import. The full manifest is [auditable on GitHub](https://github.com/TanvirTurja/openagent-android/blob/main/app/src/main/AndroidManifest.xml).

## 5. Security measures {#security}

- **API keys** encrypted via AES-GCM using Android Keystore (hardware-backed on StrongBox / TEE devices).
- **No cleartext HTTP** — `network_security_config.xml` blocks plaintext traffic by default.
- **SSRF protection** — webpage fetches are blocked from private IPs (RFC 1918), loopback, link-local, cloud metadata endpoints (`169.254.169.254`, `metadata.google.internal`), and internal TLDs (`.local`, `.internal`, `.lan`, `.intranet`). Redirect chains are re-checked at every hop.
- **DuckDuckGo redirect resolution** uses a strict host check so lookalike domains (e.g. `duckduckgo.com.evil.com`) cannot trick the app into following malicious redirects.
- **Logs** redact sensitive fields (API keys, auth tokens) before output.

## 6. Backups & uninstall {#backups}

OpenAgent opts out of both Google cloud backup and Android device-to-device transfer via `android:allowBackup="false"`, `android:fullBackupContent="false"`, and a `data_extraction_rules.xml` resource that excludes all domains. Your data will **not** be included in Google One backups, will **not** be restored on a new device from a backup, and will **not** migrate via Android's device transfer feature.

This is intentional — even with encryption, the developer does not want user content (including API keys) to leave the device via backup channels.

**Consequence:** if you uninstall OpenAgent or factory-reset your device, **all data is permanently lost.** There is no recovery mechanism. Export anything you want to keep (notes via in-app share sheet, research reports via the share button) before uninstalling.

## 7. Your rights {#rights}

Because OpenAgent does not collect any of your data, there is nothing for the developer to access, rectify, erase, or port on your behalf. You exercise every one of these rights by managing the data directly on your device:

| Right | How you exercise it |
|---|---|
| **Access** | All data is visible in the app's UI (chats, files, research, settings) |
| **Rectification** | Edit notes, delete messages, change settings directly in the app |
| **Erasure** | Clear app data from Android Settings → Apps → OpenAgent → Storage → Clear Data, or uninstall |
| **Portability** | Export notes via the in-app share sheet; export research reports via the share button |

For data held by your configured third-party providers (e.g. your OpenAI conversation history on OpenAI's servers), exercise your rights directly with that provider under their privacy policy.

## 8. Children's privacy {#children}

OpenAgent is rated **Teen** on Google Play (per the IARC content rating questionnaire) because LLM output is user-generated and not pre-moderated. The app is not directed at children under 13, and the developer does not knowingly collect any personal information from children. OpenAgent collects no personal information from anyone, of any age.

If you believe a child has provided personal information to a third-party provider through OpenAgent, contact that provider directly.

## 9. International users {#international}

OpenAgent does not perform geolocation, does not localize data storage by region, and does not transfer data across borders — because it does not collect or transmit data to the developer. The only cross-border data transfers are the explicit calls **you** make to your configured third-party providers. Review each provider's privacy policy for their data transfer practices.

## 10. Changes to this policy {#changes}

If the developer materially changes this privacy policy, the change will be:

1. Reflected in the "Last updated" date at the top of this page.
2. Committed to the public Git history on GitHub (you can [subscribe to commits](https://github.com/TanvirTurja/openagent-android/commits/main/docs/PRIVACY.md) of this file).
3. Mentioned in the next app update's release notes on Google Play.

Material changes do not apply retroactively to data already on your device (which the developer has no access to in any case).

## 11. Contact {#contact}

- **Bug reports & privacy concerns:** [github.com/TanvirTurja/openagent-android/issues](https://github.com/TanvirTurja/openagent-android/issues)
- **Security disclosures:** open a private security advisory on GitHub (Security tab → "Report a vulnerability")

The developer does not publish a direct email for privacy inquiries because there is no server, service, or staff that processes user data — every concern can be tracked transparently via GitHub issues. If you need a private channel (e.g. for a security vulnerability that shouldn't be public yet), use the private GitHub security advisory flow; the developer checks it regularly.

If you are filling out a form (such as a Play Console Data Safety form) that requires an email address, use the email on the developer's GitHub profile.

  </div>
</div>

<div class="doc-end">
  <span>OpenAgent · v2.0.0 · MIT licensed</span>
  <a href="#main">↑ Back to top</a>
</div>
