package app.prism.store.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun PrismGlassSurface(
    glassStyle: GlassStyle,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    contentPadding: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalPrismColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) (if (glassStyle == GlassStyle.LIQUID_GLASS) 0.97f else 0.99f) else 1f,
        animationSpec = if (glassStyle == GlassStyle.LIQUID_GLASS) {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        } else tween(140),
        label = "ios_spring"
    )

    val infinite = rememberInfiniteTransition(label = "liquid_glint")
    val glintX by infinite.animateFloat(
        initialValue = -120f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(tween(4800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glint"
    )

    val borderBrush = Brush.linearGradient(
        colors = if (glassStyle == GlassStyle.LIQUID_GLASS) {
            listOf(colors.glassBorderTop, colors.glassBorderBottom, colors.glassBorderTop.copy(alpha = 0.6f))
        } else {
            listOf(colors.glassBorderTop.copy(alpha = 0.5f), colors.glassBorderBottom)
        }
    )

    Column(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(
                elevation = if (colors.canvasBackground == Color.White) 12.dp else 4.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.10f),
                spotColor = Color.Black.copy(alpha = 0.12f)
            )
            .clip(shape)
            .background(if (glassStyle == GlassStyle.LIQUID_GLASS) colors.glassSurface else colors.secondaryGroupedBg.copy(alpha = 0.94f))
            .drawWithContent {
                drawContent()
                if (glassStyle == GlassStyle.LIQUID_GLASS) {
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.White.copy(alpha = 0.25f), Color.Transparent),
                            start = Offset(glintX, 0f),
                            end = Offset(glintX + 280f, size.height * 0.7f)
                        )
                    )
                }
            }
            .border(if (glassStyle == GlassStyle.LIQUID_GLASS) 1.2.dp else 0.7.dp, borderBrush, shape)
            .then(if (onClick != null) Modifier.clickable(interactionSource = interactionSource, indication = null, onClick = onClick) else Modifier)
            .padding(contentPadding),
        content = content
    )
}
