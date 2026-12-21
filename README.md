# ⚡ MeetingCopilot Full — All-in-One AI Interview Assistant

Real-time AI interview assistant with **unlimited AI tokens**. Listens to your interview, transcribes speech, auto-detects questions, and shows answers on screen. Everything bundled in one repo — **no Docker required**.

## What's Included

```
meeting-copilot-full/
├── src/main/java/copilot/    ← Java desktop app (AI assistant, 18 classes)
├── src/test/java/copilot/    ← Test suite (158 tests)
├── freellmapi/                ← FreeLLMAPI (unlimited AI gateway, Node.js)
├── run.sh                     ← One command starts everything (Mac/Linux)
├── run.bat                    ← One command starts everything (Windows)
└── build.gradle
```

---

## 🪟 Windows Setup — Step by Step

### Step 1: Install Java 17+
1. Go to https://docs.aws.amazon.com/corretto/latest/corretto-17-ug/downloads-list.html
2. Download **Windows x64 MSI installer**
3. Run installer → Next → Finish
4. Verify: open CMD → `java --version` → should show 17+

### Step 2: Install Node.js 18+
1. Go to https://nodejs.org
2. Download **LTS version**
3. Run installer → Next → Finish
4. Verify: open CMD → `node --version` → should show 18+

### Step 3: Install Git
1. Go to https://git-scm.com
2. Download → Install (keep defaults)

### Step 4: Clone and build
```cmd
cd C:\Users\YourName
git clone https://github.com/sravankumarg01-web/meeting-copilot-full.git
cd meeting-copilot-full
gradlew.bat fatJar
```

### Step 5: Run the app
```cmd
run.bat
```
> First run takes 1-2 minutes (installs npm dependencies + builds FreeLLMAPI). After that it starts in seconds.

What happens:
1. FreeLLMAPI starts automatically on `http://localhost:3001`
2. MeetingCopilot app window opens
3. When you close the app, FreeLLMAPI stops automatically

### Step 6: Setup FreeLLMAPI keys (one time only)
1. Open **http://localhost:3001** in your browser
2. Create an account (stays on your machine, not sent anywhere)
3. Click **Keys** in the top navigation
4. Add these free providers:

| Click | Paste key from | Free tier |
|---|---|---|
| **+ Groq** | https://console.groq.com | 14,400 req/day |
| **+ Google AI Studio** | https://aistudio.google.com/apikey | 15 req/min |
| **+ Mistral** (optional) | https://console.mistral.ai | Free tier |

5. For each: click the provider → paste your key → Save
6. Copy the **unified key** from the top of the Keys page (starts with `freellmapi-...`)

