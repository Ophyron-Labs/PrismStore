package app.prism.store

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.prism.store.ui.screens.*
import app.prism.store.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var themeMode by remember { mutableStateOf(AppThemeMode.LIGHT) }
            var currentTab by remember { mutableStateOf(PrismTab.HOME) }
            var selectedApp by remember { mutableStateOf<PrismApp?>(null) }
            var activeOverlay by remember { mutableStateOf<String?>(null) }

            BackHandler(enabled = selectedApp != null || activeOverlay != null || currentTab != PrismTab.HOME) {
                when { selectedApp != null -> selectedApp = null; activeOverlay != null -> activeOverlay = null; currentTab != PrismTab.HOME -> currentTab = PrismTab.HOME }
            }

            PrismStoreTheme(themeMode = themeMode) {
                val colors = LocalPrismColors.current
                Box(Modifier.fillMaxSize().background(colors.canvasBackground)) {
                    when {
                        selectedApp != null -> AppDetailsScreen(selectedApp!!, { selectedApp = null }, { Toast.makeText(this@MainActivity, "Downloading ${selectedApp!!.name}...", Toast.LENGTH_SHORT).show() }, { Toast.makeText(this@MainActivity, "Sharing ${selectedApp!!.name}", Toast.LENGTH_SHORT).show() })
                        activeOverlay == "settings" -> SettingsScreen(themeMode, { themeMode = it }, { Toast.makeText(this@MainActivity, "Rewarded Ad (Milestone 5)", Toast.LENGTH_SHORT).show() }, { Toast.makeText(this@MainActivity, "Buy Coffee / UPI (Milestone 5)", Toast.LENGTH_SHORT).show() }, { activeOverlay = null })
                        activeOverlay == "profile" -> ProfileScreen(SamplePrismCatalogue.count { it.isInstalled }, { activeOverlay = null })
                        else -> when (currentTab) {
                            PrismTab.HOME -> HomeTabContent(SamplePrismCatalogue, { activeOverlay = "settings" }, { activeOverlay = "profile" }, { selectedApp = it })
                            PrismTab.APPS -> AppsTabContent(SamplePrismCatalogue) { selectedApp = it }
                            PrismTab.ORBIT -> OrbitTabContent { Toast.makeText(this@MainActivity, "Added: $it", Toast.LENGTH_SHORT).show() }
                            PrismTab.UPDATES -> UpdatesOnlyTabContent(SamplePrismCatalogue) { selectedApp = it }
                            PrismTab.SEARCH -> SearchTabContent(SamplePrismCatalogue, { activeOverlay = "profile" }, { selectedApp = it })
                        }
                    }
                    AppleFrostedDock(currentTab, { selectedApp = null; activeOverlay = null; currentTab = it }, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp))
                }
            }
        }
    }
}
