package app.prism.store.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze

@Composable
fun AppDetailsScreen(app: PrismApp, hazeState: HazeState, onBack: () -> Unit, onDownloadClick: () -> Unit, onShareClick: () -> Unit) {
    val colors = LocalPrismColors.current
    val scrollState = rememberScrollState()
    var expandNotes by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(colors.canvasBackground)) {
        Column(modifier = Modifier.fillMaxSize().haze(state = hazeState).verticalScroll(scrollState).statusBarsPadding().padding(top = 62.dp, bottom = 105.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(modifier = Modifier.size(108.dp).clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(Color(0xFF2C2C2E), Color(0xFF141416)))).border(0.4.dp, colors.hairlineDivider, RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) {
                    Text(app.name.take(1), fontSize = 42.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Column(modifier = Modifier.weight(1f).height(108.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(app.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = colors.primaryText, lineHeight = 26.sp)
                        Text(app.developer, fontSize = 15.sp, color = colors.secondaryText)
                    }
                    Button(onClick = onDownloadClick, shape = RoundedCornerShape(50), contentPadding = PaddingValues(horizontal = 26.dp), modifier = Modifier.height(32.dp), colors = ButtonDefaults.buttonColors(containerColor = colors.appleBlue, contentColor = Color.White)) {
                        Text(if (app.hasUpdate) "Update" else "Get", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
            HorizontalDivider(color = colors.hairlineDivider, thickness = 0.35.dp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp))
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(22.dp), verticalAlignment = Alignment.CenterVertically) {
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
            HorizontalDivider(color = colors.hairlineDivider, thickness = 0.35.dp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp))
            Text("Preview", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.primaryText, modifier = Modifier.padding(horizontal = 18.dp))
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("Native Frosted UI", "Direct GitHub Releases", "SHA-256 Verified").forEachIndexed { idx, cap ->
                    Box(modifier = Modifier.width(180.dp).height(310.dp).clip(RoundedCornerShape(22.dp)).background(colors.secondaryGroupedBg).border(0.5.dp, colors.hairlineDivider, RoundedCornerShape(22.dp)).padding(16.dp), contentAlignment = Alignment.BottomStart) {
                        Column { Text("0${idx + 1}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.appleBlue); Text(cap, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colors.primaryText) }
                    }
                }
            }
            HorizontalDivider(color = colors.hairlineDivider, thickness = 0.35.dp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp))
            Column(modifier = Modifier.padding(horizontal = 18.dp).clickable { expandNotes = !expandNotes }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("What's New", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                    Text("Version ${app.version}", fontSize = 13.sp, color = colors.secondaryText)
                }
                Spacer(Modifier.height(8.dp))
                Text(app.releaseNotes, fontSize = 14.sp, color = colors.primaryText.copy(0.85f), maxLines = if (expandNotes) 20 else 3, lineHeight = 20.sp)
            }
            HorizontalDivider(color = colors.hairlineDivider, thickness = 0.35.dp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp))
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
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

        Row(
            modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PrismFrostedSurface(Modifier.size(40.dp).clip(CircleShape).clickable { onBack() }, hazeState, 20.dp, 0.dp) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = colors.primaryText, modifier = Modifier.size(20.dp))
                }
            }
            PrismFrostedSurface(Modifier.size(40.dp).clip(CircleShape).clickable { onShareClick() }, hazeState, 20.dp, 0.dp) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.IosShare, "Share", tint = colors.primaryText, modifier = Modifier.size(19.dp))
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
