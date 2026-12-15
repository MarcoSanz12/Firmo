package com.marcosanz.firmo.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.UiComposable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.ui.theme.FirmoTheme

@Preview
@Composable
private fun AdaptiveBoxWithConstraintsPreview() {
    FirmoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            AdaptiveBoxWithConstraints {
                // Example usage demonstrating expanded parameter
                if (expanded) {
                    // Expanded layout
                    @Suppress("UNUSED_EXPRESSION")
                    Unit
                } else {
                    // Compact layout
                    @Suppress("UNUSED_EXPRESSION")
                    Unit
                }
            }
        }
    }
}

@Composable
fun AdaptiveBoxWithConstraints(
    modifier: Modifier = Modifier,
    expandedMinWidth: Dp = AdaptiveBoxWithConstraintsDefaults.expandedMinWidth,
    content: @Composable @UiComposable AdaptiveBoxWithConstraintsScope.() -> Unit
) {
    BoxWithConstraints(modifier = modifier) {
        val expanded = maxWidth > maxHeight && maxWidth >= expandedMinWidth
        val scope = remember(this) {
            AdaptiveBoxWithConstraintsScopeImpl(this)
        }.apply {
            this.expanded = expanded
        }
        with(scope) {
            content()
        }
    }
}

@Stable
interface AdaptiveBoxWithConstraintsScope : BoxWithConstraintsScope {
    val expanded: Boolean
}

private class AdaptiveBoxWithConstraintsScopeImpl(
    boxWithConstraintsScope: BoxWithConstraintsScope
) : AdaptiveBoxWithConstraintsScope, BoxWithConstraintsScope by boxWithConstraintsScope {
    override var expanded: Boolean by mutableStateOf(false)
}

object AdaptiveBoxWithConstraintsDefaults {

    /** Minimum width from which two columns are used in landscape. */
    val expandedMinWidth = 600.dp
}