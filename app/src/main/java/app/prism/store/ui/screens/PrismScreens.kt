package app.prism.store.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.prism.store.ui.theme.*
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze

enum class PrismTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Rounded.Home),
    EXPLORE("Explore", Icons.Rounded.Explore),
    ORBIT("Orbit", Icons.Rounded.TrackChanges),
    MY_APPS("My Apps", Icons.Rounded.Apps),
    SETTINGS("Settings", Icons.Rounded.Settings)
}

@Composable
fun PrismAppRowCard(app: PrismApp, hazeState: HazeState, glassStyle: GlassStyle, onClick: () -> Unit) {
    val colors = LocalPrismColors.current
    PrismGlassCard(hazeState = hazeState, glassStyle = glassStyle, onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(colors.pillButtonBg.copy(alpha = 0.08f)).border(1.dp, colors.subtleDivider, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Text(app.name.take(1), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(app.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = colors.primaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(app.sourceProvider, fontSize = 10.sp, color = colors.secondaryText, modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(colors.primaryText.copy(alpha = 0.06f)).padding(horizontal = 6.dp, vertical = 2.dp))
                }
                Text("${app.developer} • ${app.version} • ${app.size}", fontSize = 12.sp, color = colors.secondaryText)
                Spacer(modifier = Modifier.height(4.dp))
                Text(app.shortDescription, fontSize = 13.sp, color = colors.primaryText.copy(alpha = 0.8f), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Box(modifier = Modifier.clip(RoundedCornerShape(50)).background(if (app.isInstalled && !app.hasUpdate) colors.primaryText.copy(alpha = 0.1f) else colors.pillButtonBg).padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(text = when { app.hasUpdate -> "Update"; app.isInstalled -> "Installed"; else -> "Get" }, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (app.isInstalled && !app.hasUpdate) colors.primaryText else colors.pillButtonText)
            }
        }
    }
}

@Composable
fun HomeTabContent(apps: List<PrismApp>, hazeState: HazeState, glassStyle: GlassStyle, onToggleGlassStyle: () -> Unit, onOpenSupport: () -> Unit, onAppClick: (PrismApp) -> Unit) {
    val colors = LocalPrismColors.current
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Tools", "Media", "Privacy", "Customization")
    val featuredApp = apps.firstOrNull { it.isFeatured }

    LazyColumn(modifier = Modifier.fillMaxSize().haze(state = hazeState), contentPadding = PaddingValues(top = 52.dp, bottom = 120.dp, start = 16.dp, end = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("PrismStore", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = colors.primaryText)
                    Text(if (glassStyle == GlassStyle.LIQUID_GLASS) "Liquid Glass • Ophyron Labs" else "Frosted Glass • Ophyron Labs", fontSize = 12.sp, color = colors.secondaryText)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onToggleGlassStyle, modifier = Modifier.size(42.dp).clip(CircleShape).background(colors.primaryText.copy(alpha = 0.06f)).border(1.dp, colors.subtleDivider, CircleShape)) {
                        Icon(if (glassStyle == GlassStyle.LIQUID_GLASS) Icons.Outlined.WaterDrop else Icons.Outlined.AcUnit, contentDescription = "Glass Mode", tint = colors.primaryText)
                    }
                    IconButton(onClick = onOpenSupport, modifier = Modifier.size(42.dp).clip(CircleShape).background(colors.primaryText.copy(alpha = 0.06f)).border(1.dp, colors.subtleDivider, CircleShape)) {
                        Icon(Icons.Outlined.LocalCafe, contentDescription = "Support", tint = colors.primaryText)
                    }
                }
            }
        }
        if (featuredApp != null) {
            item {
                PrismGlassCard(hazeState = hazeState, glassStyle = glassStyle, onClick = { onAppClick(featuredApp) }, modifier = Modifier.fillMaxWidth()) {
                    Text("FEATURED RELEASE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = colors.secondaryText)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(featuredApp.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                    Text(featuredApp.shortDescription, fontSize = 13.sp, color = colors.secondaryText)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${featuredApp.version} • ${featuredApp.abi}", fontSize = 12.sp, color = colors.secondaryText)
                        Box(modifier = Modifier.clip(RoundedCornerShape(50)).background(colors.pillButtonBg).padding(horizontal = 18.dp, vertical = 8.dp)) {
                            Text("View Details", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.pillButtonText)
                        }
                    }
                }
            }
        }
        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { cat ->
                    val selected = selectedCategory == cat
                    Box(modifier = Modifier.clip(RoundedCornerShape(50)).background(if (selected) colors.pillButtonBg else colors.primaryText.copy(alpha = 0.05f)).border(1.dp, if (selected) colors.pillButtonBg else colors.subtleDivider, RoundedCornerShape(50)).clickable { selectedCategory = cat }.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text(cat, fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) colors.pillButtonText else colors.primaryText)
                    }
                }
            }
        }
        items(apps.filter { selectedCategory == "All" || it.category == selectedCategory }) { app ->
            PrismAppRowCard(app = app, hazeState = hazeState, glassStyle = glassStyle, onClick = { onAppClick(app) })
        }
    }
}

