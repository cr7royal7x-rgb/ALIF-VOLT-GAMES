/* ==========================================================================
   ALIFVOLT GAMES — Verified Game Catalog, Release Metadata & Brand Kit
   Synced with /docs/version.json (Royal Arena v4.1 · Android 7.0+ · PWA Ready)
   ========================================================================== */

window.ALIFVOLT_CONFIG = {
  brand: "AlifVolt Games",
  websiteUrl: "https://cr7royal7x-rgb.github.io/ALIF-VOLT-GAMES/",
  versionUrl: "./version.json",
  apkUrl: "https://github.com/cr7royal7x-rgb/ALIF-VOLT-GAMES/releases/download/v1.0-latest/Royal-Chess.apk",
  defaultVersion: "4.1",
  defaultSize: "22.4 MB",
  defaultSizeMb: 22.4,
  defaultLastUpdatedEn: "Dec 25, 2026",
  defaultLastUpdatedBn: "২৫ ডিসেম্বর ২০২৬",
  defaultAndroidReq: "Android 7.0+",
  defaultSha256: ""
};

window.ALIFVOLT_BRAND_KIT = [
  {
    id: "horizontal",
    title: { en: "Primary Horizontal Logo", bn: "প্রাইমারি হরাইজন্টাল লোগো" },
    desc: { en: "AG lightning emblem + ALIFVOLT GAMES wordmark", bn: "AG লাইটনিং এমব্লেম ও ALIFVOLT GAMES লেখা" },
    preview: "assets/alifvolt-logo-horizontal.png",
    downloads: [
      { label: "PNG (Transparent)", href: "assets/alifvolt-logo-horizontal.png" },
      { label: "JPG (Dark #050505)", href: "assets/alifvolt-logo-horizontal.jpg" }
    ]
  },
  {
    id: "square-icon",
    title: { en: "Square Gaming Icon", bn: "স্কয়ার গেমিং আইকন" },
    desc: { en: "AG emblem for favicon, app icon, and profile badge", bn: "ফ্যাভিকন, মোবাইল আইকন ও প্রোফাইলের জন্য AG এমব্লেম" },
    preview: "assets/alifvolt-icon-512.png",
    downloads: [
      { label: "PNG (Transparent)", href: "assets/alifvolt-icon-512.png" },
      { label: "JPG (Dark #050505)", href: "assets/alifvolt-icon-512.jpg" }
    ]
  },
  {
    id: "flat-mono",
    title: { en: "Flat Minimal & Monochrome Vectors", bn: "ফ্ল্যাট মিনিমাল ও মনোক্রোম ভেক্টর" },
    desc: { en: "Sharp geometric A + negative-space bolt (SVG)", bn: "নেগেটিভ-স্পেস লাইটনিং বোল্টসহ ফ্ল্যাট ভেক্টর (SVG)" },
    preview: "assets/alifvolt-logo-mono.svg",
    downloads: [
      { label: "Mono Wordmark SVG", href: "assets/alifvolt-logo-mono.svg" },
      { label: "Navbar Mark SVG", href: "assets/alifvolt-mark-flat.svg" }
    ]
  }
];

