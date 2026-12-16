package com.marcosanz.firmo.ui.signature

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.domain.model.PlacedSignature
import com.marcosanz.firmo.domain.model.inkBounds
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.ic_close
import com.marcosanz.firmo.resources.ic_rotate_resize
import com.marcosanz.firmo.resources.sign_document_delete_placement
import com.marcosanz.firmo.resources.sign_document_placed_signature
import com.marcosanz.firmo.resources.sign_document_transform_handle
import com.marcosanz.firmo.ui.theme.FirmoTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** Diameter of the corner handles; the ink box is inset by half of it so they fit inside. */
private val HandleSize = 32.dp

/** Size of the icon inside a corner handle, at zoom 1. */
private val HandleIconSize = 14.dp

/** Selection color on paper: fixed, so it stays visible on the white page in dark theme too. */
private val SelectionColor = PaperInkPalette.blue

/**
 * A signature placed on a PDF page, drawn in paper colors at its position, size and rotation.
 *
 * Gestures (in page space, whatever the rotation):
 * - tap selects it;
 * - drag moves it, pinch resizes it and a two-finger twist rotates it;
 * - when selected, the bottom-end handle resizes and rotates it around its center with a single
 *   pointer (mouse, one hand) and the top-end ✕ removes it.
 *
 * Deltas are reported as fractions of the page so the caller can store them independently of the
 * on-screen size.
 *
 * @param pageWidthPx width of the displayed page in pixels.
 * @param pageHeightPx height of the displayed page in pixels.
 * @param onTransform pan (fractions of the page width / height), zoom multiplier and clockwise
 *   rotation in degrees to add.
 * @param controlsScale size multiplier of the handles and the selection border; pass `1 / zoom`
 *   when the page is magnified so they keep their on-screen size.
 */
@Composable
fun PlacedSignatureView(
    placement: PlacedSignature,
    pageWidthPx: Float,
    pageHeightPx: Float,
    selected: Boolean,
    onSelect: () -> Unit,
    onTransform: (panX: Float, panY: Float, zoom: Float, rotationDegrees: Float) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    controlsScale: Float = 1f,
) {
    val density = LocalDensity.current
    val aspectRatio = remember(placement.strokes) { placement.strokes.inkBounds()?.aspectRatio ?: 1f }
    val handleSize = HandleSize * controlsScale
    val handlePx = with(density) { handleSize.toPx() }
    val inset = handlePx / 2f

    val inkWidth = placement.widthFraction * pageWidthPx
    val inkHeight = inkWidth / aspectRatio
    val outerWidth = inkWidth + handlePx
    val outerHeight = inkHeight + handlePx

    // Gesture detectors are started once; they read the latest values through these.
    val currentRotation by rememberUpdatedState(placement.rotationDegrees)
    val currentSelected by rememberUpdatedState(selected)
    val currentPageSize by rememberUpdatedState(Offset(pageWidthPx, pageHeightPx))
    val currentOuterSize by rememberUpdatedState(Offset(outerWidth, outerHeight))
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentOnTransform by rememberUpdatedState(onTransform)

    val description = stringResource(Res.string.sign_document_placed_signature)

    Box(
        modifier = modifier
            .offset {
                IntOffset(
                    x = (placement.centerX * pageWidthPx - outerWidth / 2f).roundToInt(),
                    y = (placement.centerY * pageHeightPx - outerHeight / 2f).roundToInt(),
                )
            }
            .size(with(density) { outerWidth.toDp() }, with(density) { outerHeight.toDp() })
            .graphicsLayer { rotationZ = placement.rotationDegrees }
            .semantics {
                contentDescription = description
                this.selected = selected
                onClick { currentOnSelect(); true }
            }
            .pointerInput(Unit) { detectTapGestures(onTap = { currentOnSelect() }) }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, rotation ->
                    if (!currentSelected) currentOnSelect()
                    // The pan arrives in the rotated local space: rotate it back to page space.
                    val pagePan = pan.rotateBy(currentRotation)
                    currentOnTransform(
                        pagePan.x / currentPageSize.x,
                        pagePan.y / currentPageSize.y,
                        zoom,
                        rotation,
                    )
                }
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(with(density) { inset.toDp() })
                .drawBehind {
                    drawSignatureFitted(placement.strokes, PaperInkPalette)
                    if (selected) {
                        drawRect(
                            color = SelectionColor,
                            style = Stroke(
                                width = 1.5.dp.toPx() * controlsScale,
                                pathEffect = PathEffect.dashPathEffect(
                                    floatArrayOf(6.dp.toPx() * controlsScale, 4.dp.toPx() * controlsScale),
                                ),
                            ),
                        )
                    }
                },
        )

        if (selected) {
            PlacementHandle(
                icon = painterResource(Res.drawable.ic_close),
                contentDescription = stringResource(Res.string.sign_document_delete_placement),
                scale = controlsScale,
                rotationDegrees = placement.rotationDegrees,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clickable(role = Role.Button, onClick = onDelete),
            )
            PlacementHandle(
                icon = painterResource(Res.drawable.ic_rotate_resize),
                contentDescription = stringResource(Res.string.sign_document_transform_handle),
                scale = controlsScale,
                rotationDegrees = placement.rotationDegrees,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            // Vectors from the signature center to the pointer, before and after
                            // the move. Both are in the same (rotated) local space, so their
                            // length ratio and angle difference are already rotation-independent.
                            val outer = currentOuterSize
                            val toCenter = Offset(outer.x / 2f - handlePx, outer.y / 2f - handlePx)
                            val before = change.previousPosition + toCenter
                            val after = change.position + toCenter
                            val beforeLength = before.length()
                            if (beforeLength < 1f) return@detectDragGestures
                            currentOnTransform(
                                0f,
                                0f,
                                after.length() / beforeLength,
                                wrapDegrees(after.angleDegrees() - before.angleDegrees()),
                            )
                        }
                    },
            )
        }
    }
}

