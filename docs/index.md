---
layout: default
title: OpenAgent — Local-first AI for Android
description: "Open-source Android app: chat, voice, deep research, workspaces, and MCP — with your own LLM, search, and speech APIs. No login, no telemetry, no developer server."
---

<section class="hero">
  <div class="hero-inner">
    <img src="{{ site.baseurl }}/assets/img/logo.png" alt="OpenAgent logo" class="hero-logo" width="112" height="112" />
    <span class="hero-eyebrow"><span class="dot"></span> v2.0.0 · Open source · Android</span>
    <h1 class="hero-title">OpenAgent</h1>
    <p class="hero-tagline">Your data. Your keys. Your AI.</p>
    <p class="hero-sub">
      A local-first AI assistant for Android. Chat with streaming markdown,
      talk with voice, run deep research, and connect external tools through
      MCP — all powered by providers <em>you</em> choose.
    </p>
    <div class="hero-trust">
      <span><span class="check">✓</span> No login</span>
      <span><span class="check">✓</span> No telemetry</span>
      <span><span class="check">✓</span> No developer server</span>
      <span><span class="check">✓</span> MIT licensed</span>
    </div>
    <div class="hero-links">
      <a class="btn btn-primary" href="#get-started">Get started ↓</a>
      <a class="btn btn-secondary" href="https://github.com/TanvirTurja/openagent-android">View source ↗</a>
    </div>
  </div>
</section>

<!-- ════════════════════════════════════════════════════════════════
     FEATURES
     ════════════════════════════════════════════════════════════════ -->
<section id="features" class="section">
  <span class="section-eyebrow">What it does</span>
  <h2 class="section-title">One app. Six powerful surfaces.</h2>
  <p class="section-lead">
    Every feature is local-first. The only network calls are the ones you
    configure yourself — to your LLM, your search engine, your voice
    provider. The developer operates no backend.
  </p>

  <div class="features-grid">

    <div class="feature-card">
      <div class="feature-icon" aria-hidden="true">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
      </div>
      <h3>Chat</h3>
      <p>Multi-session conversations with streaming responses, full markdown rendering, edit / retry / branch, file attachments, and conversation search.</p>
      <div class="feature-meta">Streaming · Markdown · Tools</div>
    </div>

    <div class="feature-card">
      <div class="feature-icon" aria-hidden="true">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 1a3 3 0 0 0-3 3v8a3 3 0 0 0 6 0V4a3 3 0 0 0-3-3z"/><path d="M19 10v2a7 7 0 0 1-14 0v-2"/><line x1="12" y1="19" x2="12" y2="23"/><line x1="8" y1="23" x2="16" y2="23"/></svg>
      </div>
      <h3>Voice</h3>
      <p>Push-to-talk and continuous modes with real-time waveform visualization, STT → LLM → TTS pipeline, and barge-in support.</p>
      <div class="feature-meta">STT · TTS · Waveform</div>
    </div>

    <div class="feature-card">
      <div class="feature-icon" aria-hidden="true">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/><line x1="11" y1="8" x2="11" y2="14"/><line x1="8" y1="11" x2="14" y2="11"/></svg>
      </div>
      <h3>Deep research</h3>
      <p>Search → fetch → extract → rank → synthesize pipeline with ranking, deduplication, SafeSearch, and SSRF protection. Share the report via Android's share sheet.</p>
      <div class="feature-meta">Pipeline · Sources · Share</div>
    </div>

    <div class="feature-card">
      <div class="feature-icon" aria-hidden="true">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z"/></svg>
      </div>
      <h3>Workspaces &amp; files</h3>
      <p>Isolated projects with separate chats, notes, schedules, and tool permissions. Import PDF / DOCX / TXT / MD / CSV / JSON — extract, chunk, and query.</p>
      <div class="feature-meta">Isolated · Import · Chunk</div>
    </div>

    <div class="feature-card">
      <div class="feature-icon" aria-hidden="true">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z"/></svg>
      </div>
      <h3>18 tools + MCP</h3>
      <p>Calculator, datetime, web search/fetch, notes CRUD, file read/write, schedule CRUD, workspace search, trigger_research. Plus a Model Context Protocol client (protocol 2025-06-18) for external tool servers.</p>
      <div class="feature-meta">Built-in · MCP · Multi-server</div>
    </div>

    <div class="feature-card">
      <div class="feature-icon" aria-hidden="true">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>
      </div>
      <h3>Scheduler</h3>
      <p>Recurring background jobs via WorkManager — automated summaries, research runs, prompt execution, and MCP calls with run history and status tracking.</p>
      <div class="feature-meta">WorkManager · Recurring · History</div>
    </div>

  </div>
