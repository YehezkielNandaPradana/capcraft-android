package io.github.artcraftandroid.capcraft.ui.common

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.artcraftandroid.capcraft.ui.GlassShapes
import io.github.artcraftandroid.capcraft.ui.Palette

/**
 * The Liquid Glass material, drawn with layered Compose surfaces only: a
 * translucent tint, a soft top highlight, a hairline edge and a diffuse
 * shadow. No render-effect blur, so it looks the same on every phone the
 * app runs on and costs nothing per frame.
 */
fun Modifier.glass(
    shape: Shape = GlassShapes.Card,
    tint: Color = Palette.Glass,
    border: Color = Palette.GlassBorder,
    elevation: Dp = 18.dp,
): Modifier = this
    .shadow(elevation, shape, clip = false)
    .clip(shape)
    .background(tint)
    .background(
        Brush.verticalGradient(
            listOf(Palette.GlassHighlight, Color.Transparent),
            startY = 0f,
            endY = 90f,
        ),
    )
    .border(0.5.dp, border, shape)

/** A glass sheet surface: near-opaque, large top corners. */
fun Modifier.glassSheet(shape: Shape = GlassShapes.Sheet): Modifier =
    glass(shape = shape, tint = Palette.GlassSheet, elevation = 24.dp)

/** A grouped card inside a sheet or page. */
fun Modifier.glassCard(shape: Shape = GlassShapes.Card): Modifier =
    glass(shape = shape, tint = Palette.GlassCard, elevation = 6.dp)

/** The little handle at the top of a sheet. */
@Composable
fun Grabber(modifier: Modifier = Modifier, color: Color = Palette.TextTertiary) {
    Box(
        modifier
            .size(width = 36.dp, height = 5.dp)
            .clip(RoundedCornerShape(percent = 50))
            .background(color.copy(alpha = 0.55f)),
    )
}

/**
 * The iOS press feel: the surface dips a little under the finger and springs
 * back. Pair with the same [InteractionSource] the clickable uses.
 */
@Composable
fun Modifier.pressScale(interaction: InteractionSource, pressedScale: Float = 0.96f): Modifier {
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "press-scale",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** A tap target with the iOS press dip and no ripple: the one way buttons answer a finger. */
@Composable
fun Modifier.pressClickable(enabled: Boolean = true, pressedScale: Float = 0.94f, onClick: () -> Unit): Modifier {
    val interaction = remember { MutableInteractionSource() }
    return this
        .pressScale(interaction, pressedScale)
        .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick)
}

/** The spring the sheets and bars move with: one spec, so every surface settles the same way. */
fun <T> glassSpring() = spring<T>(
    dampingRatio = 0.86f,
    stiffness = Spring.StiffnessMediumLow,
)
