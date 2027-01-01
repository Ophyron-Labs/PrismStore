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
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeChild
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials

@OptIn(ExperimentalHazeMaterialsApi::class)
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

    // Fluid spring bounce for Liquid Glass vs smooth scale for Frosted Glass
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

    // Subtle specular reflection sweep for Liquid Glass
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
            colors = listOf(colors.specularRimStart, colors.specularRimEnd, colors.specularRimStart.copy(alpha = 0.4f))
        )
    } else {
        Brush.linearGradient(
            colors = listOf(colors.specularRimStart.copy(alpha = 0.5f), colors.specularRimEnd)
        )
    }

    val surfaceFill = if (glassStyle == GlassStyle.LIQUID_GLASS) {
        colors.glassTint.copy(alpha = colors.glassTint.alpha * 0.72f)
    } else {
        colors.glassTint
    }

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (colors.canvasBackground == Color(0xFFF6F7F9)) 6.dp else 0.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.06f),
                spotColor = Color.Black.copy(alpha = 0.08f)
            )
            .clip(shape)
            .hazeChild(
                state = hazeState,
                style = HazeMaterials.ultraThin(containerColor = colors.glassBlurContainer)
            )
            .background(surfaceFill)
            .drawWithContent {
                drawContent()
                if (glassStyle == GlassStyle.LIQUID_GLASS) {
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            start = Offset(sheenX, 0f),
                            end = Offset(sheenX + 300f, size.height * 0.65f)
                        )
                    )
                }
            }
            .border(
                width = if (glassStyle == GlassStyle.LIQUID_GLASS) 1.2.dp else 0.8.dp,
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
