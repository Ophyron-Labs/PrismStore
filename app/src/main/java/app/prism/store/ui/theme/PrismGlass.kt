package app.prism.store.ui.theme

import android.os.Build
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
import dev.chrisbanes.haze.HazeState

@Composable
fun PrismGlassCard(
    hazeState: HazeState,
    glassStyle: GlassStyle,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    contentPadding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalPrismColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) {
            if (glassStyle == GlassStyle.LIQUID_GLASS) 0.965f else 0.988f
        } else 1f,
        animationSpec = if (glassStyle == GlassStyle.LIQUID_GLASS) {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        } else {
            tween(durationMillis = 140)
        },
        label = "prism_card_scale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "liquid_sheen")
    val sheenX by infiniteTransition.animateFloat(
        initialValue = -150f,
        targetValue = 850f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sheen_x"
    )

    val borderBrush = if (glassStyle == GlassStyle.LIQUID_GLASS) {
        Brush.linearGradient(
            colors = listOf(colors.specularRimStart, colors.specularRimEnd, colors.specularRimStart.copy(alpha = 0.5f))
        )
    } else {
        Brush.linearGradient(
            colors = listOf(colors.specularRimStart.copy(alpha = 0.45f), colors.specularRimEnd)
        )
    }

    val surfaceFill = if (glassStyle == GlassStyle.LIQUID_GLASS) {
        colors.glassTint.copy(alpha = 0.78f)
    } else {
        colors.glassBlurContainer.copy(alpha = 0.92f)
    }

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (colors.canvasBackground == Color(0xFFF6F7F9)) 8.dp else 2.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.08f),
                spotColor = Color.Black.copy(alpha = 0.10f)
            )
            .clip(shape)
            .background(surfaceFill)
            .drawWithContent {
                drawContent()
                if (glassStyle == GlassStyle.LIQUID_GLASS) {
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.22f),
                                Color.Transparent
                            ),
                            start = Offset(sheenX, 0f),
                            end = Offset(sheenX + 300f, size.height * 0.65f)
                        )
                    )
                }
            }
            .border(
                width = if (glassStyle == GlassStyle.LIQUID_GLASS) 1.3.dp else 0.8.dp,
                brush = borderBrush,
                shape = shape
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            )
            .padding(contentPadding),
        content = content
    )
}
