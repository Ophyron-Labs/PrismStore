package app.prism.store.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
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
            .border(if (glassStyle == GlassStyle.LIQUID_GLASS) 1.dp else 0.5.dp, borderBrush, shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun AppleIos26LiquidDock(selectedTab: PrismTab, glassStyle: GlassStyle, onSelectTab: (PrismTab) -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalPrismColors.current
    val mainTabs = listOf(PrismTab.TODAY, PrismTab.APPS, PrismTab.ORBIT, PrismTab.UPDATES)
    var dockWidthPx by remember { mutableFloatStateOf(0f) }
    var isHolding by remember { mutableStateOf(false) }
    var dragX by remember { mutableFloatStateOf(0f) }
    val activeIdx = mainTabs.indexOf(selectedTab).coerceAtLeast(0)
    val slotWidth = if (dockWidthPx > 0f) dockWidthPx / mainTabs.size else 0f
    val targetX = if (isHolding && slotWidth > 0f) (dragX - slotWidth / 2f).coerceIn(0f, dockWidthPx - slotWidth) else activeIdx * slotWidth
    val animatedX by animateFloatAsState(targetX, spring(0.72f, Spring.StiffnessMediumLow), label = "lx")
    val lensScale by animateFloatAsState(if (isHolding && glassStyle == GlassStyle.LIQUID_GLASS) 1.24f else 1f, spring(0.55f, Spring.StiffnessLow), label = "ls")
    val lensBorder = if (isHolding && glassStyle == GlassStyle.LIQUID_GLASS) Brush.sweepGradient(listOf(Color.White, Color(0xFF00E5FF), Color(0xFF7C4DFF), Color(0xFFFFB300), Color.White)) else Brush.verticalGradient(listOf(colors.glassBorderTop, colors.glassBorderBottom))

    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        PrismGlassSurface(glassStyle, Modifier.weight(1f), 34.dp, 5.dp) {
            Box(modifier = Modifier.fillMaxWidth().onSizeChanged { dockWidthPx = it.width.toFloat() }.pointerInput(mainTabs) {
                detectDragGestures(onDragStart = { isHolding = true; dragX = it.x }, onDrag = { c, _ -> dragX = c.position.x; if (slotWidth > 0f) { val i = (dragX / slotWidth).toInt().coerceIn(0, mainTabs.lastIndex); if (mainTabs[i] != selectedTab) onSelectTab(mainTabs[i]) } }, onDragEnd = { isHolding = false }, onDragCancel = { isHolding = false })
            }) {
                if (selectedTab != PrismTab.SEARCH && slotWidth > 0f) {
                    Box(modifier = Modifier.offset { IntOffset(animatedX.roundToInt(), 0) }.width(with(LocalDensity.current) { slotWidth.toDp() }).height(52.dp).graphicsLayer { scaleX = lensScale; scaleY = lensScale }.clip(RoundedCornerShape(28.dp)).background(if (isHolding && glassStyle == GlassStyle.LIQUID_GLASS) colors.glassLensTint.copy(0.35f) else colors.primaryText.copy(0.07f)).border(if (isHolding && glassStyle == GlassStyle.LIQUID_GLASS) 1.5.dp else 0.7.dp, lensBorder, RoundedCornerShape(28.dp)))
                }
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    mainTabs.forEachIndexed { idx, tab ->
                        val sel = selectedTab == tab
                        val pop by animateFloatAsState(if (sel && isHolding) 1.18f else 1f, spring(Spring.DampingRatioMediumBouncy), label = "pop")
                        Column(modifier = Modifier.weight(1f).height(52.dp).graphicsLayer { scaleX = pop; scaleY = pop }.pointerInput(tab) { detectTapGestures(onPress = { isHolding = true; dragX = (idx + 0.5f) * slotWidth; tryAwaitRelease(); isHolding = false }, onTap = { onSelectTab(tab) }) }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Icon(tab.icon, tab.label, tint = if (sel) colors.appleBlue else colors.primaryText.copy(0.82f), modifier = Modifier.size(21.dp))
                            Spacer(Modifier.height(2.dp))
                            Text(tab.label, fontSize = 10.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium, color = if (sel) colors.appleBlue else colors.primaryText.copy(0.82f), maxLines = 1)
                        }
                    }
                }
            }
        }
        val searchSel = selectedTab == PrismTab.SEARCH
        val orbScale by animateFloatAsState(if (searchSel) 1.08f else 1f, spring(Spring.DampingRatioMediumBouncy), label = "orb")
        PrismGlassSurface(glassStyle, Modifier.size(62.dp).graphicsLayer { scaleX = orbScale; scaleY = orbScale }.clip(CircleShape).clickable { onSelectTab(PrismTab.SEARCH) }, 31.dp, 0.dp) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Search, "Search", tint = if (searchSel) colors.appleBlue else colors.primaryText, modifier = Modifier.size(24.dp))
            }
        }
    }
}
