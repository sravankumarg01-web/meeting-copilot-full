@echo off
REM ============================================================
REM  MeetingCopilot Full -- One command runs everything
REM  Starts FreeLLMAPI (Node.js) + MeetingCopilot (Java)
REM  No Docker required!
REM ============================================================

REM -- Check Java ----------------------------------------------
java --version >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Java not found! Install Java 17+ from:
    echo https://docs.aws.amazon.com/corretto/latest/corretto-17-ug/downloads-list.html
    pause
    exit /b 1
)

REM -- Find or build JAR --------------------------------------
set "JAR="
for %%F in ("%~dp0build\libs\meeting-copilot-*-all.jar") do set "JAR=%%F"
if "%JAR%"=="" (
    echo Building MeetingCopilot...
    call "%~dp0gradlew.bat" fatJar
    for %%F in ("%~dp0build\libs\meeting-copilot-*-all.jar") do set "JAR=%%F"
)
if "%JAR%"=="" (
    echo ERROR: Build failed! Run: gradlew.bat fatJar
    pause
    exit /b 1
)

REM -- Create data directories ---------------------------------
if not exist "%USERPROFILE%\.meeting-copilot" mkdir "%USERPROFILE%\.meeting-copilot"
if not exist "%USERPROFILE%\.meeting-copilot\documents" mkdir "%USERPROFILE%\.meeting-copilot\documents"

REM -- Start FreeLLMAPI (Node.js, no Docker) -------------------
set "FREELLM_STARTED=0"

REM Check if already running
curl -s http://localhost:3001 >nul 2>&1
if %ERRORLEVEL% == 0 (
    echo FreeLLMAPI already running on port 3001
    set "FREELLM_STARTED=1"
    goto :start_app
)

REM Check if Node.js is available
where node >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo Node.js not installed -- FreeLLMAPI unavailable
    echo Install from https://nodejs.org or use Gemini/Claude/Ollama instead
    goto :start_app
)

REM Check if freellmapi folder exists
if not exist "%~dp0freellmapi\package.json" (
    echo FreeLLMAPI folder not found -- skipping
    goto :start_app
)

echo Starting FreeLLMAPI...
cd /d "%~dp0freellmapi"

REM Create .env if not exists
if not exist .env (
    echo Creating .env...
    powershell -Command "$Bytes = New-Object Byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($Bytes); $KEY = -join ($Bytes | ForEach-Object { '{0:x2}' -f $_ }); 'ENCRYPTION_KEY=' + $KEY + [Environment]::NewLine + 'PORT=3001' + [Environment]::NewLine + 'NODE_TLS_REJECT_UNAUTHORIZED=0' | Out-File -Encoding utf8 .env"
)

REM Install dependencies if needed
if not exist node_modules (
    echo Installing dependencies (first time only)...
    set NODE_TLS_REJECT_UNAUTHORIZED=0
    call npm install
)

REM Build if needed (TypeScript to JavaScript)
if not exist server\dist\index.js (
    echo Building FreeLLMAPI (first time only)...
    call npm run build
)

REM Start FreeLLMAPI in background
start /B /MIN "FreeLLMAPI" cmd /c "node server\dist\index.js"
set "FREELLM_STARTED=1"

REM Wait for it to start
timeout /t 3 /nobreak >nul
echo FreeLLMAPI running on http://localhost:3001
echo Open http://localhost:3001 in browser to add provider keys

cd /d "%~dp0"

:start_app
REM -- Launch MeetingCopilot -----------------------------------
echo.
echo Starting MeetingCopilot...
echo =================================================
java --enable-native-access=ALL-UNNAMED -jar "%JAR%"

REM If Java 17 flag not supported, retry without it
if %ERRORLEVEL% NEQ 0 (
    echo Retrying without native-access flag...
    java -jar "%JAR%"
)

REM -- Cleanup: stop FreeLLMAPI when app closes ----------------
if "%FREELLM_STARTED%"=="1" (
    echo Stopping FreeLLMAPI...
    taskkill /F /FI "WINDOWTITLE eq FreeLLMAPI" >nul 2>&1
    REM Also kill any node process on port 3001
    for /f "tokens=5" %%a in ('netstat -aon ^| find ":3001" ^| find "LISTENING"') do (
        taskkill /F /PID %%a >nul 2>&1
    )
)

pause
