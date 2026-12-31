package io.github.artcraftandroid.capcraft.ui.editor.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.artcraftandroid.capcraft.ui.Glyph
import io.github.artcraftandroid.capcraft.ui.LucideIcons
import io.github.artcraftandroid.capcraft.ui.Palette
import io.github.artcraftandroid.capcraft.ui.Type
import io.github.artcraftandroid.capcraft.ui.editor.EditorViewModel
import kotlin.math.abs
import org.json.JSONArray
import org.json.JSONObject

/** One keyable property of a clip, as the engine names it. */
private class KeyProp(val id: String, val label: String, val base: (JSONObject, Double) -> Double)

private val KEY_PROPS = listOf(
    KeyProp("offsetX", "Posisi X") { json, _ -> json.optDouble("offsetX", 0.0) },
    KeyProp("offsetY", "Posisi Y") { json, _ -> json.optDouble("offsetY", 0.0) },
    KeyProp("scale", "Skala") { json, _ -> json.optDouble("scale", 1.0) },
    KeyProp("rotation", "Rotasi") { json, _ -> json.optDouble("rotation", 0.0) },
    KeyProp("opacity", "Opasitas") { json, _ -> json.optDouble("opacity", 1.0) },
    KeyProp("volume", "Volume") { _, volume -> volume },
)

/** Two keys this close (as fractions of the clip) are one moment. */
private const val NEAR = 0.002

/**
 * Keyframes per property, the Alight Motion way: a diamond puts a key at the
 * playhead holding the value the clip shows there (or takes the key there
 * off), the chevrons jump between keys, and the bin clears a property.
 * Values are then shaped with Dasar/Opasitas/Volume and eased in Grafik;
 * the engine plays the same keys in preview and export.
 */