window.ALIFVOLT_GAMES = [
  {
    id: "royal-chess",
    slug: "royal-chess",
    status: "available",
    category: "strategy",
    categoryLabel: { en: "Strategy", bn: "কৌশল" },
    tags: ["online", "offline", "ai", "pwa"],
    releaseRank: 1,
    sizeMb: 22.4,
    title: "Royal Chess",
    shortDesc: {
      en: "Play online, challenge the AI, or solve daily puzzles.",
      bn: "অনলাইনে খেলুন, AI-এর সাথে লড়ুন অথবা প্রতিদিন পাজল সমাধান করুন।"
    },
    longDesc: {
      en: "Royal Chess is part of the Royal Arena APK. It includes online matches, multiple AI difficulty levels, daily chess puzzles, and an Instant Web App (PWA Ready) edition for iPhone.",
      bn: "Royal Chess এখন Royal Arena APK-এর অংশ। এতে অনলাইন ম্যাচ, বিভিন্ন লেভেলের AI, দৈনিক দাবা পাজল এবং আইফোনের জন্য Instant Web App (PWA Ready) সংস্করণ রয়েছে।"
    },
    icon: "assets/royal-chess-emblem.jpg",
    cover: "assets/chess-shot-arena.jpg",
    heroVideo: "assets/chess-gameplay.mp4",
    heroPoster: "assets/chess-shot-mobile.jpg",
    badge: { en: "Instant Web App · APK", bn: "Instant Web App · APK" },
    apkUrl: "https://github.com/cr7royal7x-rgb/ALIF-VOLT-GAMES/releases/download/v1.0-latest/Royal-Chess.apk",
    iosUrl: "ios-chess/",
    winUrl: "ios-chess/?install=1",
    winExeUrl: "https://github.com/cr7royal7x-rgb/ALIF-VOLT-GAMES/releases/download/windows-latest/Royal-Chess-Setup.exe",
    winBtnLabel: "Download Chess (Windows)",
    version: "4.1",
    size: "22.4 MB",
    androidReq: "Android 7.0+",
    packageNote: {
      en: "Included in the unified Royal Arena APK (with Royal Ludo).",
      bn: "Royal Arena APK-এর ভেতরেই Royal Ludo-এর সাথে একসাথে রয়েছে।"
    },
    features: [
      { en: "Online matches with room codes and Google Sign-In sync", bn: "রুম কোড দিয়ে অনলাইন ম্যাচ ও Google Sign-In সিঙ্ক" },
      { en: "Smart AI opponents with selectable ratings and hints", bn: "পছন্দমতো রেটিংসহ স্মার্ট AI ও হিন্ট সুবিধা" },
      { en: "Daily chess puzzles to sharpen your tactics", bn: "দক্ষতা বাড়ানোর জন্য প্রতিদিনের নতুন দাবা পাজল" },
      { en: "Verified HTTPS + signature check before every update", bn: "প্রতিটি আপডেটের আগে HTTPS ও সিগনেচার যাচাই" }
    ],
    media: [
      {
        type: "video",
        src: "assets/chess-gameplay.mp4",
        poster: "assets/chess-shot-arena.jpg",
        thumb: "assets/chess-shot-mobile.jpg",
        portrait: true,
        caption: {
          en: "Real Android gameplay clip: starting a match against Royal Bot",
          bn: "আসল অ্যান্ড্রয়েড গেমপ্লে ক্লিপ: Royal Bot-এর সাথে ম্যাচ শুরু"
        }
      },
      {
        type: "image",
        src: "assets/chess-shot-arena.jpg",
        portrait: false,
        caption: { en: "Royal Chess 3D dark arena showcase", bn: "Royal Chess ডার্ক এরিনা প্রিভিউ" }
      },
      {
        type: "image",
        src: "assets/chess-shot-mobile.jpg",
        portrait: true,
        caption: { en: "Clean Android board layout with clocks and controls", bn: "টাইমার ও কন্ট্রোলসহ অ্যান্ড্রয়েড বোর্ড স্ক্রিন" }
      },
      {
        type: "image",
        src: "assets/chess-shot-vs.jpg",
        portrait: true,
        caption: { en: "Matchmaking versus screen before the game starts", bn: "খেলা শুরুর আগের ভার্সাস স্ক্রিন" }
      },
      {
        type: "image",
        src: "assets/chess-shot-board.jpg",
        portrait: false,
        caption: { en: "Classic wooden board theme for clear readability", bn: "স্পষ্টভাবে খেলার জন্য ক্লাসিক কাঠের বোর্ড থিম" }
      }
    ],
    changelog: [
      {
        version: "4.1",
        date: { en: "Dec 25, 2026", bn: "২৫ ডিসেম্বর ২০২৬" },
        note: {
          en: "Unified Royal Arena home screen with a dedicated 3D Royal Chess logo, quick launcher shortcut, HTTPS signature verification, and improved force-update reliability.",
          bn: "আলাদা 3D Royal Chess লোগোসহ নতুন Royal Arena হোম স্ক্রিন, কুইক শর্টকাট, HTTPS সিগনেচার যাচাই এবং আরও নির্ভরযোগ্য ফোর্স-আপডেট।"
        }
      },
      {
        version: "4.0",
        date: { en: "Dec 22, 2026", bn: "২২ ডিসেম্বর ২০২৬" },
        note: {
          en: "Hardened in-app APK updater to prevent 'App not installed' conflicts and added safer room code handling.",
          bn: "'App not installed' সমস্যা কমাতে আপডেটার উন্নত করা হয়েছে এবং রুম কোড নিরাপত্তা বাড়ানো হয়েছে।"
        }
      },
      {
        version: "3.5",
        date: { en: "Dec 18, 2026", bn: "১৮ ডিসেম্বর ২০২৬" },
        note: {
          en: "Launched the synced iPhone Instant Web App (PWA Ready) edition with full board controls.",
          bn: "আইফোনের জন্য সিঙ্ক করা Instant Web App (PWA Ready) সংস্করণ চালু করা হয়েছে।"
        }
      }
    ]
  },
  {
    id: "royal-ludo",
    slug: "royal-ludo",
    status: "available",
    category: "board",
    categoryLabel: { en: "Board", bn: "বোর্ড" },
    tags: ["online", "offline", "multiplayer", "ai", "pwa"],
    releaseRank: 2,
    sizeMb: 22.4,
    title: "Royal Ludo",
    shortDesc: {
      en: "Play online with up to 4 players, against the AI, or pass and play.",
      bn: "৪ জন পর্যন্ত অনলাইনে, AI-এর সাথে অথবা এক ফোনে পাস অ্যান্ড প্লে খেলুন।"
    },
    longDesc: {
      en: "Royal Ludo is bundled inside the Royal Arena APK alongside Royal Chess. Jump into 4-player online rooms, challenge smart bots, or enjoy Instant Web App (PWA Ready) play on iPhone.",
      bn: "Royal Ludo এখন Royal Arena APK-এর ভেতরেই Royal Chess-এর সাথে রয়েছে। ৪ জনের অনলাইন রুম, AI ম্যাচ অথবা আইফোনে Instant Web App (PWA Ready) মোডে খেলুন।"
    },
    icon: "assets/royal-ludo-icon.jpg",
    cover: "assets/ludo-shot-1.jpg",
    heroVideo: "",
    heroPoster: "assets/ludo-shot-1.jpg",
    badge: { en: "Instant Web App · APK", bn: "Instant Web App · APK" },
    apkUrl: "https://github.com/cr7royal7x-rgb/ALIF-VOLT-GAMES/releases/download/v1.0-latest/Royal-Chess.apk",
    iosUrl: "ios-ludo/",
    winUrl: "ios-ludo/?install=1",
    winExeUrl: "https://github.com/cr7royal7x-rgb/ALIF-VOLT-GAMES/releases/download/windows-latest/Royal-Ludo-Setup.exe",
    winBtnLabel: "Download Ludo (Windows)",
    version: "4.1",
    size: "22.4 MB",
    androidReq: "Android 7.0+",
    packageNote: {
      en: "Included in the unified Royal Arena APK (with Royal Chess).",
      bn: "Royal Arena APK-এর ভেতরেই Royal Chess-এর সাথে একসাথে রয়েছে।"
    },
    features: [
      { en: "Online multiplayer rooms for 2 to 4 players", bn: "২ থেকে ৪ জনের জন্য অনলাইন মাল্টিপ্লেয়ার রুম" },
      { en: "AI bots and offline pass-and-play mode", bn: "AI বট ও অফলাইন পাস অ্যান্ড প্লে মোড" },
      { en: "Dedicated dice and player name badges for fast turns", bn: "দ্রুত চালের জন্য আলাদা ডাইস ও প্লেয়ার নেম ব্যাজ" },
      { en: "Verified force-update shield and safer input sanitization", bn: "ভেরিফায়েড ফোর্স-আপডেট শিল্ড ও নিরাপদ ইনপুট ফিল্টার" }
    ],
    media: [
      {
        type: "image",
        src: "assets/ludo-shot-1.jpg",
        portrait: false,
        caption: { en: "4-player Royal Ludo board with side dice and player seats", bn: "৪ প্লেয়ার Royal Ludo বোর্ড ও প্লেয়ার সিট" }
      },
      {
        type: "image",
        src: "assets/ludo-shot-closeup.jpg",
        portrait: false,
        caption: { en: "Close-up of the star safe zones and royal center crown", bn: "স্টার সেফ জোন ও রয়্যাল সেন্টার ক্রাউনের ক্লোজআপ" }
      },
      {
        type: "image",
        src: "assets/ludo-shot-arena.jpg",
        portrait: false,
        caption: { en: "Dark luxury arena edition with golden 3D dice", bn: "সোনালি 3D ডাইসসহ ডার্ক এরিনা প্রিভিউ" }
      },
      {
        type: "image",
        src: "assets/royal-ludo-icon.jpg",
        portrait: false,
        caption: { en: "Dedicated Royal Ludo 3D emblem on the Royal Arena home screen", bn: "Royal Arena হোম স্ক্রিনের আলাদা Royal Ludo 3D লোগো" }
      }
    ],
    changelog: [
      {
        version: "4.1",
        date: { en: "Dec 25, 2026", bn: "২৫ ডিসেম্বর ২০২৬" },
        note: {
          en: "Separate 3D Royal Ludo logo on the home screen, launcher shortcut, stricter input validation for room codes, and verified force-update protection.",
          bn: "হোম স্ক্রিনে আলাদা 3D Royal Ludo লোগো, কুইক শর্টকাট, রুম কোডের বাড়তি নিরাপত্তা ও ফোর্স-আপডেট সুরক্ষা।"
        }
      },
      {
        version: "4.0",
        date: { en: "Dec 22, 2026", bn: "২২ ডিসেম্বর ২০২৬" },
        note: {
          en: "Added online room support, clearer side dice layout, and synced iPhone Instant Web App edition.",
          bn: "অনলাইন রুম সাপোর্ট, পরিষ্কার সাইড ডাইস লেআউট ও সিঙ্ক করা আইফোন Instant Web App সংস্করণ যোগ করা হয়েছে।"
        }
      },
      {
        version: "3.5",
        date: { en: "Dec 18, 2026", bn: "১৮ ডিসেম্বর ২০২৬" },
        note: {
          en: "Improved pass-and-play turn flow and safer rendering for match results on iOS Safari.",
          bn: "পাস অ্যান্ড প্লে টার্ন ফ্লো ও iOS Safari রেজাল্ট সুরক্ষা উন্নত করা হয়েছে।"
        }
      }
    ]
  }
];