</section>

<!-- ════════════════════════════════════════════════════════════════
     PROVIDERS
     ════════════════════════════════════════════════════════════════ -->
<section id="providers" class="section">
  <span class="section-eyebrow">Bring your own</span>
  <h2 class="section-title">Plug in whoever you already trust.</h2>
  <p class="section-lead">
    OpenAgent ships with adapters for the providers below. Mix and match —
    swap any provider at runtime from Settings. Don't see yours? The
    "Custom" option lets you point at any OpenAI-compatible endpoint.
  </p>

  <div class="providers-grid">

    <div class="provider-col">
      <h3>LLM</h3>
      <ul class="provider-list">
        <li>OpenAI &amp; OpenAI-compatible</li>
        <li>Anthropic Claude</li>
        <li>Google Gemini</li>
        <li>Ollama (remote)</li>
        <li>Custom REST endpoint</li>
      </ul>
    </div>

    <div class="provider-col">
      <h3>Search <span class="provider-tag">Free default</span></h3>
      <ul class="provider-list">
        <li class="is-default">DuckDuckGo — no key required</li>
        <li>Tavily</li>
        <li>Brave Search</li>
        <li>SerpAPI</li>
        <li>SearXNG (your instance)</li>
        <li>Custom endpoint</li>
      </ul>
    </div>

    <div class="provider-col">
      <h3>Speech</h3>
      <ul class="provider-list">
        <li>Android local STT / TTS</li>
        <li>Whisper API</li>
        <li>Deepgram STT</li>
        <li>Cloud TTS</li>
      </ul>
    </div>

  </div>
</section>

<!-- ════════════════════════════════════════════════════════════════
     PRIVACY PILLARS
     ════════════════════════════════════════════════════════════════ -->
<section id="privacy" class="section">
  <span class="section-eyebrow">Privacy by design</span>
  <h2 class="section-title">Three rules the app cannot break.</h2>
  <p class="section-lead">
    These aren't marketing claims — they're enforced by the architecture
    and verifiable in the source. <a href="https://github.com/TanvirTurja/openagent-android">Audit every line on GitHub</a>.
  </p>

  <div class="pillars">

    <div class="pillar">
      <div class="pillar-num">01</div>
      <h3>Local-first by design</h3>
      <p>The developer operates no backend server. Your chats, files, research, and notes never leave your device — unless you send them to a provider you configured.</p>
      <ul>
        <li>Chats, files, research → app's private storage</li>
        <li>Backups explicitly disabled (no Google One, no device transfer)</li>
        <li>Zero analytics, crash reporters, or telemetry SDKs</li>
      </ul>
    </div>

    <div class="pillar">
      <div class="pillar-num">02</div>
      <h3>Bring your own keys</h3>
      <p>API keys live in the Android Keystore, encrypted with AES-GCM (hardware-backed on StrongBox / TEE devices). They never leave the device except to the provider they belong to.</p>
      <ul>
        <li>Android Keystore + AES/GCM/NoPadding</li>
        <li>Keys redacted from all logs</li>
        <li>Cleartext HTTP blocked by default</li>
      </ul>
    </div>

    <div class="pillar">
      <div class="pillar-num">03</div>
      <h3>You send what you choose</h3>
      <p>Every outbound network call goes to a provider <em>you</em> configured in Settings. Webpage fetches are SSRF-guarded. DuckDuckGo redirects use a strict host check.</p>
      <ul>
        <li>SSRF guard: blocks RFC 1918, loopback, link-local, cloud metadata</li>
        <li>Lookalike-domain protection on DuckDuckGo redirects</li>
        <li>You can audit every URL the app calls</li>
      </ul>
    </div>

  </div>

  <p class="pillars-cta">
    <a class="btn btn-ghost" href="{{ site.baseurl }}/PRIVACY/">Read the full privacy policy →</a>
  </p>
