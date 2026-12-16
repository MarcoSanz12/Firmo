package com.marcosanz.firmo.ui.components

import androidx.compose.animation.core.animate
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isMetaPressed
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.marcosanz.firmo.core.pdf.A4PageInfo
import com.marcosanz.firmo.core.pdf.blankPageImage
import com.marcosanz.firmo.domain.model.PlacedSignature
import com.marcosanz.firmo.domain.pdf.PdfPageInfo
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.ic_add
import com.marcosanz.firmo.resources.ic_remove
import com.marcosanz.firmo.resources.sign_document_zoom_in
import com.marcosanz.firmo.resources.sign_document_zoom_level
import com.marcosanz.firmo.resources.sign_document_zoom_out
import com.marcosanz.firmo.resources.sign_document_zoom_reset
import com.marcosanz.firmo.ui.signature.PlacedSignatureView
import com.marcosanz.firmo.ui.signature.SignaturePreviewData
import com.marcosanz.firmo.ui.theme.FirmoTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Zoom and pan of a [PdfPageView]. The page is scaled around the viewport center and the offset
 * is clamped so the page never leaves an empty gap inside the viewport.
 */
@Stable
class PdfPageZoomState {

    /** Magnification, from [MIN_ZOOM] (page fitted) to [MAX_ZOOM]. */
    var zoom by mutableFloatStateOf(MIN_ZOOM)
        private set

    /** Translation of the page center from the viewport center, in viewport pixels. */
    var offset by mutableStateOf(Offset.Zero)
        private set

    private var viewportSize = Size.Zero
    private var pageSize = Size.Zero

    val isZoomed: Boolean get() = zoom > MIN_ZOOM + 0.01f

    /**
     * Center of the visible area as fractions of the page (0..1), e.g. to place new content
     * where the user is looking.
     */
    val visibleCenter: Offset
        get() {
            if (pageSize.width <= 0f || pageSize.height <= 0f) return Offset(0.5f, 0.5f)
            return Offset(
                x = (0.5f - offset.x / (zoom * pageSize.width)).coerceIn(0f, 1f),
                y = (0.5f - offset.y / (zoom * pageSize.height)).coerceIn(0f, 1f),
            )
        }

    /**
     * Applies a gesture step.
     *
     * @param focus point that stays still while zooming, relative to the viewport center.
     * @param pan translation in viewport pixels.
     * @param zoomChange zoom multiplier.
     */
    fun transform(focus: Offset = Offset.Zero, pan: Offset = Offset.Zero, zoomChange: Float = 1f) {
        val newZoom = (zoom * zoomChange).coerceIn(MIN_ZOOM, MAX_ZOOM)
        val factor = newZoom / zoom
        // Keep the page point under the focus in place, then pan.
        val newOffset = focus - (focus - offset) * factor + pan
        zoom = newZoom
        offset = clamp(newOffset, newZoom)
    }

    /** Animates to [target] zoom keeping [focus] (relative to the viewport center) still. */
    suspend fun animateZoomTo(target: Float, focus: Offset = Offset.Zero) {
        animate(initialValue = zoom, targetValue = target.coerceIn(MIN_ZOOM, MAX_ZOOM)) { value, _ ->
            transform(focus = focus, zoomChange = value / zoom)
        }
    }

    internal fun updateViewportSize(size: Size) {
        viewportSize = size
        offset = clamp(offset, zoom)
    }

    internal fun updatePageSize(size: Size) {
        pageSize = size
        offset = clamp(offset, zoom)
    }

    private fun clamp(value: Offset, zoom: Float): Offset {
        val maxX = max(0f, (pageSize.width * zoom - viewportSize.width) / 2f)
        val maxY = max(0f, (pageSize.height * zoom - viewportSize.height) / 2f)
        return Offset(value.x.coerceIn(-maxX, maxX), value.y.coerceIn(-maxY, maxY))
    }

    companion object {
        const val MIN_ZOOM = 1f
        const val MAX_ZOOM = 5f

        /** Zoom applied by a double tap on a fitted page. */
        const val DOUBLE_TAP_ZOOM = 2.5f

        /** Multiplier of the zoom buttons. */
        const val ZOOM_STEP = 1.5f
    }
}

/** Remembers a [PdfPageZoomState]; a new one (fitted page) is created when [key] changes. */
@Composable
fun rememberPdfPageZoomState(key: Any? = null): PdfPageZoomState = remember(key) { PdfPageZoomState() }

