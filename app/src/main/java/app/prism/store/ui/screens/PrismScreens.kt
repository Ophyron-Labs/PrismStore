package app.prism.store.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import app.prism.store.ui.theme.*

enum class PrismTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Rounded.Home),
    APPS("Apps", Icons.Rounded.Layers),
    ORBIT("Orbit", Icons.Rounded.TrackChanges),
    UPDATES("Updates", Icons.Rounded.Downloading),
    SEARCH("Search", Icons.Rounded.Search)
}

@Composable
fun AppleStoreAppRow(app: PrismApp, onClick: () -> Unit) {
    val colors = LocalPrismColors.current
    Column(Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(56.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(Color(0xFF2C2C2E), Color(0xFF141416)))).border(0.4.dp, colors.hairlineDivider, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Text(app.name.take(1), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Column(Modifier.weight(1f)) {
                Text(app.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = colors.primaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(app.shortDescription, fontSize = 12.5.sp, color = colors.secondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${app.sourceProvider} • ${app.version} • ${app.size}", fontSize = 11.sp, color = colors.secondaryText, maxLines = 1, softWrap = false)
            }
            Box(Modifier.width(70.dp).height(29.dp).clip(RoundedCornerShape(50)).background(colors.getButtonPill), contentAlignment = Alignment.Center) {
                Text(when { app.hasUpdate -> "Update"; app.isInstalled -> "Open"; else -> "Get" }, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = colors.appleBlue, maxLines = 1, softWrap = false)
            }
        }
        HorizontalDivider(color = colors.hairlineDivider, thickness = 0.33.dp, modifier = Modifier.padding(start = 68.dp))
    }
}

@Composable
fun HomeTabContent(apps: List<PrismApp>, onOpenSettings: () -> Unit, onOpenProfile: () -> Unit, onAppClick: (PrismApp) -> Unit) {
    val colors = LocalPrismColors.current
    val featured = apps.firstOrNull { it.isFeatured } ?: apps.first()
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(top = 18.dp, bottom = 100.dp, start = 18.dp, end = 18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item(key = "home_top") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Prism Store", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                    Text("A Product Of Ophyron", fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = colors.secondaryText)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    IconButton(onClick = onOpenSettings, modifier = Modifier.size(38.dp).clip(CircleShape).background(colors.secondaryGroupedBg)) { Icon(Icons.Outlined.Settings, "Settings", tint = colors.primaryText, modifier = Modifier.size(20.dp)) }
                    IconButton(onClick = onOpenProfile, modifier = Modifier.size(38.dp).clip(CircleShape).background(colors.secondaryGroupedBg)) { Icon(Icons.Rounded.Person, "Profile", tint = colors.appleBlue, modifier = Modifier.size(20.dp)) }
                }
            }
        }
        item(key = "home_story") {
            Box(Modifier.fillMaxWidth().height(265.dp).clip(RoundedCornerShape(22.dp)).background(Brush.verticalGradient(listOf(Color(0xFF1C1C1E), Color(0xFF0A0A0C)))).clickable { onAppClick(featured) }) {
                Column(Modifier.padding(18.dp)) {
                    Text("EDITOR'S CHOICE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(0.7f))
                    Spacer(Modifier.height(4.dp))
                    Text("Patch & Customize\nYour Android Apps", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Color.White, lineHeight = 27.sp)
                }
                PrismFrostedSurface(cornerRadius = 0.dp, contentPadding = 12.dp, modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)).background(Color.Black), contentAlignment = Alignment.Center) { Text(featured.name.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
                        Column(Modifier.weight(1f)) {
                            Text(featured.name, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = colors.primaryText, maxLines = 1)
                            Text(featured.developer, fontSize = 12.sp, color = colors.secondaryText, maxLines = 1)
                        }
                        Box(Modifier.clip(RoundedCornerShape(50)).background(colors.appleBlue).padding(horizontal = 18.dp, vertical = 6.dp)) { Text("Get", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.5.sp) }
                    }
                }
            }
        }
        item(key = "home_heading") { Text("Must-Have FOSS Apps", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.primaryText) }
        items(apps, key = { it.id }) { app -> AppleStoreAppRow(app) { onAppClick(app) } }
    }
}

@Composable
fun AppsTabContent(apps: List<PrismApp>, onAppClick: (PrismApp) -> Unit) {
    val colors = LocalPrismColors.current
    var selectedCat by remember { mutableStateOf("All") }
    val cats = listOf("All", "Tools", "Media", "Privacy", "Customization")
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(top = 18.dp, bottom = 100.dp, start = 18.dp, end = 18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Text("Apps", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                cats.forEach { cat -> val active = selectedCat == cat; Box(Modifier.clip(RoundedCornerShape(50)).background(if (active) colors.appleBlue else colors.secondaryGroupedBg).clickable { selectedCat = cat }.padding(horizontal = 15.dp, vertical = 7.dp)) { Text(cat, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (active) Color.White else colors.primaryText) } }
            }
        }
        items(apps.filter { selectedCat == "All" || it.category == selectedCat }, key = { it.id }) { app -> AppleStoreAppRow(app) { onAppClick(app) } }
    }
}
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = colors.primaryText, modifier = Modifier.size(19.dp)) }
            }
        }
    }

@Composable
fun ProfileScreen(installedCount: Int, onBack: () -> Unit) {
    val colors = LocalPrismColors.current
    Box(Modifier.fillMaxSize().background(colors.canvasBackground)) {
        Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(top = 60.dp, bottom = 100.dp, start = 18.dp, end = 18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Profile & Account", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.secondaryGroupedBg).padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(Modifier.size(54.dp).clip(CircleShape).background(colors.appleBlue), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Person, null, tint = Color.White, modifier = Modifier.size(28.dp)) }
                Column { Text("Ophyron User", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = colors.primaryText); Text("Prism Store • Open-Source Edition", fontSize = 12.5.sp, color = colors.secondaryText) }
            }
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.secondaryGroupedBg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("LIBRARY SUMMARY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.secondaryText)
                Text("Tracked & Installed Apps: $installedCount", fontSize = 14.sp, color = colors.primaryText)
                Text("Device Architecture: arm64-v8a", fontSize = 14.sp, color = colors.primaryText)
            }
        }
        PrismFrostedSurface(Modifier.align(Alignment.TopStart).statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp).size(38.dp).clip(CircleShape).clickable { onBack() }, 19.dp, 0.dp) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = colors.primaryText, modifier = Modifier.size(19.dp)) }
        }
    }
}
