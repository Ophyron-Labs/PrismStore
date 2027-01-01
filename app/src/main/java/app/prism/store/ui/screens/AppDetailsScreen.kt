package app.prism.store.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.prism.store.ui.theme.GlassStyle
import app.prism.store.ui.theme.LocalPrismColors
import app.prism.store.ui.theme.PrismGlassCard
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze

@Composable
fun AppDetailsScreen(
    app: PrismApp,
    glassStyle: GlassStyle,
    onBack: () -> Unit,
    onDownloadClick: () -> Unit
) {
    val colors = LocalPrismColors.current
    val hazeState = remember { HazeState() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvasBackground)
            .haze(state = hazeState)
            .verticalScroll(rememberScrollState())
            .padding(top = 48.dp, bottom = 32.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = colors.primaryText)
        }

        PrismGlassCard(hazeState = hazeState, glassStyle = glassStyle, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.pillButtonBg.copy(alpha = 0.08f))
                        .border(1.dp, colors.subtleDivider, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(app.name.take(1), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                }
                Column {
                    Text(app.name, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = colors.primaryText)
                    Text(app.developer, fontSize = 14.sp, color = colors.secondaryText)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("${app.version} • ${app.abi} • ${app.size}", fontSize = 12.sp, color = colors.secondaryText)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onDownloadClick,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.pillButtonBg, contentColor = colors.pillButtonText)
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Download & Install APK", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }

        PrismGlassCard(hazeState = hazeState, glassStyle = glassStyle, modifier = Modifier.fillMaxWidth()) {
            Text("What's New (${app.version})", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
            Spacer(modifier = Modifier.height(8.dp))
            Text(app.releaseNotes, fontSize = 13.sp, color = colors.secondaryText, lineHeight = 20.sp)
        }

        PrismGlassCard(hazeState = hazeState, glassStyle = glassStyle, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = colors.primaryText, modifier = Modifier.size(18.dp))
                Text("Security & Metadata", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Package: ${app.packageName}", fontSize = 12.sp, color = colors.secondaryText)
            Text("License: ${app.license} • Source: ${app.sourceProvider}", fontSize = 12.sp, color = colors.secondaryText)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "SHA-256: ${app.sha256}",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = colors.secondaryText
            )
        }
    }
}
