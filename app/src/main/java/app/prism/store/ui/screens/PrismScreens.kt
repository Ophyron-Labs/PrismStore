package app.prism.store.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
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
    TODAY("Today", Icons.Rounded.Newspaper),
    APPS("Apps", Icons.Rounded.Layers),
    ORBIT("Orbit", Icons.Rounded.TrackChanges),
    UPDATES("Updates", Icons.Rounded.Downloading),
    SEARCH("Search", Icons.Rounded.Search)
}

@Composable
fun AppleStoreAppRow(app: PrismApp, onClick: () -> Unit) {
    val colors = LocalPrismColors.current
    Column(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(modifier = Modifier.size(62.dp).clip(RoundedCornerShape(15.dp)).background(Brush.linearGradient(listOf(Color(0xFF2C2C2E), Color(0xFF141416)))).border(0.5.dp, colors.hairlineDivider, RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                Text(app.name.take(1), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(app.name, fontSize = 17.sp, fontWeight = FontWeight.Medium, color = colors.primaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(app.shortDescription, fontSize = 13.sp, color = colors.secondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(2.dp))
                Text("${app.sourceProvider} • ${app.version} • ${app.size}", fontSize = 11.sp, color = colors.secondaryText, maxLines = 1, softWrap = false)
            }
            Box(modifier = Modifier.clip(RoundedCornerShape(50)).background(colors.getButtonLightPill).padding(horizontal = 20.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
                Text(text = when { app.hasUpdate -> "Update"; app.isInstalled -> "Open"; else -> "Get" }, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.appleBlue, maxLines = 1, softWrap = false)
            }
        }
        HorizontalDivider(color = colors.hairlineDivider, thickness = 0.4.dp, modifier = Modifier.padding(start = 76.dp))
    }
}

@Composable
fun TodayTabContent(apps: List<PrismApp>, glassStyle: GlassStyle, onToggleGlass: () -> Unit, onOpenSettingsSheet: () -> Unit, onAppClick: (PrismApp) -> Unit) {
    val colors = LocalPrismColors.current
    val featured = apps.firstOrNull { it.isFeatured } ?: apps.first()
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 52.dp, bottom = 115.dp, start = 20.dp, end = 20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("FRIDAY, JAN 1", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.secondaryText)
                    Text("Today", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = colors.primaryText, letterSpacing = (-0.5).sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconButton(onClick = onToggleGlass, modifier = Modifier.size(38.dp).clip(CircleShape).background(colors.secondaryGroupedBg)) {
                        Icon(if (glassStyle == GlassStyle.LIQUID_GLASS) Icons.Outlined.WaterDrop else Icons.Outlined.AcUnit, contentDescription = "Glass Mode", tint = colors.appleBlue, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onOpenSettingsSheet, modifier = Modifier.size(38.dp).clip(CircleShape).background(colors.appleBlue)) {
                        Text("OL", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
        item {
            Box(modifier = Modifier.fillMaxWidth().height(340.dp).clip(RoundedCornerShape(24.dp)).background(Brush.verticalGradient(listOf(Color(0xFF1C1C1E), Color(0xFF0A0A0C)))).clickable { onAppClick(featured) }) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("EDITOR'S CHOICE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Patch & Customize\nYour Android Apps", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White, lineHeight = 30.sp)
                }
                PrismGlassSurface(glassStyle = glassStyle, cornerRadius = 0.dp, contentPadding = 14.dp, modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(11.dp)).background(Color.Black), contentAlignment = Alignment.Center) {
                            Text(featured.name.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(featured.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.primaryText, maxLines = 1)
                            Text(featured.developer, fontSize = 12.sp, color = colors.secondaryText, maxLines = 1)
                        }
                        Box(modifier = Modifier.clip(RoundedCornerShape(50)).background(colors.appleBlue).padding(horizontal = 18.dp, vertical = 6.dp)) {
                            Text("Get", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
        item { Text("Must-Have FOSS Apps", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = colors.primaryText) }
        items(apps) { app -> AppleStoreAppRow(app = app, onClick = { onAppClick(app) }) }
    }
}

@Composable
fun AppsTabContent(apps: List<PrismApp>, onAppClick: (PrismApp) -> Unit) {
    val colors = LocalPrismColors.current
    var selectedCat by remember { mutableStateOf("All") }
    val cats = listOf("All", "Tools", "Media", "Privacy", "Customization")
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 52.dp, bottom = 115.dp, start = 20.dp, end = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Text("Apps", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                cats.forEach { cat ->
                    val active = selectedCat == cat
                    Box(modifier = Modifier.clip(RoundedCornerShape(50)).background(if (active) colors.appleBlue else colors.secondaryGroupedBg).clickable { selectedCat = cat }.padding(horizontal = 16.dp, vertical = 7.dp)) {
                        Text(cat, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (active) Color.White else colors.primaryText)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
        items(apps.filter { selectedCat == "All" || it.category == selectedCat }) { app -> AppleStoreAppRow(app = app, onClick = { onAppClick(app) }) }
    }
}

@Composable
fun OrbitTabContent(onTrackRepo: (String) -> Unit) {
    val colors = LocalPrismColors.current
    var url by remember { mutableStateOf("") }
    val repos = remember { mutableStateListOf("https://github.com", "https://github.com") }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 52.dp, bottom = 115.dp, start = 20.dp, end = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("Orbit", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
            Text("Add any GitHub, GitLab, or Codeberg repository URL.", fontSize = 14.sp, color = colors.secondaryText)
        }
        item {
            Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.secondaryGroupedBg).padding(14.dp)) {
                OutlinedTextField(value = url, onValueChange = { url = it }, placeholder = { Text("https://github.com", color = colors.secondaryText) }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(10.dp))
                Button(onClick = { if (url.isNotBlank()) { repos.add(0, url.trim()); onTrackRepo(url.trim()); url = "" } }, modifier = Modifier.fillMaxWidth().height(44.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = colors.appleBlue, contentColor = Color.White)) {
                    Text("Track Repository", fontWeight = FontWeight.Bold)
                }
            }
        }
        items(repos) { repo ->
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Text(repo, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.primaryText)
                Text("Active • Checking GitHub Releases", fontSize = 12.sp, color = colors.secondaryText)
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = colors.hairlineDivider, thickness = 0.4.dp)
            }
        }
    }
}

@Composable
fun UpdatesAndSettingsTabContent(apps: List<PrismApp>, themeMode: AppThemeMode, glassStyle: GlassStyle, onThemeChange: (AppThemeMode) -> Unit, onGlassStyleChange: (GlassStyle) -> Unit, onWatchAdSupport: () -> Unit, onBuyCoffee: () -> Unit, onAppClick: (PrismApp) -> Unit) {
    val colors = LocalPrismColors.current
    val installed = apps.filter { it.isInstalled }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 52.dp, bottom = 115.dp, start = 20.dp, end = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text("Updates & Account", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = colors.primaryText) }
        item {
            Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.secondaryGroupedBg).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("APPEARANCE THEME", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.secondaryText)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(AppThemeMode.LIGHT to "Light", AppThemeMode.DARK to "Dark", AppThemeMode.OLED to "OLED").forEach { (m, label) ->
                        val active = themeMode == m
                        Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(if (active) colors.appleBlue else colors.canvasBackground).clickable { onThemeChange(m) }.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else colors.primaryText)
                        }
                    }
                }
                Text("GLASS RENDERING", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.secondaryText)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(GlassStyle.LIQUID_GLASS to "Liquid Glass", GlassStyle.FROSTED_GLASS to "Frosted Glass").forEach { (s, label) ->
                        val active = glassStyle == s
                        Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(if (active) colors.appleBlue else colors.canvasBackground).clickable { onGlassStyleChange(s) }.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else colors.primaryText)
                        }
                    }
                }
            }
        }
        item {
            Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.secondaryGroupedBg).padding(14.dp)) {
                Text("Support Ophyron Labs", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                Text("Zero forced ads. Support PrismStore voluntarily:", fontSize = 12.sp, color = colors.secondaryText)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onWatchAdSupport, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("Watch Ad", color = colors.appleBlue, fontWeight = FontWeight.Bold) }
                    Button(onClick = onBuyCoffee, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = colors.appleBlue)) { Text("Buy Coffee", color = Color.White, fontWeight = FontWeight.Bold) }
                }
            }
        }
        item { Text("Available Updates (${installed.count { it.hasUpdate }})", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.primaryText) }
        items(installed) { app -> AppleStoreAppRow(app = app, onClick = { onAppClick(app) }) }
    }
}

@Composable
fun SearchTabContent(apps: List<PrismApp>, onAppClick: (PrismApp) -> Unit) {
    val colors = LocalPrismColors.current
    var query by remember { mutableStateOf("") }
    val browseCards = listOf(
        Triple("Top Downloaded\nApps", Color(0xFF4FC3F7), Color(0xFF0288D1)),
        Triple("Top Open-Source\nTools", Color(0xFFFFB74D), Color(0xFFF57C00)),
        Triple("Privacy &\nSecurity", Color(0xFF4DB6AC), Color(0xFF00796B)),
        Triple("Customization\n& Launchers", Color(0xFF9575CD), Color(0xFF512DA8))
    )
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 52.dp, bottom = 115.dp, start = 20.dp, end = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Search", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = colors.primaryText, letterSpacing = (-0.5).sp)
                Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(colors.appleBlue), contentAlignment = Alignment.Center) {
                    Text("OL", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Apps, GitHub Repos, Stories, and More", color = colors.secondaryText, fontSize = 15.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.secondaryText) },
                trailingIcon = { Icon(Icons.Rounded.Mic, contentDescription = null, tint = colors.secondaryText) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = colors.secondaryGroupedBg, unfocusedContainerColor = colors.secondaryGroupedBg, focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            )
        }
        item { Text("Suggested >", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.primaryText) }
        items(apps.filter { it.name.contains(query, true) || it.developer.contains(query, true) }) { app -> AppleStoreAppRow(app = app, onClick = { onAppClick(app) }) }
        if (query.isBlank()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Browse >", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    browseCards.chunked(2).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            rowItems.forEach { (title, c1, c2) ->
                                Box(modifier = Modifier.weight(1f).height(105.dp).clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(listOf(c1, c2))).padding(14.dp), contentAlignment = Alignment.BottomStart) {
                                    Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White, lineHeight = 19.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
