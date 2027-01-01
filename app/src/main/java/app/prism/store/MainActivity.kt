package app.prism.store

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
        enableEdgeToEdge()
        setContent {
            // Default Theme: Crisp Light Mode (switchable to Dark & OLED)
            var themeMode by remember { mutableStateOf(AppThemeMode.LIGHT) }
            // Default Glass: Liquid Glass (switchable to Frosted Glass)
            var glassStyle by remember { mutableStateOf(GlassStyle.LIQUID_GLASS) }
            var currentTab by remember { mutableStateOf(PrismTab.HOME) }
            var selectedApp by remember { mutableStateOf<PrismApp?>(null) }

            PrismStoreTheme(themeMode = themeMode) {
                val colors = LocalPrismColors.current
                val hazeState = remember { HazeState() }

                if (selectedApp != null) {
                    AppDetailsScreen(
                        app = selectedApp!!,
                        glassStyle = glassStyle,
                        onBack = { selectedApp = null },
                        onDownloadClick = {
                            Toast.makeText(this, "Preparing download for ${selectedApp!!.name}...", Toast.LENGTH_SHORT).show()
                        }
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colors.canvasBackground)
                    ) {
                        when (currentTab) {
                            PrismTab.HOME -> HomeTabContent(
                                apps = SamplePrismCatalogue,
                                hazeState = hazeState,
                                glassStyle = glassStyle,
                                onToggleGlassStyle = {
                                    glassStyle = if (glassStyle == GlassStyle.LIQUID_GLASS) GlassStyle.FROSTED_GLASS else GlassStyle.LIQUID_GLASS
                                    Toast.makeText(this@MainActivity, "Switched to ${glassStyle.name}", Toast.LENGTH_SHORT).show()
                                },
                                onOpenSupport = { currentTab = PrismTab.SETTINGS },
                                onAppClick = { selectedApp = it }
                            )
                            PrismTab.EXPLORE -> ExploreTabContent(
                                apps = SamplePrismCatalogue,
                                hazeState = hazeState,
                                glassStyle = glassStyle,
                                onAppClick = { selectedApp = it }
                            )
                            PrismTab.ORBIT -> OrbitTabContent(
                                hazeState = hazeState,
                                glassStyle = glassStyle,
                                onTrackRepo = { Toast.makeText(this@MainActivity, "Added: $it", Toast.LENGTH_SHORT).show() }
                            )
                            PrismTab.MY_APPS -> MyAppsTabContent(
                                apps = SamplePrismCatalogue,
                                hazeState = hazeState,
                                glassStyle = glassStyle,
                                onAppClick = { selectedApp = it }
                            )
                            PrismTab.SETTINGS -> SettingsAndSupportTabContent(
                                themeMode = themeMode,
                                glassStyle = glassStyle,
                                hazeState = hazeState,
                                onThemeChange = { themeMode = it },
                                onGlassStyleChange = { glassStyle = it },
                                onWatchAdSupport = { Toast.makeText(this@MainActivity, "Rewarded Ad will load here (Milestone 5)", Toast.LENGTH_SHORT).show() },
                                onBuyCoffee = { Toast.makeText(this@MainActivity, "Buy Me a Coffee / UPI link (Milestone 5)", Toast.LENGTH_SHORT).show() }
                            )
                        }

                        FloatingGlassDock(
                            selectedTab = currentTab,
                            hazeState = hazeState,
                            glassStyle = glassStyle,
                            onSelectTab = { currentTab = it },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                        )
                    }
                }
            }
        }
    }
}
