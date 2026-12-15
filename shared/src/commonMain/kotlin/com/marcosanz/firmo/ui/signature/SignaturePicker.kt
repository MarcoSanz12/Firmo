package com.marcosanz.firmo.ui.signature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.domain.model.Signature
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.ic_add
import com.marcosanz.firmo.resources.sign_document_add_new_signature
import com.marcosanz.firmo.resources.sign_document_picker_empty
import com.marcosanz.firmo.resources.sign_document_picker_title
import com.marcosanz.firmo.resources.sign_document_place_signature
import com.marcosanz.firmo.ui.components.FirmoButtonVariant
import com.marcosanz.firmo.ui.components.FirmoPillButton
import com.marcosanz.firmo.ui.theme.FirmoTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * List to choose the signature to place on the document: "Add new signature" first, then the
 * saved signatures. Shown in a bottom sheet ([SignaturePickerSheet]) or in a side panel.
 */
@Composable
fun SignaturePickerContent(
    signatures: List<Signature>,
    onSignatureClick: (signatureId: Long) -> Unit,
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(FirmoTheme.spacing.md),
) {
    val spacing = FirmoTheme.spacing
    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        item(key = "title") {
            Text(
                text = stringResource(Res.string.sign_document_picker_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() },
            )
        }
        item(key = "create") {
            FirmoPillButton(
                text = stringResource(Res.string.sign_document_add_new_signature),
                onClick = onCreateClick,
                variant = FirmoButtonVariant.Tonal,
                leadingIcon = painterResource(Res.drawable.ic_add),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (signatures.isEmpty()) {
            item(key = "empty") {
                Text(
                    text = stringResource(Res.string.sign_document_picker_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(items = signatures, key = { it.id }) { signature ->
            SignatureCard(
                signature = signature,
                onClick = { onSignatureClick(signature.id) },
                onClickLabel = stringResource(Res.string.sign_document_place_signature),
                modifier = Modifier.animateItem(),
            )
        }
    }
}

/** [SignaturePickerContent] in a modal bottom sheet, for compact layouts. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignaturePickerSheet(
    signatures: List<Signature>,
    onSignatureClick: (signatureId: Long) -> Unit,
    onCreateClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        SignaturePickerContent(
            signatures = signatures,
            onSignatureClick = onSignatureClick,
            onCreateClick = onCreateClick,
            contentPadding = PaddingValues(
                start = FirmoTheme.spacing.pageMargin,
                end = FirmoTheme.spacing.pageMargin,
                bottom = FirmoTheme.spacing.lg,
            ),
        )
    }
}

@Preview
@Composable
private fun SignaturePickerContentPreview() {
    FirmoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            SignaturePickerContent(
                signatures = SignaturePreviewData.signatures,
                onSignatureClick = {},
                onCreateClick = {},
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview
@Composable
private fun SignaturePickerContentEmptyPreview() {
    FirmoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            SignaturePickerContent(
                signatures = emptyList(),
                onSignatureClick = {},
                onCreateClick = {},
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
            )
        }
    }
}
