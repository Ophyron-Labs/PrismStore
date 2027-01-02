package app.prism.store.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIosNew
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
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(top = 24.dp, bottom = 100.dp, start = 18.dp, end = 18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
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
        item {
            Box(Modifier.fillMaxWidth().height(270.dp).clip(RoundedCornerShape(22.dp)).background(Brush.verticalGradient(listOf(Color(0xFF1C1C1E), Color(0xFF0A0A0C)))).clickable { onAppClick(featured) }) {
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
        item { Text("Must-Have FOSS Apps", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.primaryText) }
        items(apps) { app -> AppleStoreAppRow(app) { onAppClick(app) } }
    }
}

@Composable
fun AppsTabContent(apps: List<PrismApp>, onAppClick: (PrismApp) -> Unit) {
    val colors = LocalPrismColors.current
    var selectedCat by remember { mutableStateOf("All") }
    val cats = listOf("All", "Tools", "Media", "Privacy", "Customization")
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(top = 24.dp, bottom = 100.dp, start = 18.dp, end = 18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Text("Apps", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                cats.forEach { cat ->
                    val active = selectedCat == cat
                    Box(Modifier.clip(RoundedCornerShape(50)).background(if (active) colors.appleBlue else colors.secondaryGroupedBg).clickable { selectedCat = cat }.padding(horizontal = 15.dp, vertical = 7.dp)) {
                        Text(cat, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (active) Color.White else colors.primaryText)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }
        items(apps.filter { selectedCat == "All" || it.category == selectedCat }) { app -> AppleStoreAppRow(app) { onAppClick(app) } }
    }
}

@Composable
fun OrbitTabContent(onTrackRepo: (String) -> Unit) {
    val colors = LocalPrismColors.current
    var url by remember { mutableStateOf("") }
    val repos = remember { mutableStateListOf("https://github.com", "https://github.com") }
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(top = 24.dp, bottom = 100.dp, start = 18.dp, end = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("Orbit", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
            Text("Add any GitHub, GitLab, or Codeberg repository URL.", fontSize = 13.5.sp, color = colors.secondaryText)
        }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.secondaryGroupedBg).padding(14.dp)) {
                OutlinedTextField(value = url, onValueChange = { url = it }, placeholder = { Text("https://github.com", color = colors.secondaryText, fontSize = 13.5.sp) }, singleLine = true, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                Button(onClick = { if (url.isNotBlank()) { repos.add(0, url.trim()); onTrackRepo(url.trim()); url = "" } }, modifier = Modifier.fillMaxWidth().height(42.dp), shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.buttonColors(containerColor = colors.appleBlue, contentColor = Color.White)) {
                    Text("Track Repository", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
        items(repos) { repo ->
            Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text(repo, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.primaryText)
                Text("Active • Checking GitHub Releases", fontSize = 12.sp, color = colors.secondaryText)
                Spacer(Modifier.height(6.dp))
                HorizontalDivider(color = colors.hairlineDivider, thickness = 0.33.dp)
            }
        }
    }
}

@Composable
fun UpdatesOnlyTabContent(apps: List<PrismApp>, onAppClick: (PrismApp) -> Unit) {
    val colors = LocalPrismColors.current
    val updatable = apps.filter { it.hasUpdate }
    val installed = apps.filter { it.isInstalled && !it.hasUpdate }
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(top = 24.dp, bottom = 100.dp, start = 18.dp, end = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Updates", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                if (updatable.isNotEmpty()) { Text("Update All", fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = colors.appleBlue) }
            }
        }
        item { Text("Available Updates (${updatable.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colors.secondaryText) }
        items(updatable) { app -> AppleStoreAppRow(app) { onAppClick(app) } }
        item { Spacer(Modifier.height(6.dp)); Text("Recently Updated & Installed", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colors.secondaryText) }
        items(installed) { app -> AppleStoreAppRow(app) { onAppClick(app) } }
    }
}

@Composable
fun SearchTabContent(apps: List<PrismApp>, onOpenProfile: () -> Unit, onAppClick: (PrismApp) -> Unit) {
    val colors = LocalPrismColors.current
    var query by remember { mutableStateOf("") }
    val cards = listOf(Triple("Top Downloaded\nApps", Color(0xFF4FC3F7), Color(0xFF0288D1)), Triple("Top Open-Source\nTools", Color(0xFFFFB74D), Color(0xFFF57C00)), Triple("Privacy &\nSecurity", Color(0xFF4DB6AC), Color(0xFF00796B)), Triple("Customization\n& Launchers", Color(0xFF9575CD), Color(0xFF512DA8)))
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(top = 24.dp, bottom = 100.dp, start = 18.dp, end = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Search", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                IconButton(onClick = onOpenProfile, modifier = Modifier.size(38.dp).clip(CircleShape).background(colors.secondaryGroupedBg)) { Icon(Icons.Rounded.Person, "Profile", tint = colors.appleBlue, modifier = Modifier.size(20.dp)) }
            }
            Spacer(Modifier.height(14.dp))
            TextField(value = query, onValueChange = { query = it }, placeholder = { Text("Apps, GitHub Repos, and More", color = colors.secondaryText, fontSize = 14.sp, maxLines = 1) }, leadingIcon = { Icon(Icons.Rounded.Search, null, tint = colors.secondaryText, modifier = Modifier.size(20.dp)) }, singleLine = true, shape = RoundedCornerShape(13.dp), colors = TextFieldDefaults.colors(focusedContainerColor = colors.secondaryGroupedBg, unfocusedContainerColor = colors.secondaryGroupedBg, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent, focusedTextColor = colors.primaryText, unfocusedTextColor = colors.primaryText), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp))
        }
        item { Text("Suggested >", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = colors.primaryText) }
        items(apps.filter { it.name.contains(query, true) || it.developer.contains(query, true) }) { app -> AppleStoreAppRow(app) { onAppClick(app) } }
        if (query.isBlank()) {
            item {
                Text("Browse >", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    cards.chunked(2).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row.forEach { (title, c1, c2) -> Box(Modifier.weight(1f).height(95.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(c1, c2))).padding(12.dp), contentAlignment = Alignment.BottomStart) { Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White, lineHeight = 18.sp) } }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(themeMode: AppThemeMode, onThemeChange: (AppThemeMode) -> Unit, onWatchAdSupport: () -> Unit, onBuyCoffee: () -> Unit, onBack: () -> Unit) {
    val colors = LocalPrismColors.current
    Column(Modifier.fillMaxSize().background(colors.canvasBackground).statusBarsPadding().verticalScroll(rememberScrollState()).padding(top = 18.dp, bottom = 100.dp, start = 18.dp, end = 18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) { Icon(Icons.AutoMirrored.Rounded.ArrowBackIosNew, "Back", tint = colors.appleBlue, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Back", color = colors.appleBlue, fontSize = 16.sp) }
        Text("Settings", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.secondaryGroupedBg).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("APPEARANCE THEME", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.secondaryText)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(AppThemeMode.LIGHT to "Light", AppThemeMode.DARK to "Dark", AppThemeMode.OLED to "OLED").forEach { (m, label) ->
                    val active = themeMode == m
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(if (active) colors.appleBlue else colors.canvasBackground).clickable { onThemeChange(m) }.padding(vertical = 9.dp), contentAlignment = Alignment.Center) { Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else colors.primaryText) }
                }
            }
        }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.secondaryGroupedBg).padding(14.dp)) {
            Text("Support Ophyron Labs", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
            Text("Zero forced ads. Support Prism Store voluntarily:", fontSize = 12.5.sp, color = colors.secondaryText)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onWatchAdSupport, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) { Text("Watch Ad", color = colors.appleBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                Button(onClick = onBuyCoffee, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.buttonColors(containerColor = colors.appleBlue)) { Text("Buy Coffee", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            }
        }
    }
}

@Composable
fun ProfileScreen(installedCount: Int, onBack: () -> Unit) {
    val colors = LocalPrismColors.current
    Column(Modifier.fillMaxSize().background(colors.canvasBackground).statusBarsPadding().verticalScroll(rememberScrollState()).padding(top = 18.dp, bottom = 100.dp, start = 18.dp, end = 18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) { Icon(Icons.AutoMirrored.Rounded.ArrowBackIosNew, "Back", tint = colors.appleBlue, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Back", color = colors.appleBlue, fontSize = 16.sp) }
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
}
