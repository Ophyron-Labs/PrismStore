package app.prism.store.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import app.prism.store.ui.theme.*

enum class PrismTab(val label: String, val icon: ImageVector) {
    APPS("Apps", Icons.Rounded.Android),
    PC("PC", Icons.Rounded.Computer),
    TV("TV", Icons.Rounded.Tv),
    DEV("Dev", Icons.Rounded.Code)
}

@Composable
fun PrismTopBarWithSearch(placeholder: String, query: String, onQueryChange: (String) -> Unit, onOpenSettings: () -> Unit, onOpenProfile: () -> Unit) {
    val colors = LocalPrismColors.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column { Text("Prism Store", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = colors.primaryText); Text("A Product Of Ophyron", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = colors.secondaryText) }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconButton(onClick = onOpenSettings, modifier = Modifier.size(36.dp).clip(CircleShape).background(colors.secondaryGroupedBg)) { Icon(Icons.Outlined.Settings, "Settings", tint = colors.primaryText, modifier = Modifier.size(19.dp)) }
                IconButton(onClick = onOpenProfile, modifier = Modifier.size(36.dp).clip(CircleShape).background(colors.secondaryGroupedBg)) { Icon(Icons.Rounded.Person, "Profile", tint = colors.appleBlue, modifier = Modifier.size(19.dp)) }
            }
        }
        Row(Modifier.fillMaxWidth().height(40.dp).clip(RoundedCornerShape(20.dp)).background(colors.secondaryGroupedBg).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.Search, null, tint = colors.secondaryText, modifier = Modifier.size(18.dp))
            BasicTextField(value = query, onValueChange = onQueryChange, singleLine = true, textStyle = TextStyle(color = colors.primaryText, fontSize = 14.sp, fontFamily = AppleFontFamily), decorationBox = { inner -> if (query.isEmpty()) Text(placeholder, color = colors.secondaryText, fontSize = 14.sp, maxLines = 1); inner() }, modifier = Modifier.weight(1f))
            if (query.isNotEmpty()) { Icon(Icons.Rounded.Close, "Clear", tint = colors.secondaryText, modifier = Modifier.size(17.dp).clickable { onQueryChange("") }) }
        }
    }
}

@Composable
fun AppleStoreAppRow(app: PrismApp, onDownloadDone: () -> Unit, onClick: () -> Unit) {
    val colors = LocalPrismColors.current
    Column(Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(54.dp).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(Color(0xFF2C2C2E), Color(0xFF141416)))).border(0.4.dp, colors.hairlineDivider, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) { Text(app.name.take(1), fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color.White) }
            Column(Modifier.weight(1f)) {
                Text(app.name, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, color = colors.primaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(app.shortDescription, fontSize = 12.sp, color = colors.secondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${app.osSubTag} • ${app.version} • ${app.size}", fontSize = 10.5.sp, color = colors.secondaryText, maxLines = 1, softWrap = false)
            }
            AppleStoreDownloadButton(app.isInstalled, app.hasUpdate, onCompleted = onDownloadDone)
        }
        HorizontalDivider(color = colors.hairlineDivider, thickness = 0.33.dp, modifier = Modifier.padding(start = 66.dp))
    }
}

