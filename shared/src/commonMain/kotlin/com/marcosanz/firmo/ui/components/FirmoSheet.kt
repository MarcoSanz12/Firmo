package com.marcosanz.firmo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.composeunstyled.DragHandle
import com.composeunstyled.DrawerPlacement
import com.composeunstyled.DrawerPresentation
import com.composeunstyled.DrawerSnapPoint
import com.composeunstyled.DrawerSnapPoints
import com.composeunstyled.Panel
import com.composeunstyled.UnstyledDrawer
import com.composeunstyled.UnstyledDrawerState
import com.composeunstyled.Viewport
import com.marcosanz.firmo.ui.theme.FirmoTheme
import kotlin.math.roundToInt

/** Resting positions of a [FirmoSheet]. */
enum class FirmoSheetValue {
    /** Only the handle strip shows, so the sheet can be dragged or tapped open again. */
    Peek,

    /** The whole content shows. */
    Expanded,
}

/** Screen edge a [FirmoSheet] is attached to. */
enum class FirmoSheetEdge { Bottom, End }

/** Thickness of the handle strip: what stays visible when the sheet is collapsed. */
private val SheetHandleSize = 28.dp

/**
 * Extra room under the grip of a bottom sheet, so the collapsed handle stays clear of the system
 * gesture area at the bottom of the screen and is easy to grab.
 */
private val BottomHandleExtra = 16.dp

/** Thickness of the handle strip of a sheet on [edge]. */
private fun handleSize(edge: FirmoSheetEdge) =
    if (edge == FirmoSheetEdge.Bottom) SheetHandleSize + BottomHandleExtra else SheetHandleSize

/**
 * State of a [FirmoSheet] attached to [edge], backed by Compose Unstyled's [UnstyledDrawerState].
 * Create it with [rememberFirmoSheetState].
 */
@Stable
class FirmoSheetState internal constructor(val edge: FirmoSheetEdge, initialValue: FirmoSheetValue) {

    internal val drawerState = UnstyledDrawerState(
        initialValue = initialValue,
        snapPoints = DrawerSnapPoints {
            FirmoSheetValue.Peek at DrawerSnapPoint { _, _ -> handleSize(edge) }
            FirmoSheetValue.Expanded at DrawerSnapPoint.ContentSize
        },
    )

    /** Where the sheet rests, or is heading to while it is dragged or animated. */
    val targetValue: FirmoSheetValue get() = drawerState.targetValue

    /** Settled position of the sheet. */
    val currentValue: FirmoSheetValue get() = drawerState.currentValue

    /**
     * Visible size of the sheet along its edge's axis, in pixels (height for [FirmoSheetEdge.Bottom],
     * width for [FirmoSheetEdge.End]). Follows the finger while dragging, so content beside the
     * sheet can make room live; read it in the layout or draw phase to avoid recompositions.
     */
    val visibleSizePx: Float get() = drawerState.offset.takeUnless { it.isNaN() } ?: 0f

    /** Animates to the other resting position. */
    fun toggle() {
        drawerState.targetValue = if (targetValue == FirmoSheetValue.Expanded) {
            FirmoSheetValue.Peek
        } else {
            FirmoSheetValue.Expanded
        }
    }
}

/**
 * Remembers a [FirmoSheetState]. Whether it is expanded survives configuration changes and
 * process death.
 */
@Composable
fun rememberFirmoSheetState(
    edge: FirmoSheetEdge,
    initialValue: FirmoSheetValue = FirmoSheetValue.Expanded,
): FirmoSheetState {
    var savedValue by rememberSaveable { mutableStateOf(initialValue) }
    val state = remember(edge) { FirmoSheetState(edge, savedValue) }
    LaunchedEffect(state) {
        snapshotFlow { state.currentValue }.collect { savedValue = it }
    }
    return state
}

/**
 * Non-modal sheet attached to the edge of its area given by [FirmoSheetState.edge], drawn over the content behind it. Drag it
 * (anywhere on the sheet) or tap its handle to switch between [FirmoSheetValue.Expanded] and
 * [FirmoSheetValue.Peek]; collapsed, only the handle strip remains visible.
 *
 * Built on Compose Unstyled's `UnstyledDrawer` (in-place presentation). Give it the whole area it
 * slides over (e.g. `Modifier.fillMaxSize()`); taps outside the sheet reach the content behind.
 * Use [Modifier.insetBySheet] on that content so it is never covered.
 *
 * @param handleDescription accessibility label of the handle (e.g. "Hide tools" / "Show tools").
 * @param content sheet content; for [FirmoSheetEdge.End] give it an explicit width.
 */
