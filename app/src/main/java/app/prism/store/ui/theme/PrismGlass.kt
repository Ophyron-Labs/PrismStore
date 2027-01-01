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
fun PrismFrostedSurface(modifier: Modifier = Modifier, cornerRadius: Dp = 26.dp, contentPadding: Dp = 0.dp, content: @Composable ColumnScope.() -> Unit) {
    val colors = LocalPrismColors.current
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .shadow(if (colors.canvasBackground == Color.White) 10.dp else 4.dp, shape)
            .clip(shape)
            .background(colors.frostedSurface)
            .border(0.6.dp, colors.frostedBorder, shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun AppleFrostedDock(selectedTab: PrismTab, onSelectTab: (PrismTab) -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalPrismColors.current
    val mainTabs = listOf(PrismTab.HOME, PrismTab.APPS, PrismTab.ORBIT, PrismTab.UPDATES)
    var dockWidthPx by remember { mutableFloatStateOf(0f) }
    var isHolding by remember { mutableStateOf(false) }
    var dragX by remember { mutableFloatStateOf(0f) }
    val activeIdx = mainTabs.indexOf(selectedTab).coerceAtLeast(0)
    val slotWidth = if (dockWidthPx > 0f) dockWidthPx / mainTabs.size else 0f
    val targetX = if (isHolding && slotWidth > 0f) (dragX - slotWidth / 2f).coerceIn(0f, dockWidthPx - slotWidth) else activeIdx * slotWidth
    val animatedX by animateFloatAsState(targetX, spring(0.78f, Spring.StiffnessMedium), label = "fx")

    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        PrismFrostedSurface(Modifier.weight(1f), 28.dp, 4.dp) {
            Box(modifier = Modifier.fillMaxWidth().onSizeChanged { dockWidthPx = it.width.toFloat() }.pointerInput(mainTabs) {
                detectDragGestures(onDragStart = { isHolding = true; dragX = it.x }, onDrag = { c, _ -> dragX = c.position.x; if (slotWidth > 0f) { val i = (dragX / slotWidth).toInt().coerceIn(0, mainTabs.lastIndex); if (mainTabs[i] != selectedTab) onSelectTab(mainTabs[i]) } }, onDragEnd = { isHolding = false }, onDragCancel = { isHolding = false })
            }) {
                if (selectedTab != PrismTab.SEARCH && slotWidth > 0f) {
                    Box(modifier = Modifier.offset { IntOffset(animatedX.roundToInt(), 0) }.width(with(LocalDensity.current) { slotWidth.toDp() }).height(44.dp).clip(RoundedCornerShape(24.dp)).background(colors.primaryText.copy(0.08f)))
                }
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    mainTabs.forEachIndexed { idx, tab ->
                        val sel = selectedTab == tab
                        Column(modifier = Modifier.weight(1f).height(44.dp).pointerInput(tab) { detectTapGestures(onPress = { isHolding = true; dragX = (idx + 0.5f) * slotWidth; tryAwaitRelease(); isHolding = false }, onTap = { onSelectTab(tab) }) }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Icon(tab.icon, tab.label, tint = if (sel) colors.appleBlue else colors.primaryText.copy(0.75f), modifier = Modifier.size(19.dp))
                            Text(tab.label, fontSize = 9.5.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium, color = if (sel) colors.appleBlue else colors.primaryText.copy(0.75f), maxLines = 1)
                        }
                    }
                }
            }
        }
        val searchSel = selectedTab == PrismTab.SEARCH
        PrismFrostedSurface(Modifier.size(52.dp).clip(CircleShape).clickable { onSelectTab(PrismTab.SEARCH) }, 26.dp, 0.dp) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Search, "Search", tint = if (searchSel) colors.appleBlue else colors.primaryText, modifier = Modifier.size(21.dp))
            }
        }
    }
}