/**
 * Round corner handle of a selected placement.
 *
 * @param rotationDegrees rotation of the placement; the icon is turned back by it so it always
 *   points up, while the (round) handle follows the corner.
 */
@Composable
private fun PlacementHandle(
    icon: Painter,
    contentDescription: String,
    scale: Float,
    rotationDegrees: Float,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(HandleSize * scale)
            .padding(4.dp * scale)
            .background(Color.White, CircleShape)
            .border(1.5.dp * scale, SelectionColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        // A vector painter is rasterized into a cached bitmap at its draw size. Drawing it at
        // 14.dp * scale and letting the page zoom (1 / scale) magnify it would pixelate it, so it
        // is rasterized at its full 14.dp and shrunk by a layer: both scales cancel out on screen.
        Icon(
            painter = icon,
            contentDescription = contentDescription,
            tint = SelectionColor,
            modifier = Modifier
                .requiredSize(HandleIconSize)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    rotationZ = -rotationDegrees
                },
        )
    }
}

/** Rotates this vector clockwise (screen space, y down) by [degrees]. */
private fun Offset.rotateBy(degrees: Float): Offset {
    val radians = degrees * PI.toFloat() / 180f
    val cos = cos(radians)
    val sin = sin(radians)
    return Offset(x * cos - y * sin, x * sin + y * cos)
}

private fun Offset.length(): Float = sqrt(x * x + y * y)

/** Clockwise angle from the x axis in screen space (y down). */
private fun Offset.angleDegrees(): Float = atan2(y, x) * 180f / PI.toFloat()

/** Wraps an angle difference into `(-180, 180]` so crossing ±180° doesn't spin the signature. */
private fun wrapDegrees(degrees: Float): Float {
    var result = degrees % 360f
    if (result > 180f) result -= 360f
    if (result <= -180f) result += 360f
    return result
}

@Preview
@Composable
private fun PlacedSignatureViewPreview() {
    val placement = PlacedSignature(
        id = "preview",
        signatureId = 1L,
        strokes = SignaturePreviewData.signatures.first().strokes,
        pageIndex = 0,
        centerX = 0.5f,
        centerY = 0.5f,
        widthFraction = 0.6f,
        rotationDegrees = -8f,
    )
    FirmoTheme {
        Box(modifier = Modifier.size(320.dp, 200.dp).background(Color.White)) {
            val density = LocalDensity.current
            PlacedSignatureView(
                placement = placement,
                pageWidthPx = with(density) { 320.dp.toPx() },
                pageHeightPx = with(density) { 200.dp.toPx() },
                selected = true,
                onSelect = {},
                onTransform = { _, _, _, _ -> },
                onDelete = {},
            )
        }
    }
}