@Composable
fun KeyframesPanel(vm: EditorViewModel) {
    val clip = vm.selectedClip ?: run { vm.panel = null; return }
    val json = remember(clip.json) { vm.clipJson(clip.id) ?: JSONObject() }
    val keys: JSONArray = remember(clip.json) { json.optJSONArray("keys") ?: JSONArray() }
    val at = ((vm.playhead - clip.startUs).toDouble() / clip.durationUs.coerceAtLeast(1)).coerceIn(0.0, 1.0)
    val props = when {
        clip.kind == "audio" -> KEY_PROPS.filter { it.id == "volume" }
        clip.audible -> KEY_PROPS
        else -> KEY_PROPS.filter { it.id != "volume" }
    }

    fun keysOf(prop: String): List<JSONObject> =
        (0 until keys.length()).map { keys.getJSONObject(it) }
            .filter { it.optString("property") == prop }
            .sortedBy { it.optDouble("at") }

    PanelFrame("Keyframe", vm, height = 330.dp) {
        Column(
            Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                "Geser playhead, ketuk berlian untuk pasang keyframe di situ. Nilainya diatur di Dasar, kurvanya di Grafik.",
                style = Type.Footnote,
                modifier = Modifier.padding(bottom = 4.dp),
            )
            props.forEach { prop ->
                val mine = keysOf(prop.id)
                val here = mine.firstOrNull { abs(it.optDouble("at") - at) <= NEAR }
                val prev = mine.lastOrNull { it.optDouble("at") < at - NEAR }
                val next = mine.firstOrNull { it.optDouble("at") > at + NEAR }
                Row(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Palette.GlassCard)
                        .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(prop.label, style = Type.Body.copy(fontSize = 15.sp))
                        Text(
                            when {
                                mine.isEmpty() -> "Belum ada keyframe"
                                here != null -> "${mine.size} keyframe · di playhead"
                                else -> "${mine.size} keyframe"
                            },
                            style = Type.Caption,
                        )
                    }
                    KeyButton(
                        icon = LucideIcons.ChevronLeft,
                        enabled = prev != null,
                        description = "Keyframe sebelumnya",
                    ) {
                        prev?.let { vm.scrub(clip.startUs + (it.optDouble("at") * clip.durationUs).toLong()) }
                    }
                    // the diamond: filled blue on a key, hollow off one
                    Box(
                        Modifier.size(42.dp)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(if (here != null) Palette.Accent else Palette.CardPressed)
                            .clickable {
                                if (here != null) {
                                    vm.command(
                                        JSONObject().put("op", "clearClipKey").put("clipId", clip.id)
                                            .put("property", prop.id).put("at", here.optDouble("at")),
                                    )
                                } else {
                                    val value = valueAt(mine, at, prop.base(json, clip.volume))
                                    vm.command(
                                        JSONObject().put("op", "setClipKey").put("clipId", clip.id)
                                            .put("property", prop.id).put("at", at).put("value", value),
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Glyph(
                            LucideIcons.Diamond,
                            if (here != null) Palette.OnAccent else Palette.DockText,
                            size = 19.dp,
                            description = if (here != null) "Hapus keyframe di playhead" else "Pasang keyframe di playhead",
                        )
                    }
                    KeyButton(
                        icon = LucideIcons.ChevronRight,
                        enabled = next != null,
                        description = "Keyframe berikutnya",
                    ) {
                        next?.let { vm.scrub(clip.startUs + (it.optDouble("at") * clip.durationUs).toLong()) }
                    }
                    KeyButton(
                        icon = LucideIcons.Trash2,
                        enabled = mine.isNotEmpty(),
                        description = "Hapus semua keyframe ${prop.label}",
                    ) {
                        vm.command(
                            JSONObject().put("op", "clearClipKeys").put("clipId", clip.id).put("property", prop.id),
                        )
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(percent = 50)).background(Palette.GlassCard)
                        .clickable { vm.panel = io.github.artcraftandroid.capcraft.ui.editor.Panel.Basic }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) { Text("Atur nilai (Dasar)", style = Type.Body.copy(fontSize = 14.sp)) }
                val graphsOn = clip.keysUs.distinct().size >= 2
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(percent = 50))
                        .background(if (graphsOn) Palette.Accent else Palette.GlassCard)
                        .clickable(enabled = graphsOn) { vm.panel = io.github.artcraftandroid.capcraft.ui.editor.Panel.Graphs }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "Kurva (Grafik)",
                        style = Type.Body.copy(
                            fontSize = 14.sp,
                            color = if (graphsOn) Palette.OnAccent else Palette.TextTertiary,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun KeyButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    description: String,
    onClick: () -> Unit,
) {
    Box(
        Modifier.size(38.dp).clip(RoundedCornerShape(percent = 50))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Glyph(icon, if (enabled) Palette.DockText else Palette.Disabled, size = 19.dp, description = description)
    }
    Spacer(Modifier.width(2.dp))
}

/** The value [keys] show at [at], eased as the engine eases it; [base] with no keys. */
private fun valueAt(keys: List<JSONObject>, at: Double, base: Double): Double {
    if (keys.isEmpty()) return base
    val first = keys.first()
    if (at <= first.optDouble("at")) return first.optDouble("value", base)
    for (i in 0 until keys.size - 1) {
        val a = keys[i]
        val b = keys[i + 1]
        val aAt = a.optDouble("at")
        val bAt = b.optDouble("at")
        if (at <= bAt) {
            if (bAt <= aAt) return b.optDouble("value", base)
            val t = easeOf(b).let { e -> bezierY(e[0], e[1], e[2], e[3], (at - aAt) / (bAt - aAt)) }
            return a.optDouble("value", base) + (b.optDouble("value", base) - a.optDouble("value", base)) * t
        }
    }
    return keys.last().optDouble("value", base)
}

private fun easeOf(key: JSONObject): DoubleArray {
    key.optJSONArray("ease")?.let { a -> if (a.length() == 4) return DoubleArray(4) { a.optDouble(it) } }
    return when (key.optString("ease")) {
        "in" -> doubleArrayOf(0.42, 0.0, 1.0, 1.0)
        "out" -> doubleArrayOf(0.0, 0.0, 0.58, 1.0)
        "inOut" -> doubleArrayOf(0.42, 0.0, 0.58, 1.0)
        else -> doubleArrayOf(0.0, 0.0, 1.0, 1.0)
    }
}

/** CSS cubic-bezier y at x, solved the way concat-core's Ease::apply solves it. */
private fun bezierY(x1: Double, y1: Double, x2: Double, y2: Double, x: Double): Double {
    fun axis(p1: Double, p2: Double, t: Double): Double {
        val u = 1.0 - t
        return 3.0 * u * u * t * p1 + 3.0 * u * t * t * p2 + t * t * t
    }
    val target = x.coerceIn(0.0, 1.0)
    var lo = 0.0
    var hi = 1.0
    var t = target
    repeat(32) {
        val at = axis(x1, x2, t)
        if (abs(at - target) < 1e-7) return axis(y1, y2, t)
        if (at > target) hi = t else lo = t
        t = (lo + hi) / 2.0
    }
    return axis(y1, y2, t)
}
