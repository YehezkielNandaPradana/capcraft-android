package io.github.artcraftandroid.capcraft.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * CapCraft's palette, iOS Liquid Glass edition: a calm black editor, layered
 * translucent glass surfaces with hairline edges, and one solid blue accent.
 * Timeline clip colours stay functional coding, not chrome.
 */
object Palette {
    val Black = Color(0xFF000000)
    /** The editor's chrome: top bar, timeline and dock. */
    val Chrome = Color(0xFF0A0A0C)
    /** Panels and sheets over the editor (iOS grouped background, dark). */
    val Panel = Color(0xFF1C1C1E)
    /** Cards and raised rows (iOS secondary grouped background, dark). */
    val Card = Color(0xFF2C2C2E)
    val CardPressed = Color(0xFF3A3A3C)
    val Divider = Color(0xFF38383A)
    /** The one accent: iOS system blue. */
    val Accent = Color(0xFF007AFF)
    /** System blue as iOS draws it on dark glass: a touch brighter. */
    val AccentOnDark = Color(0xFF0A84FF)
    /** Words on the accent: the Export button's white ink. */
    val OnAccent = Color(0xFFFFFFFF)
    /** The editor's top part: top bar, preview surround and play bar. */
    val EditorTop = Color(0xFF000000)
    /** The timeline and the bottom bar under it. */
    val Timeline = Color(0xFF101012)
    /** The bottom bar while a clip is selected, and the panels: frosted glass. */
    val DockSelected = Color(0xF21C1C1E)
    /** The back button of a bottom bar level. */
    val DockBack = Color(0xFF3A3A3C)
    /** Labels and icons in the bottom bar. */
    val DockText = Color(0xFFE8E8EA)
    /** The resolution chip in the top bar. */
    val Chip = Color(0xFF2C2C2E)
    /** The "add audio" / "add text" rows and their tiles. */
    val HintRow = Color(0xFF2C2C2E)
    val HintIcon = Color(0xFF8E8E93)
    val Text = Color(0xFFFFFFFF)
    /** iOS secondary label on dark. */
    val TextSecondary = Color(0xFF98989F)
    /** iOS tertiary label on dark. */
    val TextTertiary = Color(0xFF636366)
    val Disabled = Color(0xFF48484A)
    val Danger = Color(0xFFFF453A)

    // ── Liquid Glass material ──
    /** A floating glass bar or dock: dark, translucent, over whatever scrolls under it. */
    val Glass = Color(0xD91C1C1E)
    /** A glass sheet: nearer opaque, so dense controls stay readable. */
    val GlassSheet = Color(0xF21C1C1E)
    /** A glass card or grouped row inside a sheet. */
    val GlassCard = Color(0xFF2C2C2E)
    /** The hairline edge that catches light around a glass surface. */
    val GlassBorder = Color(0x33FFFFFF)
    /** The brighter top edge of a glass surface. */
    val GlassHighlight = Color(0x26FFFFFF)
    /** A selected capsule inside a glass bar. */
    val GlassSelected = Color(0xFF3A3A3C)
    /** The dim behind a sheet or dialog. */
    val Scrim = Color(0x66000000)

    /** Timeline clip colours by row. */
    val TextClip = Color(0xFFE67300)
    /** Captions, a lighter amber than titles. */
    val CaptionClip = Color(0xFFDA9208)
    val EffectClip = Color(0xFF7E61EE)
    val FilterClip = Color(0xFFE36BBF)
    val StickerClip = Color(0xFFDCB108)
    val AudioClip = Color(0xFF2A5256)
    /** Beat marks on sound clips. */
    val Beat = Color(0xFFFFD60A)
    val AudioWave = Color(0xFF00B2C2)
    val OverlayClip = Color(0xFF2B2B2B)
}

/**
 * The type scale, following iOS text styles at their usual sizes. The system
 * font carries it; no bundled face.
 */
object Type {
    /** iOS large title. */
    val LargeTitle = TextStyle(color = Palette.Text, fontSize = 34.sp, lineHeight = 41.sp, fontWeight = FontWeight.Bold)
    /** iOS title 2. */
    val Title2 = TextStyle(color = Palette.Text, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
    /** iOS title 3. */
    val Title3 = TextStyle(color = Palette.Text, fontSize = 20.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold)
    /** iOS headline. */
    val Headline = TextStyle(color = Palette.Text, fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
    val Title = Headline
    /** iOS body, a step down for dense editor panels. */
    val Body = TextStyle(color = Palette.Text, fontSize = 15.sp, lineHeight = 20.sp)
    val BodyStrong = TextStyle(color = Palette.Text, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
    /** iOS subheadline. */
    val Subhead = TextStyle(color = Palette.Text, fontSize = 15.sp, lineHeight = 20.sp)
    /** iOS footnote. */
    val Footnote = TextStyle(color = Palette.TextSecondary, fontSize = 13.sp, lineHeight = 18.sp)
    /** iOS caption. */
    val Caption = TextStyle(color = Palette.TextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
    val Small = Caption
    val Tiny = TextStyle(color = Palette.TextSecondary, fontSize = 11.sp, lineHeight = 13.sp)
    val DockLabel = TextStyle(color = Palette.Text, fontSize = 10.sp, lineHeight = 12.sp)
}

/** Continuous-feeling corners, large where iOS is large. */
object GlassShapes {
    val Sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val Card = RoundedCornerShape(20.dp)
    val Tile = RoundedCornerShape(16.dp)
    val Capsule = RoundedCornerShape(percent = 50)
    val Bar = RoundedCornerShape(32.dp)
    val Dialog = RoundedCornerShape(28.dp)
}

@Composable
fun CapCraftTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Palette.Accent,
            onPrimary = Palette.OnAccent,
            background = Palette.Black,
            surface = Palette.Panel,
            surfaceVariant = Palette.Card,
            surfaceContainer = Palette.Panel,
            surfaceContainerHigh = Palette.Card,
            surfaceContainerHighest = Palette.CardPressed,
            outline = Palette.Divider,
            outlineVariant = Palette.Divider,
            onSurface = Palette.Text,
            onSurfaceVariant = Palette.TextSecondary,
            onBackground = Palette.Text,
            error = Palette.Danger,
        ),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(10.dp),
            small = RoundedCornerShape(14.dp),
            medium = RoundedCornerShape(20.dp),
            large = RoundedCornerShape(28.dp),
            extraLarge = RoundedCornerShape(32.dp),
        ),
        content = content,
    )
}
