package app.prism.store.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import app.prism.store.ui.screens.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class RepoSeed(val owner: String, val repo: String, val category: String, val platform: AppPlatform, val osTag: String, val pkg: String, val featured: Boolean = false)

val DefaultRepoSeeds = listOf(
    RepoSeed("ReVanced", "revanced-manager", "Tools", AppPlatform.ANDROID, "Android", "app.revanced.manager.flutter", true),
    RepoSeed("TeamNewPipe", "NewPipe", "Media", AppPlatform.ANDROID, "Android", "org.schabi.newpipe"),
    RepoSeed("beemdevelopment", "Aegis", "Privacy", AppPlatform.ANDROID, "Android", "com.beemdevelopment.aegis"),
    RepoSeed("LawnchairLauncher", "lawnchair", "Customization", AppPlatform.ANDROID, "Android", "app.lawnchair"),
    RepoSeed("Kunzisoft", "KeePassDX", "Privacy", AppPlatform.ANDROID, "Android", "com.kunzisoft.keepass.free"),
    RepoSeed("zen-browser", "desktop", "Browsers", AppPlatform.PC, "Windows", "app.zen-browser.desktop", true),
    RepoSeed("localsend", "localsend", "Tools", AppPlatform.PC, "Linux", "org.localsend.localsend_app"),
    RepoSeed("yuliskov", "SmartTube", "Media", AppPlatform.TV, "Android TV", "com.teamsmart.videomanager.tv", true),
    RepoSeed("jellyfin", "jellyfin-androidtv", "Media", AppPlatform.TV, "Android TV", "org.jellyfin.androidtv")
)

object PrismNetworkEngine {
    suspend fun fetchLiveApp(context: Context, seed: RepoSeed): PrismApp? = withContext(Dispatchers.IO) {
        try {
            val url = URL("https://https://github.com{seed.owner}/${seed.repo}/releases/latest")
            val conn = (url.openConnection() as HttpURLConnection).apply { setRequestProperty("Accept", "application/vnd.github+json"); connectTimeout = 7000; readTimeout = 7000 }
            if (conn.responseCode != 200) return@withContext null
            val json = JSONObject(conn.inputStream.bufferedReader().readText())
            val tag = json.optString("tag_name", "v1.0.0")
            val body = json.optString("body", "Latest official release from ${seed.owner}.").take(300)
            val assets = json.optJSONArray("assets")
            var dlUrl = json.optString("html_url", "https://https://github.com{seed.owner}/${seed.repo}/releases")
            var sizeMb = "15.0 MB"
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val a = assets.getJSONObject(i)
                    val name = a.optString("name", "").lowercase()
                    val match = when (seed.platform) {
                        AppPlatform.ANDROID, AppPlatform.TV -> name.endsWith(".apk")
                        AppPlatform.PC -> name.endsWith(".exe") || name.endsWith(".dmg") || name.endsWith(".appimage")
                    }
                    if (match) {
                        dlUrl = a.optString("browser_download_url", dlUrl)
                        sizeMb = String.format("%.1f MB", a.optLong("size", 15000000L) / (1024.0 * 1024.0))
                        break
                    }
                }
            }
            val installedVer = try { context.packageManager.getPackageInfo(seed.pkg, 0).versionName } catch (_: Exception) { null }
            val isInst = installedVer != null
            val hasUpd = isInst && installedVer != tag.removePrefix("v")
            PrismApp(seed.repo.lowercase(), seed.repo.replaceFirstChar { it.uppercase() }, seed.owner, seed.category, seed.platform, seed.osTag, tag, "GitHub", if (seed.platform == AppPlatform.PC) "x64" else "arm64-v8a", sizeMb, "Live GitHub Release • $dlUrl", body, "Verified via GitHub TLS", seed.pkg, "Open Source", seed.featured, isInst, hasUpd)
        } catch (_: Exception) { null }
    }

    suspend fun downloadAndInstall(context: Context, app: PrismApp, onProgress: (Float) -> Unit): Boolean = withContext(Dispatchers.IO) {
        try {
            val rawUrl = app.shortDescription.substringAfter("• ", "").trim()
            if (!rawUrl.startsWith("http")) return@withContext false
            if (app.platform == AppPlatform.PC || !rawUrl.endsWith(".apk")) {
                withContext(Dispatchers.Main) { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                return@withContext true
            }
            val conn = (URL(rawUrl).openConnection() as HttpURLConnection).apply { instanceFollowRedirects = true; connect() }
            val total = conn.contentLength.coerceAtLeast(1)
            val file = File(context.cacheDir, "${app.id}.apk")
            conn.inputStream.use { input -> file.outputStream().use { out ->
                val buf = ByteArray(8192); var read: Int; var sum = 0L
                while (input.read(buf).also { read = it } != -1) { out.write(buf, 0, read); sum += read; onProgress((sum.toFloat() / total).coerceIn(0f, 1f)) }
            } }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val installIntent = Intent(Intent.ACTION_VIEW).apply { setDataAndType(uri, "application/vnd.android.package-archive"); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK) }
            withContext(Dispatchers.Main) { context.startActivity(installIntent) }
            true
        } catch (_: Exception) { false }
    }
}