@Composable
fun ExploreTabContent(apps: List<PrismApp>, hazeState: HazeState, glassStyle: GlassStyle, onAppClick: (PrismApp) -> Unit) {
    val colors = LocalPrismColors.current
    var query by remember { mutableStateOf("") }
    LazyColumn(modifier = Modifier.fillMaxSize().haze(state = hazeState), contentPadding = PaddingValues(top = 52.dp, bottom = 120.dp, start = 16.dp, end = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Explore", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = colors.primaryText) }
        item { OutlinedTextField(value = query, onValueChange = { query = it }, placeholder = { Text("Search apps, packages...", color = colors.secondaryText) }, leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.primaryText) }, singleLine = true, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) }
        items(apps.filter { it.name.contains(query, true) || it.developer.contains(query, true) }) { app ->
            PrismAppRowCard(app = app, hazeState = hazeState, glassStyle = glassStyle, onClick = { onAppClick(app) })
        }
    }
}

@Composable
fun OrbitTabContent(hazeState: HazeState, glassStyle: GlassStyle, onTrackRepo: (String) -> Unit) {
    val colors = LocalPrismColors.current
    var repoUrl by remember { mutableStateOf("") }
    val trackedRepos = remember { mutableStateListOf("https://github.com", "https://github.com") }
    LazyColumn(modifier = Modifier.fillMaxSize().haze(state = hazeState), contentPadding = PaddingValues(top = 52.dp, bottom = 120.dp, start = 16.dp, end = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("Orbit Tracker", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = colors.primaryText)
            Text("Track & install APKs directly from any GitHub, GitLab, or Codeberg URL.", fontSize = 13.sp, color = colors.secondaryText)
        }
        item {
            PrismGlassCard(hazeState = hazeState, glassStyle = glassStyle, modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = repoUrl, onValueChange = { repoUrl = it }, placeholder = { Text("https://github.com", color = colors.secondaryText) }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = { if (repoUrl.isNotBlank()) { trackedRepos.add(0, repoUrl.trim()); onTrackRepo(repoUrl.trim()); repoUrl = "" } }, modifier = Modifier.fillMaxWidth().height(46.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = colors.pillButtonBg, contentColor = colors.pillButtonText)) {
                    Icon(Icons.Rounded.Add, contentDescription = null); Spacer(modifier = Modifier.width(6.dp)); Text("Add Repository", fontWeight = FontWeight.Bold)
                }
            }
        }
        items(trackedRepos) { url ->
            PrismGlassCard(hazeState = hazeState, glassStyle = glassStyle, modifier = Modifier.fillMaxWidth()) {
                Text(url, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = colors.primaryText)
                Text("Synced • Monitoring latest releases", fontSize = 11.sp, color = colors.secondaryText)
            }
        }
    }
}

