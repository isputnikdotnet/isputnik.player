package net.isputnik.laika.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

/**
 * Renders an audiobook cover. When [coverUrl] is available the artwork is loaded
 * asynchronously with Coil; otherwise a deterministic gradient placeholder with
 * the book's initials is shown so layouts never collapse on missing art.
 */
@Composable
fun BookCover(
    title: String,
    coverUrl: String?,
    modifier: Modifier = Modifier,
    cornerRadius: Int = 12,
) {
    val shape = RoundedCornerShape(cornerRadius.dp)
    if (coverUrl != null) {
        AsyncImage(
            model = coverUrl,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(shape),
        )
    } else {
        Box(
            modifier = modifier
                .clip(shape)
                .background(placeholderBrush(title)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = title.initials(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Clip,
                modifier = Modifier.padding(8.dp),
            )
        }
    }
}

/** A small set of pleasant gradient pairs, chosen deterministically per title. */
private val gradients = listOf(
    Color(0xFF3A7BD5) to Color(0xFF1E4A8A),
    Color(0xFFE8740C) to Color(0xFF9C4A00),
    Color(0xFF2E8B7D) to Color(0xFF134E45),
    Color(0xFF7A5AF8) to Color(0xFF3B2D8C),
    Color(0xFFC2456E) to Color(0xFF7A2342),
    Color(0xFF1F2D3D) to Color(0xFF060E15),
)

private fun placeholderBrush(seed: String): Brush {
    val pair = gradients[(seed.hashCode().rem(gradients.size).let { if (it < 0) it + gradients.size else it })]
    return Brush.linearGradient(listOf(pair.first, pair.second))
}

private fun String.initials(): String =
    trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }
