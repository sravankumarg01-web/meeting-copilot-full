# ⚡ MeetingCopilot Full — All-in-One AI Interview Assistant

Real-time AI interview assistant with **unlimited AI tokens**. Everything bundled in one repo — no Docker required.

## What's Included

```
meeting-copilot-full/
├── src/main/java/copilot/    ← Java desktop app (AI assistant)
├── freellmapi/                ← FreeLLMAPI (unlimited AI gateway, Node.js)
├── run.sh                     ← One command starts everything (Mac/Linux)
├── run.bat                    ← One command starts everything (Windows)
└── build.gradle
```

## Prerequisites

| Tool | Required | Install |
|---|---|---|
| **Java 17+** | ✅ Yes | https://docs.aws.amazon.com/corretto/latest/corretto-17-ug/downloads-list.html |
| **Node.js 18+** | ✅ Yes (for FreeLLMAPI) | https://nodejs.org |
| **Git** | For cloning | https://git-scm.com |
| Docker | ❌ NOT needed | — |

## Setup — Windows

```cmd
git clone https://github.com/YOUR_USERNAME/meeting-copilot-full.git
cd meeting-copilot-full
gradlew.bat fatJar
run.bat
```

## Setup — macOS / Linux

```bash
git clone https://github.com/YOUR_USERNAME/meeting-copilot-full.git
cd meeting-copilot-full
./gradlew fatJar
./run.sh
```

## What Happens When You Run

1. **FreeLLMAPI starts** automatically on `http://localhost:3001` (Node.js, no Docker)
2. **MeetingCopilot app** launches with the AI assistant UI
3. When you close the app, FreeLLMAPI stops automatically

## First-Time Setup

1. Run the app (above commands)
2. Open **http://localhost:3001** in your browser → Create account
3. Go to **Keys** → Add free provider keys:

| Provider | Free key from | What it gives you |
|---|---|---|
| **Groq** | https://console.groq.com | Fast AI (14,400 req/day) |
| **Google AI** | https://aistudio.google.com/apikey | AI + vision (free) |
| **Mistral** | https://console.mistral.ai | Quality AI (free tier) |

4. Copy the unified key from the Keys page (starts with `freellmapi-...`)
5. In the MeetingCopilot app, click **🔑 Keys** → paste the FreeLLMAPI key → OK
6. Click **▶ Start** → speak → answers appear

## Features

- 🎙️ 3 STT engines (AssemblyAI, Deepgram, Vosk offline)
- 🧠 6 AI providers (FreeLLMAPI unlimited, Gemini, OpenAI, Claude, Ollama, All)
- 🚀 Unlimited AI tokens via FreeLLMAPI (runs with Node.js, no Docker)
- ⚡ Auto question detection with instant answers
- 📸 Screen capture + mouse region selection
- 🖱️ Drag-to-select screen regions for AI analysis
- 📋 Job description intelligence (upload JD, match vs resume)
- 🎯 10 answer modes (Auto, Glance, Coding, System Design, etc.)
- 💬 Follow-up question suggestions after every answer
- 💾 Session management (auto-save, history, export)
- 👻 Stealth mode (invisible on Windows screen share)
- 🔒 Privacy lock (PIN protection)
- 🎨 5 themes (Dark Glass, Midnight, Forest, Rose, Ocean)
- ⌨️ 10 keyboard shortcuts
- 🔊 System audio capture (mic + speaker output)