window.ALIFVOLT_COMING_SOON = [
  {
    id: "neon-tactics-lab",
    title: "Neon Tactics Lab",
    desc: { en: "A quick logic puzzle game.", bn: "দ্রুত খেলার একটি লজিক পাজল গেম।" },
    concept: {
      en: "Bite-sized tactical grid puzzles designed for short offline sessions. Plan routes, trigger chain reactions, and beat par moves.",
      bn: "ছোট অফলাইন সেশনের জন্য তৈরি লজিক ও গ্রিড পাজল গেম। সঠিক রুট পরিকল্পনা করে কম চালে ধাঁধা সমাধান করুন।"
    },
    platforms: { en: "Android APK & iOS Web App", bn: "Android APK ও iOS Web App" },
    status: { en: "In Concept / Prototype", bn: "প্রোটোটাইপ পর্যায়ে" },
    tags: ["offline", "pwa"],
    icon: "grid"
  },
  {
    id: "volt-runner-zero",
    title: "Volt Runner Zero",
    desc: { en: "A fast arcade action game.", bn: "দ্রুতগতির একটি আর্কেড অ্যাকশন গেম।" },
    concept: {
      en: "High-speed neon lane runner with instant restarts, crisp touch controls, and lightweight performance for older Android phones.",
      bn: "হাই-স্পিড আর্কেড রানার যেখানে দ্রুত রিস্টার্ট, সহজ টাচ কন্ট্রোল ও হালকা পারফরম্যান্স থাকবে।"
    },
    platforms: { en: "Android APK & iOS Web App", bn: "Android APK ও iOS Web App" },
    status: { en: "Planned for 2027", bn: "২০২৭ সালে পরিকল্পিত" },
    tags: ["offline"],
    icon: "bolt"
  }
];
