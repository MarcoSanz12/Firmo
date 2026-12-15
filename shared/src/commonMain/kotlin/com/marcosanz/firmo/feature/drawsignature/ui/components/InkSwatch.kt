package com.marcosanz.firmo.feature.drawsignature.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.domain.model.SignatureInk
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.draw_signature_ink_blue
import com.marcosanz.firmo.resources.draw_signature_ink_default
import com.marcosanz.firmo.resources.draw_signature_ink_red
import com.marcosanz.firmo.ui.theme.FirmoTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** 28dp color dot; the selected one gets an outer ring. Touch target is 40dp. */
@Composable
internal fun InkSwatch(
    color: Color,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ringColor = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .border(2.dp, ringColor, CircleShape)
                .padding(4.dp)
                .background(color, CircleShape),
        )
    }
}

internal fun SignatureInk.labelRes(): StringResource = when (this) {
    SignatureInk.Default -> Res.string.draw_signature_ink_default
    SignatureInk.Blue -> Res.string.draw_signature_ink_blue
    SignatureInk.Red -> Res.string.draw_signature_ink_red
}

@Preview
@Composable
private fun InkSwatchSelectedPreview() {
    FirmoTheme {
        InkSwatch(
            color = Color.Blue,
            label = "Blue ink",
            selected = true,
            onClick = {}
        )
    }
}

@Preview
@Composable
private fun InkSwatchUnselectedPreview() {
    FirmoTheme {
        InkSwatch(
            color = Color.Black,
            label = "Default ink",
            selected = false,
            onClick = {}
        )
    }
}
