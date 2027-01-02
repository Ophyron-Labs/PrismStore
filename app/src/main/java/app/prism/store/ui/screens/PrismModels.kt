package app.prism.store.ui.screens

enum class AppPlatform { ANDROID, PC, TV }

data class PrismApp(
    val id: String,
    val name: String,
    val developer: String,
    val category: String,
    val platform: AppPlatform,
    val osSubTag: String = "Android",
    val version: String,
    val sourceProvider: String,
    val abi: String,
    val size: String,
    val shortDescription: String,
    val releaseNotes: String,
    val sha256: String,
    val packageName: String,
    val license: String,
    val isFeatured: Boolean = false,
    val isInstalled: Boolean = false,
    val hasUpdate: Boolean = false
)

data class PrismBadge(val title: String, val category: String, val unlocked: Boolean)

val SampleBadges = listOf(
    PrismBadge("Backer", "Fuel the Code", true),
    PrismBadge("Supernova", "Fuel the Code", true),
    PrismBadge("Void Walker", "Fuel the Code", false),
    PrismBadge("Guardian", "Fuel the Code", false),
    PrismBadge("Dino Rookie", "Dino Run", true),
    PrismBadge("Dino Master", "Dino Run", true),
    PrismBadge("Bronze Wings", "Pilot Ranks", false),
    PrismBadge("Icon Collector", "Collections", false),
    PrismBadge("Dev Mode", "Secrets", false)
)

val SamplePrismCatalogue = listOf(
    PrismApp("revanced-manager", "ReVanced Manager", "ReVanced Team", "Tools", AppPlatform.ANDROID, "Android", "v1.23.2", "GitHub", "arm64-v8a", "18.4 MB", "Modular Android application patcher & customization suite.", "• Latest YouTube & Reddit patches\n• Faster memory patching", "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", "app.revanced.manager.flutter", "GPL-3.0", isFeatured = true),
    PrismApp("newpipe", "NewPipe", "TeamNewPipe", "Media", AppPlatform.ANDROID, "Android", "v0.27.4", "GitHub", "universal", "12.1 MB", "Lightweight, privacy-focused media streaming frontend.", "• Fixed stream extraction\n• Background audio improvements", "8f434346648f6b96df89dda901c5176b10a6d83961dd3c1ac88b59b2dc327aa4", "org.schabi.newpipe", "GPL-3.0", isInstalled = true, hasUpdate = true),
    PrismApp("aegis", "Aegis Authenticator", "beemdevelopment", "Privacy", AppPlatform.ANDROID, "Android", "v3.1.0", "GitHub", "arm64-v8a", "9.8 MB", "Free, secure and open-source 2FA token manager for Android.", "• Encrypted vault backups\n• Biometric unlock", "2c26b46b68ffc68ff99b453c1d30413413422d706483bfa0f98a5e886266e7ae", "com.beemdevelopment.aegis", "GPL-3.0"),
    PrismApp("lawnchair", "Lawnchair 14", "Lawnchair", "Customization", AppPlatform.ANDROID, "Android", "v14.0.0-Beta3", "GitHub", "universal", "15.6 MB", "Pixel Launcher features with deep open-source customization.", "• Predictive back animations\n• Custom monochrome icons", "4b227777d4dd1fc61c6f884f48641d02b4d121d3fd328cb08b5531fcacdabf8a", "app.lawnchair", "Apache-2.0", isInstalled = true),
    PrismApp("keepassdx", "KeePassDX", "Kunzisoft", "Privacy", AppPlatform.ANDROID, "Android", "v4.0.8", "GitHub", "arm64-v8a", "14.2 MB", "Lightweight vault and password manager with Material & Apple-clean UX.", "• Passkey & TOTP support\n• Biometric hardware key", "99887766554433221100ffeeddccbbaa99887766554433221100ffeeddccbbaa", "com.kunzisoft.keepass.free", "GPL-3.0"),

    PrismApp("zen-browser", "Zen Browser", "zen-browser", "Browsers", AppPlatform.PC, "Windows", "v1.7.6b", "GitHub", "x64 • .exe", "74.2 MB", "Experience tranquillity while browsing the web without trackers.", "• Split view workspaces\n• Vertical tabs & compact mode", "9a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6e7f8a9b0c1d2e3f4a5b6c7d8e9f0a1b", "app.zen-browser.desktop", "MPL-2.0", isFeatured = true),
    PrismApp("obs-studio", "OBS Studio", "obsproject", "Media", AppPlatform.PC, "Windows", "v31.0.1", "GitHub", "x64 • .exe", "128.5 MB", "Free and open source software for video recording and live streaming.", "• AV1 hardware encoding\n• Low-latency capture", "1f2e3d4c5b6a79887766554433221100ffeeddccbbaa99887766554433221100", "com.obsproject.Studio", "GPL-2.0"),
    PrismApp("localsend-pc", "LocalSend Desktop", "localsend", "Tools", AppPlatform.PC, "Linux", "v1.16.1", "GitHub", "AppImage", "24.0 MB", "Share files to nearby devices over local Wi-Fi without internet.", "• Cross-platform AirDrop alternative\n• End-to-end TLS encryption", "5566778899aabbccddeeff00112233445566778899aabbccddeeff0011223344", "org.localsend.localsend_app", "MIT"),
    PrismApp("iina-mac", "IINA Media Player", "iina", "Media", AppPlatform.PC, "macOS", "v1.3.5", "GitHub", "Universal • .dmg", "48.3 MB", "The modern open-source media player for macOS.", "• Force Touch & Picture-in-Picture\n• mpv engine powered", "778899aabbccddeeff00112233445566778899aabbccddeeff00112233445566", "com.colliderli.iina", "GPL-3.0"),

    PrismApp("smarttube", "SmartTube TV", "yuliskov", "Media", AppPlatform.TV, "Android TV", "v25.40", "GitHub", "arm64 / armeabi", "31.2 MB", "Ad-free YouTube client for Android TV & Fire TV boxes with SponsorBlock.", "• 4K 60fps HDR playback\n• SponsorBlock & DeArrow built-in", "aabbccddeeff00112233445566778899aabbccddeeff00112233445566778899", "com.teamsmart.videomanager.tv", "GPL-3.0", isFeatured = true),
    PrismApp("jellyfin-tv", "Jellyfin Android TV", "jellyfin", "Media", AppPlatform.TV, "Android TV", "v0.18.4", "GitHub", "universal", "26.8 MB", "The Free Software Media System client built for big TV screens.", "• Direct Play MKV/HEVC\n• Live TV & DVR guide", "11223344556677889900aabbccddeeff11223344556677889900aabbccddeeff", "org.jellyfin.androidtv", "GPL-2.0")
)
