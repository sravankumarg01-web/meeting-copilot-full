#!/bin/bash
# ============================================================
#  MeetingCopilot Full -- One command runs everything
#  Starts FreeLLMAPI (Node.js) + MeetingCopilot (Java)
#  No Docker required!
# ============================================================
DIR="$(cd "$(dirname "$0")" && pwd)"
FREELLM_PID=""

cleanup() {
    echo ""
    echo "Shutting down..."
    if [ -n "$FREELLM_PID" ] && kill -0 "$FREELLM_PID" 2>/dev/null; then
        kill "$FREELLM_PID" 2>/dev/null
        echo "   FreeLLMAPI stopped"
    fi
    exit 0
}
trap cleanup EXIT INT TERM

# -- Step 1: Find Java JAR ------------------------------------
JAR=$(find "$DIR/build/libs" -name 'meeting-copilot-*-all.jar' -type f 2>/dev/null | head -n 1)
if [ -z "$JAR" ]; then
    echo "Building MeetingCopilot..."
    cd "$DIR" && ./gradlew fatJar
    JAR=$(find "$DIR/build/libs" -name 'meeting-copilot-*-all.jar' -type f 2>/dev/null | head -n 1)
    if [ -z "$JAR" ]; then
        echo "ERROR: Build failed. Run: ./gradlew fatJar"
        exit 1
    fi
fi
echo "[OK] JAR: $JAR"

# -- Step 2: Start FreeLLMAPI ---------------------------------
if [ -d "$DIR/freellmapi" ]; then
    # Check if Node.js is installed
    if command -v node &>/dev/null; then
        # Check if already running on port 3001
        if curl -s http://localhost:3001 &>/dev/null 2>&1; then
            echo "FreeLLMAPI already running on port 3001"
        else
            echo "Starting FreeLLMAPI..."
            cd "$DIR/freellmapi"

            # Create .env if not exists
            if [ ! -f .env ]; then
                ENCRYPTION_KEY="$(openssl rand -hex 32)"
                printf "ENCRYPTION_KEY=%s\nPORT=3001\nNODE_TLS_REJECT_UNAUTHORIZED=0\n" "$ENCRYPTION_KEY" > .env
                echo "   Created .env with encryption key"
            fi

            # Install dependencies if needed
            if [ ! -d node_modules ]; then
                echo "   Installing dependencies (first time only)..."
                NODE_TLS_REJECT_UNAUTHORIZED=0 npm install 2>&1 | tail -1
            fi

            # Build if needed (TypeScript -> JavaScript)
            if [ ! -f server/dist/index.js ]; then
                echo "   Building FreeLLMAPI (first time only)..."
                npm run build 2>&1 | tail -1
            fi

            # Start FreeLLMAPI in background
            node server/dist/index.js &>/dev/null &
            FREELLM_PID=$!
            sleep 3

            if kill -0 "$FREELLM_PID" 2>/dev/null; then
                echo "   FreeLLMAPI running on http://localhost:3001 (PID: $FREELLM_PID)"
                echo "   Open http://localhost:3001 to add provider keys"
            else
                echo "   [Warning] FreeLLMAPI failed to start -- using other AI providers"
                FREELLM_PID=""
            fi
            cd "$DIR"
        fi
    else
        echo "[Warning] Node.js not installed -- FreeLLMAPI unavailable"
        echo "  Install Node.js from https://nodejs.org or use Gemini/Claude/Ollama instead"
    fi
fi

# -- Step 3: Start Ollama if available -------------------------
if command -v ollama &>/dev/null; then
    if ! curl -s http://localhost:11434/api/tags &>/dev/null 2>&1; then
        echo "Starting Ollama..."
        ollama serve &>/dev/null &
        sleep 2
    else
        echo "Ollama already running"
    fi
fi

# -- Step 4: Custom truststore (corporate proxy) --------------
CACERTS=""
for candidate in "$DIR/cacerts" "$HOME/.meeting-copilot/cacerts" "$JAVA_HOME/lib/security/cacerts"; do
    if [ -f "$candidate" ]; then CACERTS="$candidate"; break; fi
done

# -- Step 5: Launch MeetingCopilot -----------------------------
echo ""
echo "Starting MeetingCopilot..."
echo "================================================="
if [ -n "$CACERTS" ]; then
    echo "Using truststore: $CACERTS"
    java --enable-native-access=ALL-UNNAMED \
         -Djavax.net.ssl.trustStore="$CACERTS" \
         -Djavax.net.ssl.trustStorePassword="${TRUSTSTORE_PASSWORD:-changeit}" \
         -jar "$JAR"
else
    java --enable-native-access=ALL-UNNAMED -jar "$JAR"
fi
