package compress.joshattic.us.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** VidPressor brand colours, taken from the orange app icon. */
object VidColors {
    val Yellow = Color(0xFFFFD21E)
    val Orange = Color(0xFFFF9A1F)
    val Red = Color(0xFFFF5A1F)
    /** Orange text: lighter in the dark look, deeper in the light look. */
    val AccentText: Color @androidx.compose.runtime.Composable get() = compress.joshattic.us.ui.theme.VidPalette.accentText
    val Gradient = listOf(Yellow, Orange, Red)
    /** Soft square behind the settings icons. */
    val SoftBadge = Brush.linearGradient(listOf(Color(0x2EFFD21E), Color(0x38FF5A1F)))
}

/** Line icons in the VidPressor style (24 x 24, round caps). Gradient ones carry their own colour: draw them with Image, not Icon. */
object VidIcons {
    private val gradient = Brush.linearGradient(VidColors.Gradient, start = Offset(0f, 0f), end = Offset(24f, 24f))

    private fun icon(name: String, stroke: Brush, width: Float, vararg paths: String, mirror: Boolean = false): ImageVector {
        // mirror: flipped in right-to-left languages (Arabic), for arrows.
        val b = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f, autoMirror = mirror)
        paths.forEach { d ->
            b.addPath(
                pathData = addPathNodes(d),
                fill = null,
                stroke = stroke,
                strokeLineWidth = width,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
        return b.build()
    }

    private fun plain(name: String, width: Float, vararg paths: String) = icon(name, SolidColor(Color.White), width, *paths)
    private fun grad(name: String, vararg paths: String) = icon(name, gradient, 2f, *paths)

    // Plain (tint with Icon)
    val Menu = plain("Menu", 2f, "M4 7h16", "M4 12h16", "M4 17h16")
    val Gear = plain(
        "Gear", 1.8f,
        "M12 9a3 3 0 1 1 0 6a3 3 0 1 1 0-6z",
        "M19.4 15a1.7 1.7 0 0 0 .3 1.8l.1.1a2 2 0 1 1-2.8 2.8l-.1-.1a1.7 1.7 0 0 0-1.8-.3 1.7 1.7 0 0 0-1 1.5V21a2 2 0 1 1-4 0v-.1a1.7 1.7 0 0 0-1.1-1.5 1.7 1.7 0 0 0-1.8.3l-.1.1a2 2 0 1 1-2.8-2.8l.1-.1a1.7 1.7 0 0 0 .3-1.8 1.7 1.7 0 0 0-1.5-1H3a2 2 0 1 1 0-4h.1a1.7 1.7 0 0 0 1.5-1.1 1.7 1.7 0 0 0-.3-1.8l-.1-.1a2 2 0 1 1 2.8-2.8l.1.1a1.7 1.7 0 0 0 1.8.3H9a1.7 1.7 0 0 0 1-1.5V3a2 2 0 1 1 4 0v.1a1.7 1.7 0 0 0 1 1.5 1.7 1.7 0 0 0 1.8-.3l.1-.1a2 2 0 1 1 2.8 2.8l-.1.1a1.7 1.7 0 0 0-.3 1.8V9a1.7 1.7 0 0 0 1.5 1H21a2 2 0 1 1 0 4h-.1a1.7 1.7 0 0 0-1.5 1z"
    )
    val Power = plain("Power", 2.2f, "M12 3v8", "M6.3 6.6a8 8 0 1 0 11.4 0")
    val Chevron = icon("Chevron", SolidColor(Color.White), 2f, "M9 6l6 6-6 6", mirror = true)
    val Back = icon("Back", SolidColor(Color.White), 2.2f, "M15 5l-7 7 7 7", mirror = true)
    val Flag = plain("Flag", 1.9f, "M5 21V4", "M5 4h12l-2.5 4.5L17 13H5")
    val Sun = plain(
        "Sun", 1.9f,
        "M12 8a4 4 0 1 1 0 8a4 4 0 1 1 0-8z",
        "M12 2v2", "M12 20v2", "M4.9 4.9l1.4 1.4", "M17.7 17.7l1.4 1.4",
        "M2 12h2", "M20 12h2", "M4.9 19.1l1.4-1.4", "M17.7 6.3l1.4-1.4"
    )
    val MoonPlain = plain("MoonPlain", 1.9f, "M20 14.5A8 8 0 1 1 9.5 4a6.5 6.5 0 0 0 10.5 10.5z")
    val History = plain("History", 1.9f, "M3 12a9 9 0 1 0 2.6-6.4L3 8", "M3 3v5h5", "M12 7v5l3 2")

    // Gradient (draw with Image)
    val Moon = grad("Moon", "M20 14.5A8 8 0 1 1 9.5 4a6.5 6.5 0 0 0 10.5 10.5z")
    val Star = grad("Star", "M12 3l2.7 5.6 6.1.9-4.4 4.3 1 6.1L12 17l-5.4 2.9 1-6.1-4.4-4.3 6.1-.9z")
    val Update = grad("Update", "M21 12a9 9 0 1 1-3-6.7L21 8", "M21 3v5h-5")
    val Mail = grad("Mail", "M5 5h14a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2z", "M3 7l9 6 9-6")
    val Globe = grad("Globe", "M12 3a9 9 0 1 1 0 18a9 9 0 1 1 0-18z", "M3 12h18", "M12 3a14 14 0 0 1 0 18", "M12 3a14 14 0 0 0 0 18")
    val Chip = grad("Chip", "M8 6h8a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2z", "M10 10h4v4h-4z", "M9 2v4", "M15 2v4", "M9 18v4", "M15 18v4", "M2 9h4", "M2 15h4", "M18 9h4", "M18 15h4")
    val Licenses = grad("Licenses", "M7 3h7l5 5v13H7z", "M14 3v5h5", "M10 13h6", "M10 17h6")
    val Sliders = grad(
        "Sliders",
        "M4 6h10", "M18 6h2", "M4 12h4", "M12 12h8", "M4 18h12",
        "M16 4a2 2 0 1 1 0 4a2 2 0 1 1 0-4z", "M10 10a2 2 0 1 1 0 4a2 2 0 1 1 0-4z", "M18 16a2 2 0 1 1 0 4a2 2 0 1 1 0-4z"
    )
    val Bookmark = grad("Bookmark", "M6 3h12v18l-6-4-6 4z")
    val Film = grad(
        "Film",
        "M5 5h14a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2z",
        "M7 5v14", "M17 5v14", "M3 9h4", "M3 15h4", "M17 9h4", "M17 15h4"
    )
    val Wave = grad("Wave", "M4 10v4", "M8 7v10", "M12 4v16", "M16 8v8", "M20 11v2")
}
