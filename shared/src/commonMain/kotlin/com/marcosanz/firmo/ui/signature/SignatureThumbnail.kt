package com.marcosanz.firmo.ui.signature

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.ui.theme.FirmoTheme
import com.marcosanz.firmo.domain.model.SignatureStroke

/**
 * Read-only rendering of a signature, scaled to fit the available space.
 *
 * @param contentDescription accessibility label, or `null` if the signature is decorative.
 */
@Composable
fun SignatureThumbnail(
    strokes: List<SignatureStroke>,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    val palette = signatureInkPalette()
    val semanticsModifier = if (contentDescription != null) {
        Modifier.semantics { this.contentDescription = contentDescription }
    } else {
        Modifier
    }
    Canvas(modifier = modifier.then(semanticsModifier)) {
        drawSignatureFitted(strokes = strokes, palette = palette, padding = 2.dp.toPx())
    }
}

@Preview
@Composable
private fun SignatureThumbnailPreview() {
    FirmoTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            SignatureThumbnail(
                strokes = SignaturePreviewData.loopStrokes,
                contentDescription = null,
                modifier = Modifier.padding(16.dp).size(width = 160.dp, height = 64.dp),
            )
        }
    }
}
