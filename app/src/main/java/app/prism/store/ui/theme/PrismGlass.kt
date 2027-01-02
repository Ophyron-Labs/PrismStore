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
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeChild
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import kotlin.math.roundToInt

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun PrismFrostedSurface(
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    cornerRadius: Dp = 32.dp,
    contentPadding: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalPrismColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val rimBrush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.90f), colors.frostedBorder))

    Column(
        modifier = modifier
            .shadow(if (colors.canvasBackground == Color.White) 12.dp else 5.dp, shape, ambientColor = Color.Black.copy(0.08f), spotColor = Color.Black.copy(0.12f))
            .clip(shape)
            .then(
                if (hazeState != null) {
                    Modifier.hazeChild(state = hazeState, style = HazeMaterials.ultraThin(containerColor = colors.frostedSurface))
                } else {
                    Modifier.background(colors.frostedSurface)
                }
            )
            .background(colors.frostedSurface.copy(alpha = 0.65f))
            .border(0.8.dp, rimBrush, shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun AppleFrostedDock(
    selectedTab: PrismTab,
    hazeState: HazeState,
    onSelectTab: (PrismTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPrismColors.current
    val tabs = PrismTab.entries
    var dockWidthPx by remember { mutableFloatStateOf(0f) }
    var isHolding by remember { mutableStateOf(false) }
    var dragX by remember { mutableFloatStateOf(0f) }
    val activeIdx = tabs.indexOf(selectedTab).coerceAtLeast(0)
    val slotWidth = if (dockWidthPx > 0f) dockWidthPx / tabs.size else 0f
    val targetX = if (isHolding && slotWidth > 0f) (dragX - slotWidth / 2f).coerceIn(0f, dockWidthPx - slotWidth) else activeIdx * slotWidth
    val animatedX by animateFloatAsState(targetX, spring(0.82f, Spring.StiffnessMedium), label = "fx")
    val pillScale by animateFloatAsState(if (isHolding) 1.07f else 1f, spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMedium), label = "ps")

    PrismFrostedSurface(modifier = modifier.fillMaxWidth(), hazeState = hazeState, cornerRadius = 34.dp, contentPadding = 5.dp) {
        Box(modifier = Modifier.fillMaxWidth().onSizeChanged { dockWidthPx = it.width.toFloat() }.pointerInput(tabs) {
            detectDragGestures(
                onDragStart = { isHolding = true; dragX = it.x },
                onDrag = { c, _ -> dragX = c.position.x; if (slotWidth > 0f) { val i = (dragX / slotWidth).toInt().coerceIn(0, tabs.lastIndex); if (tabs[i] != selectedTab) onSelectTab(tabs[i]) } },
                onDragEnd = { isHolding = false },
                onDragCancel = { isHolding = false }
            )
        }) {
            if (slotWidth > 0f) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(animatedX.roundToInt(), 0) }
                        .width(with(LocalDensity.current) { slotWidth.toDp() })
                        .height(50.dp)
                        .graphicsLayer { scaleX = pillScale; scaleY = pillScale }
                        .clip(RoundedCornerShape(28.dp))
                        .background(if (colors.canvasBackground == Color.White) Color(0xFFE5E5EA).copy(alpha = 0.78f) else Color.White.copy(alpha = 0.16f))
                        .border(0.6.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(28.dp))
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                tabs.forEachIndexed { idx, tab ->
                    val sel = selectedTab == tab
                    Column(
                        modifier = Modifier.weight(1f).height(50.dp).pointerInput(tab) {
                            detectTapGestures(
                                onPress = { isHolding = true; dragX = (idx + 0.5f) * slotWidth; tryAwaitRelease(); isHolding = false },
                                onTap = { onSelectTab(tab) }
                            )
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
