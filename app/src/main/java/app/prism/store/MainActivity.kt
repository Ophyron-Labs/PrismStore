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
import app.prism.store.ui.screens.*
import app.prism.store.ui.theme.*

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

            val route: PrismRoute = when {
                selectedApp != null -> PrismRoute.Details(selectedApp!!)
                activeOverlay == "settings" -> PrismRoute.Settings
                activeOverlay == "profile" -> PrismRoute.Profile
                else -> PrismRoute.Tab(currentTab)
            }

            BackHandler(enabled = route !is PrismRoute.Tab || currentTab != PrismTab.APPS) {
                when { selectedApp != null -> selectedApp = null; activeOverlay != null -> activeOverlay = null; currentTab != PrismTab.APPS -> currentTab = PrismTab.APPS }
            }

            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale = 1.0f)) {
                PrismStoreTheme(themeMode = themeMode) {
                    val colors = LocalPrismColors.current
                    Box(Modifier.fillMaxSize().background(colors.canvasBackground)) {
                        AnimatedContent(
                            targetState = route,
                            transitionSpec = {
                                val openingSub = targetState !is PrismRoute.Tab
                                val closingSub = initialState !is PrismRoute.Tab && targetState is PrismRoute.Tab
                                when {
                                    openingSub -> (slideInHorizontally(tween(170)) { it / 2 } + fadeIn(tween(140))) togetherWith fadeOut(tween(90))
                                    closingSub -> fadeIn(tween(140)) togetherWith (slideOutHorizontally(tween(170)) { it / 2 } + fadeOut(tween(110)))
                                    else -> fadeIn(tween(40)) togetherWith fadeOut(tween(30))
                                }
                            },
                            label = "prism_nav"
                        ) { target ->
                            when (target) {
                                is PrismRoute.Details -> AppDetailsScreen(target.app, { selectedApp = null }, { downloadedCount++; xpEarned += 25; Toast.makeText(this@MainActivity, "Installed ${target.app.name} (+25 XP)", Toast.LENGTH_SHORT).show() }, { Toast.makeText(this@MainActivity, "Sharing ${target.app.name}", Toast.LENGTH_SHORT).show() })
                                PrismRoute.Settings -> SettingsScreen(themeMode, { themeMode = it }, SamplePrismCatalogue, { downloadedCount++; xpEarned += 25 }) { activeOverlay = null }
                                PrismRoute.Profile -> ProfileScreen(downloadedCount, xpEarned) { activeOverlay = null }
                                is PrismRoute.Tab -> when (target.tab) {
                                    PrismTab.APPS -> AppsTabContent(SamplePrismCatalogue, { activeOverlay = "settings" }, { activeOverlay = "profile" }, { activeOverlay = "settings" }, { currentTab = PrismTab.DEV }, { downloadedCount++; xpEarned += 25 }) { selectedApp = it }
                                    PrismTab.PC -> PcTabContent(SamplePrismCatalogue, { activeOverlay = "settings" }, { activeOverlay = "profile" }, { currentTab = PrismTab.DEV }, { downloadedCount++; xpEarned += 25 }) { selectedApp = it }
                                    PrismTab.TV -> TvTabContent(SamplePrismCatalogue, { activeOverlay = "settings" }, { activeOverlay = "profile" }, { downloadedCount++; xpEarned += 25 }) { selectedApp = it }
                                    PrismTab.DEV -> DevTabContent({ activeOverlay = "settings" }, { activeOverlay = "profile" }, { xpEarned += 50; Toast.makeText(this@MainActivity, "+50 XP! Fuel the Code", Toast.LENGTH_SHORT).show() }) { Toast.makeText(this@MainActivity, "Tracked: $it", Toast.LENGTH_SHORT).show() }
                                }
                            }
                        }

                        AppleFrostedDock(
                            selectedTab = currentTab,
                            onSelectTab = { selectedApp = null; activeOverlay = null; currentTab = it },
                            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = 24.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}
