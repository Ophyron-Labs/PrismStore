package app.prism.store.ui.screens

data class PrismApp(
    val id: String,
    val name: String,
    val developer: String,
    val category: String,
    val version: String,
    val sourceProvider: String, // GitHub, GitLab, Codeberg
    val abi: String,            // arm64-v8a, universal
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

val SamplePrismCatalogue = listOf(
    PrismApp(
        id = "revanced-manager",
        name = "ReVanced Manager",
        developer = "ReVanced Team",
        category = "Tools",
        version = "v1.23.2",
        sourceProvider = "GitHub",
        abi = "arm64-v8a",
        size = "18.4 MB",
        shortDescription = "Modular Android application patcher & customization suite.",
        releaseNotes = "• Added support for latest YouTube & Reddit builds\n• Improved patcher memory stability\n• Updated Material 3 UI components",
        sha256 = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
        packageName = "app.revanced.manager.flutter",
        license = "GPL-3.0",
        isFeatured = true
    ),
    PrismApp(
        id = "newpipe",
        name = "NewPipe",
        developer = "TeamNewPipe",
        category = "Media",
        version = "v0.27.4",
        sourceProvider = "GitHub",
        abi = "universal",
        size = "12.1 MB",
        shortDescription = "Lightweight, privacy-focused media streaming frontend.",
        releaseNotes = "• Fixed stream extraction errors\n• Smoother background player transitions\n• Reduced battery consumption",
        sha256 = "8f434346648f6b96df89dda901c5176b10a6d83961dd3c1ac88b59b2dc327aa4",
        packageName = "org.schabi.newpipe",
        license = "GPL-3.0",
        isInstalled = true,
        hasUpdate = true
    ),
    PrismApp(
        id = "aegis",
        name = "Aegis Authenticator",
        developer = "beemdevelopment",
        category = "Privacy",
        version = "v3.1.0",
        sourceProvider = "GitHub",
        abi = "arm64-v8a",
        size = "9.8 MB",
        shortDescription = "Free, secure and open-source 2FA token manager for Android.",
        releaseNotes = "• Added encrypted cloud backup options\n• Biometric vault unlock improvements",
        sha256 = "2c26b46b68ffc68ff99b453c1d30413413422d706483bfa0f98a5e886266e7ae",
        packageName = "com.beemdevelopment.aegis",
        license = "GPL-3.0"
    ),
    PrismApp(
        id = "lawnchair",
        name = "Lawnchair 14",
        developer = "Lawnchair",
        category = "Customization",
        version = "v14.0.0-Beta3",
        sourceProvider = "GitHub",
        abi = "universal",
        size = "15.6 MB",
        shortDescription = "Pixel Launcher features combined with deep open-source customization.",
        releaseNotes = "• Android 15 predictive back animations\n• Custom monochrome icon theming",
        sha256 = "4b227777d4dd1fc61c6f884f48641d02b4d121d3fd328cb08b5531fcacdabf8a",
        packageName = "app.lawnchair",
        license = "Apache-2.0",
        isInstalled = true
    )
)
