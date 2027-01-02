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
import androidx.compose.ui.unit.dp
import app.prism.store.ui.screens.*
import app.prism.store.ui.theme.*
import dev.chrisbanes.haze.HazeState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var themeMode by remember { mutableStateOf(AppThemeMode.LIGHT) }
            var currentTab by remember { mutableStateOf(PrismTab.HOME) }
            var selectedApp by remember { mutableStateOf<PrismApp?>(null) }
            var activeOverlay by remember { mutableStateOf<String?>(null) }
            val hazeState = remember { HazeState() }

            BackHandler(enabled = selectedApp != null || activeOverlay != null || currentTab != PrismTab.HOME) {
                when { selectedApp != null -> selectedApp = null; activeOverlay != null -> activeOverlay = null; currentTab != PrismTab.HOME -> currentTab = PrismTab.HOME }
            }
            PrismStoreTheme(themeMode = themeMode) {
                val colors = LocalPrismColors.current
                Box(Modifier.fillMaxSize().background(colors.canvasBackground)) {
                    val screenKey = when {
                        selectedApp != null -> "details_${selectedApp!!.id}"
                        activeOverlay != null -> "overlay_$activeOverlay"
                        else -> "tab_${currentTab.name}"
                    }

                    AnimatedContent(
                        targetState = screenKey,
                        transitionSpec = {
                            if (targetState.startsWith("details_") || targetState.startsWith("overlay_")) {
                                (slideInHorizontally(tween(220)) { it / 3 } + fadeIn(tween(180))) togetherWith (fadeOut(tween(150)))
                            } else if (initialState.startsWith("details_") || initialState.startsWith("overlay_")) {
                                (fadeIn(tween(180))) togetherWith (slideOutHorizontally(tween(220)) { it / 3 } + fadeOut(tween(150)))
                            } else {
                                fadeIn(tween(120)) togetherWith fadeOut(tween(100))
                            }
                        },
                        label = "screen_nav"
                    ) { key ->
                        when {
                            key.startsWith("details_") && selectedApp != null -> AppDetailsScreen(selectedApp!!, hazeState, { selectedApp = null }, { Toast.makeText(this@MainActivity, "Downloading ${selectedApp!!.name}...", Toast.LENGTH_SHORT).show() }, { Toast.makeText(this@MainActivity, "Sharing ${selectedApp!!.name}", Toast.LENGTH_SHORT).show() })
                            key == "overlay_settings" -> SettingsScreen(themeMode, hazeState, { themeMode = it }, { Toast.makeText(this@MainActivity, "Rewarded Ad (Milestone 5)", Toast.LENGTH_SHORT).show() }, { Toast.makeText(this@MainActivity, "Buy Coffee / UPI (Milestone 5)", Toast.LENGTH_SHORT).show() }, { activeOverlay = null })
                            key == "overlay_profile" -> ProfileScreen(SamplePrismCatalogue.count { it.isInstalled }, hazeState, { activeOverlay = null })
                            else -> when (currentTab) {
                                PrismTab.HOME -> HomeTabContent(SamplePrismCatalogue, hazeState, { activeOverlay = "settings" }, { activeOverlay = "profile" }, { selectedApp = it })
                                PrismTab.APPS -> AppsTabContent(SamplePrismCatalogue, hazeState) { selectedApp = it }
                                PrismTab.ORBIT -> OrbitTabContent(hazeState) { Toast.makeText(this@MainActivity, "Added: $it", Toast.LENGTH_SHORT).show() }
                                PrismTab.UPDATES -> UpdatesOnlyTabContent(SamplePrismCatalogue, hazeState) { selectedApp = it }
                                PrismTab.SEARCH -> SearchTabContent(SamplePrismCatalogue, hazeState, { activeOverlay = "profile" }, { selectedApp = it })
                            }
                        }
                    }

                    AppleFrostedDock(
                        selectedTab = currentTab,
                        hazeState = hazeState,
                        onSelectTab = { selectedApp = null; activeOverlay = null; currentTab = it },
                        modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
