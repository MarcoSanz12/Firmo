package com.marcosanz.firmo.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.core.pdf.A4PageInfo
import com.marcosanz.firmo.core.pdf.blankPageImage
import com.marcosanz.firmo.domain.model.PlacedSignature
import com.marcosanz.firmo.domain.pdf.PdfPageInfo
import com.marcosanz.firmo.ui.signature.PlacedSignatureView
import com.marcosanz.firmo.ui.signature.SignaturePreviewData
import com.marcosanz.firmo.ui.theme.FirmoTheme

/**
 * A PDF page fitted into the available space with its real proportions, with the placed
 * signatures on top. Tapping the page outside a signature clears the selection.
 *
 * @param pageImage rendering of the page, or `null` while it is being rendered.
 * @param pageDescription accessibility description of the page image.
 */
@Composable
fun PdfPageView(
    pageImage: ImageBitmap?,
    pageInfo: PdfPageInfo,
    placements: List<PlacedSignature>,
    selectedPlacementId: String?,
    pageDescription: String,
    onPlacementSelect: (placementId: String?) -> Unit,
    onPlacementTransform: (placementId: String, panX: Float, panY: Float, zoom: Float, rotationDegrees: Float) -> Unit,
    onPlacementDelete: (placementId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnSelect by rememberUpdatedState(onPlacementSelect)
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        BoxWithConstraints(
            modifier = Modifier
                .aspectRatio(pageInfo.aspectRatio)
                .shadow(elevation = 4.dp, shape = MaterialTheme.shapes.extraSmall)
                .background(Color.White)
                .pointerInput(Unit) { detectTapGestures { currentOnSelect(null) } },
        ) {
            val pageWidthPx = constraints.maxWidth.toFloat()
            val pageHeightPx = constraints.maxHeight.toFloat()

            if (pageImage != null) {
                Image(
                    bitmap = pageImage,
                    contentDescription = pageDescription,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds,
                )
            } else {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center).size(32.dp),
                    color = Color.Gray,
                    strokeWidth = 3.dp,
                )
            }

            placements.forEach { placement ->
                // key() keeps each placement's gesture detectors attached to the same signature.
                key(placement.id) {
                    PlacedSignatureView(
                        placement = placement,
                        pageWidthPx = pageWidthPx,
                        pageHeightPx = pageHeightPx,
                        selected = placement.id == selectedPlacementId,
                        onSelect = { onPlacementSelect(placement.id) },
                        onTransform = { panX, panY, zoom, rotation ->
                            onPlacementTransform(placement.id, panX, panY, zoom, rotation)
                        },
                        onDelete = { onPlacementDelete(placement.id) },
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun PdfPageViewPreview() {
    val placement = PlacedSignature(
        id = "preview",
        signatureId = 1L,
        strokes = SignaturePreviewData.signatures.first().strokes,
        pageIndex = 0,
        centerX = 0.65f,
        centerY = 0.8f,
        widthFraction = 0.4f,
        rotationDegrees = 0f,
    )
    FirmoTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
            PdfPageView(
                pageImage = blankPageImage(),
                pageInfo = A4PageInfo,
                placements = listOf(placement),
                selectedPlacementId = placement.id,
                pageDescription = "Página 1",
                onPlacementSelect = {},
                onPlacementTransform = { _, _, _, _, _ -> },
                onPlacementDelete = {},
                modifier = Modifier.size(360.dp, 520.dp).padding(16.dp),
            )
        }
    }
}