@Composable
fun AppsTabContent(apps: List<PrismApp>, onOpenSettings: () -> Unit, onOpenProfile: () -> Unit, onOpenUpdates: () -> Unit, onOpenSubmit: () -> Unit, onDownloadDone: () -> Unit, onAppClick: (PrismApp) -> Unit) {
    val colors = LocalPrismColors.current
    val androidApps = apps.filter { it.platform == AppPlatform.ANDROID }
    val featured = androidApps.firstOrNull { it.isFeatured } ?: androidApps.first()
    var query by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf("Home") }
    val cats = listOf("Home", "Tools", "Media", "Privacy", "Customization")
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(top = 16.dp, bottom = 95.dp, start = 18.dp, end = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item(key = "a_hdr") { PrismTopBarWithSearch("Search Android apps...", query, { query = it }, onOpenSettings, onOpenProfile) }
        item(key = "a_cats") {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                cats.forEach { cat -> val active = selectedCat == cat; Box(Modifier.clip(RoundedCornerShape(50)).background(if (active) colors.appleBlue else colors.secondaryGroupedBg).clickable { selectedCat = cat }.padding(horizontal = 14.dp, vertical = 6.dp)) { Text(cat, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = if (active) Color.White else colors.primaryText) } }
            }
        }
        item(key = "a_meta") { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("${androidApps.size} apps • Recently Added", fontSize = 12.sp, color = colors.secondaryText); Text("+ Submit app", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.appleBlue, modifier = Modifier.clickable { onOpenSubmit() }) } }
        if (query.isBlank()) {
            item(key = "a_hero") {
                Box(Modifier.fillMaxWidth().height(230.dp).clip(RoundedCornerShape(20.dp)).background(Brush.verticalGradient(listOf(Color(0xFF1C1C1E), Color(0xFF0A0A0C)))).clickable { onAppClick(featured) }) {
                    Column(Modifier.padding(16.dp)) { Text("EDITOR'S CHOICE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(0.7f)); Spacer(Modifier.height(4.dp)); Text("Patch & Customize\nYour Android Apps", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color.White, lineHeight = 25.sp) }
                    PrismFrostedSurface(cornerRadius = 0.dp, contentPadding = 11.dp, modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(Modifier.size(38.dp).clip(RoundedCornerShape(9.dp)).background(Color.Black), contentAlignment = Alignment.Center) { Text(featured.name.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                            Column(Modifier.weight(1f)) { Text(featured.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = colors.primaryText, maxLines = 1); Text(featured.developer, fontSize = 11.5.sp, color = colors.secondaryText, maxLines = 1) }
                            AppleStoreDownloadButton(featured.isInstalled, featured.hasUpdate, isHeroBlue = true, onCompleted = onDownloadDone)
                        }
                    }
                }
            }
            item(key = "a_upd") {
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.secondaryGroupedBg).clickable { onOpenUpdates() }.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column { Text("${apps.count { it.hasUpdate }} update available", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = colors.primaryText); Text("Tap to review pending app updates", fontSize = 11.5.sp, color = colors.secondaryText) }
                    Box(Modifier.clip(RoundedCornerShape(50)).background(colors.appleBlue).padding(horizontal = 14.dp, vertical = 6.dp)) { Text("Updates", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
        items(androidApps.filter { (selectedCat == "Home" || it.category == selectedCat) && it.name.contains(query, true) }, key = { it.id }) { app -> AppleStoreAppRow(app, onDownloadDone) { onAppClick(app) } }
    }
}

@Composable
fun PcTabContent(apps: List<PrismApp>, onOpenSettings: () -> Unit, onOpenProfile: () -> Unit, onOpenSubmit: () -> Unit, onDownloadDone: () -> Unit, onAppClick: (PrismApp) -> Unit) {
    val colors = LocalPrismColors.current
    val pcApps = apps.filter { it.platform == AppPlatform.PC }
    var query by remember { mutableStateOf("") }
    var selectedOs by remember { mutableStateOf("All OS") }
    val osList = listOf("All OS", "Windows", "macOS", "Linux")
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(top = 16.dp, bottom = 95.dp, start = 18.dp, end = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { PrismTopBarWithSearch("Search PC (.exe, .dmg, Linux)...", query, { query = it }, onOpenSettings, onOpenProfile) }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                osList.forEach { os -> val active = selectedOs == os; Box(Modifier.clip(RoundedCornerShape(50)).background(if (active) colors.appleBlue else colors.secondaryGroupedBg).clickable { selectedOs = os }.padding(horizontal = 14.dp, vertical = 6.dp)) { Text(os, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = if (active) Color.White else colors.primaryText) } }
            }
        }
        items(pcApps.filter { (selectedOs == "All OS" || it.osSubTag.equals(selectedOs, true)) && it.name.contains(query, true) }, key = { it.id }) { app -> AppleStoreAppRow(app, onDownloadDone) { onAppClick(app) } }
    }
}

@Composable
fun TvTabContent(apps: List<PrismApp>, onOpenSettings: () -> Unit, onOpenProfile: () -> Unit, onDownloadDone: () -> Unit, onAppClick: (PrismApp) -> Unit) {
    val colors = LocalPrismColors.current
    val tvApps = apps.filter { it.platform == AppPlatform.TV }
    var query by remember { mutableStateOf("") }
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(top = 16.dp, bottom = 95.dp, start = 18.dp, end = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { PrismTopBarWithSearch("Search TV & Fire OS apps...", query, { query = it }, onOpenSettings, onOpenProfile) }
        item { Text("${tvApps.size} TV apps • Android TV & Google TV", fontSize = 12.sp, color = colors.secondaryText) }
        items(tvApps.filter { it.name.contains(query, true) }, key = { it.id }) { app -> AppleStoreAppRow(app, onDownloadDone) { onAppClick(app) } }
    }
}

@Composable
fun DevTabContent(onOpenSettings: () -> Unit, onOpenProfile: () -> Unit, onWatchAdFuel: () -> Unit, onTrackRepo: (String) -> Unit) {
    val colors = LocalPrismColors.current
    var coinFlipped by remember { mutableStateOf(false) }
    val coinRot by animateFloatAsState(if (coinFlipped) 180f else 0f, spring(0.65f, Spring.StiffnessLow), label = "coin")
    var repoUrl by remember { mutableStateOf("") }
    var showSupport by remember { mutableStateOf(false) }
    val repos = remember { mutableStateListOf("https://github.com", "https://github.com") }

    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(top = 16.dp, bottom = 95.dp, start = 18.dp, end = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("About & Dev", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconButton(onClick = onOpenSettings, modifier = Modifier.size(36.dp).clip(CircleShape).background(colors.secondaryGroupedBg)) { Icon(Icons.Outlined.Settings, "Settings", tint = colors.primaryText, modifier = Modifier.size(19.dp)) }
                    IconButton(onClick = onOpenProfile, modifier = Modifier.size(36.dp).clip(CircleShape).background(colors.secondaryGroupedBg)) { Icon(Icons.Rounded.Person, "Profile", tint = colors.appleBlue, modifier = Modifier.size(19.dp)) }
                }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(colors.secondaryGroupedBg).padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(76.dp).graphicsLayer { rotationY = coinRot }.clip(CircleShape).background(Brush.linearGradient(listOf(colors.appleBlue, Color(0xFF5856D6)))).clickable { coinFlipped = !coinFlipped }, contentAlignment = Alignment.Center) { Text(if (coinFlipped) "OL" else "P", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White) }
                Spacer(Modifier.height(10.dp))
                Text("Ophyron Labs", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                Text("Tap the coin to flip • No ads, no tracking, just open code.", fontSize = 12.sp, color = colors.secondaryText)
            }
        }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.secondaryGroupedBg).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ORBIT REPO TRACKER & SUBMIT APP", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.secondaryText)
                OutlinedTextField(value = repoUrl, onValueChange = { repoUrl = it }, placeholder = { Text("https://github.com", fontSize = 13.sp) }, singleLine = true, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth())
                Button(onClick = { if (repoUrl.isNotBlank()) { repos.add(0, repoUrl.trim()); onTrackRepo(repoUrl.trim()); repoUrl = "" } }, modifier = Modifier.fillMaxWidth().height(40.dp), shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.buttonColors(containerColor = colors.appleBlue)) { Text("Track / Submit Repository", fontWeight = FontWeight.Bold, color = Color.White) }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.secondaryGroupedBg).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("SUPPORT PRISM STORE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.secondaryText)
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(colors.appleBlue.copy(0.12f)).clickable { onWatchAdFuel() }.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column { Text("Fuel the Code", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.appleBlue); Text("Watch voluntary ad • +50 XP", fontSize = 11.5.sp, color = colors.secondaryText) }
                    Icon(Icons.Rounded.PlayArrow, null, tint = colors.appleBlue)
                }
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(colors.canvasBackground).clickable { showSupport = !showSupport }.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column { Text("Buy me a coffee", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.primaryText); Text("Ko-fi, UPI or PayPal", fontSize = 11.5.sp, color = colors.secondaryText) }
                    Icon(Icons.Rounded.ChevronRight, null, tint = colors.secondaryText)
                }
                if (showSupport) {
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(colors.canvasBackground).padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("• UPI ID: ophyronlabs@upi", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = colors.primaryText)
                        Text("• Ko-fi: https://ko-fi.com", fontSize = 12.5.sp, color = colors.appleBlue)
                        Text("• PayPal: paypal.me/ophyronlabs", fontSize = 12.5.sp, color = colors.appleBlue)
                    }
                }
            }
        }
        items(repos) { r -> Text("• $r (Synced)", fontSize = 12.5.sp, color = colors.secondaryText) }
    }
}

