package com.marcosanz.firmo.ui.preview

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.marcosanz.firmo.ui.theme.FirmoTheme

/**
 * Multipreview covering the main form factors and orientations. Uses explicit `widthDp` /
 * `heightDp` instead of `device` so it works from `commonMain`.
 */
@Preview(name = "Phone portrait", widthDp = 411, heightDp = 891)
@Preview(name = "Phone landscape", widthDp = 891, heightDp = 411)
@Preview(name = "Tablet landscape", widthDp = 1280, heightDp = 800)
@Preview(name = "Desktop", widthDp = 1440, heightDp = 900)
annotation class FormFactorPreviews

@FormFactorPreviews
@Composable
private fun FormFactorPreviewsPreview() {
    FirmoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Text("Form factor preview")
        }
    }
}
