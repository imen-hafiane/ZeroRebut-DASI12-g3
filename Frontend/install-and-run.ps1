#!/usr/bin/env pwsh
#
# Frontend Installation and Run Script for ZeroRebut
#

Write-Host @"
╔════════════════════════════════════════════════════════════╗
║          ZeroRebut - Frontend Installation & Run           ║
╚════════════════════════════════════════════════════════════╝

"@

# Step 1: Check Node.js
Write-Host "[1/4] Checking Node.js installation..."
$nodeVersion = & node -v 2>$null
if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Node.js not found! Please install Node.js 18+ from https://nodejs.org/"
    pause
    exit 1
}
Write-Host "✅ Node.js found: $nodeVersion"

# Step 2: Check npm
Write-Host ""
Write-Host "[2/4] Checking npm installation..."
$npmVersion = & npm -v 2>$null
if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ npm not found!"
    pause
    exit 1
}
Write-Host "✅ npm found: $npmVersion"

# Step 3: Install dependencies
Write-Host ""
Write-Host "[3/4] Installing dependencies..."
Write-Host "Please wait, this may take 2-3 minutes..."

if (Test-Path "node_modules") {
    Write-Host "✅ Dependencies already installed"
} else {
    Write-Host "Starting npm install..."
    & npm install --legacy-peer-deps
    if ($LASTEXITCODE -ne 0) {
        Write-Host "❌ npm install failed"
        pause
        exit 1
    }
    Write-Host "✅ Dependencies installed successfully"
}

# Step 4: Start development server
Write-Host ""
Write-Host "[4/4] Starting Angular development server..."
Write-Host ""
Write-Host "✅ Starting ng serve on http://localhost:4200"
Write-Host "   The application will open in your default browser"
Write-Host "   Press Ctrl+C to stop the server"
Write-Host ""

& npm start

pause
