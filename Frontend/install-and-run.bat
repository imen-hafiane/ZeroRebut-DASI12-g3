@echo off
REM Frontend Installation and Run Script for ZeroRebut

echo.
echo ╔════════════════════════════════════════════════════════════╗
echo ║          ZeroRebut - Frontend Installation & Run           ║
echo ╚════════════════════════════════════════════════════════════╝
echo.

REM Check Node.js
echo [1/4] Checking Node.js installation...
node -v >nul 2>&1
if errorlevel 1 (
    echo ❌ Node.js not found! Please install Node.js 18+ from https://nodejs.org/
    pause
    exit /b 1
)
echo ✅ Node.js found: 
node -v

REM Check npm
echo.
echo [2/4] Checking npm installation...
npm -v >nul 2>&1
if errorlevel 1 (
    echo ❌ npm not found!
    pause
    exit /b 1
)
echo ✅ npm found: 
npm -v

REM Install dependencies
echo.
echo [3/4] Installing dependencies...
echo Please wait, this may take 2-3 minutes...
if exist node_modules (
    echo Dependencies already installed
) else (
    call npm install --legacy-peer-deps
    if errorlevel 1 (
        echo ❌ npm install failed
        pause
        exit /b 1
    )
)
echo ✅ Dependencies installed

REM Start development server
echo.
echo [4/4] Starting Angular development server...
echo.
echo ✅ Starting ng serve...
echo Application will open at http://localhost:4200 in your browser
echo Press Ctrl+C to stop the server
echo.

call npm start
pause