@Composable
fun MyAppsTabContent(apps: List<PrismApp>, hazeState: HazeState, glassStyle: GlassStyle, onAppClick: (PrismApp) -> Unit) {
    val colors = LocalPrismColors.current
    val installed = apps.filter { it.isInstalled }
    LazyColumn(modifier = Modifier.fillMaxSize().haze(state = hazeState), contentPadding = PaddingValues(top = 52.dp, bottom = 120.dp, start = 16.dp, end = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("My Apps", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = colors.primaryText)
            Text("${installed.count { it.hasUpdate }} update available", fontSize = 13.sp, color = colors.secondaryText)
        }
        items(installed) { app -> PrismAppRowCard(app = app, hazeState = hazeState, glassStyle = glassStyle, onClick = { onAppClick(app) }) }
    }
}

@Composable
fun SettingsAndSupportTabContent(themeMode: AppThemeMode, glassStyle: GlassStyle, hazeState: HazeState, onThemeChange: (AppThemeMode) -> Unit, onGlassStyleChange: (GlassStyle) -> Unit, onWatchAdSupport: () -> Unit, onBuyCoffee: () -> Unit) {
    val colors = LocalPrismColors.current
    LazyColumn(modifier = Modifier.fillMaxSize().haze(state = hazeState), contentPadding = PaddingValues(top = 52.dp, bottom = 120.dp, start = 16.dp, end = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text("Settings & Support", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = colors.primaryText) }
        item {
            PrismGlassCard(hazeState = hazeState, glassStyle = glassStyle, modifier = Modifier.fillMaxWidth()) {
                Text("Appearance Theme", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(AppThemeMode.LIGHT to "Light", AppThemeMode.DARK to "Dark", AppThemeMode.OLED to "OLED").forEach { (mode, label) ->
                        val active = themeMode == mode
                        Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if (active) colors.pillButtonBg else colors.primaryText.copy(alpha = 0.06f)).clickable { onThemeChange(mode) }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (active) colors.pillButtonText else colors.primaryText)
                        }
                    }
                }
            }
        }
        item {
            PrismGlassCard(hazeState = hazeState, glassStyle = glassStyle, modifier = Modifier.fillMaxWidth()) {
                Text("Glass Renderer Engine", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(GlassStyle.LIQUID_GLASS to "Liquid Glass", GlassStyle.FROSTED_GLASS to "Frosted Glass").forEach { (style, label) ->
                        val active = glassStyle == style
                        Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if (active) colors.pillButtonBg else colors.primaryText.copy(alpha = 0.06f)).clickable { onGlassStyleChange(style) }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (active) colors.pillButtonText else colors.primaryText)
                        }
                    }
                }
            }
        }
        item {
            PrismGlassCard(hazeState = hazeState, glassStyle = glassStyle, modifier = Modifier.fillMaxWidth()) {
                Text("Support PrismStore", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                Text("PrismStore is 100% open-source (GPL-3.0) with zero forced ads. Support development voluntarily:", fontSize = 12.sp, color = colors.secondaryText)
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onWatchAdSupport, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Rounded.PlayCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp)); Spacer(modifier = Modifier.width(6.dp)); Text("Watch Ad", fontSize = 12.sp)
                    }
                    Button(onClick = onBuyCoffee, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = colors.pillButtonBg, contentColor = colors.pillButtonText)) {
                        Icon(Icons.Rounded.LocalCafe, contentDescription = null, modifier = Modifier.size(18.dp)); Spacer(modifier = Modifier.width(6.dp)); Text("Buy Coffee", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingGlassDock(selectedTab: PrismTab, hazeState: HazeState, glassStyle: GlassStyle, onSelectTab: (PrismTab) -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalPrismColors.current
    PrismGlassCard(hazeState = hazeState, glassStyle = glassStyle, cornerRadius = 32.dp, contentPadding = 10.dp, modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically) {
            PrismTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                Box(modifier = Modifier.clip(CircleShape).background(if (isSelected) colors.pillButtonBg else colors.canvasBackground.copy(alpha = 0f)).clickable { onSelectTab(tab) }.padding(horizontal = 14.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                    Icon(imageVector = tab.icon, contentDescription = tab.label, tint = if (isSelected) colors.pillButtonText else colors.secondaryText, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}
