package app.prism.store.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import app.prism.store.ui.theme.*

@Composable
fun AppDetailsScreen(app: PrismApp, glassStyle: GlassStyle, onBack: () -> Unit, onDownloadClick: () -> Unit, onShareClick: () -> Unit) {
    val colors = LocalPrismColors.current
    Column(modifier = Modifier.fillMaxSize().background(colors.canvasBackground).verticalScroll(rememberScrollState()).padding(top = 44.dp, bottom = 40.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBackIos, contentDescription = "Back", tint = colors.appleBlue, modifier = Modifier.size(18.dp))
                Text("Apps", color = colors.appleBlue, fontSize = 17.sp)
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(modifier = Modifier.size(108.dp).clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(Color(0xFF2C2C2E), Color(0xFF141416)))).border(0.5.dp, colors.hairlineDivider, RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) {
                Text(app.name.take(1), fontSize = 42.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Column(modifier = Modifier.weight(1f).height(108.dp), verticalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(app.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = colors.primaryText, lineHeight = 26.sp)
                    Text(app.developer, fontSize = 14.sp, color = colors.secondaryText)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = onDownloadClick, shape = RoundedCornerShape(50), contentPadding = PaddingValues(horizontal = 26.dp), modifier = Modifier.height(34.dp), colors = ButtonDefaults.buttonColors(containerColor = colors.appleBlue, contentColor = Color.White)) {
                        Text(if (app.hasUpdate) "Update" else "Get", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    IconButton(onClick = onShareClick, modifier = Modifier.size(34.dp).clip(CircleShape).background(colors.secondaryGroupedBg)) {
                        Icon(Icons.Outlined.IosShare, contentDescription = "Share", tint = colors.appleBlue, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
        HorizontalDivider(color = colors.hairlineDivider, thickness = 0.6.dp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
            AppleInfoMetric("VERSION", app.version.removePrefix("v"), "Latest")
            VerticalDivider(modifier = Modifier.height(32.dp), color = colors.hairlineDivider)
            AppleInfoMetric("ARCHITECTURE", app.abi, "Compatible")
            VerticalDivider(modifier = Modifier.height(32.dp), color = colors.hairlineDivider)
            AppleInfoMetric("SIZE", app.size, "Direct APK")
            VerticalDivider(modifier = Modifier.height(32.dp), color = colors.hairlineDivider)
            AppleInfoMetric("LICENSE", app.license, "Open Source")
            VerticalDivider(modifier = Modifier.height(32.dp), color = colors.hairlineDivider)
            AppleInfoMetric("PROVIDER", app.sourceProvider, "Verified Repo")
        }
        HorizontalDivider(color = colors.hairlineDivider, thickness = 0.6.dp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("What's New", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                Text("Version ${app.version}", fontSize = 13.sp, color = colors.secondaryText)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(app.releaseNotes, fontSize = 14.sp, color = colors.primaryText.copy(alpha = 0.85f), lineHeight = 20.sp)
        }
        HorizontalDivider(color = colors.hairlineDivider, thickness = 0.6.dp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp))
        Column {
            Text("Preview", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.primaryText, modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("Clean Interface", "Open Source Core", "Zero Trackers").forEachIndexed { idx, caption ->
                    Box(modifier = Modifier.width(180.dp).height(320.dp).clip(RoundedCornerShape(22.dp)).background(colors.secondaryGroupedBg).border(0.6.dp, colors.hairlineDivider, RoundedCornerShape(22.dp)).padding(16.dp), contentAlignment = Alignment.BottomStart) {
                        Column {
                            Text("0${idx + 1}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.appleBlue)
                            Text(caption, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = colors.hairlineDivider, thickness = 0.6.dp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp))
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = colors.appleBlue, modifier = Modifier.size(18.dp))
                Text("App Privacy & SHA-256", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.secondaryGroupedBg).padding(14.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Package ID: ${app.packageName}", fontSize = 12.sp, color = colors.primaryText)
                    Text("SHA-256: ${app.sha256}", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = colors.secondaryText)
                }
            }
        }
    }
}

@Composable
private fun AppleInfoMetric(top: String, main: String, bottom: String) {
    val colors = LocalPrismColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(top, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = colors.secondaryText, letterSpacing = 0.5.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(main, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = colors.secondaryText)
        Spacer(modifier = Modifier.height(2.dp))
        Text(bottom, fontSize = 11.sp, color = colors.secondaryText)
    }
}
