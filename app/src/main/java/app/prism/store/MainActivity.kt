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
            var showSettingsOrProfile by remember { mutableStateOf(false) }

            BackHandler(enabled = selectedApp != null || showSettingsOrProfile || currentTab != PrismTab.HOME) {
                when {
                    selectedApp != null -> selectedApp = null
                    showSettingsOrProfile -> showSettingsOrProfile = false
                    currentTab != PrismTab.HOME -> currentTab = PrismTab.HOME
                }
            }
            PrismStoreTheme(themeMode = themeMode) {
                val colors = LocalPrismColors.current
                when {
                    selectedApp != null -> AppDetailsScreen(
                        app = selectedApp!!,
                        onBack = { selectedApp = null },
                        onDownloadClick = { Toast.makeText(this, "Downloading ${selectedApp!!.name}...", Toast.LENGTH_SHORT).show() },
                        onShareClick = { Toast.makeText(this, "Sharing ${selectedApp!!.name}", Toast.LENGTH_SHORT).show() }
                    )
                    showSettingsOrProfile -> SettingsAndProfileScreen(
                        themeMode = themeMode,
                        onThemeChange = { themeMode = it },
                        onWatchAdSupport = { Toast.makeText(this, "Rewarded Ad (Milestone 5)", Toast.LENGTH_SHORT).show() },
                        onBuyCoffee = { Toast.makeText(this, "Buy Coffee / UPI (Milestone 5)", Toast.LENGTH_SHORT).show() },
                        onBack = { showSettingsOrProfile = false }
                    )
                    else -> Box(modifier = Modifier.fillMaxSize().background(colors.canvasBackground)) {
                        when (currentTab) {
                            PrismTab.HOME -> HomeTabContent(SamplePrismCatalogue, { showSettingsOrProfile = true }, { showSettingsOrProfile = true }, { selectedApp = it })
                            PrismTab.APPS -> AppsTabContent(SamplePrismCatalogue) { selectedApp = it }
                            PrismTab.ORBIT -> OrbitTabContent { Toast.makeText(this@MainActivity, "Added: $it", Toast.LENGTH_SHORT).show() }
                            PrismTab.UPDATES -> UpdatesOnlyTabContent(SamplePrismCatalogue) { selectedApp = it }
                            PrismTab.SEARCH -> SearchTabContent(SamplePrismCatalogue, { showSettingsOrProfile = true }, { selectedApp = it })
                        }
                        AppleFrostedDock(
                            selectedTab = currentTab,
                            onSelectTab = { currentTab = it },
                            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}
