/* ==========================================================================
   ALIFVOLT GAMES — Interactive Router, Full EN/BN i18n, Gallery & Live Meta
   Security: strict safeUrl() & escapeHtml() on all dynamic rendering
   ========================================================================== */

(function () {
  "use strict";

  const CFG = window.ALIFVOLT_CONFIG || {};
  const GAMES = Array.isArray(window.ALIFVOLT_GAMES) ? window.ALIFVOLT_GAMES : [];
  const COMING = Array.isArray(window.ALIFVOLT_COMING_SOON) ? window.ALIFVOLT_COMING_SOON : [];

  const I18N = {
    en: {
      doc_title: "AlifVolt Games — Play Chess and Ludo for Free",
      skip_link: "Skip to content",
      nav_home: "Home",
      nav_games: "Games",
      nav_install: "Install Guide",
      lang_switch_label: "বাংলা",
      hero_title_before: "Play Chess and Ludo for",
      hero_title_accent: "Free",
      hero_subtitle: "Play solo or with friends on Android and iPhone.",
      btn_download_apk: "Download APK",
      btn_play_now: "Play Now",
      btn_play_iphone: "Play on iPhone",
      btn_view_all_games: "View All Games",
      btn_view_details: "View screenshots & updates",
      btn_back_games: "Back to Games",
      btn_copy_link: "Copy Link",
      btn_reset_filters: "Show All Games",
      hero_meta_free: "Free",
      hero_meta_android: "Android 7.0+",
      hero_meta_ios: "iPhone & iPad Safari",
      hero_preview_label: "Gameplay Preview",
      our_games_heading: "Our Games",
      our_games_sub: "Choose a game to download for Android or launch instantly on iPhone.",
      coming_soon_heading: "Coming Soon",
      coming_soon_badge: "Soon",
      install_steps_heading: "Install in 3 Steps",
      install_steps_sub: "Quick setup for Android phones. On iPhone, tap “Play on iPhone” to play in Safari.",
      install_read_full: "Full Install Guide",
      step1_title: "Download",
      step1_desc: "Tap “Download APK”.",
      step2_title: "Open",
      step2_desc: "Open the downloaded file.",
      step3_title: "Play",
      step3_desc: "Allow installation if asked, then start playing.",
      before_dl_heading: "Before You Download",
      label_version: "Version",
      label_size: "Size",
      label_updated: "Last updated:",
      label_platform: "Platform",
      label_category: "Category",
      questions_contact: "Questions? Contact us:",
      hash_pending: "Security: HTTPS-only release with in-app signature verification. Release SHA-256 hash will appear here once published.",
      hash_verified_prefix: "SHA-256:",
      games_page_eyebrow: "Official Library",
      games_page_title: "All Games & Downloads",
      games_page_sub: "Browse every AlifVolt Games release for Android APK and iPhone instant play in one place.",
      search_label: "Search games",
      search_placeholder: "Search games...",
      filter_all: "All",
      filter_strategy: "Strategy",
      filter_board: "Board",
      filter_soon: "Coming Soon",
      empty_title: "No games found",
      empty_sub: "Try another search word or reset the filter.",
      detail_features_heading: "What You Can Play",
      detail_changelog_heading: "What's New",
      detail_iphone_heading: "Play on iPhone (Web App Ready)",
      detail_iphone_intro: "No App Store needed. Open the synced iPhone edition in Safari and optionally add it to your Home Screen like an app.",
      detail_ios_step1: "Tap “Play on iPhone” below to open the game in Safari.",
      detail_ios_step2: "Tap Safari’s Share button at the bottom of the screen.",
      detail_ios_step3: "Choose “Add to Home Screen” to launch it full-screen anytime.",
      detail_video_badge: "Video Clip",
      detail_bundle_note: "Both Royal Chess and Royal Ludo are inside the same verified Royal Arena APK.",
      install_page_eyebrow: "Setup & Help",
      install_page_title: "How to Install & Play",
      install_page_sub: "Simple steps for Android APK installation and instant play on iPhone Safari.",
      faq_heading: "Frequently Asked Questions",
      install_need_help: "Need help installing?",
      install_help_sub: "Reach out with your phone model and Android or iOS version.",
      footer_privacy: "Privacy Policy",
      footer_contact: "Contact",
      privacy_title: "Privacy Policy",
      toast_copied: "Game link copied!",
      toast_copy_fail: "Could not copy link.",
      faqs: [
        {
          q: "What is AlifVolt Games?",
          a: "AlifVolt Games builds Royal Chess and Royal Ludo for Android and iPhone. Both games are free to play online, against AI, or with friends."
        },
        {
          q: "Why do Royal Chess and Royal Ludo download the same APK?",
          a: "On Android, both games live together inside one verified Royal Arena APK (22.4 MB). Each game has its own logo on the home screen and its own quick shortcut."
        },
        {
          q: "How do I avoid 'App not installed' when updating?",
          a: "Always download updates directly from this official site or from the in-app updater. Never install modified copies from third-party websites."
        },
        {
          q: "How do I play on iPhone or iPad?",
          a: "Tap “Play on iPhone” on either game card. It opens immediately in Safari with no download required, and you can add it to your Home Screen."
        },
        {
          q: "How can I check the current version?",
          a: "The latest release version, file size, and update date are shown under “Before You Download” on the Home page and on each game’s page."
        }
      ],
      privacy_sections: [
        {
          h: "Data Collection",
          p: "This website does not require an account, does not show ads, and does not sell personal information. We only save your chosen display language (English or Bengali) in your browser."
        },
        {
          h: "Game Accounts & Cloud Sync",
          p: "Inside the Android app, signing in with Google is optional and used only to sync online matches, player profiles, and room codes securely over HTTPS."
        },
        {
          h: "Download Verification",
          p: "Official APKs are served over HTTPS from GitHub Releases and checked by the app’s built-in signature and update verification system."
        },
        {
          h: "Contact",
          p: "For privacy questions or support, email alifenterprise456@gmail.com."
        }
      ]
    },
    bn: {
      doc_title: "AlifVolt Games — ফ্রিতে দাবা ও লুডু খেলুন",
      skip_link: "মূল কনটেন্টে যান",
      nav_home: "হোম",
      nav_games: "গেমস",
      nav_install: "ইনস্টল গাইড",
      lang_switch_label: "English",
      hero_title_before: "ফ্রিতে খেলুন দাবা ও",
      hero_title_accent: "লুডু",
      hero_subtitle: "অ্যান্ড্রয়েড ও আইফোনে একা অথবা বন্ধুদের সাথে খেলুন।",
      btn_download_apk: "ডাউনলোড APK",
      btn_play_now: "এখনই খেলুন",
      btn_play_iphone: "আইফোনে খেলুন",
      btn_view_all_games: "সব গেম দেখুন",
      btn_view_details: "স্ক্রিনশট ও আপডেট দেখুন",
      btn_back_games: "গেম তালিকায় ফিরুন",
      btn_copy_link: "লিংক কপি করুন",
      btn_reset_filters: "সব গেম দেখান",
      hero_meta_free: "ফ্রি",
      hero_meta_android: "Android 7.0+",
      hero_meta_ios: "iPhone ও iPad Safari",
      hero_preview_label: "গেমপ্লে প্রিভিউ",
      our_games_heading: "আমাদের গেমস",
      our_games_sub: "অ্যান্ড্রয়েডের জন্য ডাউনলোড করুন অথবা আইফোনে সরাসরি চালু করুন।",
      coming_soon_heading: "শীঘ্রই আসছে",
      coming_soon_badge: "শীঘ্রই",
      install_steps_heading: "৩ ধাপে ইনস্টল করুন",
      install_steps_sub: "অ্যান্ড্রয়েডে দ্রুত সেটআপ। আইফোনে “আইফোনে খেলুন” বাটনে চাপ দিয়ে Safari-তে খেলুন।",
      install_read_full: "পূর্ণ ইনস্টল গাইড",
      step1_title: "ডাউনলোড",
      step1_desc: "“ডাউনলোড APK” বাটনে ট্যাপ করুন।",
      step2_title: "ওপেন",
      step2_desc: "ডাউনলোড হওয়া ফাইলটি খুলুন।",
      step3_title: "খেলুন",
      step3_desc: "অনুমতি চাইলে Allow দিয়ে খেলা শুরু করুন।",
      before_dl_heading: "ডাউনলোডের আগে",
      label_version: "ভার্সন",
      label_size: "সাইজ",
      label_updated: "সর্বশেষ আপডেট:",
      label_platform: "প্ল্যাটফর্ম",
      label_category: "ক্যাটাগরি",
      questions_contact: "প্রশ্ন আছে? যোগাযোগ করুন:",
      hash_pending: "সুরক্ষা: শুধু HTTPS ডাউনলোড ও অ্যাপের ভেতরে সিগনেচার যাচাই। রিলিজ হ্যাশ যুক্ত হলে SHA-256 এখানে দেখা যাবে।",
      hash_verified_prefix: "SHA-256:",
      games_page_eyebrow: "অফিসিয়াল লাইব্রেরি",
      games_page_title: "সব গেম ও ডাউনলোড",
      games_page_sub: "অ্যান্ড্রয়েড APK এবং আইফোন ইনস্ট্যান্ট প্লে — সব গেম এক জায়গায়।",
      search_label: "গেম খুঁজুন",
      search_placeholder: "গেমের নাম লিখুন...",
      filter_all: "সব",
      filter_strategy: "কৌশল",
      filter_board: "বোর্ড",
      filter_soon: "শীঘ্রই আসছে",
      empty_title: "কোনো গেম পাওয়া যায়নি",
      empty_sub: "অন্য শব্দ লিখে খুঁজুন অথবা ফিল্টার রিসেট করুন।",
      detail_features_heading: "গেমের মূল সুবিধা",
      detail_changelog_heading: "কী কী বদলেছে",
      detail_iphone_heading: "আইফোনে খেলুন (Web App Ready)",
      detail_iphone_intro: "App Store লাগবে না। Safari-তে গেমটি খুলুন এবং চাইলে হোম স্ক্রিনে অ্যাপের মতো যোগ করুন।",
      detail_ios_step1: "নিচের “আইফোনে খেলুন” বাটনে ট্যাপ করে Safari-তে খুলুন।",
      detail_ios_step2: "Safari-র নিচে থাকা Share বাটনে ট্যাপ করুন।",
      detail_ios_step3: "“Add to Home Screen” বেছে নিলে ফুল-স্ক্রিনে অ্যাপের মতো খুলবে।",
      detail_video_badge: "ভিডিও ক্লিপ",
      detail_bundle_note: "Royal Chess এবং Royal Ludo দুটোই একই ভেরিফায়েড Royal Arena APK-এর ভেতরে আছে।",
      install_page_eyebrow: "সেটআপ ও সহায়তা",
      install_page_title: "কীভাবে ইনস্টল ও খেলবেন",
      install_page_sub: "অ্যান্ড্রয়েড APK ইনস্টল এবং আইফোন Safari-তে খেলার সহজ নিয়ম।",
      faq_heading: "সাধারণ প্রশ্নোত্তর",
      install_need_help: "ইনস্টল করতে সাহায্য লাগবে?",
      install_help_sub: "আপনার ফোনের মডেল এবং Android বা iOS ভার্সনসহ ইমেইল করুন।",
      footer_privacy: "প্রাইভেসি পলিসি",
      footer_contact: "যোগাযোগ",
      privacy_title: "প্রাইভেসি পলিসি",
      toast_copied: "গেমের লিংক কপি হয়েছে!",
      toast_copy_fail: "লিংক কপি করা যায়নি।",
      faqs: [
        {
          q: "AlifVolt Games কী?",
          a: "AlifVolt Games অ্যান্ড্রয়েড ও আইফোনের জন্য Royal Chess এবং Royal Ludo তৈরি করে। দুটো গেমই অনলাইনে, AI-এর সাথে অথবা বন্ধুদের সাথে ফ্রি খেলা যায়।"
        },
        {
          q: "Royal Chess আর Royal Ludo একই APK কেন?",
          a: "অ্যান্ড্রয়েডে দুটো গেমই একটি ভেরিফায়েড Royal Arena APK (22.4 MB)-এর ভেতর আছে। হোম স্ক্রিনে দুটো গেমের আলাদা লোগো ও কুইক শর্টকাট রয়েছে।"
        },
        {
          q: "আপডেট করার সময় 'App not installed' এড়াব কীভাবে?",
          a: "সবসময় এই অফিসিয়াল ওয়েবসাইট বা অ্যাপের ভেতরের আপডেটার থেকেই নতুন ভার্সন ডাউনলোড করুন। অন্য সাইটের কপি ইনস্টল করবেন না।"
        },
        {
          q: "আইফোন বা আইপ্যাডে কীভাবে খেলব?",
          a: "যেকোনো গেম কার্ডের “আইফোনে খেলুন” বাটনে চাপ দিন। কোনো ডাউনলোড ছাড়াই Safari-তে সরাসরি চালু হবে এবং হোম স্ক্রিনে যোগ করতে পারবেন।"
        },
        {
          q: "সর্বশেষ ভার্সন কোথায় দেখব?",
          a: "হোম পেজের “ডাউনলোডের আগে” অংশে এবং প্রতিটি গেমের আলাদা পেজে ভার্সন, সাইজ ও আপডেট তারিখ দেওয়া আছে।"
        }
      ],
      privacy_sections: [
        {
          h: "তথ্য সংগ্রহ",
          p: "এই ওয়েবসাইটে কোনো অ্যাকাউন্ট লাগে না, কোনো বিজ্ঞাপন নেই এবং কোনো ব্যক্তিগত তথ্য বিক্রি করা হয় না। শুধু আপনার নির্বাচিত ভাষা (English বা বাংলা) ব্রাউজারে সেভ থাকে।"
        },
        {
          h: "গেম অ্যাকাউন্ট ও সিঙ্ক",
          p: "অ্যান্ড্রয়েড অ্যাপে Google Sign-In ঐচ্ছিক এবং এটি শুধু HTTPS-এর মাধ্যমে নিরাপদভাবে অনলাইন ম্যাচ ও প্রোফাইল সিঙ্ক করতে ব্যবহৃত হয়।"
        },
        {
          h: "ডাউনলোড যাচাই",
          p: "অফিসিয়াল APK ফাইলগুলো GitHub Releases থেকে HTTPS-এ আসে এবং অ্যাপের সিগনেচার যাচাই সিস্টেমের মাধ্যমে চেক করা হয়।"
        },
        {
          h: "যোগাযোগ",
          p: "প্রাইভেসি বা সহায়তার জন্য ইমেইল করুন: alifenterprise456@gmail.com।"
        }
      ]
    }
  };

  let state = {
    lang: "en",
    route: "home",
    gameSlug: null,
    filter: "all",
    query: "",
    activeMediaIdx: 0,
    liveMeta: {
      version: CFG.defaultVersion || "4.1",
      size: CFG.defaultSize || "22.4 MB",
      lastUpdatedEn: CFG.defaultLastUpdatedEn || "Dec 25, 2026",
      lastUpdatedBn: CFG.defaultLastUpdatedBn || "২৫ ডিসেম্বর ২০২৬",
      apkUrl: CFG.apkUrl || "",
      sha256: CFG.defaultSha256 || ""
    }
  };

  try {
    const saved = localStorage.getItem("alifvolt_lang");
    if (saved === "bn" || saved === "en") {
      state.lang = saved;
    }
  } catch (_) {
    // ignore storage errors
  }

  function t(key) {
    const pack = I18N[state.lang] || I18N.en;
    return pack[key] !== undefined ? pack[key] : (I18N.en[key] || "");
  }

  function loc(obj) {
    if (!obj) return "";
    if (typeof obj === "string") return obj;
    return obj[state.lang] || obj.en || "";
  }

  function escapeHtml(str) {
    return String(str)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function safeUrl(raw) {
    if (!raw || typeof raw !== "string") return "#";
    const trimmed = raw.trim();
    if (trimmed.startsWith("#") || trimmed.startsWith("./") || trimmed.startsWith("../")) {
      return trimmed;
    }
    if (/^[a-zA-Z0-9/_.-]+\/?$/.test(trimmed)) {
      return trimmed;
    }
    try {
      const parsed = new URL(trimmed, window.location.href);
      if (parsed.protocol === "https:" || parsed.protocol === "http:" || parsed.protocol === "mailto:") {
        return parsed.href;
      }
    } catch (_) {
      return "#";
    }
    return "#";
  }

  function isIosDevice() {
    const ua = navigator.userAgent || "";
    const platform = navigator.platform || "";
    const iOS = /iPhone|iPad|iPod/i.test(ua);
    const iPadOS = platform === "MacIntel" && navigator.maxTouchPoints > 1;
    return iOS || iPadOS;
  }

  const IS_IOS = isIosDevice();
  let toastTimer = null;

  function showToast(msg) {
    const el = document.getElementById("toast");
    if (!el) return;
    el.textContent = msg;
    el.classList.add("show");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => {
      el.classList.remove("show");
    }, 2600);
  }

  function applyStaticI18n() {
    document.documentElement.lang = state.lang;
    document.title = t("doc_title");

    document.querySelectorAll("[data-i18n]").forEach((el) => {
      const key = el.getAttribute("data-i18n");
      if (key) {
        el.textContent = t(key);
      }
    });

    const desktopLang = document.getElementById("lang-toggle-desktop");
    const mobileLang = document.getElementById("lang-toggle-mobile");
    if (desktopLang) desktopLang.textContent = t("lang_switch_label");
    if (mobileLang) mobileLang.textContent = t("lang_switch_label");

    const searchInput = document.getElementById("games-search");
    if (searchInput) searchInput.placeholder = t("search_placeholder");

    // Hero primary CTA adapts automatically on iPhone/iPad
    const heroCta = document.getElementById("hero-primary-cta");
    const heroLabel = document.getElementById("hero-primary-cta-label");
    const heroPlatform = document.getElementById("hero-meta-platform");
    if (heroCta && heroLabel && heroPlatform) {
      if (IS_IOS) {
        heroCta.setAttribute("href", "#games");
        heroLabel.textContent = t("btn_play_now");
        heroPlatform.textContent = t("hero_meta_ios");
      } else {
        heroCta.setAttribute("href", safeUrl(state.liveMeta.apkUrl));
        heroLabel.textContent = t("btn_download_apk");
        heroPlatform.textContent = t("hero_meta_android");
      }
    }

    renderMetaBar();
    renderFaq();
    renderPrivacyBody();
  }

  function renderMetaBar() {
    const verEl = document.getElementById("meta-version");
    const sizeEl = document.getElementById("meta-size");
    const updEl = document.getElementById("meta-updated");
    const hashEl = document.getElementById("meta-hash-line");

    if (verEl) verEl.textContent = state.liveMeta.version;
    if (sizeEl) sizeEl.textContent = state.liveMeta.size;
    if (updEl) {
      updEl.textContent = state.lang === "bn" ? state.liveMeta.lastUpdatedBn : state.liveMeta.lastUpdatedEn;
    }
    if (hashEl) {
      hashEl.replaceChildren();
      if (state.liveMeta.sha256) {
        const strong = document.createElement("strong");
        strong.textContent = t("hash_verified_prefix") + " ";
        const code = document.createElement("code");
        code.textContent = state.liveMeta.sha256;
        hashEl.append(strong, code);
      } else {
        hashEl.textContent = t("hash_pending");
      }
    }
  }

  function iconSvg(kind) {
    if (kind === "grid") {
      return '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="3" y="3" width="7" height="7" rx="1.5"></rect><rect x="14" y="3" width="7" height="7" rx="1.5"></rect><rect x="14" y="14" width="7" height="7" rx="1.5"></rect><rect x="3" y="14" width="7" height="7" rx="1.5"></rect></svg>';
    }
    if (kind === "bolt") {
      return '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M13 2L4 14h7l-1 8 10-12h-7l1-8z"></path></svg>';
    }
    if (kind === "download") {
      return '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M12 3v12"></path><path d="M7 10l5 5 5-5"></path><path d="M5 20h14"></path></svg>';
    }
    if (kind === "play") {
      return '<svg viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M8 5.14v13.72L19 12 8 5.14z"></path></svg>';
    }
    if (kind === "check") {
      return '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M20 6L9 17l-5-5"></path></svg>';
    }
    return "";
  }

  function gameCardMarkup(game) {
    const apk = safeUrl(state.liveMeta.apkUrl || game.apkUrl);
    const ios = safeUrl(game.iosUrl);
    const detailHash = "#game/" + encodeURIComponent(game.slug);

    return `
      <article class="game-card">
        <a href="${detailHash}" class="game-card-media" aria-label="${escapeHtml(game.title)}">
          <img src="${escapeHtml(safeUrl(game.cover))}" alt="${escapeHtml(game.title)} preview" loading="lazy" decoding="async">
          <span class="game-card-badge">${escapeHtml(loc(game.badge))}</span>
        </a>
        <div class="game-card-body">
          <div class="game-card-head">
            <img src="${escapeHtml(safeUrl(game.icon))}" alt="${escapeHtml(game.title)} logo" class="game-card-icon" loading="lazy">
            <div>
              <h3 class="game-card-title"><a href="${detailHash}">${escapeHtml(game.title)}</a></h3>
              <p class="game-card-meta">${escapeHtml(loc(game.categoryLabel))} · v${escapeHtml(state.liveMeta.version)} · ${escapeHtml(state.liveMeta.size)}</p>
            </div>
          </div>
          <p class="game-card-desc">${escapeHtml(loc(game.shortDesc))}</p>
          <div class="game-card-actions">
            <a href="${escapeHtml(apk)}" class="btn btn-primary btn-sm">${iconSvg("download")}<span>${escapeHtml(t("btn_download_apk"))}</span></a>
            <a href="${escapeHtml(ios)}" class="btn btn-secondary btn-sm">${iconSvg("play")}<span>${escapeHtml(t("btn_play_iphone"))}</span></a>
          </div>
          <a href="${detailHash}" class="game-card-footer-link">
            <span>${escapeHtml(t("btn_view_details"))}</span>
            <span aria-hidden="true">→</span>
          </a>
        </div>
      </article>
    `;
  }

  function comingCardMarkup(item) {
    return `
      <article class="coming-card">
        <div class="coming-icon">${iconSvg(item.icon)}</div>
        <div class="coming-info">
          <div class="coming-title-line">
            <h3 class="coming-title">${escapeHtml(item.title)}</h3>
            <span class="pill-soon">${escapeHtml(t("coming_soon_badge"))}</span>
          </div>
          <p class="coming-desc">${escapeHtml(loc(item.desc))}</p>
        </div>
      </article>
    `;
  }

  function renderHome() {
    const gamesGrid = document.getElementById("home-games-grid");
    const comingRow = document.getElementById("home-coming-row");
    if (gamesGrid) {
      gamesGrid.innerHTML = GAMES.map(gameCardMarkup).join("");
    }
    if (comingRow) {
      comingRow.innerHTML = COMING.map(comingCardMarkup).join("");
    }
  }

  function renderLibrary() {
    const grid = document.getElementById("library-games-grid");
    const comingWrap = document.getElementById("library-coming-wrap");
    const comingRow = document.getElementById("library-coming-row");
    const empty = document.getElementById("library-empty");

    const q = state.query.trim().toLowerCase();
    const matchText = (title, desc) => {
      if (!q) return true;
      return (title + " " + desc).toLowerCase().includes(q);
    };

    const showLive = state.filter === "all" || state.filter === "strategy" || state.filter === "board";
    const showSoon = state.filter === "all" || state.filter === "soon";

    const filteredGames = showLive
      ? GAMES.filter((g) => {
          const catMatch = state.filter === "all" || g.category === state.filter;
          return catMatch && matchText(g.title, loc(g.shortDesc) + " " + loc(g.categoryLabel));
        })
      : [];

    const filteredSoon = showSoon
      ? COMING.filter((c) => matchText(c.title, loc(c.desc)))
      : [];

    if (grid) {
      grid.innerHTML = filteredGames.map(gameCardMarkup).join("");
      grid.style.display = filteredGames.length ? "" : "none";
    }
    if (comingWrap && comingRow) {
      comingRow.innerHTML = filteredSoon.map(comingCardMarkup).join("");
      comingWrap.style.display = filteredSoon.length ? "" : "none";
    }
    if (empty) {
      empty.hidden = filteredGames.length > 0 || filteredSoon.length > 0;
    }

    document.querySelectorAll("#games-filters .filter-pill").forEach((btn) => {
      btn.classList.toggle("active", btn.getAttribute("data-filter") === state.filter);
    });
  }

  function renderGameDetail(slug) {
    const container = document.getElementById("game-detail-container");
    if (!container) return;

    const game = GAMES.find((g) => g.slug === slug) || GAMES[0];
    if (!game) return;

    const media = Array.isArray(game.media) ? game.media : [];
    const safeIdx = state.activeMediaIdx >= 0 && state.activeMediaIdx < media.length ? state.activeMediaIdx : 0;
    const current = media[safeIdx];
    const apk = safeUrl(state.liveMeta.apkUrl || game.apkUrl);
    const ios = safeUrl(game.iosUrl);

    const stageMarkup = current
      ? current.type === "video"
        ? `<video src="${escapeHtml(safeUrl(current.src))}" poster="${escapeHtml(safeUrl(current.poster || current.thumb))}" class="${current.portrait ? "portrait-clip" : ""}" controls autoplay muted loop playsinline></video>`
        : `<img src="${escapeHtml(safeUrl(current.src))}" alt="${escapeHtml(loc(current.caption))}" class="${current.portrait ? "portrait-shot" : ""}">`
      : "";

    const thumbsMarkup = media
      .map((item, i) => {
        const thumbSrc = safeUrl(item.thumb || item.src);
        const isActive = i === safeIdx;
        return `
          <button type="button" class="thumb-btn ${isActive ? "active" : ""}" data-media-idx="${i}" aria-label="${escapeHtml(loc(item.caption))}" aria-pressed="${isActive ? "true" : "false"}">
            <img src="${escapeHtml(thumbSrc)}" alt="" loading="lazy">
            ${item.type === "video" ? `<span class="thumb-play" aria-hidden="true">${iconSvg("play")}</span>` : ""}
          </button>
        `;
      })
      .join("");

    const featuresMarkup = (game.features || [])
      .map((f) => `<li>${iconSvg("check")}<span>${escapeHtml(loc(f))}</span></li>`)
      .join("");

    const changelogMarkup = (game.changelog || [])
      .map(
        (c) => `
          <li class="changelog-item">
            <div class="changelog-ver">
              <span class="ver-tag">v${escapeHtml(c.version)}</span>
              <span class="ver-date">${escapeHtml(loc(c.date))}</span>
            </div>
            <p>${escapeHtml(loc(c.note))}</p>
          </li>
        `
      )
      .join("");

    const hashText = state.liveMeta.sha256
      ? `${t("hash_verified_prefix")} <code>${escapeHtml(state.liveMeta.sha256)}</code>`
      : escapeHtml(t("hash_pending"));

    container.innerHTML = `
      <div class="detail-hero">
        <div>
          <div class="gallery-stage" id="detail-gallery-stage">${stageMarkup}</div>
          <p class="gallery-caption" id="detail-gallery-caption">${current ? escapeHtml(loc(current.caption)) : ""}</p>
          <div class="gallery-thumbs" id="detail-gallery-thumbs">${thumbsMarkup}</div>
        </div>

        <div>
          <div class="detail-title-row">
            <img src="${escapeHtml(safeUrl(game.icon))}" alt="${escapeHtml(game.title)} logo" class="detail-icon">
            <div>
              <h1 class="detail-title">${escapeHtml(game.title)}</h1>
              <p class="game-card-meta">${escapeHtml(loc(game.categoryLabel))} · ${escapeHtml(loc(game.badge))}</p>
            </div>
          </div>

          <p class="detail-tagline">${escapeHtml(loc(game.longDesc))}</p>

          <div class="detail-actions">
            <a href="${escapeHtml(apk)}" class="btn btn-primary">${iconSvg("download")}<span>${escapeHtml(t("btn_download_apk"))}</span></a>
            <a href="${escapeHtml(ios)}" class="btn btn-secondary">${iconSvg("play")}<span>${escapeHtml(t("btn_play_iphone"))}</span></a>
            <button type="button" class="btn btn-ghost" id="copy-game-link-btn">${escapeHtml(t("btn_copy_link"))}</button>
          </div>

          <div class="detail-specs">
            <div class="spec-box">
              <div class="spec-label">${escapeHtml(t("label_version"))}</div>
              <div class="spec-value">${escapeHtml(state.liveMeta.version)}</div>
            </div>
            <div class="spec-box">
              <div class="spec-label">${escapeHtml(t("label_size"))}</div>
              <div class="spec-value">${escapeHtml(state.liveMeta.size)}</div>
            </div>
            <div class="spec-box">
              <div class="spec-label">${escapeHtml(t("label_platform"))}</div>
              <div class="spec-value">${escapeHtml(game.androidReq)} / iOS</div>
            </div>
            <div class="spec-box">
              <div class="spec-label">${escapeHtml(t("label_updated").replace(":", ""))}</div>
              <div class="spec-value">${escapeHtml(state.lang === "bn" ? state.liveMeta.lastUpdatedBn : state.liveMeta.lastUpdatedEn)}</div>
            </div>
          </div>

          <p class="info-strip-hash" style="margin-bottom: 18px;">${escapeHtml(loc(game.packageNote))}<br>${hashText}</p>

          <h2 style="font-size: 1.3rem; margin-bottom: 12px;">${escapeHtml(t("detail_features_heading"))}</h2>
          <ul class="feature-list">${featuresMarkup}</ul>
        </div>
      </div>

      <div class="detail-panels section-divider">
        <article class="panel-card">
          <h2>${escapeHtml(t("detail_changelog_heading"))}</h2>
          <ul class="changelog-list">${changelogMarkup}</ul>
        </article>

        <article class="panel-card">
          <h2>${escapeHtml(t("detail_iphone_heading"))}</h2>
          <p style="color: var(--text-secondary);">${escapeHtml(t("detail_iphone_intro"))}</p>
          <ol class="ios-steps">
            <li><span class="ios-step-badge" aria-hidden="true">1</span><span>${escapeHtml(t("detail_ios_step1"))}</span></li>
            <li><span class="ios-step-badge" aria-hidden="true">2</span><span>${escapeHtml(t("detail_ios_step2"))}</span></li>
            <li><span class="ios-step-badge" aria-hidden="true">3</span><span>${escapeHtml(t("detail_ios_step3"))}</span></li>
          </ol>
          <a href="${escapeHtml(ios)}" class="btn btn-primary">${iconSvg("play")}<span>${escapeHtml(t("btn_play_iphone"))}</span></a>
        </article>
      </div>
    `;

    container.querySelectorAll("[data-media-idx]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const idx = Number(btn.getAttribute("data-media-idx"));
        if (!Number.isNaN(idx)) {
          state.activeMediaIdx = idx;
          renderGameDetail(game.slug);
        }
      });
    });

    const copyBtn = document.getElementById("copy-game-link-btn");
    if (copyBtn) {
      copyBtn.addEventListener("click", () => {
        const shareUrl = `${window.location.origin}${window.location.pathname}#game/${encodeURIComponent(game.slug)}`;
        if (navigator.clipboard && navigator.clipboard.writeText) {
          navigator.clipboard
            .writeText(shareUrl)
            .then(() => showToast(t("toast_copied")))
            .catch(() => showToast(t("toast_copy_fail")));
        } else {
          showToast(t("toast_copy_fail"));
        }
      });
    }
  }

  function renderFaq() {
    const list = document.getElementById("faq-list");
    if (!list) return;
    const faqs = (I18N[state.lang] && I18N[state.lang].faqs) || I18N.en.faqs;
    list.innerHTML = faqs
      .map(
        (item, idx) => `
          <details class="faq-item"${idx === 0 ? " open" : ""}>
            <summary>${escapeHtml(item.q)}</summary>
            <div class="faq-body">${escapeHtml(item.a)}</div>
          </details>
        `
      )
      .join("");
  }

  function renderPrivacyBody() {
    const body = document.getElementById("privacy-modal-body");
    if (!body) return;
    const sections = (I18N[state.lang] && I18N[state.lang].privacy_sections) || I18N.en.privacy_sections;
    body.innerHTML = sections
      .map((s) => `<h3>${escapeHtml(s.h)}</h3><p>${escapeHtml(s.p)}</p>`)
      .join("");
  }

  function parseRouteFromHash() {
    const raw = (window.location.hash || "#home").replace(/^#/, "").trim();
    if (!raw || raw === "home") {
      return { route: "home", gameSlug: null };
    }
    if (raw === "games" || raw === "vault" || raw === "ios" || raw === "apks") {
      return { route: "games", gameSlug: null };
    }
    if (raw === "install" || raw === "guide") {
      return { route: "install", gameSlug: null };
    }
    if (raw.startsWith("game/")) {
      const slug = decodeURIComponent(raw.slice(5)).replace(/[^a-z0-9-]/gi, "");
      if (GAMES.some((g) => g.slug === slug)) {
        return { route: "game-detail", gameSlug: slug };
      }
    }
    return { route: "home", gameSlug: null };
  }

  function closeMobileMenu() {
    const menu = document.getElementById("mobile-menu");
    const toggle = document.getElementById("menu-toggle");
    if (menu) menu.classList.remove("open");
    if (toggle) toggle.setAttribute("aria-expanded", "false");
  }

  function navigate() {
    const next = parseRouteFromHash();
    const changedGame = next.gameSlug !== state.gameSlug;
    state.route = next.route;
    state.gameSlug = next.gameSlug;
    if (changedGame) state.activeMediaIdx = 0;

    document.querySelectorAll(".view").forEach((v) => v.classList.remove("active"));
    const target = document.getElementById("view-" + state.route);
    if (target) target.classList.add("active");

    const activeNavKey = state.route === "game-detail" ? "games" : state.route;
    document.querySelectorAll(".nav-link[data-route]").forEach((link) => {
      link.classList.toggle("active", link.getAttribute("data-route") === activeNavKey);
    });

    if (state.route === "home") {
      renderHome();
    } else if (state.route === "games") {
      renderLibrary();
    } else if (state.route === "game-detail") {
      renderGameDetail(state.gameSlug);
    }

    closeMobileMenu();
    window.scrollTo({ top: 0, behavior: "auto" });
  }

  function toggleLanguage() {
    state.lang = state.lang === "en" ? "bn" : "en";
    try {
      localStorage.setItem("alifvolt_lang", state.lang);
    } catch (_) {
      // ignore storage errors
    }
    applyStaticI18n();
    renderHome();
    if (state.route === "games") renderLibrary();
    if (state.route === "game-detail") renderGameDetail(state.gameSlug);
  }

  function openPrivacyModal() {
    const modal = document.getElementById("privacy-modal");
    const closeBtn = document.getElementById("close-privacy-btn");
    if (!modal) return;
    renderPrivacyBody();
    modal.hidden = false;
    modal.classList.add("open");
    if (closeBtn) closeBtn.focus();
  }

  function closePrivacyModal() {
    const modal = document.getElementById("privacy-modal");
    const opener = document.getElementById("open-privacy-btn");
    if (!modal) return;
    modal.classList.remove("open");
    modal.hidden = true;
    if (opener) opener.focus();
  }

  async function syncLiveVersion() {
    if (!CFG.versionUrl) return;
    try {
      const res = await fetch(CFG.versionUrl, { cache: "no-store" });
      if (!res.ok) return;
      const data = await res.json();
      if (data && typeof data === "object") {
        if (typeof data.versionName === "string" && data.versionName.trim()) {
          state.liveMeta.version = data.versionName.trim();
        }
        if (typeof data.apkSize === "string" && data.apkSize.trim()) {
          state.liveMeta.size = data.apkSize.trim();
        }
        if (typeof data.lastUpdated === "string" && data.lastUpdated.trim()) {
          state.liveMeta.lastUpdatedEn = data.lastUpdated.trim();
        }
        if (typeof data.lastUpdatedBn === "string" && data.lastUpdatedBn.trim()) {
          state.liveMeta.lastUpdatedBn = data.lastUpdatedBn.trim();
        }
        if (typeof data.apkUrl === "string" && data.apkUrl.startsWith("https://")) {
          state.liveMeta.apkUrl = data.apkUrl.trim();
        }
        if (typeof data.apkSha256 === "string") {
          const cleanHash = data.apkSha256.trim();
          state.liveMeta.sha256 = /^[a-fA-F0-9]{64}$/.test(cleanHash) ? cleanHash.toLowerCase() : "";
        }
        applyStaticI18n();
        renderHome();
        if (state.route === "games") renderLibrary();
        if (state.route === "game-detail") renderGameDetail(state.gameSlug);
      }
    } catch (_) {
      // Keep verified defaults offline or on fetch error
    }
  }

  function initEvents() {
    window.addEventListener("hashchange", navigate);

    window.addEventListener(
      "scroll",
      () => {
        const nav = document.getElementById("navbar");
        if (nav) nav.classList.toggle("scrolled", window.scrollY > 12);
      },
      { passive: true }
    );

    const langDesk = document.getElementById("lang-toggle-desktop");
    const langMob = document.getElementById("lang-toggle-mobile");
    if (langDesk) langDesk.addEventListener("click", toggleLanguage);
    if (langMob) langMob.addEventListener("click", toggleLanguage);

    const menuBtn = document.getElementById("menu-toggle");
    const mobileMenu = document.getElementById("mobile-menu");
    if (menuBtn && mobileMenu) {
      menuBtn.addEventListener("click", () => {
        const isOpen = mobileMenu.classList.toggle("open");
        menuBtn.setAttribute("aria-expanded", isOpen ? "true" : "false");
      });
    }

    const searchInput = document.getElementById("games-search");
    if (searchInput) {
      searchInput.addEventListener("input", (e) => {
        state.query = e.target.value || "";
        renderLibrary();
      });
    }

    document.querySelectorAll("#games-filters .filter-pill").forEach((btn) => {
      btn.addEventListener("click", () => {
        state.filter = btn.getAttribute("data-filter") || "all";
        renderLibrary();
      });
    });

    const resetBtn = document.getElementById("reset-filters-btn");
    if (resetBtn) {
      resetBtn.addEventListener("click", () => {
        state.filter = "all";
        state.query = "";
        if (searchInput) searchInput.value = "";
        renderLibrary();
      });
    }

    const openPrivacy = document.getElementById("open-privacy-btn");
    const closePrivacy = document.getElementById("close-privacy-btn");
    const privacyModal = document.getElementById("privacy-modal");
    if (openPrivacy) openPrivacy.addEventListener("click", openPrivacyModal);
    if (closePrivacy) closePrivacy.addEventListener("click", closePrivacyModal);
    if (privacyModal) {
      privacyModal.addEventListener("click", (e) => {
        if (e.target === privacyModal) closePrivacyModal();
      });
    }

    document.addEventListener("keydown", (e) => {
      if (e.key === "Escape") {
        closePrivacyModal();
        closeMobileMenu();
      }
    });
  }

  function init() {
    applyStaticI18n();
    initEvents();
    navigate();
    syncLiveVersion();
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", init);
  } else {
    init();
  }
})();