@Composable
fun SettingsScreen(themeMode: AppThemeMode, onThemeChange: (AppThemeMode) -> Unit, apps: List<PrismApp>, onDownloadDone: () -> Unit, onBack: () -> Unit) {
    val colors = LocalPrismColors.current
    var subPage by remember { mutableStateOf<String?>(null) }
    var autoUpdate by remember { mutableStateOf(true) }
    var wifiOnly by remember { mutableStateOf(true) }
    var smoothMotion by remember { mutableStateOf(true) }
    var compactMode by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().background(colors.canvasBackground)) {
        Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(top = 60.dp, bottom = 100.dp, start = 18.dp, end = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(subPage ?: "Settings", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
            if (subPage == null) {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.secondaryGroupedBg).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("QUICK TOGGLES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.secondaryText)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(AppThemeMode.LIGHT to "Light", AppThemeMode.DARK to "Dark", AppThemeMode.OLED to "OLED").forEach { (m, label) ->
                            val active = themeMode == m
                            Box(Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(if (active) colors.appleBlue else colors.canvasBackground).clickable { onThemeChange(m) }.padding(vertical = 8.dp), contentAlignment = Alignment.Center) { Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else colors.primaryText) }
                        }
                    }
                    SettingToggle("Auto-update", autoUpdate) { autoUpdate = it }
                    SettingToggle("Wi-Fi only", wifiOnly) { wifiOnly = it }
                    SettingToggle("Smooth motion", smoothMotion) { smoothMotion = it }
                    SettingToggle("Compact mode", compactMode) { compactMode = it }
                }
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.secondaryGroupedBg).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("EVERYTHING ELSE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.secondaryText)
                    listOf("Downloads" to "Queue, installs & updates", "Look & Feel" to "Theme, font & dock layout", "Network" to "Wi-Fi rules & pre-releases", "Storage" to "Janitor & saved APKs (24.6 MB)", "Orbit" to "Tracked GitHub & GitLab repos", "Sounds" to "Subtle audio cues & volume", "Prism Xtra" to "Guardian, Sentinel & Shizuku", "Backup" to "Save/restore .psf identity", "Interface" to "Store layout & visible tabs").forEach { (title, sub) ->
                        Row(Modifier.fillMaxWidth().clickable { subPage = title }.padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) { Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = colors.primaryText); Text(sub, fontSize = 12.sp, color = colors.secondaryText) }
                            Icon(Icons.Rounded.ChevronRight, null, tint = colors.secondaryText)
                        }
                    }
                }
            } else if (subPage == "Downloads") {
                apps.filter { it.hasUpdate || it.isInstalled }.forEach { app -> AppleStoreAppRow(app, onDownloadDone) {} }
            } else {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.secondaryGroupedBg).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    when (subPage) {
                        "Look & Feel" -> { SettingToggle("Haptic feedback", true) {}; SettingToggle("Glass dock blur", true) {}; SettingToggle("Show back arrow on app pages", true) {} }
                        "Network" -> { SettingToggle("Include pre-releases (Beta/Nightly)", false) {}; SettingToggle("Stable releases only", true) {}; SettingToggle("Lock preferred ABI variant", true) {}; SettingToggle("VirusTotal scan check", true) {} }
                        "Storage" -> { Text("2 APKs waiting for cleanup (24.6 MB)", fontSize = 14.sp, color = colors.primaryText); SettingToggle("Auto-cleanup installer APKs", true) {} }
                        "Sounds" -> { SettingToggle("UI sound effects", true) {}; SettingToggle("Dock switching swoosh", true) {}; SettingToggle("Download completion chime", true) {} }
                        "Prism Xtra" -> { SettingToggle("Shizuku silent install", false) {}; SettingToggle("Root mode", false) {}; SettingToggle("Sideloading protection shield", true) {}; SettingToggle("Install for current user only", true) {} }
                        "Backup" -> { Text("Prism is serverless. Export your settings, favorites & Orbit repos as a .psf file.", fontSize = 13.sp, color = colors.secondaryText) }
                        else -> { Text("Configured & synced with Ophyron Engine.", fontSize = 14.sp, color = colors.primaryText) }
                    }
                }
            }
        }
        PrismFrostedSurface(Modifier.align(Alignment.TopStart).statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp).size(38.dp).clip(CircleShape).clickable { if (subPage != null) subPage = null else onBack() }, 19.dp, 0.dp) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = colors.primaryText, modifier = Modifier.size(19.dp)) }
        }
    }
}