@Composable
fun FirmoSheet(
    state: FirmoSheetState,
    handleDescription: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val bottom = state.edge == FirmoSheetEdge.Bottom
    val handleSize = handleSize(state.edge)
    val radius = 16.dp
    UnstyledDrawer(
        state = state.drawerState,
        modifier = modifier,
        placement = if (bottom) DrawerPlacement.Bottom else DrawerPlacement.End,
        presentation = DrawerPresentation.InPlace,
        dismissOnNavigateBack = false,
        dismissOnClickOutside = false,
    ) {
        Viewport<FirmoSheetValue>(modifier = Modifier.fillMaxSize().clipToBounds()) {
            Panel(modifier = if (bottom) Modifier.fillMaxWidth() else Modifier.fillMaxHeight()) {
                Surface(
                    shape = if (bottom) {
                        RoundedCornerShape(topStart = radius, topEnd = radius)
                    } else {
                        RoundedCornerShape(topStart = radius, bottomStart = radius)
                    },
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 6.dp,
                ) {
                    val handle: @Composable () -> Unit = {
                        DragHandle(
                            modifier = Modifier
                                .then(
                                    if (bottom) {
                                        Modifier.fillMaxWidth().height(handleSize)
                                    } else {
                                        Modifier.fillMaxHeight().width(handleSize)
                                    },
                                )
                                .clickable(role = Role.Button, onClick = state::toggle)
                                .semantics { contentDescription = handleDescription },
                        ) {
                            SheetGrip(vertical = !bottom)
                        }
                    }
                    if (bottom) {
                        Column {
                            handle()
                            content()
                        }
                    } else {
                        Row(modifier = Modifier.fillMaxHeight()) {
                            handle()
                            content()
                        }
                    }
                }
            }
        }
    }
}

/**
 * Small rounded bar, the usual "drag me" affordance. Centered in the first [SheetHandleSize] of
 * the strip, so the extra room of a bottom handle stays below it, away from the screen edge.
 */
@Composable
private fun SheetGrip(vertical: Boolean) {
    Box(
        modifier = if (vertical) Modifier.fillMaxSize() else Modifier.fillMaxWidth().height(SheetHandleSize),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(width = if (vertical) 4.dp else 36.dp, height = if (vertical) 36.dp else 4.dp)
                .background(MaterialTheme.colorScheme.outline, RoundedCornerShape(2.dp)),
        )
    }
}

/**
 * Shrinks this content by the visible size of [state]'s sheet, leaving that room only on the
 * sheet's side, so the sheet never covers it. Reads the size in the layout phase: dragging the
 * sheet only re-lays out.
 */
fun Modifier.insetBySheet(state: FirmoSheetState): Modifier =
    layout { measurable, constraints ->
        val inset = state.visibleSizePx.roundToInt()
        val reduced = if (state.edge == FirmoSheetEdge.Bottom) {
            val height = (constraints.maxHeight - inset).coerceAtLeast(0)
            constraints.copy(minHeight = minOf(constraints.minHeight, height), maxHeight = height)
        } else {
            val width = (constraints.maxWidth - inset).coerceAtLeast(0)
            constraints.copy(minWidth = minOf(constraints.minWidth, width), maxWidth = width)
        }
        val placeable = measurable.measure(reduced)
        // Keep the full incoming size: reporting a smaller one would make the parent center the
        // content, splitting the inset between both sides. Placing at the start leaves all the
        // room on the sheet's side (placeRelative mirrors it for RTL).
        layout(
            width = maxOf(placeable.width, constraints.minWidth),
            height = maxOf(placeable.height, constraints.minHeight),
        ) {
            placeable.placeRelative(0, 0)
        }
    }

@Preview
@Composable
private fun FirmoSheetBottomPreview() {
    FirmoTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
            Box(modifier = Modifier.size(360.dp, 320.dp)) {
                FirmoSheet(
                    state = rememberFirmoSheetState(FirmoSheetEdge.Bottom),
                    handleDescription = "Ocultar herramientas",
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Text("Contenido de la hoja", modifier = Modifier.padding(24.dp))
                }
            }
        }
    }
}

@Preview
@Composable
private fun FirmoSheetEndPreview() {
    FirmoTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
            Box(modifier = Modifier.size(480.dp, 280.dp)) {
                FirmoSheet(
                    state = rememberFirmoSheetState(FirmoSheetEdge.End),
                    handleDescription = "Ocultar panel",
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Text("Panel lateral", modifier = Modifier.width(200.dp).padding(24.dp))
                }
            }
        }
    }
}