### Step 7: Enter keys in the app
1. In MeetingCopilot app → click **🔑 Keys**
2. Paste the FreeLLMAPI unified key
3. Paste AssemblyAI key (get free at https://www.assemblyai.com — 100 hours/month)
4. Paste Groq key (for direct ultra-fast access)
5. Click **OK**

### Step 8: Enable system audio capture (optional — hear interviewer)
1. Right-click the 🔊 speaker icon in taskbar → **Sound Settings**
2. Scroll down → **More sound settings** → **Recording** tab
3. Right-click empty area → **Show Disabled Devices**
4. Find **Stereo Mix** → right-click → **Enable**
5. In the app, select **Both (Mic+System)** capture mode

> If Stereo Mix is not available, install [VB-CABLE](https://vb-audio.com/Cable/) (free virtual audio cable)

### Step 9: Start using
1. Select AI: **⚡ Smart (Fast + Best)** (recommended) or **Groq (Ultra Fast)**
2. Select STT: **AssemblyAI (Cloud)**
3. Click **▶ Start** → speak → answers appear in real-time
4. Click **👻** for stealth mode → **invisible on Zoom/Teams/Meet screen share**

---

## 🍎 macOS Setup — Step by Step

### Step 1: Install Java 17+ and Node.js 18+
```bash
brew install openjdk@17
brew install node
```
Verify: `java --version` and `node --version`

### Step 2: Clone and build
```bash
git clone https://github.com/sravankumarg01-web/meeting-copilot-full.git
cd meeting-copilot-full
./gradlew fatJar
```

### Step 3: Run the app
```bash
./run.sh
```

### Step 4-7: Same as Windows steps 6-9 above
- Open `http://localhost:3001` → add provider keys
- In app → 🔑 Keys → paste unified key + AssemblyAI key
- Select AI provider + STT → click ▶ Start

### macOS extra: Screen Recording permission
Go to **System Settings → Privacy & Security → Screen Recording** → enable Java/Terminal app

### macOS extra: System audio capture (optional)
```bash
brew install blackhole-2ch
```
Then:
1. Open **Audio MIDI Setup** (search in Spotlight)
2. Click **+** → **Create Multi-Output Device**
3. Check both your speakers/headphones AND **BlackHole 2ch**
4. Set this Multi-Output as your system output
5. In the app, select **Both (Mic+System)** capture mode

---

## 🚀 Every Time After Setup

Just one command:

**Windows:**
```cmd
cd meeting-copilot-full
run.bat
```

**macOS:**
```bash
cd meeting-copilot-full
./run.sh
```

Starts FreeLLMAPI + MeetingCopilot together. Close the app → both stop.

---

## ✨ Features

### AI Providers (10 options)
| Provider | Speed | Quality | Free tier |
|---|---|---|---|
| **⚡ Smart (Fast + Best)** | 2s first, 10s upgrade | ⭐⭐⭐⭐⭐ | Uses all configured keys |
| **Groq (Ultra Fast)** | <1 second | ⭐⭐⭐⭐ | 14,400 req/day |
| **Gemini (Google)** | 2-3 seconds | ⭐⭐⭐⭐ | 15 req/min |
| **FreeLLMAPI (Fusion)** | 10-20 seconds | ⭐⭐⭐⭐⭐ | Unlimited |
| **FreeLLMAPI (Fast)** | 3-5 seconds | ⭐⭐⭐ | Unlimited |
| **ChatGPT (OpenAI)** | 3-5 seconds | ⭐⭐⭐⭐ | Pay-as-you-go |
| **Claude (Anthropic)** | 3-5 seconds | ⭐⭐⭐⭐⭐ | $5 free credit |
| **Ollama (Local)** | 5-15 seconds | ⭐⭐⭐ | Free, unlimited, offline |
| **All Providers** | Varies | Shows all | Uses all keys |

### Core Features
- 🎙️ **3 STT engines** — AssemblyAI (100hrs free), Deepgram (200min free), Vosk (unlimited offline)
- ⚡ **Real-time streaming** — answers appear word-by-word as they generate (Groq, OpenAI)
- 🧠 **Smart mode** — instant fast answer + automatic quality upgrade from slower models
- 📸 **Screen capture** — full screen, specific monitor, or drag-to-select region
- 🖱 **Mouse region selection** — drag to select any area on screen for AI analysis
- 📋 **Job description intelligence** — upload JD, match vs resume, skill gap analysis
- 🎯 **10 answer modes** — Auto, Short, Detailed, Interview, Technical, Bullets, Step-by-Step, Glance, Coding, System Design
- 💬 **Follow-up suggestions** — 3 clickable suggested questions after every answer
- 📋 **Copy Answer** — one-click copy to clipboard
- 🔊 **Text-to-Speech** — read answers aloud through earbuds
- 💾 **Session management** — auto-save, history, search past answers, export
- 🔍 **Answer history search** — find past answers across all saved sessions
- 📄 **Resume context** — upload .docx/.pdf for personalized answers
- 🔊 **System audio capture** — capture interviewer's voice (Mic Only / System Audio / Both)
- 🎨 **5 themes** — Dark Glass, Midnight Blue, Forest, Rose, Ocean
- ⚙ **Settings** — opacity, font size, cooldown, privacy controls
- 🔒 **Privacy lock** — PIN protection for sensitive content

### Stealth Mode (👻)
| Feature | Windows | macOS |
|---|---|---|
| **Invisible on screen share** | ✅ Fully invisible (Zoom, Teams, Meet) | ⚠️ Share specific window instead |
| Hidden from taskbar/Alt+Tab | ✅ | ✅ |
| No focus stealing | ✅ | ✅ |
| Default cursor everywhere | ✅ | ✅ |

### Keyboard Shortcuts
| Mac | Windows | Action |
|---|---|---|
| ⌘+Shift+G | Alt+Shift+G | Stealth mode |
| ⌘+Shift+S | Alt+Shift+S | Start/stop recording |
| ⌘+Shift+X | Alt+Shift+X | Capture screen |
| ⌘+Shift+R | Alt+Shift+R | Mouse region select |
| ⌘+Shift+M | Alt+Shift+M | Toggle compact mode |
| ⌘+Shift+L | Alt+Shift+L | Lock/unlock |
| ⌘+Shift+Space | Alt+Shift+Space | Restore from tray |
| Escape | Escape | Cancel/clear |

---

## 🔑 API Keys (all FREE, no credit card)

| Service | Purpose | Free tier | Get key |
|---|---|---|---|
| **Groq** | Ultra-fast AI | 14,400 req/day | https://console.groq.com |
| **AssemblyAI** | Speech-to-text | 100 hours/month | https://www.assemblyai.com |
| **Google Gemini** | AI + vision | 15 req/min | https://aistudio.google.com/apikey |
| **Deepgram** | Speech-to-text (alt) | 200 min/month | https://console.deepgram.com |
| **Mistral** | AI answers | Free tier | https://console.mistral.ai |
| **Claude** | AI answers | $5 free credit | https://console.anthropic.com |
| **FreeLLMAPI** | Unlimited AI gateway | Unlimited | Runs locally (bundled) |

---

## 📁 Project Structure

```
meeting-copilot-full/
├── src/main/java/copilot/
│   ├── MeetingCopilotApp.java     — Main UI (2000+ lines, glassmorphism Swing)
│   ├── LLMAnalyzer.java           — Multi-provider AI engine + streaming + Smart mode
│   ├── AudioCapture.java          — Mic + system audio capture (3 modes)
│   ├── AssemblyAITranscriber.java — Real-time STT (best accuracy)
│   ├── DeepgramTranscriber.java   — Alternative STT
│   ├── Transcriber.java           — Vosk offline STT (fallback)
│   ├── AnswerMode.java            — 10 answer format modes
│   ├── DocumentStore.java         — Resume reader (docx, pdf, txt)
│   ├── JobDescriptionStore.java   — JD upload, skill extraction, resume matching
│   ├── SessionManager.java        — Session save/load/search/export
│   ├── SettingsManager.java       — All app settings (persisted JSON)
│   ├── ThemeManager.java          — 5 color themes
│   ├── MouseSelector.java         — Drag-to-select screen region overlay
│   ├── ScreenCapture.java         — Multi-monitor screen capture
│   ├── ScreenshotHistory.java     — Screenshot tracking and history
│   ├── ClipboardWatcher.java      — Screenshot auto-detection
│   └── StealthMode.java           — Screen share invisibility (Windows)
├── src/test/java/copilot/         — 158 tests (JUnit 5)
├── freellmapi/                    — FreeLLMAPI Node.js gateway (embedded)
├── build.gradle
├── run.sh / run.bat               — One command starts everything
└── README.md
```

---

## 🔧 Troubleshooting

| Problem | Fix |
|---|---|
| `run.bat` says "Java not found" | Install Java 17+ from the link above |
| `run.bat` says "Node.js not installed" | Install Node.js 18+ from nodejs.org |
| FreeLLMAPI won't start | Run `cd freellmapi && npm install` manually, then try again |
| "Invalid API key" | Open localhost:3001 → Keys → add/update provider keys |
| No audio devices | Check mic permissions in Settings → Privacy |
| Screen capture blank (Mac) | System Settings → Privacy → Screen Recording → enable Java |
| Answers too slow | Switch to **Groq (Ultra Fast)** or **⚡ Smart** mode |
| Stealth not invisible (Mac) | Share a specific window in Zoom instead of full screen |
| FreeLLMAPI port 3001 in use | Kill the process: `lsof -ti:3001 | xargs kill` (Mac) or find in Task Manager (Win) |
| npm install fails | Try: `NODE_TLS_REJECT_UNAUTHORIZED=0 npm install` (corporate proxy) |
