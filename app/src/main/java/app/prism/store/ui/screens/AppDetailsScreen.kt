package app.prism.store.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import app.prism.store.ui.theme.*

@Composable
fun AppDetailsScreen(app: PrismApp, glassStyle: GlassStyle, onBack: () -> Unit, onDownloadClick: () -> Unit, onShareClick: () -> Unit) {
    val colors = LocalPrismColors.current
    val scrollState = rememberScrollState()
    val showStickyHeader by remember { derivedStateOf { scrollState.value > 240 } }
    var expandNotes by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(colors.canvasBackground)) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(top = 84.dp, bottom = 44.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(modifier = Modifier.size(118.dp).clip(RoundedCornerShape(26.dp)).background(Brush.linearGradient(listOf(Color(0xFF2C2C2E), Color(0xFF141416)))).border(0.4.dp, colors.hairlineDivider, RoundedCornerShape(26.dp)), contentAlignment = Alignment.Center) {
                    Text(app.name.take(1), fontSize = 46.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Column(modifier = Modifier.weight(1f).height(118.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(app.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = colors.primaryText, lineHeight = 26.sp)
                        Text(app.developer, fontSize = 15.sp, color = colors.secondaryText)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Button(onClick = onDownloadClick, shape = RoundedCornerShape(50), contentPadding = PaddingValues(horizontal = 24.dp), modifier = Modifier.height(32.dp), colors = ButtonDefaults.buttonColors(containerColor = colors.appleBlue, contentColor = Color.White)) {
                            Text(if (app.hasUpdate) "Update" else "Get", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        IconButton(onClick = onShareClick, modifier = Modifier.size(32.dp).clip(CircleShape).background(colors.secondaryGroupedBg)) {
                            Icon(Icons.Outlined.IosShare, "Share", tint = colors.appleBlue, modifier = Modifier.size(17.dp))
                        }
                    }
                }
            }
            HorizontalDivider(color = colors.hairlineDivider, thickness = 0.35.dp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp))
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(22.dp), verticalAlignment = Alignment.CenterVertically) {
                AppleMetric("VERSION", app.version.removePrefix("v"), "Latest")
                VerticalDivider(Modifier.height(32.dp), color = colors.hairlineDivider)
                AppleMetric("ARCHITECTURE", app.abi, "Supported")
                VerticalDivider(Modifier.height(32.dp), color = colors.hairlineDivider)
                AppleMetric("SIZE", app.size, "Direct APK")
                VerticalDivider(Modifier.height(32.dp), color = colors.hairlineDivider)
                AppleMetric("LICENSE", app.license, "FOSS")
                VerticalDivider(Modifier.height(32.dp), color = colors.hairlineDivider)
                AppleMetric("SOURCE", app.sourceProvider, "Verified")
            }
            HorizontalDivider(color = colors.hairlineDivider, thickness = 0.35.dp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp))
            Column(modifier = Modifier.padding(horizontal = 20.dp).clickable { expandNotes = !expandNotes }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("What's New", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                    Text("Version ${app.version}", fontSize = 13.sp, color = colors.secondaryText)
                }
                Spacer(Modifier.height(8.dp))
                Text(app.releaseNotes, fontSize = 14.sp, color = colors.primaryText.copy(0.85f), maxLines = if (expandNotes) 20 else 3, lineHeight = 20.sp)
            }
            HorizontalDivider(color = colors.hairlineDivider, thickness = 0.35.dp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp))
            Text("Preview", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.primaryText, modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("Native Liquid UI", "Direct GitHub Releases", "SHA-256 Verified").forEachIndexed { idx, cap ->
                    Box(modifier = Modifier.width(185.dp).height(330.dp).clip(RoundedCornerShape(22.dp)).background(colors.secondaryGroupedBg).border(0.5.dp, colors.hairlineDivider, RoundedCornerShape(22.dp)).padding(16.dp), contentAlignment = Alignment.BottomStart) {
                        Column { Text("0${idx + 1}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.appleBlue); Text(cap, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colors.primaryText) }
                    }
                }
            }
            HorizontalDivider(color = colors.hairlineDivider, thickness = 0.35.dp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp))
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.VerifiedUser, null, tint = colors.appleBlue, modifier = Modifier.size(18.dp))
                    Text("App Privacy & SHA-256", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                }
                Spacer(Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.secondaryGroupedBg).padding(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Package: ${app.packageName}", fontSize = 12.sp, color = colors.primaryText)
                        Text("SHA-256: ${app.sha256}", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = colors.secondaryText)
                    }
                }
            }
        }

        // Sticky Blurred Glass Top Bar (Exact Apple Store Scroll Header)
        PrismGlassSurface(glassStyle, Modifier.align(Alignment.TopCenter).fillMaxWidth(), 0.dp, 0.dp) {
            Row(modifier = Modifier.fillMaxWidth().statusBarsPadding().height(50.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBackIos, "Back", tint = colors.appleBlue, modifier = Modifier.size(18.dp))
                    Text("Apps", color = colors.appleBlue, fontSize = 17.sp)
                }
                AnimatedVisibility(visible = showStickyHeader) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(end = 12.dp)) {
                        Box(modifier = Modifier.size(28.dp).clip(RoundedCornerShape(7.dp)).background(Color(0xFF1C1C1E)), contentAlignment = Alignment.Center) {
                            Text(app.name.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Box(modifier = Modifier.clip(RoundedCornerShape(50)).background(colors.appleBlue).clickable { onDownloadClick() }.padding(horizontal = 16.dp, vertical = 4.dp)) {
                            Text("Get", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppleMetric(top: String, main: String, bottom: String) {
    val colors = LocalPrismColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(top, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = colors.secondaryText)
        Spacer(Modifier.height(2.dp))
        Text(main, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = colors.secondaryText)
        Spacer(Modifier.height(2.dp))
        Text(bottom, fontSize = 11.sp, color = colors.secondaryText)
    }
}
