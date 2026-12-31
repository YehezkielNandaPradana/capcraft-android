package io.github.artcraftandroid.capcraft.ui.common

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.artcraftandroid.capcraft.ui.GlassShapes
import io.github.artcraftandroid.capcraft.ui.Palette
import io.github.artcraftandroid.capcraft.ui.Type
import kotlinx.coroutines.delay

/**
 * An iOS action sheet: a floating glass card of grouped actions, and Batal in
 * a capsule of its own below it.
 */
@Composable
fun ActionSheet(
    title: String? = null,
    body: String? = null,
    actions: List<Pair<String, () -> Unit>>,
    destructive: Set<String> = emptySet(),
    onDismiss: () -> Unit,
) {
    val shown = remember { MutableTransitionState(false).apply { targetState = true } }
    val dim by androidx.compose.animation.core.animateFloatAsState(
        if (shown.targetState) 1f else 0f, glassSpring(), label = "sheet-dim",
    )
    BackHandler(onBack = onDismiss)
    Box(
        Modifier
            .fillMaxSize()
            .background(Palette.Scrim.copy(alpha = Palette.Scrim.alpha * dim))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter,
    ) {
        AnimatedVisibility(
            visibleState = shown,
            enter = slideInVertically(glassSpring()) { it } + fadeIn(glassSpring()),
            exit = slideOutVertically(glassSpring()) { it } + fadeOut(glassSpring()),
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                    .navigationBarsPadding()
                    .padding(horizontal = 10.dp)
                    .padding(bottom = 10.dp),
            ) {
                Column(Modifier.fillMaxWidth().glassSheet(GlassShapes.Card)) {
                    if (title != null || body != null) {
                        Column(
                            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            title?.let { Text(it, style = Type.Footnote.copy(fontWeight = FontWeight.SemiBold), maxLines = 1) }
                            body?.let {
                                Spacer(Modifier.height(4.dp))
                                Text(it, style = Type.Footnote, textAlign = TextAlign.Center)
                            }
                        }
                        Divider(Modifier.padding(horizontal = 16.dp))
                    }
                    actions.forEachIndexed { index, (label, action) ->
                        if (index > 0) Divider(Modifier.padding(horizontal = 16.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .pressClickable(pressedScale = 0.98f) { onDismiss(); action() }
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                label,
                                style = Type.Body.copy(
                                    fontSize = Type.Headline.fontSize,
                                    color = if (label in destructive) Palette.Danger else Palette.AccentOnDark,
                                ),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .glass(GlassShapes.Card, tint = Palette.GlassSheet)
                        .pressClickable(pressedScale = 0.98f, onClick = onDismiss)
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Batal", style = Type.Headline.copy(color = Palette.AccentOnDark))
                }
            }
        }
    }
}

@Composable
fun Divider(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(0.5.dp).background(Palette.Divider))
}

/** A centred iOS alert: a glass card, the message, then Batal / [confirm] capsules. */
@Composable
fun ConfirmDialog(
    text: String,
    confirm: String,
    destructive: Boolean = false,
    onDismiss: () -> Unit,
    content: (@Composable () -> Unit)? = null,
    onConfirm: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        val shown = remember { MutableTransitionState(false).apply { targetState = true } }
        AnimatedVisibility(
            visibleState = shown,
            enter = scaleIn(glassSpring(), initialScale = 0.92f) + fadeIn(glassSpring()),
            exit = fadeOut(glassSpring()),
        ) {
        Column(
            Modifier
                .widthIn(max = 320.dp)
                .glassSheet(GlassShapes.Dialog)
                .padding(20.dp),
        ) {
            Text(
                text,
                style = Type.Headline.copy(textAlign = TextAlign.Center),
                modifier = Modifier.fillMaxWidth(),
            )
            content?.let {
                Spacer(Modifier.height(14.dp))
                it()
            }
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier
                        .weight(1f)
                        .glass(GlassShapes.Capsule, tint = Palette.GlassCard, elevation = 0.dp)
                        .pressClickable(onClick = onDismiss)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Batal", style = Type.BodyStrong.copy(color = Palette.Text))
                }
                Box(
                    Modifier
                        .weight(1f)
                        .glass(
                            GlassShapes.Capsule,
                            tint = if (destructive) Palette.Danger else Palette.Accent,
                            border = Palette.GlassBorder,
                            elevation = 0.dp,
                        )
                        .pressClickable(onClick = onConfirm)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(confirm, style = Type.BodyStrong.copy(color = Palette.OnAccent, fontWeight = FontWeight.SemiBold))
                }
            }
        }
        }
    }
}

/** A short glass capsule near the bottom of the screen that goes away by itself. */
@Composable
fun Toast(message: String?, bottom: androidx.compose.ui.unit.Dp = 120.dp, onGone: () -> Unit) {
    if (message == null) return
    LaunchedEffect(message) {
        delay(2200)
        onGone()
    }
    Box(Modifier.fillMaxSize().padding(bottom = bottom, start = 24.dp, end = 24.dp), contentAlignment = Alignment.BottomCenter) {
        AnimatedVisibility(
            visible = true,
            enter = slideInVertically(glassSpring()) { it / 2 } + fadeIn(glassSpring()),
            exit = slideOutVertically(glassSpring()) { it / 2 } + fadeOut(glassSpring()),
        ) {
            Box(
                Modifier
                    .glass(GlassShapes.Capsule, tint = Palette.GlassSheet)
                    .padding(horizontal = 18.dp, vertical = 11.dp),
            ) { Text(message, style = Type.BodyStrong, textAlign = TextAlign.Center) }
        }
    }
}
