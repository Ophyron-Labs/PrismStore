package app.prism.store.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import app.prism.store.ui.screens.PrismTab
import kotlin.math.roundToInt

@Composable
fun PrismFrostedSurface(modifier: Modifier = Modifier, cornerRadius: Dp = 32.dp, contentPadding: Dp = 0.dp, content: @Composable ColumnScope.() -> Unit) {
    val colors = LocalPrismColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val rimBrush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.85f), colors.frostedBorder))
    Column(
        modifier = modifier
            .shadow(if (colors.canvasBackground == Color.White) 14.dp else 6.dp, shape, ambientColor = Color.Black.copy(0.10f), spotColor = Color.Black.copy(0.14f))
            .clip(shape)
            .background(colors.frostedSurface)
            .border(0.8.dp, rimBrush, shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun AppleFrostedDock(selectedTab: PrismTab, onSelectTab: (PrismTab) -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalPrismColors.current
    val tabs = PrismTab.entries
    var dockWidthPx by remember { mutableFloatStateOf(0f) }
    var isHolding by remember { mutableStateOf(false) }
    var dragX by remember { mutableFloatStateOf(0f) }
    val activeIdx = tabs.indexOf(selectedTab).coerceAtLeast(0)
    val slotWidth = if (dockWidthPx > 0f) dockWidthPx / tabs.size else 0f
    val targetX = if (isHolding && slotWidth > 0f) (dragX - slotWidth / 2f).coerceIn(0f, dockWidthPx - slotWidth) else activeIdx * slotWidth
    val animatedX by animateFloatAsState(targetX, spring(0.75f, Spring.StiffnessMediumLow), label = "fx")
    val pillScale by animateFloatAsState(if (isHolding) 1.08f else 1f, spring(Spring.DampingRatioMediumBouncy), label = "ps")

    PrismFrostedSurface(modifier.fillMaxWidth(), 34.dp, 5.dp) {
        Box(modifier = Modifier.fillMaxWidth().onSizeChanged { dockWidthPx = it.width.toFloat() }.pointerInput(tabs) {
            detectDragGestures(onDragStart = { isHolding = true; dragX = it.x }, onDrag = { c, _ -> dragX = c.position.x; if (slotWidth > 0f) { val i = (dragX / slotWidth).toInt().coerceIn(0, tabs.lastIndex); if (tabs[i] != selectedTab) onSelectTab(tabs[i]) } }, onDragEnd = { isHolding = false }, onDragCancel = { isHolding = false })
        }) {
            if (slotWidth > 0f) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(animatedX.roundToInt(), 0) }
                        .width(with(LocalDensity.current) { slotWidth.toDp() })
                        .height(50.dp)
                        .graphicsLayer { scaleX = pillScale; scaleY = pillScale }
                        .clip(RoundedCornerShape(28.dp))
                        .background(if (colors.canvasBackground == Color.White) Color(0xFFE5E5EA).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.14f))
                        .border(0.6.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(28.dp))
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                tabs.forEachIndexed { idx, tab ->
                    val sel = selectedTab == tab
                    val iconPop by animateFloatAsState(if (sel) 1.06f else 1f, spring(Spring.DampingRatioMediumBouncy), label = "ip")
                    Column(
                        modifier = Modifier.weight(1f).height(50.dp).graphicsLayer { scaleX = iconPop; scaleY = iconPop }.pointerInput(tab) {
                            detectTapGestures(onPress = { isHolding = true; dragX = (idx + 0.5f) * slotWidth; tryAwaitRelease(); isHolding = false }, onTap = { onSelectTab(tab) })
                        },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(tab.icon, tab.label, tint = if (sel) colors.appleBlue else colors.primaryText.copy(0.85f), modifier = Modifier.size(21.dp))
                        Spacer(Modifier.height(2.dp))
                        Text(tab.label, fontSize = 10.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium, color = if (sel) colors.appleBlue else colors.primaryText.copy(0.85f), maxLines = 1)
                    }
                }
            }
        }
    }
}
