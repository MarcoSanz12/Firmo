package com.marcosanz.firmo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.ic_edit
import com.marcosanz.firmo.ui.theme.FirmoTheme
import org.jetbrains.compose.resources.painterResource

/**
 * Header title the user can edit in place. It looks like a regular [FirmoHeader] title, with a
 * pencil icon right after the text to hint that it can be changed. Tapping the text or the icon
 * starts editing; "Done" on the keyboard finishes it.
 *
 * The text being edited lives in a local `TextFieldState`; every change is reported through
 * [onValueChange], and external changes of [value] (e.g. loaded from the database) are pushed
 * back into the field.
 *
 * @param placeholder text shown (dimmed) while the field is empty.
 * @param label accessibility label of the field, e.g. "Signature name".
 * @param maxLength maximum number of characters accepted.
 */
@Composable
fun FirmoEditableTitle(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    label: String,
    modifier: Modifier = Modifier,
    maxLength: Int = Int.MAX_VALUE,
) {
    val focusManager = LocalFocusManager.current
    val scheme = MaterialTheme.colorScheme
    val textStyle = MaterialTheme.typography.headlineSmall
    val fieldState = rememberTextFieldState(value)
    val currentValue by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)

    // External value -> field (only when it really differs, to keep the cursor while typing).
    LaunchedEffect(value) {
        if (fieldState.text.toString() != value) fieldState.setTextAndPlaceCursorAtEnd(value)
    }
    // Field -> caller.
    LaunchedEffect(fieldState) {
        snapshotFlow { fieldState.text.toString() }.collect { text ->
            if (text != currentValue) currentOnValueChange(text)
        }
    }

    BasicTextField(
        state = fieldState,
        modifier = modifier.semantics { contentDescription = label },
        inputTransformation = if (maxLength == Int.MAX_VALUE) null else InputTransformation.maxLengthTrim(maxLength),
        textStyle = textStyle.copy(color = scheme.onSurface),
        lineLimits = TextFieldLineLimits.SingleLine,
        cursorBrush = SolidColor(scheme.primary),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done,
        ),
        onKeyboardAction = { focusManager.clearFocus() },
        decorator = TextFieldDecorator { innerTextField ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FirmoTheme.spacing.xs),
            ) {
                // fill = false: the pencil stays right after the text instead of at the far end.
                Box(modifier = Modifier.weight(1f, fill = false)) {
                    if (fieldState.text.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = textStyle,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    innerTextField()
                }
                Icon(
                    painter = painterResource(Res.drawable.ic_edit),
                    contentDescription = null, // The field itself carries the label.
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        },
    )
}

@Preview
@Composable
private fun FirmoEditableTitlePreview() {
    FirmoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            var name by remember { mutableStateOf("") }
            FirmoEditableTitle(
                value = name,
                onValueChange = { name = it },
                placeholder = "Nueva firma",
                label = "Nombre de la firma",
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview
@Composable
private fun FirmoEditableTitleFilledPreview() {
    FirmoTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            FirmoEditableTitle(
                value = "Firma corta",
                onValueChange = {},
                placeholder = "Nueva firma",
                label = "Nombre de la firma",
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
