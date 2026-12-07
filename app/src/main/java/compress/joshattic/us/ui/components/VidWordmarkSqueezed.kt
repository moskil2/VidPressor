package compress.joshattic.us.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.TextUnit

/**
 * "VidPressor" wordmark for the centre of the main screen: "Vid" plain, and in "Pressor"
 * every next letter is narrower, down to [minScale] of its width for the last "r",
 * as if the word were being compressed. The yellow-red gradient runs across the whole word.
 * Drawn on a canvas, so it is always left to right, also in right-to-left languages.
 */
@Composable
fun VidWordmarkSqueezed(
    size: TextUnit,
    color: Color,
    modifier: Modifier = Modifier,
    minScale: Float = 0.25f
) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val word = "Pressor"
    val style = TextStyle(fontSize = size, fontWeight = FontWeight.SemiBold)
    val vid = remember(size, density) { measurer.measure("Vid", style) }
    val letters = remember(size, density) { word.map { measurer.measure(it.toString(), style) } }
    val scales = remember(minScale) {
        List(word.length) { i -> 1f - (1f - minScale) * i / (word.length - 1) }
    }
    val vidWidth = vid.size.width.toFloat()
    val totalWidth = vidWidth + letters.indices.sumOf { (letters[it].size.width * scales[it]).toDouble() }.toFloat()
    val height = maxOf(vid.size.height, letters.maxOf { it.size.height })

    Canvas(
        modifier
            .size(with(density) { totalWidth.toDp() }, with(density) { height.toDp() })
            .semantics { contentDescription = "VidPressor" }
    ) {
        drawText(vid, color = color)
        val start = vidWidth
        val end = totalWidth
        var x = vidWidth
        letters.forEachIndexed { i, letter ->
            val s = scales[i]
            // Gradient given in the letter's own (unscaled) coordinates, so it lines up across the word.
            val brush = Brush.horizontalGradient(
                listOf(VidColors.Yellow, VidColors.Red),
                startX = (start - x) / s,
                endX = (end - x) / s
            )
            withTransform({
                translate(left = x)
                scale(scaleX = s, scaleY = 1f, pivot = Offset.Zero)
            }) {
                drawText(letter, brush = brush)
            }
            x += letter.size.width * s
        }
    }
}
