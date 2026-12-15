package com.marcosanz.firmo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.ui.theme.FirmoTheme
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.ic_ink_pen
import org.jetbrains.compose.resources.painterResource

/**
 * Firmo logo mark: primary-colored rounded square with the ink pen icon.
 *
 * @param size side of the square.
 * @param iconSize size of the pen icon.
 */
@Composable
fun FirmoAppMark(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    iconSize: Dp = 24.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .background(MaterialTheme.colorScheme.primary, MaterialTheme.shapes.medium),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_ink_pen),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Preview
@Composable
private fun FirmoAppMarkPreview() {
    FirmoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            FirmoAppMark(modifier = Modifier.padding(16.dp))
        }
    }
}