</section>

<!-- ════════════════════════════════════════════════════════════════
     GET STARTED
     ════════════════════════════════════════════════════════════════ -->
<section id="get-started" class="section">
  <span class="section-eyebrow">Get started</span>
  <h2 class="section-title">Three paths. Pick yours.</h2>
  <p class="section-lead">
    OpenAgent is not yet on Google Play (in submission). Until it is,
    build from source or sideload the debug APK — both take about five
    minutes.
  </p>

  <div class="getting-started">

    <div class="gs-card">
      <span class="gs-step">1</span>
      <h3>Clone &amp; build</h3>
      <p>Requires Android Studio Ladybug+, JDK 17+, Android SDK 35. Debug build needs no signing.</p>
      <div class="gs-cmd"><span class="comment"># clone</span>
git clone https://github.com/TanvirTurja/openagent-android.git
cd openagent-android</div>
      <div class="gs-cmd"><span class="comment"># build (Windows: set JAVA_HOME first)</span>
<span class="prompt">$</span> ./gradlew assembleDebug</div>
    </div>

    <div class="gs-card">
      <span class="gs-step">2</span>
      <h3>Install on device</h3>
      <p>Plug in an Android 8.0+ device with USB debugging on, then sideload the APK.</p>
      <div class="gs-cmd"><span class="prompt">$</span> adb install -r app/build/outputs/apk/debug/app-debug.apk</div>
      <p style="margin-top: 0.85rem;">Or drag the APK from <code>app/build/outputs/apk/debug/</code> onto an emulator.</p>
    </div>

    <div class="gs-card">
      <span class="gs-step">3</span>
      <h3>Configure providers</h3>
      <p>On first launch, onboarding walks you through provider setup. DuckDuckGo search works with zero config — start researching immediately.</p>
      <p style="margin: 0.85rem 0 0;">Add OpenAI / Anthropic / Gemini / Ollama from <strong>Settings → Providers</strong> whenever you're ready.</p>
    </div>

  </div>

  <p class="pillars-cta" style="margin-top: 2.5rem;">
    <a class="btn btn-secondary" href="https://github.com/TanvirTurja/openagent-android/blob/main/README.md">Full build docs ↗</a>
    <a class="btn btn-ghost" href="https://github.com/TanvirTurja/openagent-android/blob/main/RELEASE.md">Release guide ↗</a>
  </p>
</section>

<!-- ════════════════════════════════════════════════════════════════
     OPEN SOURCE BAND
     ════════════════════════════════════════════════════════════════ -->
<section class="oss-band">
  <div class="section">
    <span class="section-eyebrow center">Open source · MIT licensed</span>
    <h2>Audit every line. Fork it. Ship your own.</h2>
    <p>
      OpenAgent is 100% open source — no proprietary blobs, no hidden SDKs,
      no "core" vs "enterprise" split. If something feels off, read the code
      and open an issue.
    </p>
    <div class="hero-links">
      <a class="btn btn-primary" href="https://github.com/TanvirTurja/openagent-android">★ Star on GitHub</a>
      <a class="btn btn-secondary" href="https://github.com/TanvirTurja/openagent-android/blob/main/LICENSE">MIT License ↗</a>
    </div>
  </div>
</section>
