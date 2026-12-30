"use strict";

const { app, BrowserWindow, Menu } = require("electron");
const path = require("path");

app.setName("Royal Chess");
if (process.platform === "win32") {
  app.setAppUserModelId("com.alifvolt.royalchess");
}

function createWindow() {
  const win = new BrowserWindow({
    title: "Royal Chess",
    width: 600,
    height: 860,
    minWidth: 420,
    minHeight: 680,
    autoHideMenuBar: true,
    backgroundColor: "#0b0c10",
    icon: path.join(__dirname, "build", "icon.png"),
    webPreferences: {
      contextIsolation: true,
      nodeIntegration: false,
      sandbox: true,
      webSecurity: true,
      spellcheck: false
    }
  });

  Menu.setApplicationMenu(null);

  win.webContents.setWindowOpenHandler(() => ({ action: "deny" }));
  win.webContents.on("will-navigate", (event, url) => {
    if (!url.startsWith("file://")) {
      event.preventDefault();
    }
  });

  win.loadFile(path.join(__dirname, "app", "index.html"));
}

app.whenReady().then(() => {
  createWindow();
  app.on("activate", () => {
    if (BrowserWindow.getAllWindows().length === 0) createWindow();
  });
});

app.on("window-all-closed", () => {
  if (process.platform !== "darwin") app.quit();
});
