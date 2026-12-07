package compress.joshattic.us.ui.icons

import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/*
 * The 12 Material icons the app uses that are not in the small core icon set.
 * Copied from Google's material-design-icons (Apache License 2.0), same shapes as
 * androidx material-icons-extended, which is no longer bundled (about 37 MB of code).
 * Names match the library ones, so only the imports changed.
 */

private fun materialIcon(name: String, vararg paths: String): ImageVector {
    val b = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
    paths.forEach { d -> b.addPath(pathData = addPathNodes(d), fill = SolidColor(Color.Black)) }
    return b.build()
}

private var _accessibility: ImageVector? = null
val Icons.Filled.Accessibility: ImageVector
    get() = _accessibility ?: materialIcon(
        "Filled.Accessibility",
        "M12 2c1.1 0 2 .9 2 2s-.9 2-2 2-2-.9-2-2 .9-2 2-2zm9 7h-6v13h-2v-6h-2v6H9V9H3V7h18v2z"
    ).also { _accessibility = it }

private var _autoAwesome: ImageVector? = null
val Icons.Filled.AutoAwesome: ImageVector
    get() = _autoAwesome ?: materialIcon(
        "Filled.AutoAwesome",
        "M19 9l1.25-2.75L23 5l-2.75-1.25L19 1l-1.25 2.75L15 5l2.75 1.25L19 9zm-7.5.5L9 4 6.5 9.5 1 12l5.5 2.5L9 20l2.5-5.5L17 12l-5.5-2.5zM19 15l-1.25 2.75L15 19l2.75 1.25L19 23l1.25-2.75L23 19l-2.75-1.25L19 15z"
    ).also { _autoAwesome = it }

private var _bugReport: ImageVector? = null
val Icons.Filled.BugReport: ImageVector
    get() = _bugReport ?: materialIcon(
        "Filled.BugReport",
        "M20 8h-2.81c-.45-.78-1.07-1.45-1.82-1.96L17 4.41 15.59 3l-2.17 2.17C12.96 5.06 12.49 5 12 5c-.49 0-.96.06-1.41.17L8.41 3 7 4.41l1.62 1.63C7.88 6.55 7.26 7.22 6.81 8H4v2h2.09c-.05.33-.09.66-.09 1v1H4v2h2v1c0 .34.04.67.09 1H4v2h2.81c1.04 1.79 2.97 3 5.19 3s4.15-1.21 5.19-3H20v-2h-2.09c.05-.33.09-.66.09-1v-1h2v-2h-2v-1c0-.34-.04-.67-.09-1H20V8zm-6 8h-4v-2h4v2zm0-4h-4v-2h4v2z"
    ).also { _bugReport = it }

private var _download: ImageVector? = null
val Icons.Filled.Download: ImageVector
    get() = _download ?: materialIcon(
        "Filled.Download",
        "M5,20h14v-2H5V20z M19,9h-4V3H9v6H5l7,7L19,9z"
    ).also { _download = it }

private var _expandLess: ImageVector? = null
val Icons.Filled.ExpandLess: ImageVector
    get() = _expandLess ?: materialIcon(
        "Filled.ExpandLess",
        "M12 8l-6 6 1.41 1.41L12 10.83l4.59 4.58L18 14z"
    ).also { _expandLess = it }

private var _expandMore: ImageVector? = null
val Icons.Filled.ExpandMore: ImageVector
    get() = _expandMore ?: materialIcon(
        "Filled.ExpandMore",
        "M16.59 8.59L12 13.17 7.41 8.59 6 10l6 6 6-6z"
    ).also { _expandMore = it }

private var _movie: ImageVector? = null
val Icons.Filled.Movie: ImageVector
    get() = _movie ?: materialIcon(
        "Filled.Movie",
        "M18 4l2 4h-3l-2-4h-2l2 4h-3l-2-4H8l2 4H7L5 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V4h-4z"
    ).also { _movie = it }

private var _musicNote: ImageVector? = null
val Icons.Filled.MusicNote: ImageVector
    get() = _musicNote ?: materialIcon(
        "Filled.MusicNote",
        "M12 3v10.55c-.59-.34-1.27-.55-2-.55-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4V7h4V3h-6z"
    ).also { _musicNote = it }

private var _tune: ImageVector? = null
val Icons.Filled.Tune: ImageVector
    get() = _tune ?: materialIcon(
        "Filled.Tune",
        "M3 17v2h6v-2H3zM3 5v2h10V5H3zm10 16v-2h8v-2h-8v-2h-2v6h2zM7 9v2H3v2h4v2h2V9H7zm14 4v-2H11v2h10zm-6-4h2V7h4V5h-4V3h-2v6z"
    ).also { _tune = it }

private var _bookmarkBorder: ImageVector? = null
val Icons.Outlined.BookmarkBorder: ImageVector
    get() = _bookmarkBorder ?: materialIcon(
        "Outlined.BookmarkBorder",
        "M17 3H7c-1.1 0-2 .9-2 2v16l7-3 7 3V5c0-1.1-.9-2-2-2zm0 15l-5-2.18L7 18V5h10v13z"
    ).also { _bookmarkBorder = it }

private var _speed: ImageVector? = null
val Icons.Outlined.Speed: ImageVector
    get() = _speed ?: materialIcon(
        "Outlined.Speed",
        "M20.38 8.57l-1.23 1.85a8 8 0 0 1-.22 7.58H5.07A8 8 0 0 1 15.58 6.85l1.85-1.23A10 10 0 0 0 3.35 19a2 2 0 0 0 1.72 1h13.85a2 2 0 0 0 1.74-1 10 10 0 0 0-.27-10.44z",
        "M10.59 15.41a2 2 0 0 0 2.83 0l5.66-8.49-8.49 5.66a2 2 0 0 0 0 2.83z"
    ).also { _speed = it }

private var _warningAmber: ImageVector? = null
val Icons.Outlined.WarningAmber: ImageVector
    get() = _warningAmber ?: materialIcon(
        "Outlined.WarningAmber",
        "M12 5.99L19.53 19H4.47L12 5.99M12 2L1 21h22L12 2zm1 14h-2v2h2v-2zm0-6h-2v4h2v-4z"
    ).also { _warningAmber = it }
