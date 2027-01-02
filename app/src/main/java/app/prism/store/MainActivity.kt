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
            var currentTab by remember { mutableStateOf(PrismTab.HOME) }
            var selectedApp by remember { mutableStateOf<PrismApp?>(null) }
            var activeOverlay by remember { mutableStateOf<String?>(null) }

            val route: PrismRoute = when {
                selectedApp != null -> PrismRoute.Details(selectedApp!!)
                activeOverlay == "settings" -> PrismRoute.Settings
                activeOverlay == "profile" -> PrismRoute.Profile
                else -> PrismRoute.Tab(currentTab)
            }

            BackHandler(enabled = route !is PrismRoute.Tab || currentTab != PrismTab.HOME) {
                when {
                    selectedApp != null -> selectedApp = null
                    activeOverlay != null -> activeOverlay = null
                    currentTab != PrismTab.HOME -> currentTab = PrismTab.HOME
                }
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
                                    openingSub -> (slideInHorizontally(tween(200)) { it / 2 } + fadeIn(tween(180))) togetherWith fadeOut(tween(120))
                                    closingSub -> fadeIn(tween(180)) togetherWith (slideOutHorizontally(tween(200)) { it / 2 } + fadeOut(tween(150)))
                                    else -> fadeIn(tween(100)) togetherWith fadeOut(tween(80))
                                }
                            },
                            label = "prism_nav"
                        ) { target ->
                            when (target) {
                                is PrismRoute.Details -> AppDetailsScreen(target.app, { selectedApp = null }, { Toast.makeText(this@MainActivity, "Downloading ${target.app.name}...", Toast.LENGTH_SHORT).show() }, { Toast.makeText(this@MainActivity, "Sharing ${target.app.name}", Toast.LENGTH_SHORT).show() })
                                PrismRoute.Settings -> SettingsScreen(themeMode, { themeMode = it }, { Toast.makeText(this@MainActivity, "Rewarded Ad (Milestone 5)", Toast.LENGTH_SHORT).show() }, { Toast.makeText(this@MainActivity, "Buy Coffee / UPI (Milestone 5)", Toast.LENGTH_SHORT).show() }, { activeOverlay = null })
                                PrismRoute.Profile -> ProfileScreen(SamplePrismCatalogue.count { it.isInstalled }, { activeOverlay = null })
                                is PrismRoute.Tab -> when (target.tab) {
                                    PrismTab.HOME -> HomeTabContent(SamplePrismCatalogue, { activeOverlay = "settings" }, { activeOverlay = "profile" }, { selectedApp = it })
                                    PrismTab.APPS -> AppsTabContent(SamplePrismCatalogue) { selectedApp = it }
                                    PrismTab.ORBIT -> OrbitTabContent { Toast.makeText(this@MainActivity, "Added: $it", Toast.LENGTH_SHORT).show() }
                                    PrismTab.UPDATES -> UpdatesOnlyTabContent(SamplePrismCatalogue) { selectedApp = it }
                                    PrismTab.SEARCH -> SearchTabContent(SamplePrismCatalogue, { activeOverlay = "profile" }, { selectedApp = it })
                                }
                            }
                        }

                        AppleFrostedDock(
                            selectedTab = currentTab,
                            onSelectTab = { selectedApp = null; activeOverlay = null; currentTab = it },
                            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}