@Composable
private fun SettingToggle(title: String, initial: Boolean, onChange: (Boolean) -> Unit) {
    val colors = LocalPrismColors.current
    var checked by remember(initial) { mutableStateOf(initial) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 14.sp, color = colors.primaryText)
        Switch(checked = checked, onCheckedChange = { checked = it; onChange(it) }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = colors.appleBlue))
    }
}

@Composable
fun ProfileScreen(downloadedCount: Int, xpEarned: Int, onBack: () -> Unit) {
    val colors = LocalPrismColors.current
    var alias by remember { mutableStateOf("") }
    var savedAlias by remember { mutableStateOf("Unnamed Pilot") }
    var showBadges by remember { mutableStateOf(false) }
    var showWrapped by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().background(colors.canvasBackground)) {
        Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(top = 60.dp, bottom = 100.dp, start = 18.dp, end = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(when { showBadges -> "Badge Archive"; showWrapped -> "Prism Wrapped"; else -> "Prism Pilot" }, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
            if (showBadges) {
                SampleBadges.forEach { b ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(colors.secondaryGroupedBg).padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column { Text(b.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.primaryText); Text(b.category, fontSize = 12.sp, color = colors.secondaryText) }
                        Text(if (b.unlocked) "Unlocked" else "Locked", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (b.unlocked) colors.appleBlue else colors.secondaryText)
                    }
                }
            } else if (showWrapped) {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Brush.verticalGradient(listOf(colors.appleBlue, Color(0xFF5856D6)))).padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("JANUARY RECAP", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(0.8f))
                    Text("Prism Wrapped", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("• $xpEarned XP Earned\n• $downloadedCount Apps Downloaded\n• 100% Open-Source & Tracker-Free", fontSize = 14.sp, color = Color.White, lineHeight = 22.sp)
                }
            } else {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(listOf(Color(0xFF1C1C1E), Color(0xFF2C2C2E)))).padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("PRISM PILOT • 0003 • 3929", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(0.7f)); Text("LVL ${(xpEarned / 100) + 1}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64D2FF)) }
                    Spacer(Modifier.height(10.dp))
                    Text(savedAlias, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Cadet • $xpEarned XP • Since Today", fontSize = 12.sp, color = Color.White.copy(0.75f))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = alias, onValueChange = { alias = it }, placeholder = { Text("Set your pilot alias...", fontSize = 13.sp) }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
                    Button(onClick = { if (alias.isNotBlank()) { savedAlias = alias.trim(); alias = "" } }, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = colors.appleBlue)) { Text("Save", fontWeight = FontWeight.Bold) }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(colors.secondaryGroupedBg).padding(14.dp)) { Text("3", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.primaryText); Text("Favorites", fontSize = 12.sp, color = colors.secondaryText) }
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(colors.secondaryGroupedBg).padding(14.dp)) { Text("$downloadedCount", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.primaryText); Text("Downloaded", fontSize = 12.sp, color = colors.secondaryText) }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(colors.secondaryGroupedBg).padding(14.dp)) { Text("$xpEarned", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.primaryText); Text("XP Earned", fontSize = 12.sp, color = colors.secondaryText) }
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(colors.secondaryGroupedBg).padding(14.dp)) { Text("Lvl ${(xpEarned / 100) + 1}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.primaryText); Text("Rank", fontSize = 12.sp, color = colors.secondaryText) }
                }
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.secondaryGroupedBg).clickable { showBadges = true }.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column { Text("Badge Collection", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.primaryText); Text("4 of 17 unlocked", fontSize = 12.sp, color = colors.secondaryText) }
                    Icon(Icons.Rounded.ChevronRight, null, tint = colors.secondaryText)
                }
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.appleBlue.copy(0.12f)).clickable { showWrapped = true }.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column { Text("Prism Wrapped", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.appleBlue); Text("Your monthly discovery & XP recap", fontSize = 12.sp, color = colors.secondaryText) }
                    Icon(Icons.Rounded.ChevronRight, null, tint = colors.appleBlue)
                }
            }
        }
        PrismFrostedSurface(Modifier.align(Alignment.TopStart).statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp).size(38.dp).clip(CircleShape).clickable { if (showBadges || showWrapped) { showBadges = false; showWrapped = false } else onBack() }, 19.dp, 0.dp) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = colors.primaryText, modifier = Modifier.size(19.dp)) }
        }
    }
}