/**
 * A PDF page fitted into the available space with its real proportions, with the placed
 * signatures on top.
 *
 * Zoom: pinch or double tap on the page, Ctrl/⌘ + mouse wheel, or the − / + buttons. When
 * zoomed, dragging the page (or the mouse wheel) pans it. Gestures that start on a signature
 * move / resize / rotate the signature instead. Tapping the page outside a signature clears the
 * selection.
 *
 * @param pageImage rendering of the page, or `null` while it is being rendered.
 * @param pageDescription accessibility description of the page image.
 * @param pagePadding margin around the fitted page; a zoomed page can use the whole area.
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
    pagePadding: Dp = 0.dp,
    zoomState: PdfPageZoomState = rememberPdfPageZoomState(),
) {
    val currentOnSelect by rememberUpdatedState(onPlacementSelect)
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .clipToBounds()
            .onSizeChanged { zoomState.updateViewportSize(it.toSize()) }
            .pointerInput(zoomState) {
                detectTapGestures(
                    onTap = { currentOnSelect(null) },
                    onDoubleTap = { position ->
                        val focus = position - size.toSize().center()
                        scope.launch {
                            val target = if (zoomState.isZoomed) PdfPageZoomState.MIN_ZOOM else PdfPageZoomState.DOUBLE_TAP_ZOOM
                            zoomState.animateZoomTo(target, focus)
                        }
                    },
                )
            }
            .pointerInput(zoomState) {
                detectTransformGestures { centroid, pan, zoom, _ ->
                    zoomState.transform(focus = centroid - size.toSize().center(), pan = pan, zoomChange = zoom)
                }
            }
            .pointerInput(zoomState) { handleMouseWheel(zoomState) },
        contentAlignment = Alignment.Center,
    ) {
        // The page is a document, not UI: it must never be mirrored in right-to-left languages,
        // or placed signatures (positioned with layout-direction-aware offsets) would flip sides.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = Modifier
                .padding(pagePadding)
                .aspectRatio(pageInfo.aspectRatio)
                .onSizeChanged { zoomState.updatePageSize(it.toSize()) }
                .graphicsLayer {
                    scaleX = zoomState.zoom
                    scaleY = zoomState.zoom
                    translationX = zoomState.offset.x
                    translationY = zoomState.offset.y
                }
                .shadow(elevation = 4.dp, shape = MaterialTheme.shapes.extraSmall)
                .background(Color.White),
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
                        controlsScale = 1f / zoomState.zoom,
                    )
                }
            }
        }
        }

        ZoomControls(
            zoomState = zoomState,
            modifier = Modifier.align(Alignment.BottomEnd).padding(FirmoTheme.spacing.sm),
        )
    }
}

/**
 * Mouse wheel / trackpad scroll: Ctrl or ⌘ zooms around the pointer; otherwise, when zoomed,
 * it pans (Shift scrolls horizontally).
 */
private suspend fun androidx.compose.ui.input.pointer.PointerInputScope.handleMouseWheel(
    zoomState: PdfPageZoomState,
) {
    val panStep = 48.dp.toPx()
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            if (event.type != PointerEventType.Scroll) continue
            val change = event.changes.firstOrNull() ?: continue
            val delta = change.scrollDelta
            val modifiers = event.keyboardModifiers
            when {
                modifiers.isCtrlPressed || modifiers.isMetaPressed -> zoomState.transform(
                    focus = change.position - size.toSize().center(),
                    zoomChange = WHEEL_ZOOM_BASE.pow(-delta.y),
                )

                !zoomState.isZoomed -> continue
                modifiers.isShiftPressed -> zoomState.transform(pan = Offset(-delta.y * panStep, 0f))
                else -> zoomState.transform(pan = Offset(-delta.x * panStep, -delta.y * panStep))
            }
            change.consume()
        }
    }
}

/** Zoom multiplier per wheel notch. */
private const val WHEEL_ZOOM_BASE = 1.15f

private fun Size.center() = Offset(width / 2f, height / 2f)

/** "− 150 % +" floating control; tapping the percentage fits the page again. */
@Composable
private fun ZoomControls(zoomState: PdfPageZoomState, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val spacing = FirmoTheme.spacing
    val resetDescription = stringResource(Res.string.sign_document_zoom_reset)
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FirmoSmallIconButton(
                icon = painterResource(Res.drawable.ic_remove),
                contentDescription = stringResource(Res.string.sign_document_zoom_out),
                onClick = {
                    scope.launch { zoomState.animateZoomTo(zoomState.zoom / PdfPageZoomState.ZOOM_STEP) }
                },
                containerColor = Color.Transparent,
            )
            Text(
                text = stringResource(Res.string.sign_document_zoom_level, (zoomState.zoom * 100).roundToInt()),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .widthIn(min = 44.dp)
                    .clickable(role = Role.Button) {
                        scope.launch { zoomState.animateZoomTo(PdfPageZoomState.MIN_ZOOM) }
                    }
                    .semantics { contentDescription = resetDescription }
                    .padding(vertical = spacing.sm),
            )
            FirmoSmallIconButton(
                icon = painterResource(Res.drawable.ic_add),
                contentDescription = stringResource(Res.string.sign_document_zoom_in),
                onClick = {
                    scope.launch { zoomState.animateZoomTo(zoomState.zoom * PdfPageZoomState.ZOOM_STEP) }
                },
                containerColor = Color.Transparent,
            )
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
                modifier = Modifier.size(360.dp, 520.dp),
                pagePadding = 16.dp,
            )
        }
    }
}
