# Standalone Windows Desktop Installers (Royal Chess & Royal Ludo)

These two folders are **100% separate Electron desktop apps** — neither includes the AlifVolt website hub. Each installs with its own Windows name, multi-size `.ico` icon, Desktop shortcut, and Start Menu entry, and runs completely offline.

- `windows-apps/royal-chess/` → builds **`Royal-Chess-Setup.exe`** (`com.alifvolt.royalchess`, icon: `build/icon.ico`)
- `windows-apps/royal-ludo/` → builds **`Royal-Ludo-Setup.exe`** (`com.alifvolt.royalludo`, icon: `build/icon.ico`)

## Option 1 — Automatic Cloud Build (Recommended, Zero Setup)
1. Push this repo to GitHub (`main` branch).
2. GitHub Actions workflow **`.github/workflows/build-windows-installers.yml`** automatically builds both `.exe` installers on `windows-latest` and publishes them to the **`windows-latest`** GitHub Release:
   - `https://github.com/cr7royal7x-rgb/ALIF-VOLT-GAMES/releases/download/windows-latest/Royal-Chess-Setup.exe`
   - `https://github.com/cr7royal7x-rgb/ALIF-VOLT-GAMES/releases/download/windows-latest/Royal-Ludo-Setup.exe`
3. You can also trigger a rebuild anytime under **Actions → Build Standalone Windows Installers → Run workflow**.

## Option 2 — Build Locally on a Windows PC (Node.js 20+)
Open PowerShell or Command Prompt:

```powershell
# Build ONLY Royal Chess installer (dist/Royal-Chess-Setup.exe)
cd windows-apps\royal-chess
npm install
npm run dist

# Build ONLY Royal Ludo installer (dist/Royal-Ludo-Setup.exe)
cd ..\royal-ludo
npm install
npm run dist
```

Both `dist/` folders will contain their own standalone NSIS Windows `.exe` setup file.

## Website Buttons
Once the `windows-latest` release is published, the website buttons **"Download Chess (Windows)"** and **"Download Ludo (Windows)"** download each `.exe` installer directly!
