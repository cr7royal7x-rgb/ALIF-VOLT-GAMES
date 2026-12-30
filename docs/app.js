/* ==========================================================================
   ALIFVOLT GAMES — Multi-Color Tab Themes + Cursor Crosshair Orb + Full EN/BN
   Security: strict safeUrl() & escapeHtml() on all dynamic rendering
   ========================================================================== */

(function () {
  "use strict";

  const CFG = window.ALIFVOLT_CONFIG || {};
  const GAMES = Array.isArray(window.ALIFVOLT_GAMES) ? window.ALIFVOLT_GAMES : [];
  const COMING = Array.isArray(window.ALIFVOLT_COMING_SOON) ? window.ALIFVOLT_COMING_SOON : [];
  const BRAND_KIT = Array.isArray(window.ALIFVOLT_BRAND_KIT) ? window.ALIFVOLT_BRAND_KIT : [];

  const I18N = {
    en: {
      doc_title: "AlifVolt Games — Official Android APK & iPhone Gaming Portal",
      skip_link: "Skip to content",
      nav_home: "Home",
      nav_games: "Games",
      nav_apks: "Android APK",
      nav_ios: "iPhone & PC",
      nav_faq: "Install & FAQ",
      lang_switch_label: "বাংলা",
      hero_eyebrow: "Official Game Vault",
      hero_subtitle: "Free Royal Chess and Royal Ludo for Android and iPhone — play solo, online, or pass and play.",
      badge_live_val: "02 LIVE",
      badge_live_lbl: "Games Ready",
      badge_https_val: "HTTPS",
      badge_https_lbl: "Verified Free",
      badge_plat_val: "ANDROID 7.0+",
      badge_plat_lbl: "& iPhone PWA",
      btn_explore_vault: "Explore Game Vault",
      btn_android_apk: "Android APK",
      btn_ios_play: "iPhone / iOS Play",
      btn_pc_install: "Install on PC / Laptop",
      btn_download_apk: "Download APK",
      btn_play_iphone: "Play on iPhone",
      btn_open_details: "Details",
      btn_view_all_games: "View All Games",
      btn_view_details: "View screenshots & changelog",
      btn_back_games: "Back to Games",
      btn_copy_link: "Copy Link",
      btn_reset_filters: "Show All Games",
      btn_teaser: "Teaser Preview",
      btn_notify_me: "Notify Me",
      quick_strip_label: "Quick Launch:",
      featured_tag_video: "Gameplay Clip",
      featured_tag_board: "4-Player Board",
      our_games_heading: "Our Games",
      our_games_sub: "Download the verified Android APK or open the Instant Web App (PWA Ready) on iPhone.",
      why_heading: "Why AlifVolt?",
      why_items: [
        { icon: "shield", t: "HTTPS Update Shield", d: "Direct official APK releases with built-in signature and update verification." },
        { icon: "phone", t: "Instant Web App (PWA)", d: "Launch Royal Chess and Royal Ludo on iPhone Safari with no App Store wait." },
        { icon: "bolt", t: "Lightweight & Ad-Free", d: "Both Android games share one compact 22.4 MB APK with zero ads." },
        { icon: "check", t: "Honest Release Info", d: "Real version numbers, file sizes, update dates, and transparent SHA-256 status." }
      ],
      coming_soon_heading: "Coming Soon",
      coming_soon_badge: "Soon",
      install_steps_heading: "Install in 3 Steps",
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
      questions_contact: "Questions? Contact us:",
      hash_pending: "SHA-256: Pending next release hash · Protected by HTTPS + in-app signature check",
      hash_verified_prefix: "SHA-256:",
      games_page_eyebrow: "Official Library",
      games_page_title: "Game Vault & Downloads",
      games_page_sub: "Search, sort, and filter every AlifVolt Games release for Android APK and iPhone Instant Web App.",
      apks_eyebrow: "Android 7.0+ Direct Release",
      apks_title: "Free Android APKs",
      apks_sub: "Official Royal Arena APK includes both Royal Chess and Royal Ludo with separate 3D home logos and HTTPS signature verification.",
      ios_eyebrow: "Instant Web App · PWA Ready",
      ios_title: "Play on iPhone, Laptop & PC",
      ios_sub: "No App Store or installer exe needed. Play Royal Chess & Royal Ludo on iPhone Safari, Windows, Mac, Linux, or Chromebook and install as a real desktop app.",
      pc_card_heading: "Desktop / Laptop (Windows · Mac · Chromebook)",
      pc_card_intro: "Install AlifVolt Games, Royal Chess, or Royal Ludo directly from Google Chrome or Microsoft Edge as a real standalone app — opens in its own window with offline support.",
      pc_step1: "Open this portal, Royal Chess, or Royal Ludo in Google Chrome or Microsoft Edge on your laptop or computer.",
      pc_step2: "Click the “Install PC” button in the top bar (or the small Install icon inside the browser address bar).",
      pc_step3: "Launch anytime from your Desktop shortcut, Windows Start Menu, or Mac Dock — works fast and even offline.",
      btn_install_portal: "Install AlifVolt Hub on PC",
      btn_open_chess_pc: "Install Royal Chess on PC",
      btn_open_ludo_pc: "Install Royal Ludo on PC",
      btn_install_game_pc: "Download for Windows / Desktop",
      pc_separate_note: "All 3 apps install separately with their own Desktop icon and window — full AlifVolt Hub, standalone Royal Chess, and standalone Royal Ludo.",
      toast_pc_installed: "AlifVolt Games installed on your device!",
      toast_pc_guide: "Open in Chrome or Edge on PC/Laptop and click the Install icon in the address bar.",
      search_label: "Search games",
      search_placeholder: "Search games...",
      sort_label: "Sort games",
      sort_featured: "Sort: Featured",
      sort_latest: "Sort: Latest",
      sort_name: "Sort: Name A–Z",
      sort_size: "Sort: Size",
      filter_all: "All",
      filter_strategy: "Strategy",
      filter_board: "Board",
      filter_soon: "Coming Soon",
      tag_all: "All Features",
      tag_online: "Online",
      tag_offline: "Offline",
      tag_multiplayer: "Multiplayer",
      tag_ai: "AI Bot",
      tag_pwa: "PWA Ready",
      empty_title: "No games found",
      empty_sub: "Try another search word or reset the filters.",
      detail_features_heading: "What You Can Play",
      detail_changelog_heading: "What's New",
      detail_iphone_heading: "iPhone Edition (Instant Web App · PWA Ready)",
      detail_iphone_intro: "No App Store needed. Open the synced edition in Safari and optionally add it to your Home Screen like an app.",
      detail_ios_step1: "Tap “Play on iPhone” below to open the game in Safari.",
      detail_ios_step2: "Tap Safari’s Share button at the bottom of the screen.",
      detail_ios_step3: "Choose “Add to Home Screen” to launch it full-screen anytime.",
      install_page_eyebrow: "Setup & Help",
      install_page_title: "How to Install & FAQ",
      install_page_sub: "Simple steps for Android APK installation and Instant Web App (PWA Ready) play on iPhone Safari.",
      faq_heading: "Frequently Asked Questions",
      install_need_help: "Need help installing?",
      install_help_sub: "Reach out with your phone model and Android or iOS version.",
      footer_brand_kit: "Brand Logos",
      footer_privacy: "Privacy Policy",
      footer_contact: "Contact",
      privacy_title: "Privacy Policy",
      brand_modal_title: "AlifVolt Games Brand Logos",
      brand_modal_intro: "Download all three official logo versions for website headers, favicons, and dark backgrounds.",
      teaser_notify_note: "This upcoming title is currently in development. Check back on AlifVolt Games for release updates.",
      toast_copied: "Game link copied!",
      toast_copy_fail: "Could not copy link.",
      faqs: [
        { q: "What is AlifVolt Games?", a: "AlifVolt Games (also searched as alif volt games, ALIF VOLT GAMES, Alif Volt Games, Alif Board Games, Alif Bolt Games, or আলিফ ভোল্ট গেমস) builds Royal Chess and Royal Ludo for Android, iPhone, laptop, and desktop PC. Both games are free to play online, against AI, or with friends." },
        { q: "Why do Royal Chess and Royal Ludo share the same APK?", a: "On Android, both games live together inside one verified Royal Arena APK (22.4 MB). Each game has its own logo on the home screen and its own quick shortcut." },
        { q: "How do I avoid 'App not installed' when updating?", a: "Always download updates directly from this official site or from the in-app updater. Never install modified copies from third-party websites." },
        { q: "What does Instant Web App / PWA Ready mean for iPhone?", a: "You can tap “Play on iPhone” to start immediately in Safari with no App Store install, then use Share → Add to Home Screen if you want a full-screen icon." },
        { q: "How can I check version and security info?", a: "Every card, game page, and the “Before You Download” bar shows the live version, size, update date, and SHA-256 verification status." }
      ],
      privacy_sections: [
        { h: "Data Collection", p: "This website does not require an account, does not show ads, and does not sell personal information. Only your chosen language (English or Bengali) is stored locally in your browser." },
        { h: "Game Accounts & Cloud Sync", p: "Inside the Android app, signing in with Google is optional and used only to sync online matches, player profiles, and room codes securely over HTTPS." },
        { h: "Third-Party Cookies Blocked", p: "This website, Royal Chess, and Royal Ludo use zero third-party cookies, zero ad trackers, and zero analytics scripts. Network requests send no cookies or referrer data, and the Windows desktop apps block all cookies and external requests completely." },
        { h: "Download Verification", p: "Official APKs and Windows installers are served over HTTPS from GitHub Releases and checked by the app’s built-in signature and update verification system." }
      ]
    },
    bn: {
      doc_title: "AlifVolt Games — অফিসিয়াল Android APK ও iPhone গেমিং পোর্টাল",
      skip_link: "মূল কনটেন্টে যান",
      nav_home: "হোম",
      nav_games: "গেমস",
      nav_apks: "অ্যান্ড্রয়েড APK",
      nav_ios: "আইফোন ও PC",
      nav_faq: "ইনস্টল ও FAQ",
      lang_switch_label: "English",
      hero_eyebrow: "অফিসিয়াল গেম ভল্ট",
      hero_subtitle: "অ্যান্ড্রয়েড ও আইফোনে ফ্রি Royal Chess ও Royal Ludo — একা, অনলাইনে অথবা এক ফোনে খেলুন।",
      badge_live_val: "০২ টি লাইভ",
      badge_live_lbl: "গেম প্রস্তুত",
      badge_https_val: "HTTPS",
      badge_https_lbl: "সুরক্ষিত ও ফ্রি",
      badge_plat_val: "ANDROID 7.0+",
      badge_plat_lbl: "ও iPhone PWA",
      btn_explore_vault: "গেম ভল্ট দেখুন",
      btn_android_apk: "অ্যান্ড্রয়েড APK",
      btn_ios_play: "আইফোন / iOS প্লে",
      btn_pc_install: "PC ও ল্যাপটপে নিন",
      btn_download_apk: "ডাউনলোড APK",
      btn_play_iphone: "আইফোনে খেলুন",
      btn_open_details: "বিস্তারিত",
      btn_view_all_games: "সব গেম দেখুন",
      btn_view_details: "স্ক্রিনশট ও আপডেট দেখুন",
      btn_back_games: "গেম তালিকায় ফিরুন",
      btn_copy_link: "লিংক কপি করুন",
      btn_reset_filters: "সব গেম দেখান",
      btn_teaser: "টিজার প্রিভিউ",
      btn_notify_me: "জানাবেন (Notify)",
      quick_strip_label: "দ্রুত খুলুন:",
      featured_tag_video: "গেমপ্লে ক্লিপ",
      featured_tag_board: "৪ প্লেয়ার বোর্ড",
      our_games_heading: "আমাদের গেমস",
      our_games_sub: "ভেরিফায়েড অ্যান্ড্রয়েড APK ডাউনলোড করুন অথবা আইফোনে Instant Web App (PWA Ready) খুলুন।",
      why_heading: "কেন AlifVolt?",
      why_items: [
        { icon: "shield", t: "HTTPS আপডেট শিল্ড", d: "সিগনেচার ও আপডেট যাচাই সুবিধাসহ সরাসরি অফিসিয়াল APK রিলিজ।" },
        { icon: "phone", t: "Instant Web App (PWA)", d: "App Store ছাড়াই আইফোন Safari-তে সরাসরি দাবা ও লুডু খেলুন।" },
        { icon: "bolt", t: "হালকা ও বিজ্ঞাপনমুক্ত", d: "দুটো গেমই একসাথে মাত্র 22.4 MB APK-এর ভেতরে এবং সম্পূর্ণ ফ্রি।" },
        { icon: "check", t: "স্বচ্ছ রিলিজ তথ্য", d: "আসল ভার্সন, সাইজ, আপডেট তারিখ ও SHA-256 স্ট্যাটাস সবসময় দৃশ্যমান।" }
      ],
      coming_soon_heading: "শীঘ্রই আসছে",
      coming_soon_badge: "শীঘ্রই",
      install_steps_heading: "৩ ধাপে ইনস্টল করুন",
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
      questions_contact: "প্রশ্ন আছে? যোগাযোগ করুন:",
      hash_pending: "SHA-256: পরবর্তী রিলিজ হ্যাশ যুক্ত হবে · HTTPS ও সিগনেচার যাচাই দ্বারা সুরক্ষিত",
      hash_verified_prefix: "SHA-256:",
      games_page_eyebrow: "অফিসিয়াল লাইব্রেরি",
      games_page_title: "গেম ভল্ট ও ডাউনলোড",
      games_page_sub: "সার্চ, সর্ট ও ফিল্টার করে অ্যান্ড্রয়েড APK এবং আইফোন Instant Web App খুঁজুন।",
      apks_eyebrow: "Android 7.0+ ডাইরেক্ট রিলিজ",
      apks_title: "ফ্রি অ্যান্ড্রয়েড APK",
      apks_sub: "Royal Arena APK-এর ভেতরেই আলাদা 3D লোগো ও HTTPS সিগনেচার যাচাইসহ Royal Chess এবং Royal Ludo রয়েছে।",
      ios_eyebrow: "Instant Web App · PWA Ready",
      ios_title: "আইফোন, ল্যাপটপ ও কম্পিউটারে খেলুন",
      ios_sub: "App Store বা আলাদা exe ফাইল লাগবে না। আইফোন Safari, Windows, Mac, Linux বা Chromebook-এ সরাসরি খেলুন এবং অ্যাপ হিসেবে ইনস্টল করুন।",
      pc_card_heading: "ডেস্কটপ / ল্যাপটপ (Windows · Mac · Chromebook)",
      pc_card_intro: "Google Chrome বা Microsoft Edge থেকে AlifVolt Games, Royal Chess বা Royal Ludo সরাসরি আলাদা অ্যাপ হিসেবে ইনস্টল করুন — অফলাইনেও চলে।",
      pc_step1: "ল্যাপটপ বা কম্পিউটারে Google Chrome বা Microsoft Edge দিয়ে এই সাইট, Royal Chess বা Royal Ludo খুলুন।",
      pc_step2: "উপরের “Install PC” বাটনে (অথবা ব্রাউজারের অ্যাড্রেস বারের ডানদিকের Install আইকনে) ক্লিক করুন।",
      pc_step3: "ইনস্টল হলে Desktop শর্টকাট, Start Menu বা Mac Dock থেকে সরাসরি ওপেন করে খেলুন।",
      btn_install_portal: "AlifVolt Hub PC-তে ইনস্টল",
      btn_open_chess_pc: "Royal Chess আলাদা PC ইনস্টল",
      btn_open_ludo_pc: "Royal Ludo আলাদা PC ইনস্টল",
      btn_install_game_pc: "উইন্ডোজ / ডেস্কটপ / ল্যাপটপ ডাউনলোড",
      pc_separate_note: "তিনটাই আলাদা আলাদা আইকন ও উইন্ডোসহ ডেস্কটপ/ল্যাপটপে ইনস্টল হবে — পুরো AlifVolt Hub, আলাদা Royal Chess, আর আলাদা Royal Ludo।",
      toast_pc_installed: "AlifVolt Games সফলভাবে ইনস্টল হয়েছে!",
      toast_pc_guide: "PC বা ল্যাপটপে Chrome/Edge দিয়ে খুলে অ্যাড্রেস বারের Install আইকনে ক্লিক করুন।",
      search_label: "গেম খুঁজুন",
      search_placeholder: "গেমের নাম লিখুন...",
      sort_label: "সাজান",
      sort_featured: "সর্ট: ফিচার্ড",
      sort_latest: "সর্ট: সর্বশেষ",
      sort_name: "সর্ট: নাম A–Z",
      sort_size: "সর্ট: সাইজ",
      filter_all: "সব",
      filter_strategy: "কৌশল",
      filter_board: "বোর্ড",
      filter_soon: "শীঘ্রই আসছে",
      tag_all: "সব ফিচার",
      tag_online: "অনলাইন",
      tag_offline: "অফলাইন",
      tag_multiplayer: "মাল্টিপ্লেয়ার",
      tag_ai: "AI বট",
      tag_pwa: "PWA Ready",
      empty_title: "কোনো গেম পাওয়া যায়নি",
      empty_sub: "অন্য শব্দ লিখে খুঁজুন অথবা ফিল্টার রিসেট করুন।",
      detail_features_heading: "গেমের মূল সুবিধা",
      detail_changelog_heading: "কী কী বদলেছে",
      detail_iphone_heading: "আইফোন সংস্করণ (Instant Web App · PWA Ready)",
      detail_iphone_intro: "App Store লাগবে না। Safari-তে গেমটি খুলুন এবং চাইলে হোম স্ক্রিনে অ্যাপের মতো যোগ করুন।",
      detail_ios_step1: "নিচের “আইফোনে খেলুন” বাটনে ট্যাপ করে Safari-তে খুলুন।",
      detail_ios_step2: "Safari-র নিচে থাকা Share বাটনে ট্যাপ করুন।",
      detail_ios_step3: "“Add to Home Screen” বেছে নিলে ফুল-স্ক্রিনে অ্যাপের মতো খুলবে।",
      install_page_eyebrow: "সেটআপ ও সহায়তা",
      install_page_title: "কীভাবে ইনস্টল ও FAQ",
      install_page_sub: "অ্যান্ড্রয়েড APK ইনস্টল এবং আইফোন Safari-তে Instant Web App (PWA Ready) খেলার সহজ নিয়ম।",
      faq_heading: "সাধারণ প্রশ্নোত্তর",
      install_need_help: "ইনস্টল করতে সাহায্য লাগবে?",
      install_help_sub: "আপনার ফোনের মডেল এবং Android, iOS বা PC ব্রাউজার ভার্সন চেক করে ইনস্টল ধাপগুলো অনুসরণ করুন।",
      footer_brand_kit: "ব্র্যান্ড লোগো",
      footer_privacy: "প্রাইভেসি পলিসি",
      footer_contact: "যোগাযোগ",
      privacy_title: "প্রাইভেসি পলিসি",
      brand_modal_title: "AlifVolt Games ব্র্যান্ড লোগো",
      brand_modal_intro: "ওয়েবসাইট, ফ্যাভিকন ও ডার্ক ব্যাকগ্রাউন্ডের জন্য তিনটি অফিসিয়াল লোগো সংস্করণ এখান থেকে ডাউনলোড করুন।",
      teaser_notify_note: "এই গেমটি এখনো তৈরি হচ্ছে। রিলিজ আপডেট জানতে নিয়মিত AlifVolt Games ওয়েবসাইটে চোখ রাখুন।",
      toast_copied: "গেমের লিংক কপি হয়েছে!",
      toast_copy_fail: "লিংক কপি করা যায়নি।",
      faqs: [
        { q: "AlifVolt Games কী?", a: "AlifVolt Games (alif volt games, ALIF VOLT GAMES, Alif Volt Games, Alif Board Games, Alif Bolt Games, আলিফভোল্ট গেমস বা আলিফ ভোল্ট গেমস) অ্যান্ড্রয়েড, আইফোন, ল্যাপটপ ও কম্পিউটারের জন্য Royal Chess এবং Royal Ludo তৈরি করে। দুটো গেমই অনলাইনে, AI-এর সাথে অথবা বন্ধুদের সাথে ফ্রি খেলা যায়।" },
        { q: "Royal Chess আর Royal Ludo একই APK কেন?", a: "অ্যান্ড্রয়েডে দুটো গেমই একটি ভেরিফায়েড Royal Arena APK (22.4 MB)-এর ভেতর আছে। হোম স্ক্রিনে দুটো গেমের আলাদা লোগো ও কুইক শর্টকাট রয়েছে।" },
        { q: "আপডেট করার সময় 'App not installed' এড়াব কীভাবে?", a: "সবসময় এই অফিসিয়াল ওয়েবসাইট বা অ্যাপের ভেতরের আপডেটার থেকেই নতুন ভার্সন ডাউনলোড করুন। অন্য সাইটের কপি ইনস্টল করবেন না।" },
        { q: "আইফোনে Instant Web App / PWA Ready মানে কী?", a: "App Store ছাড়াই “আইফোনে খেলুন” বাটনে চাপ দিলে Safari-তে সরাসরি চালু হবে, আর Share → Add to Home Screen করে আইকন যোগ করতে পারবেন।" },
        { q: "সর্বশেষ ভার্সন ও নিরাপত্তা তথ্য কোথায় দেখব?", a: "প্রতিটি কার্ড, গেমের পেজ এবং হোম পেজের “ডাউনলোডের আগে” অংশে ভার্সন, সাইজ, আপডেট তারিখ ও SHA-256 স্ট্যাটাস দেওয়া আছে।" }
      ],
      privacy_sections: [
        { h: "তথ্য সংগ্রহ", p: "এই ওয়েবসাইটে কোনো অ্যাকাউন্ট লাগে না, কোনো বিজ্ঞাপন নেই এবং কোনো ব্যক্তিগত তথ্য বিক্রি করা হয় না। শুধু আপনার নির্বাচিত ভাষা (English বা বাংলা) ব্রাউজারে সেভ থাকে।" },
        { h: "গেম অ্যাকাউন্ট ও সিঙ্ক", p: "অ্যান্ড্রয়েড অ্যাপে Google Sign-In ঐচ্ছিক এবং এটি শুধু HTTPS-এর মাধ্যমে নিরাপদভাবে অনলাইন ম্যাচ ও প্রোফাইল সিঙ্ক করতে ব্যবহৃত হয়।" },
        { h: "থার্ড-পার্টি কুকিজ ব্লকড", p: "এই ওয়েবসাইট, Royal Chess ও Royal Ludo-তে কোনো থার্ড-পার্টি কুকি, বিজ্ঞাপন ট্র্যাকার বা অ্যানালিটিক্স স্ক্রিপ্ট নেই। কোনো নেটওয়ার্ক রিকোয়েস্টে কুকি বা রেফারার পাঠানো হয় না, আর Windows ডেস্কটপ অ্যাপগুলোতে সব কুকি ও বাইরের রিকোয়েস্ট সম্পূর্ণ ব্লক করা থাকে।" },
        { h: "ডাউনলোড যাচাই", p: "অফিসিয়াল APK ও Windows ইনস্টলার GitHub Releases থেকে HTTPS-এ আসে এবং অ্যাপের সিগনেচার যাচাই সিস্টেমের মাধ্যমে চেক করা হয়।" }
      ]
    }
  };

  let state = {
    lang: "en",
    route: "home",
    gameSlug: null,
    featuredSlug: "royal-chess",
    filter: "all",
    tag: "all",
    sort: "featured",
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
    if (saved === "bn" || saved === "en") state.lang = saved;
  } catch (_) {}

  function t(key) {
    const pack = I18N[state.lang] || I18N.en;
    return pack[key] !== undefined ? pack[key] : (I18N.en[key] || "");
  }

  function loc(obj) {
    if (!obj) return "";
    if (typeof obj === "string") return obj;
    return obj[state.lang] || obj.en || "";
  }

  function tagLabel(tag) {
    return t("tag_" + tag) || tag;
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
    if (trimmed.startsWith("../")) return "#";
    if (trimmed.startsWith("#") || trimmed.startsWith("./")) return trimmed;
    if (/^[a-zA-Z0-9/_.-]+\/?$/.test(trimmed)) return trimmed;
    try {
      const parsed = new URL(trimmed, window.location.href);
      if (parsed.protocol === "https:" || (parsed.protocol === "http:" && parsed.origin === window.location.origin)) {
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
    return /iPhone|iPad|iPod/i.test(ua) || (platform === "MacIntel" && navigator.maxTouchPoints > 1);
  }

  const IS_IOS = isIosDevice();
  let toastTimer = null;
  let lastModalOpener = null;

  function showToast(msg) {
    const el = document.getElementById("toast");
    if (!el) return;
    el.textContent = msg;
    el.classList.add("show");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => el.classList.remove("show"), 2600);
  }

  function iconSvg(kind) {
    const map = {
      grid: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="3" y="3" width="7" height="7" rx="1.5"></rect><rect x="14" y="3" width="7" height="7" rx="1.5"></rect><rect x="14" y="14" width="7" height="7" rx="1.5"></rect><rect x="3" y="14" width="7" height="7" rx="1.5"></rect></svg>',
      bolt: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M13 2L4 14h7l-1 8 10-12h-7l1-8z"></path></svg>',
      download: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M12 3v12"></path><path d="M7 10l5 5 5-5"></path><path d="M5 20h14"></path></svg>',
      play: '<svg viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M8 5.14v13.72L19 12 8 5.14z"></path></svg>',
      check: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M20 6L9 17l-5-5"></path></svg>',
      shield: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"></path><path d="M9 12l2 2 4-4"></path></svg>',
      phone: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="6" y="2" width="12" height="20" rx="2.5"></rect><path d="M11 18h2"></path></svg>',
      desktop: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="2" y="4" width="20" height="13" rx="2"></rect><path d="M8 21h8M12 17v4"></path></svg>',
      bell: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M18 8a6 6 0 10-12 0c0 7-3 9-3 9h18s-3-2-3-9"></path><path d="M13.73 21a2 2 0 01-3.46 0"></path></svg>'
    };
    return map[kind] || "";
  }

  /* ========================================================================
     Smooth Glowing Crosshair Circle Orb (Follows Mouse & Shifts With Theme!)
     ======================================================================== */
  function initCursorOrb() {
    const ring = document.getElementById("cursor-ring");
    const dot = document.getElementById("cursor-dot");
    const spot = document.getElementById("cursor-spotlight");
    if (!ring || !dot || !spot) return;

    const coarse = window.matchMedia && window.matchMedia("(pointer: coarse)").matches;
    const reduced = window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    if (coarse || reduced) return;

    let mx = -300, my = -300;
    let rx = -300, ry = -300;
    let sx = -500, sy = -500;
    let ringScale = 1;
    let targetScale = 1;
    let pressTimer = null;
    let active = false;

    const interactiveSelector =
      "a, button, input, select, textarea, summary, [role='button'], [role='tab'], .nav-link, .game-card, .trust-badge, .quick-chip, .why-card, .coming-card, .thumb-btn, .filter-pill, .switcher-tab, .footer-link, .modal-close";

    function releasePress(delay) {
      clearTimeout(pressTimer);
      pressTimer = setTimeout(() => {
        targetScale = 1;
        ring.classList.remove("pressing");
      }, delay);
    }

    window.addEventListener("pointermove", (e) => {
      if (e.pointerType !== "mouse") return;
      mx = e.clientX;
      my = e.clientY;
      if (!active) {
        active = true;
        rx = mx; ry = my;
        sx = mx; sy = my;
        document.body.classList.add("cursor-active");
      }
      const isHover = Boolean(e.target && e.target.closest && e.target.closest(interactiveSelector));
      ring.classList.toggle("hovering", isHover);
    }, { passive: true });

    // Shrink crosshair circle ONLY when pressing a real clickable element (never empty space)
    window.addEventListener("pointerdown", (e) => {
      if (e.pointerType !== "mouse" || e.button !== 0) return;
      const hit = e.target && e.target.closest && e.target.closest(interactiveSelector);
      if (!hit) return;
      clearTimeout(pressTimer);
      targetScale = 0.52;
      ring.classList.add("pressing");
      // Always bounce back smoothly even if click triggers a quick view change
      releasePress(220);
    }, { passive: true });

    window.addEventListener("pointerup", (e) => {
      if (e.pointerType !== "mouse") return;
      if (ring.classList.contains("pressing")) {
        releasePress(110);
      }
    }, { passive: true });

    document.addEventListener("mouseleave", () => {
      active = false;
      targetScale = 1;
      ring.classList.remove("pressing");
      document.body.classList.remove("cursor-active");
    });

    function tick() {
      if (active) {
        rx += (mx - rx) * 0.22;
        ry += (my - ry) * 0.22;
        sx += (mx - sx) * 0.11;
        sy += (my - sy) * 0.11;
        ringScale += (targetScale - ringScale) * 0.30;

        const rHalf = ring.offsetWidth / 2;
        dot.style.transform = `translate3d(${mx - 3.5}px, ${my - 3.5}px, 0)`;
        ring.style.transform = `translate3d(${rx - rHalf}px, ${ry - rHalf}px, 0) scale(${ringScale.toFixed(3)})`;
        spot.style.transform = `translate3d(${sx - 130}px, ${sy - 130}px, 0)`;
      }
      requestAnimationFrame(tick);
    }
    requestAnimationFrame(tick);
  }

  /* ========================================================================
     Sports Arena Preloader (Small Slow-Spin Logo + Wide Thin Steady 1% → 100%)
     ======================================================================== */
  function initPreloader() {
    const loader = document.getElementById("preloader");
    const bar = document.getElementById("preloader-bar");
    const pctEl = document.getElementById("preloader-percent");
    const statusEl = document.getElementById("preloader-status");
    const kickerEl = document.getElementById("preloader-kicker");
    if (!loader) return;

    const isBn = state.lang === "bn";
    if (kickerEl) kickerEl.textContent = isBn ? "স্পোর্টস অ্যারেনা" : "SPORTS ARENA";

    const duration = 6000; // Calm steady medium-slow climb: 1% → 100% over 6 seconds
    const start = performance.now();
    let lastPct = 1;

    function statusText(p) {
      if (isBn) {
        if (p < 35) return "প্রস্তুত হচ্ছে";
        if (p < 70) return "অ্যারেনা লোড হচ্ছে";
        if (p < 96) return "গেম সিঙ্ক হচ্ছে";
        return "খেলার জন্য প্রস্তুত";
      }
      if (p < 35) return "WARMING UP";
      if (p < 70) return "LOADING ARENA";
      if (p < 96) return "SYNCING GAMES";
      return "READY TO PLAY";
    }

    if (bar) bar.style.width = "1%";
    if (pctEl) pctEl.textContent = "1%";
    if (statusEl) statusEl.textContent = statusText(1);

    function step(now) {
      const tNorm = Math.min(1, (now - start) / duration);
      // Steady linear progression so every step from 1% to 100% feels calm & even
      const exactWidth = 1 + tNorm * 99;
      const pct = Math.min(100, Math.max(lastPct, Math.floor(exactWidth + 0.0001)));
      lastPct = pct;

      if (bar) bar.style.width = exactWidth.toFixed(2) + "%";
      if (pctEl) pctEl.textContent = pct + "%";
      if (statusEl) statusEl.textContent = statusText(pct);

      if (tNorm < 1) {
        requestAnimationFrame(step);
      } else {
        if (bar) bar.style.width = "100%";
        if (pctEl) pctEl.textContent = "100%";
        if (statusEl) statusEl.textContent = statusText(100);
        setTimeout(() => {
          loader.classList.add("hide");
          setTimeout(() => loader.remove(), 700);
        }, 320);
      }
    }
    requestAnimationFrame(step);
  }

  /* ========================================================================
     Minimal Small Floating Micro-Orbs (Clean Dark Esports Mode!)
     ======================================================================== */
  function initFloatingOrbs() {
    const canvas = document.getElementById("bg-orbs-canvas");
    if (!canvas || !canvas.getContext) return;
    const reduced = window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    const motionScale = reduced ? 0.3 : 1;

    const ctx = canvas.getContext("2d");
    const THEME_RGB = {
      home: [255, 45, 85],    // Crimson Red
      games: [168, 85, 247],  // Violet Purple
      apks: [16, 185, 129],   // Emerald Green
      ios: [6, 182, 212],     // Cyan / Sky Blue
      faq: [245, 158, 11]     // Amber Gold
    };

    let curColor = [255, 45, 85];
    let width = 0, height = 0, dpr = 1;
    let pointer = { x: -999, y: -999 };
    const isMobile = window.innerWidth < 720;
    const count = isMobile ? 14 : 22;
    const balls = [];

    function resize() {
      dpr = Math.min(window.devicePixelRatio || 1, 2);
      width = window.innerWidth;
      height = window.innerHeight;
      canvas.width = Math.floor(width * dpr);
      canvas.height = Math.floor(height * dpr);
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    }
    resize();
    window.addEventListener("resize", resize, { passive: true });
    window.addEventListener("pointermove", (e) => {
      if (e.pointerType === "mouse") {
        pointer.x = e.clientX;
        pointer.y = e.clientY;
      }
    }, { passive: true });
    document.addEventListener("mouseleave", () => { pointer.x = -999; pointer.y = -999; });

    const softCount = isMobile ? 5 : 8;

    for (let i = 0; i < count; i++) {
      const isSoft = i < softCount;
      balls.push({
        x: Math.random() * width,
        y: Math.random() * height,
        r: isSoft
          ? 2.2 + Math.random() * 1.8
          : 1.0 + Math.random() * 0.9,
        vx: (Math.random() - 0.5) * (isSoft ? 0.24 : 0.36) * motionScale,
        vy: ((Math.random() - 0.5) * (isSoft ? 0.24 : 0.36) - 0.04) * motionScale,
        alpha: isSoft
          ? 0.20 + Math.random() * 0.16
          : 0.28 + Math.random() * 0.24,
        isSoft,
        phase: Math.random() * Math.PI * 2
      });
    }

    function draw() {
      const theme = document.body.getAttribute("data-theme") || "home";
      const target = THEME_RGB[theme] || THEME_RGB.home;
      curColor[0] += (target[0] - curColor[0]) * 0.05;
      curColor[1] += (target[1] - curColor[1]) * 0.05;
      curColor[2] += (target[2] - curColor[2]) * 0.05;
      const r = Math.round(curColor[0]);
      const g = Math.round(curColor[1]);
      const b = Math.round(curColor[2]);

      ctx.clearRect(0, 0, width, height);

      // Draw clean, small, low-glare floating Esports dots (no clutter, no web lines)
      for (let i = 0; i < balls.length; i++) {
        const p = balls[i];
        p.phase += 0.012 * motionScale;
        p.x += p.vx + Math.sin(p.phase) * 0.08 * motionScale;
        p.y += p.vy + Math.cos(p.phase * 0.9) * 0.08 * motionScale;

        // Subtle mouse deflection near the cursor crosshair
        const dxm = p.x - pointer.x;
        const dym = p.y - pointer.y;
        const dm = Math.hypot(dxm, dym);
        if (dm > 1 && dm < 110) {
          const push = (110 - dm) / 110 * 0.35;
          p.x += (dxm / dm) * push;
          p.y += (dym / dm) * push;
        }

        if (p.x < -20) p.x = width + 20;
        if (p.x > width + 20) p.x = -20;
        if (p.y < -20) p.y = height + 20;
        if (p.y > height + 20) p.y = -20;

        const twinkle = 0.84 + Math.sin(p.phase * 1.2) * 0.16;

        if (p.isSoft) {
          // Small soft floating ball with minimal gentle glow
          const haloR = p.r * 1.9;
          const grad = ctx.createRadialGradient(p.x, p.y, 0.4, p.x, p.y, haloR);
          grad.addColorStop(0, `rgba(${r},${g},${b},${p.alpha * twinkle})`);
          grad.addColorStop(0.5, `rgba(${r},${g},${b},${p.alpha * 0.35 * twinkle})`);
          grad.addColorStop(1, `rgba(${r},${g},${b},0)`);
          ctx.fillStyle = grad;
          ctx.beginPath();
          ctx.arc(p.x, p.y, haloR, 0, Math.PI * 2);
          ctx.fill();
        } else {
          // Tiny crisp Esports micro-dot
          ctx.fillStyle = `rgba(${r},${g},${b},${p.alpha * twinkle})`;
          ctx.beginPath();
          ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2);
          ctx.fill();
        }
      }

      requestAnimationFrame(draw);
    }
    requestAnimationFrame(draw);
  }

  function applyStaticI18n() {
    document.documentElement.lang = state.lang;
    document.title = t("doc_title");

    document.querySelectorAll("[data-i18n]").forEach((el) => {
      const key = el.getAttribute("data-i18n");
      if (key) el.textContent = t(key);
    });

    const dLang = document.getElementById("lang-toggle-desktop");
    const mLang = document.getElementById("lang-toggle-mobile");
    if (dLang) dLang.textContent = t("lang_switch_label");
    if (mLang) mLang.textContent = t("lang_switch_label");

    const searchInput = document.getElementById("games-search");
    if (searchInput) searchInput.placeholder = t("search_placeholder");

    const androidBtn = document.getElementById("hero-android-btn");
    const iosBtn = document.getElementById("hero-ios-btn");
    const row = document.getElementById("hero-secondary-row");
    if (androidBtn) androidBtn.setAttribute("href", safeUrl(state.liveMeta.apkUrl));
    if (row && androidBtn && iosBtn) {
      if (IS_IOS) {
        row.insertBefore(iosBtn, androidBtn);
        iosBtn.className = "btn btn-outline-accent btn-sm";
        androidBtn.className = "btn btn-ghost btn-sm";
      } else {
        row.insertBefore(androidBtn, iosBtn);
        androidBtn.className = "btn btn-secondary btn-sm";
        iosBtn.className = "btn btn-outline-accent btn-sm";
      }
    }

    renderMetaBar();
    renderFeaturedPanel();
    renderQuickStrip();
    renderWhyGrid();
    renderFaq();
    renderPrivacyBody();
    renderBrandKitBody();
  }

  function renderMetaBar() {
    const verEl = document.getElementById("meta-version");
    const sizeEl = document.getElementById("meta-size");
    const updEl = document.getElementById("meta-updated");
    const hashEl = document.getElementById("meta-hash-line");

    if (verEl) verEl.textContent = state.liveMeta.version;
    if (sizeEl) sizeEl.textContent = state.liveMeta.size;
    if (updEl) updEl.textContent = state.lang === "bn" ? state.liveMeta.lastUpdatedBn : state.liveMeta.lastUpdatedEn;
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

  function renderFeaturedPanel() {
    const panel = document.getElementById("featured-panel");
    if (!panel) return;
    const game = GAMES.find((g) => g.slug === state.featuredSlug) || GAMES[0];
    if (!game) return;

    const tabs = GAMES.map(
      (g) => `<button type="button" class="switcher-tab ${g.slug === game.slug ? "active" : ""}" data-switch-game="${escapeHtml(g.slug)}">${escapeHtml(g.title)}</button>`
    ).join("");

    const clipHtml = game.heroVideo
      ? `<div class="featured-phone-clip"><video src="${escapeHtml(safeUrl(game.heroVideo))}" poster="${escapeHtml(safeUrl(game.heroPoster))}" autoplay muted loop playsinline preload="metadata"></video></div>`
      : "";

    const ctaHref = IS_IOS ? safeUrl(game.iosUrl) : "#game/" + encodeURIComponent(game.slug);
    const ctaLabel = IS_IOS ? t("btn_play_iphone") : t("btn_open_details");

    panel.innerHTML = `
      <div class="featured-switcher">
        <div class="switcher-tabs" role="tablist">${tabs}</div>
        <span class="featured-tag">${escapeHtml(game.heroVideo ? t("featured_tag_video") : t("featured_tag_board"))}</span>
      </div>
      <div class="featured-stage">
        <img src="${escapeHtml(safeUrl(game.cover))}" alt="${escapeHtml(game.title)} preview" width="900" height="560" decoding="async">
        ${clipHtml}
      </div>
      <div class="featured-footer">
        <div class="featured-info">
          <img src="${escapeHtml(safeUrl(game.icon))}" alt="${escapeHtml(game.title)} emblem" class="featured-icon">
          <div>
            <h2 class="featured-title">${escapeHtml(game.title)}</h2>
            <p class="featured-meta">v${escapeHtml(state.liveMeta.version)} · ${escapeHtml(state.liveMeta.size)} · PWA Ready</p>
          </div>
        </div>
        <a href="${escapeHtml(ctaHref)}" class="btn btn-primary btn-sm">${escapeHtml(ctaLabel)}</a>
      </div>
    `;

    panel.querySelectorAll("[data-switch-game]").forEach((btn) => {
      btn.addEventListener("click", () => {
        state.featuredSlug = btn.getAttribute("data-switch-game") || "royal-chess";
        renderFeaturedPanel();
      });
    });
  }

  function renderQuickStrip() {
    const strip = document.getElementById("quick-game-strip");
    if (!strip) return;
    const liveChips = GAMES.map(
      (g) => `<a href="#game/${encodeURIComponent(g.slug)}" class="quick-chip"><span class="quick-chip-dot" aria-hidden="true"></span><span>${escapeHtml(g.title)}</span></a>`
    ).join("");
    const soonChips = COMING.map(
      (c) => `<button type="button" class="quick-chip" data-open-teaser="${escapeHtml(c.id)}"><span class="quick-chip-dot soon" aria-hidden="true"></span><span>${escapeHtml(c.title)}</span></button>`
    ).join("");
    strip.innerHTML = `<span class="quick-strip-label">${escapeHtml(t("quick_strip_label"))}</span>${liveChips}${soonChips}`;
    bindTeaserButtons(strip);
  }

  function renderWhyGrid() {
    const grid = document.getElementById("home-why-grid");
    if (!grid) return;
    const items = (I18N[state.lang] && I18N[state.lang].why_items) || I18N.en.why_items;
    grid.innerHTML = items.map((it) => `
      <article class="why-card">
        <div class="why-icon">${iconSvg(it.icon)}</div>
        <h3>${escapeHtml(it.t)}</h3>
        <p>${escapeHtml(it.d)}</p>
      </article>
    `).join("");
  }

  function gameCardMarkup(game, preferMode) {
    const apk = safeUrl(state.liveMeta.apkUrl || game.apkUrl);
    const ios = safeUrl(game.iosUrl);
    const detailHash = "#game/" + encodeURIComponent(game.slug);
    const updDate = state.lang === "bn" ? state.liveMeta.lastUpdatedBn : state.liveMeta.lastUpdatedEn;

    const tagsHtml = (game.tags || []).map((tg) => `<span class="mini-tag">${escapeHtml(tagLabel(tg))}</span>`).join("");
    const secText = state.liveMeta.sha256
      ? `SHA-256: ${state.liveMeta.sha256.slice(0, 16)}… · ${updDate}`
      : `${t("label_updated")} ${updDate} · HTTPS Verified`;

    const iosFirst = preferMode === "ios" || (preferMode !== "apk" && IS_IOS);
    const actionsHtml = iosFirst
      ? `<a href="${escapeHtml(ios)}" class="btn btn-primary btn-sm">${iconSvg("play")}<span>${escapeHtml(t("btn_play_iphone"))}</span></a>
         <a href="${escapeHtml(apk)}" class="btn btn-secondary btn-sm">${iconSvg("download")}<span>${escapeHtml(t("btn_download_apk"))}</span></a>`
      : `<a href="${escapeHtml(apk)}" class="btn btn-primary btn-sm">${iconSvg("download")}<span>${escapeHtml(t("btn_download_apk"))}</span></a>
         <a href="${escapeHtml(ios)}" class="btn btn-secondary btn-sm">${iconSvg("play")}<span>${escapeHtml(t("btn_play_iphone"))}</span></a>`;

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
          <div class="card-tags">${tagsHtml}</div>
          <p class="game-card-security">${escapeHtml(secText)}</p>
          <div class="game-card-actions">${actionsHtml}</div>
          <a href="${escapeHtml(safeUrl(game.winUrl || ios + "?install=1"))}" class="btn btn-desktop-pc btn-sm">${iconSvg("desktop")}<span>${escapeHtml(game.winBtnLabel || t("btn_install_game_pc"))}</span></a>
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
        <div class="coming-top">
          <div class="coming-icon">${iconSvg(item.icon)}</div>
          <div>
            <div class="coming-title-line">
              <h3 class="coming-title">${escapeHtml(item.title)}</h3>
              <span class="pill-soon">${escapeHtml(t("coming_soon_badge"))}</span>
            </div>
            <p class="coming-desc">${escapeHtml(loc(item.desc))}</p>
          </div>
        </div>
        <div class="coming-actions">
          <button type="button" class="btn btn-secondary btn-sm" data-open-teaser="${escapeHtml(item.id)}">${escapeHtml(t("btn_teaser"))}</button>
        </div>
      </article>
    `;
  }

  function bindTeaserButtons(scope) {
    if (!scope) return;
    scope.querySelectorAll("[data-open-teaser]").forEach((btn) => {
      btn.addEventListener("click", (e) => openTeaserModal(btn.getAttribute("data-open-teaser"), e.currentTarget));
    });
  }

  function renderHome() {
    const gamesGrid = document.getElementById("home-games-grid");
    const comingRow = document.getElementById("home-coming-row");
    if (gamesGrid) gamesGrid.innerHTML = GAMES.map((g) => gameCardMarkup(g)).join("");
    if (comingRow) {
      comingRow.innerHTML = COMING.map(comingCardMarkup).join("");
      bindTeaserButtons(comingRow);
    }
  }

  function renderApks() {
    const grid = document.getElementById("apks-games-grid");
    if (grid) grid.innerHTML = GAMES.map((g) => gameCardMarkup(g, "apk")).join("");
  }

  function renderIos() {
    const grid = document.getElementById("ios-games-grid");
    if (grid) grid.innerHTML = GAMES.map((g) => gameCardMarkup(g, "ios")).join("");
  }

  function renderLibrary() {
    const grid = document.getElementById("library-games-grid");
    const comingWrap = document.getElementById("library-coming-wrap");
    const comingRow = document.getElementById("library-coming-row");
    const empty = document.getElementById("library-empty");

    const q = state.query.trim().toLowerCase();
    const matchText = (text) => !q || text.toLowerCase().includes(q);
    const matchTag = (tags) => state.tag === "all" || (Array.isArray(tags) && tags.includes(state.tag));

    const showLive = state.filter === "all" || state.filter === "strategy" || state.filter === "board";
    const showSoon = state.filter === "all" || state.filter === "soon";

    let filteredGames = showLive
      ? GAMES.filter((g) => (state.filter === "all" || g.category === state.filter) && matchTag(g.tags) && matchText(g.title + " " + loc(g.shortDesc) + " " + loc(g.categoryLabel)))
      : [];

    if (state.sort === "name") filteredGames = [...filteredGames].sort((a, b) => a.title.localeCompare(b.title));
    else if (state.sort === "latest") filteredGames = [...filteredGames].sort((a, b) => b.releaseRank - a.releaseRank);
    else if (state.sort === "size") filteredGames = [...filteredGames].sort((a, b) => a.sizeMb - b.sizeMb);

    const filteredSoon = showSoon ? COMING.filter((c) => matchTag(c.tags) && matchText(c.title + " " + loc(c.desc))) : [];

    if (grid) {
      grid.innerHTML = filteredGames.map((g) => gameCardMarkup(g)).join("");
      grid.style.display = filteredGames.length ? "" : "none";
    }
    if (comingWrap && comingRow) {
      comingRow.innerHTML = filteredSoon.map(comingCardMarkup).join("");
      comingWrap.style.display = filteredSoon.length ? "" : "none";
      bindTeaserButtons(comingRow);
    }
    if (empty) empty.hidden = filteredGames.length > 0 || filteredSoon.length > 0;

    document.querySelectorAll("#games-filters .filter-pill").forEach((btn) => btn.classList.toggle("active", btn.getAttribute("data-filter") === state.filter));
    document.querySelectorAll("#games-tag-filters .filter-pill").forEach((btn) => btn.classList.toggle("active", btn.getAttribute("data-tag") === state.tag));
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

    const thumbsMarkup = media.map((item, i) => `
      <button type="button" class="thumb-btn ${i === safeIdx ? "active" : ""}" data-media-idx="${i}" aria-label="${escapeHtml(loc(item.caption))}">
        <img src="${escapeHtml(safeUrl(item.thumb || item.src))}" alt="" loading="lazy">
        ${item.type === "video" ? `<span class="thumb-play" aria-hidden="true">${iconSvg("play")}</span>` : ""}
      </button>
    `).join("");

    const featuresMarkup = (game.features || []).map((f) => `<li>${iconSvg("check")}<span>${escapeHtml(loc(f))}</span></li>`).join("");
    const changelogMarkup = (game.changelog || []).map((c) => `
      <li class="changelog-item">
        <div class="changelog-ver"><span class="ver-tag">v${escapeHtml(c.version)}</span><span class="ver-date">${escapeHtml(loc(c.date))}</span></div>
        <p>${escapeHtml(loc(c.note))}</p>
      </li>
    `).join("");

    const hashText = state.liveMeta.sha256
      ? `${escapeHtml(t("hash_verified_prefix"))} <code>${escapeHtml(state.liveMeta.sha256)}</code>`
      : escapeHtml(t("hash_pending"));

    container.innerHTML = `
      <div class="detail-hero">
        <div>
          <div class="gallery-stage">${stageMarkup}</div>
          <p class="gallery-caption">${current ? escapeHtml(loc(current.caption)) : ""}</p>
          <div class="gallery-thumbs">${thumbsMarkup}</div>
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
            <a href="${escapeHtml(IS_IOS ? ios : apk)}" class="btn btn-primary">${iconSvg(IS_IOS ? "play" : "download")}<span>${escapeHtml(t(IS_IOS ? "btn_play_iphone" : "btn_download_apk"))}</span></a>
            <a href="${escapeHtml(IS_IOS ? apk : ios)}" class="btn btn-secondary">${iconSvg(IS_IOS ? "download" : "play")}<span>${escapeHtml(t(IS_IOS ? "btn_download_apk" : "btn_play_iphone"))}</span></a>
            <a href="${escapeHtml(safeUrl(game.winUrl || ios + "?install=1"))}" class="btn btn-desktop-pc">${iconSvg("desktop")}<span>${escapeHtml(game.winBtnLabel || t("btn_install_game_pc"))}</span></a>
            <button type="button" class="btn btn-ghost" id="copy-game-link-btn">${escapeHtml(t("btn_copy_link"))}</button>
          </div>
          <div class="detail-specs">
            <div class="spec-box"><div class="spec-label">${escapeHtml(t("label_version"))}</div><div class="spec-value">${escapeHtml(state.liveMeta.version)}</div></div>
            <div class="spec-box"><div class="spec-label">${escapeHtml(t("label_size"))}</div><div class="spec-value">${escapeHtml(state.liveMeta.size)}</div></div>
            <div class="spec-box"><div class="spec-label">${escapeHtml(t("label_platform"))}</div><div class="spec-value">${escapeHtml(game.androidReq)} / PWA</div></div>
            <div class="spec-box"><div class="spec-label">${escapeHtml(t("label_updated").replace(":", ""))}</div><div class="spec-value">${escapeHtml(state.lang === "bn" ? state.liveMeta.lastUpdatedBn : state.liveMeta.lastUpdatedEn)}</div></div>
          </div>
          <p class="info-strip-hash" style="margin-bottom: 18px;">${escapeHtml(loc(game.packageNote))}<br>${hashText}</p>
          <h2 style="font-size: 1.28rem; margin-bottom: 12px;">${escapeHtml(t("detail_features_heading"))}</h2>
          <ul class="feature-list">${featuresMarkup}</ul>
        </div>
      </div>
      <div class="detail-panels section-divider">
        <article class="panel-card"><h2>${escapeHtml(t("detail_changelog_heading"))}</h2><ul class="changelog-list">${changelogMarkup}</ul></article>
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
          navigator.clipboard.writeText(shareUrl).then(() => showToast(t("toast_copied"))).catch(() => showToast(t("toast_copy_fail")));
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
    list.innerHTML = faqs.map((item, idx) => `<details class="faq-item"${idx === 0 ? " open" : ""}><summary>${escapeHtml(item.q)}</summary><div class="faq-body">${escapeHtml(item.a)}</div></details>`).join("");
  }

  function renderPrivacyBody() {
    const body = document.getElementById("privacy-modal-body");
    if (!body) return;
    const sections = (I18N[state.lang] && I18N[state.lang].privacy_sections) || I18N.en.privacy_sections;
    body.innerHTML = sections.map((s) => `<h3>${escapeHtml(s.h)}</h3><p>${escapeHtml(s.p)}</p>`).join("");
  }

  function renderBrandKitBody() {
    const body = document.getElementById("brand-modal-body");
    if (!body) return;
    const cards = BRAND_KIT.map((bk) => {
      const links = bk.downloads.map((d) => `<a href="${escapeHtml(safeUrl(d.href))}" download class="btn btn-secondary btn-sm">${iconSvg("download")}<span>${escapeHtml(d.label)}</span></a>`).join("");
      return `
        <div class="brand-kit-card">
          <div class="brand-kit-preview"><img src="${escapeHtml(safeUrl(bk.preview))}" alt="${escapeHtml(loc(bk.title))}"></div>
          <h3 style="margin-top: 0;">${escapeHtml(loc(bk.title))}</h3>
          <p>${escapeHtml(loc(bk.desc))}</p>
          <div class="brand-kit-row">${links}</div>
        </div>
      `;
    }).join("");
    body.innerHTML = `<p>${escapeHtml(t("brand_modal_intro"))}</p><div class="brand-kit-grid">${cards}</div>`;
  }

  function openModal(id, opener) {
    const modal = document.getElementById(id);
    if (!modal) return;
    lastModalOpener = opener || null;
    modal.hidden = false;
    modal.classList.add("open");
    const closeBtn = modal.querySelector(".modal-close");
    if (closeBtn) closeBtn.focus();
  }

  function closeAllModals() {
    document.querySelectorAll(".modal-backdrop.open").forEach((m) => {
      m.classList.remove("open");
      m.hidden = true;
    });
    if (lastModalOpener && typeof lastModalOpener.focus === "function") lastModalOpener.focus();
    lastModalOpener = null;
  }

  function openTeaserModal(itemId, opener) {
    const item = COMING.find((c) => c.id === itemId);
    const titleEl = document.getElementById("teaser-modal-title");
    const bodyEl = document.getElementById("teaser-modal-body");
    if (!item || !titleEl || !bodyEl) return;

    titleEl.textContent = item.title;
    bodyEl.innerHTML = `
      <div class="coming-top" style="margin-bottom: 16px;">
        <div class="coming-icon">${iconSvg(item.icon)}</div>
        <div>
          <span class="pill-soon">${escapeHtml(loc(item.status))}</span>
          <p style="margin-top: 6px; margin-bottom: 0;"><strong>${escapeHtml(t("label_platform"))}:</strong> ${escapeHtml(loc(item.platforms))}</p>
        </div>
      </div>
      <p>${escapeHtml(loc(item.concept))}</p>
      <p style="font-size: 0.92rem; color: var(--text-muted);">${escapeHtml(t("teaser_notify_note"))}</p>
    `;
    openModal("teaser-modal", opener);
  }

  function parseRouteFromHash() {
    const raw = (window.location.hash || "#home").replace(/^#/, "").trim();
    if (!raw || raw === "home") return { route: "home", gameSlug: null };
    if (raw === "games" || raw === "vault") return { route: "games", gameSlug: null };
    if (raw === "apks" || raw === "android") return { route: "apks", gameSlug: null };
    if (raw === "ios" || raw === "iphone") return { route: "ios", gameSlug: null };
    if (raw === "faq" || raw === "install" || raw === "guide") return { route: "faq", gameSlug: null };
    if (raw.startsWith("game/")) {
      const slug = decodeURIComponent(raw.slice(5)).replace(/[^a-z0-9-]/gi, "");
      if (GAMES.some((g) => g.slug === slug)) return { route: "game-detail", gameSlug: slug };
    }
    return { route: "home", gameSlug: null };
  }

  function themeForRoute(route, slug) {
    if (route === "games") return "games";
    if (route === "apks") return "apks";
    if (route === "ios") return "ios";
    if (route === "faq") return "faq";
    if (route === "game-detail") return slug === "royal-ludo" ? "faq" : "home";
    return "home";
  }

  function closeMobileMenu() {
    const menu = document.getElementById("mobile-menu");
    const toggle = document.getElementById("menu-toggle");
    if (menu) menu.classList.remove("open");
    if (toggle) toggle.setAttribute("aria-expanded", "false");
  }

  function navigate() {
    const next = parseRouteFromHash();
    if (next.gameSlug !== state.gameSlug) state.activeMediaIdx = 0;
    state.route = next.route;
    state.gameSlug = next.gameSlug;

    document.body.setAttribute("data-theme", themeForRoute(state.route, state.gameSlug));

    document.querySelectorAll(".view").forEach((v) => v.classList.remove("active"));
    const target = document.getElementById("view-" + state.route);
    if (target) target.classList.add("active");

    const activeNavKey = state.route === "game-detail" ? "games" : state.route;
    document.querySelectorAll(".nav-link[data-route]").forEach((link) => {
      link.classList.toggle("active", link.getAttribute("data-route") === activeNavKey);
    });

    if (state.route === "home") renderHome();
    else if (state.route === "games") renderLibrary();
    else if (state.route === "apks") renderApks();
    else if (state.route === "ios") renderIos();
    else if (state.route === "game-detail") renderGameDetail(state.gameSlug);

    closeMobileMenu();
    window.scrollTo({ top: 0, behavior: "auto" });
  }

  function toggleLanguage() {
    state.lang = state.lang === "en" ? "bn" : "en";
    try { localStorage.setItem("alifvolt_lang", state.lang); } catch (_) {}
    applyStaticI18n();
    renderHome();
    renderApks();
    renderIos();
    if (state.route === "games") renderLibrary();
    if (state.route === "game-detail") renderGameDetail(state.gameSlug);
  }

  async function syncLiveVersion() {
    if (!CFG.versionUrl) return;
    try {
      const res = await fetch(CFG.versionUrl, { cache: "no-store", credentials: "omit" });
      if (!res.ok) return;
      const data = await res.json();
      if (data && typeof data === "object") {
        if (typeof data.versionName === "string" && data.versionName.trim()) state.liveMeta.version = data.versionName.trim();
        if (typeof data.apkSize === "string" && data.apkSize.trim()) state.liveMeta.size = data.apkSize.trim();
        if (typeof data.lastUpdated === "string" && data.lastUpdated.trim()) state.liveMeta.lastUpdatedEn = data.lastUpdated.trim();
        if (typeof data.lastUpdatedBn === "string" && data.lastUpdatedBn.trim()) state.liveMeta.lastUpdatedBn = data.lastUpdatedBn.trim();
        if (typeof data.apkUrl === "string" && data.apkUrl.startsWith("https://")) state.liveMeta.apkUrl = data.apkUrl.trim();
        if (typeof data.apkSha256 === "string") {
          const clean = data.apkSha256.trim();
          state.liveMeta.sha256 = /^[a-fA-F0-9]{64}$/.test(clean) ? clean.toLowerCase() : "";
        }
        applyStaticI18n();
        renderHome();
        renderApks();
        renderIos();
        if (state.route === "games") renderLibrary();
        if (state.route === "game-detail") renderGameDetail(state.gameSlug);
      }
    } catch (_) {}
  }

  function initEvents() {
    window.addEventListener("hashchange", navigate);
    window.addEventListener("scroll", () => {
      const nav = document.getElementById("navbar");
      if (nav) nav.classList.toggle("scrolled", window.scrollY > 12);
    }, { passive: true });

    const dLang = document.getElementById("lang-toggle-desktop");
    const mLang = document.getElementById("lang-toggle-mobile");
    if (dLang) dLang.addEventListener("click", toggleLanguage);
    if (mLang) mLang.addEventListener("click", toggleLanguage);

    const menuBtn = document.getElementById("menu-toggle");
    const mobileMenu = document.getElementById("mobile-menu");
    if (menuBtn && mobileMenu) {
      menuBtn.addEventListener("click", () => {
        const isOpen = mobileMenu.classList.toggle("open");
        menuBtn.setAttribute("aria-expanded", isOpen ? "true" : "false");
      });
    }

    const searchInput = document.getElementById("games-search");
    if (searchInput) searchInput.addEventListener("input", (e) => { state.query = e.target.value || ""; renderLibrary(); });

    const sortSelect = document.getElementById("games-sort");
    if (sortSelect) sortSelect.addEventListener("change", (e) => { state.sort = e.target.value || "featured"; renderLibrary(); });

    document.querySelectorAll("#games-filters .filter-pill").forEach((btn) => {
      btn.addEventListener("click", () => { state.filter = btn.getAttribute("data-filter") || "all"; renderLibrary(); });
    });

    document.querySelectorAll("#games-tag-filters .filter-pill").forEach((btn) => {
      btn.addEventListener("click", () => { state.tag = btn.getAttribute("data-tag") || "all"; renderLibrary(); });
    });

    const resetBtn = document.getElementById("reset-filters-btn");
    if (resetBtn) {
      resetBtn.addEventListener("click", () => {
        state.filter = "all"; state.tag = "all"; state.sort = "featured"; state.query = "";
        if (searchInput) searchInput.value = "";
        if (sortSelect) sortSelect.value = "featured";
        renderLibrary();
      });
    }

    const openPrivacy = document.getElementById("open-privacy-btn");
    const openBrand = document.getElementById("open-brand-btn");
    if (openPrivacy) openPrivacy.addEventListener("click", (e) => openModal("privacy-modal", e.currentTarget));
    if (openBrand) openBrand.addEventListener("click", (e) => openModal("brand-modal", e.currentTarget));

    document.querySelectorAll("[data-close-modal]").forEach((btn) => btn.addEventListener("click", closeAllModals));
    document.querySelectorAll(".modal-backdrop").forEach((bd) => bd.addEventListener("click", (e) => { if (e.target === bd) closeAllModals(); }));
    document.addEventListener("keydown", (e) => { if (e.key === "Escape") { closeAllModals(); closeMobileMenu(); } });
  }

  function initDesktopInstall() {
    if ("serviceWorker" in navigator) {
      navigator.serviceWorker.register("./sw.js").catch(() => {});
    }
    let deferredPrompt = null;
    window.addEventListener("beforeinstallprompt", (e) => {
      e.preventDefault();
      deferredPrompt = e;
    });
    window.addEventListener("appinstalled", () => {
      deferredPrompt = null;
      showToast(t("toast_pc_installed"));
    });
    const triggerInstall = async () => {
      if (deferredPrompt) {
        deferredPrompt.prompt();
        try {
          await deferredPrompt.userChoice;
        } catch (_) {}
        deferredPrompt = null;
      } else {
        if (window.location.hash !== "#ios") window.location.hash = "#ios";
        showToast(t("toast_pc_guide"));
      }
    };
    const heroPcBtn = document.getElementById("hero-pc-btn");
    const portalPcBtn = document.getElementById("install-portal-pc-btn");
    if (heroPcBtn) heroPcBtn.addEventListener("click", triggerInstall);
    if (portalPcBtn) portalPcBtn.addEventListener("click", triggerInstall);
  }

  function init() {
    initPreloader();
    initFloatingOrbs();
    initCursorOrb();
    applyStaticI18n();
    initEvents();
    initDesktopInstall();
    navigate();
    syncLiveVersion();
  }

  if (document.readyState === "loading") document.addEventListener("DOMContentLoaded", init);
  else init();
})();
