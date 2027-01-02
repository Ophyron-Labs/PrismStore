package app.prism.store

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import app.prism.store.data.*
import app.prism.store.ui.screens.*
import app.prism.store.ui.theme.*
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch

sealed interface PrismRoute {
    data class Tab(val tab: PrismTab) : PrismRoute
    data class Details(val app: PrismApp) : PrismRoute
    data object Settings : PrismRoute
    data object Profile : PrismRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var themeMode by remember { mutableStateOf(AppThemeMode.LIGHT) }
            var currentTab by remember { mutableStateOf(PrismTab.APPS) }
            var selectedApp by remember { mutableStateOf<PrismApp?>(null) }
            var activeOverlay by remember { mutableStateOf<String?>(null) }
            var downloadedCount by remember { mutableIntStateOf(27) }
            var xpEarned by remember { mutableIntStateOf(516) }
            val catalogue = remember { mutableStateListOf<PrismApp>().apply { addAll(SamplePrismCatalogue) } }
            val scope = rememberCoroutineScope()

            LaunchedEffect(Unit) {
                val live = DefaultRepoSeeds.map { async { PrismNetworkEngine.fetchLiveApp(this@MainActivity, it) } }.awaitAll().filterNotNull()
                if (live.isNotEmpty()) { catalogue.clear(); catalogue.addAll(live) }
            }

            fun triggerRealInstall(app: PrismApp) {
                Toast.makeText(this, "Fetching ${app.name}...", Toast.LENGTH_SHORT).show()
                scope.launch {
                    val ok = PrismNetworkEngine.downloadAndInstall(this@MainActivity, app) {}
                    if (ok) { downloadedCount++; xpEarned += 25 } else { Toast.makeText(this@MainActivity, "Download failed or no APK asset", Toast.LENGTH_SHORT).show() }
                }
            }

            val route: PrismRoute = when { selectedApp != null -> PrismRoute.Details(selectedApp!!); activeOverlay == "settings" -> PrismRoute.Settings; activeOverlay == "profile" -> PrismRoute.Profile; else -> PrismRoute.Tab(currentTab) }
            BackHandler(enabled = route !is PrismRoute.Tab || currentTab != PrismTab.APPS) {
                when { selectedApp != null -> selectedApp = null; activeOverlay != null -> activeOverlay = null; currentTab != PrismTab.APPS -> currentTab = PrismTab.APPS }
            }

            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale = 1.0f)) {
                PrismStoreTheme(themeMode = themeMode) {
                    val colors = LocalPrismColors.current
                    Box(Modifier.fillMaxSize().background(colors.canvasBackground)) {
                        AnimatedContent(targetState = route, transitionSpec = { fadeIn(tween(80)) togetherWith fadeOut(tween(60)) }, label = "nav") { target ->
                            when (target) {
                                is PrismRoute.Details -> AppDetailsScreen(target.app, { selectedApp = null }, { triggerRealInstall(target.app) }, { Toast.makeText(this@MainActivity, "Sharing ${target.app.name}", Toast.LENGTH_SHORT).show() })
                                PrismRoute.Settings -> SettingsScreen(themeMode, { themeMode = it }, catalogue, { downloadedCount++; xpEarned += 25 }) { activeOverlay = null }
                                PrismRoute.Profile -> ProfileScreen(downloadedCount, xpEarned) { activeOverlay = null }
                                is PrismRoute.Tab -> when (target.tab) {
                                    PrismTab.APPS -> AppsTabContent(catalogue, { activeOverlay = "settings" }, { activeOverlay = "profile" }, { activeOverlay = "settings" }, { currentTab = PrismTab.DEV }, { downloadedCount++; xpEarned += 25 }) { selectedApp = it }
                                    PrismTab.PC -> PcTabContent(catalogue, { activeOverlay = "settings" }, { activeOverlay = "profile" }, { currentTab = PrismTab.DEV }, { downloadedCount++; xpEarned += 25 }) { selectedApp = it }
                                    PrismTab.TV -> TvTabContent(catalogue, { activeOverlay = "settings" }, { activeOverlay = "profile" }, { downloadedCount++; xpEarned += 25 }) { selectedApp = it }
                                    PrismTab.DEV -> DevTabContent({ activeOverlay = "settings" }, { activeOverlay = "profile" }, { xpEarned += 50 }) { url ->
                                        val parts = url.removeSuffix("/").split("/")
                                        if (parts.size >= 2) {
                                            scope.launch {
                                                val fetched = PrismNetworkEngine.fetchLiveApp(this@MainActivity, RepoSeed(parts[parts.size - 2], parts.last(), "Tools", AppPlatform.ANDROID, "Android", "app.custom.${parts.last()}"))
                                                if (fetched != null) { catalogue.add(0, fetched); Toast.makeText(this@MainActivity, "Added ${fetched.name} (${fetched.version})!", Toast.LENGTH_SHORT).show() }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        AppleFrostedDock(currentTab, { selectedApp = null; activeOverlay = null; currentTab = it }, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = 24.dp, vertical = 10.dp))
                    }
                }
            }
        }
    }
}
