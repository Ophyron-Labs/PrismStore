package app.prism.store.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
fun PrismGlassSurface(glassStyle: GlassStyle, modifier: Modifier = Modifier, cornerRadius: Dp = 32.dp, contentPadding: Dp = 0.dp, content: @Composable ColumnScope.() -> Unit) {
    val colors = LocalPrismColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val borderBrush = Brush.linearGradient(listOf(colors.glassBorderTop, colors.glassBorderBottom))
    Column(
        modifier = modifier
            .shadow(if (colors.canvasBackground == Color.White) 16.dp else 6.dp, shape)
            .clip(shape)
            .background(if (glassStyle == GlassStyle.LIQUID_GLASS) colors.glassSurface else colors.secondaryGroupedBg.copy(alpha = 0.96f))
            .border(if (glassStyle == GlassStyle.LIQUID_GLASS) 1.dp else 0.6.dp, borderBrush, shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun AppleIos26LiquidDock(selectedTab: PrismTab, glassStyle: GlassStyle, onSelectTab: (PrismTab) -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalPrismColors.current
    val tabs = PrismTab.entries
    var dockWidthPx by remember { mutableFloatStateOf(0f) }
    var isHolding by remember { mutableStateOf(false) }
    var dragX by remember { mutableFloatStateOf(0f) }
    val slotWidth = if (dockWidthPx > 0f) dockWidthPx / tabs.size else 0f
    val targetX = if (isHolding && slotWidth > 0f) (dragX - slotWidth / 2f).coerceIn(0f, dockWidthPx - slotWidth) else tabs.indexOf(selectedTab).coerceAtLeast(0) * slotWidth
    val animatedX by animateFloatAsState(targetX, spring(0.72f, Spring.StiffnessMediumLow), label = "lx")
    val lensScale by animateFloatAsState(if (isHolding && glassStyle == GlassStyle.LIQUID_GLASS) 1.26f else 1f, spring(0.55f, Spring.StiffnessLow), label = "ls")
    val lensBorder = if (isHolding && glassStyle == GlassStyle.LIQUID_GLASS) Brush.sweepGradient(listOf(Color.White, Color(0xFF00E5FF), Color(0xFF7C4DFF), Color(0xFFFFB300), Color.White)) else Brush.verticalGradient(listOf(colors.glassBorderTop, colors.glassBorderBottom))

    PrismGlassSurface(glassStyle, modifier.fillMaxWidth(), 36.dp, 5.dp) {
        Box(modifier = Modifier.fillMaxWidth().onSizeChanged { dockWidthPx = it.width.toFloat() }.pointerInput(tabs) {
            detectDragGestures(onDragStart = { isHolding = true; dragX = it.x }, onDrag = { c, _ -> dragX = c.position.x; if (slotWidth > 0f) { val i = (dragX / slotWidth).toInt().coerceIn(0, tabs.lastIndex); if (tabs[i] != selectedTab) onSelectTab(tabs[i]) } }, onDragEnd = { isHolding = false }, onDragCancel = { isHolding = false })
        }) {
            if (slotWidth > 0f) {
                Box(modifier = Modifier.offset { IntOffset(animatedX.roundToInt(), 0) }.width(with(LocalDensity.current) { slotWidth.toDp() }).height(54.dp).graphicsLayer { scaleX = lensScale; scaleY = lensScale }.clip(RoundedCornerShape(30.dp)).background(if (isHolding && glassStyle == GlassStyle.LIQUID_GLASS) colors.glassLensTint.copy(0.35f) else colors.primaryText.copy(0.07f)).border(if (isHolding && glassStyle == GlassStyle.LIQUID_GLASS) 1.6.dp else 0.8.dp, lensBorder, RoundedCornerShape(30.dp)))
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                tabs.forEachIndexed { idx, tab ->
                    val sel = selectedTab == tab
                    val pop by animateFloatAsState(if (sel && isHolding) 1.18f else 1f, spring(Spring.DampingRatioMediumBouncy), label = "pop")
                    Column(modifier = Modifier.weight(1f).height(54.dp).graphicsLayer { scaleX = pop; scaleY = pop }.pointerInput(tab) { detectTapGestures(onPress = { isHolding = true; dragX = (idx + 0.5f) * slotWidth; tryAwaitRelease(); isHolding = false }, onTap = { onSelectTab(tab) }) }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(tab.icon, tab.label, tint = if (sel) colors.appleBlue else colors.primaryText.copy(0.82f), modifier = Modifier.size(22.dp))
                        Spacer(Modifier.height(2.dp))
                        Text(tab.label, fontSize = 10.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium, color = if (sel) colors.appleBlue else colors.primaryText.copy(0.82f), maxLines = 1)
                    }
                }
            }
        }
    }
}
