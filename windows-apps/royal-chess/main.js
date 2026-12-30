"use strict";

const { app, BrowserWindow, Menu, session } = require("electron");
const path = require("path");
const { pathToFileURL } = require("url");

const ENTRY_HTML = path.join(__dirname, "app", "index.html");
const ENTRY_URL = pathToFileURL(ENTRY_HTML).href;

app.setName("Royal Chess");
if (process.platform === "win32") {
  app.setAppUserModelId("com.alifvolt.royalchess");
}

function isAllowedAppUrl(targetUrl) {
  return targetUrl === ENTRY_URL || targetUrl.startsWith(ENTRY_URL + "#") || targetUrl.startsWith("data:") || targetUrl.startsWith("blob:");
}

function hardenSession(ses) {
  ses.setPermissionRequestHandler((_wc, _perm, callback) => callback(false));
  ses.setPermissionCheckHandler(() => false);

  // Block all non-local (third-party / external) requests completely
  ses.webRequest.onBeforeRequest((details, callback) => {
    const allowed = details.url.startsWith("file://") || details.url.startsWith("data:") || details.url.startsWith("blob:");
    callback({ cancel: !allowed });
  });

  // Strip Cookie headers on outgoing requests
  ses.webRequest.onBeforeSendHeaders((details, callback) => {
    const headers = Object.assign({}, details.requestHeaders);
    for (const key of Object.keys(headers)) {
      if (key.toLowerCase() === "cookie") delete headers[key];
    }
    callback({ requestHeaders: headers });
  });

  // Strip Set-Cookie headers on incoming responses
  ses.webRequest.onHeadersReceived((details, callback) => {
    const headers = Object.assign({}, details.responseHeaders);
    for (const key of Object.keys(headers)) {
      const k = key.toLowerCase();
      if (k === "set-cookie" || k === "set-cookie2") delete headers[key];
    }
    callback({ responseHeaders: headers });
  });
}

app.on("web-contents-created", (_event, contents) => {
  contents.setWindowOpenHandler(() => ({ action: "deny" }));
  contents.on("will-attach-webview", (event) => event.preventDefault());
  contents.on("will-navigate", (event, url) => {
    if (!isAllowedAppUrl(url)) event.preventDefault();
  });
});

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
      allowRunningInsecureContent: false,
      navigateOnDragDrop: false,
      disableBlinkFeatures: "Auxclick",
      devTools: !app.isPackaged,
      spellcheck: false
    }
  });

  Menu.setApplicationMenu(null);
  win.loadFile(ENTRY_HTML);
}

app.whenReady().then(async () => {
  hardenSession(session.defaultSession);
  await session.defaultSession.clearStorageData({ storages: ["cookies", "thirdpartycookies"] }).catch(() => {});
  createWindow();
  app.on("activate", () => {
    if (BrowserWindow.getAllWindows().length === 0) createWindow();
  });
});

app.on("window-all-closed", () => {
  if (process.platform !== "darwin") app.quit();
});
