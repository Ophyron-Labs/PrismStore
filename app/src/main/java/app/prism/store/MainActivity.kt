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
            var glassStyle by remember { mutableStateOf(GlassStyle.LIQUID_GLASS) }
            var currentTab by remember { mutableStateOf(PrismTab.TODAY) }
            var selectedApp by remember { mutableStateOf<PrismApp?>(null) }

            // Handle Android System Back Gesture / Button properly
            BackHandler(enabled = selectedApp != null || currentTab != PrismTab.TODAY) {
                if (selectedApp != null) {
                    selectedApp = null
                } else if (currentTab != PrismTab.TODAY) {
                    currentTab = PrismTab.TODAY
                }
            }

            PrismStoreTheme(themeMode = themeMode) {
                val colors = LocalPrismColors.current
                if (selectedApp != null) {
                    AppDetailsScreen(
                        app = selectedApp!!,
                        glassStyle = glassStyle,
                        onBack = { selectedApp = null },
                        onDownloadClick = { Toast.makeText(this, "Downloading ${selectedApp!!.name}...", Toast.LENGTH_SHORT).show() },
                        onShareClick = { Toast.makeText(this, "Sharing ${selectedApp!!.name}", Toast.LENGTH_SHORT).show() }
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize().background(colors.canvasBackground)) {
                        when (currentTab) {
                            PrismTab.TODAY -> TodayTabContent(SamplePrismCatalogue, glassStyle, { glassStyle = if (glassStyle == GlassStyle.LIQUID_GLASS) GlassStyle.FROSTED_GLASS else GlassStyle.LIQUID_GLASS }, { currentTab = PrismTab.UPDATES }, { selectedApp = it })
                            PrismTab.APPS -> AppsTabContent(SamplePrismCatalogue) { selectedApp = it }
                            PrismTab.ORBIT -> OrbitTabContent { Toast.makeText(this@MainActivity, "Added: $it", Toast.LENGTH_SHORT).show() }
                            PrismTab.UPDATES -> UpdatesAndSettingsTabContent(SamplePrismCatalogue, themeMode, glassStyle, { themeMode = it }, { glassStyle = it }, { Toast.makeText(this@MainActivity, "Rewarded Ad (Milestone 5)", Toast.LENGTH_SHORT).show() }, { Toast.makeText(this@MainActivity, "Buy Coffee / UPI (Milestone 5)", Toast.LENGTH_SHORT).show() }, { selectedApp = it })
                            PrismTab.SEARCH -> SearchTabContent(SamplePrismCatalogue) { selectedApp = it }
                        }
                        AppleIos26LiquidDock(currentTab, glassStyle, { currentTab = it }, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp))
                    }
                }
            }
        }
    }
}
