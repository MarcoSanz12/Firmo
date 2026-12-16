package com.marcosanz.firmo.feature.f03_legal_info.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.domain.model.OpenSourceLibrary
import com.marcosanz.firmo.domain.model.UsedLibrary
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.app_version_label
import com.marcosanz.firmo.resources.ic_chevron_right
import com.marcosanz.firmo.resources.ic_open_in_new
import androidx.compose.ui.graphics.painter.Painter
import com.marcosanz.firmo.resources.library_activity_compose
import com.marcosanz.firmo.resources.library_compose_multiplatform
import com.marcosanz.firmo.resources.library_compose_unstyled
import com.marcosanz.firmo.resources.library_filekit
import com.marcosanz.firmo.resources.library_koin
import com.marcosanz.firmo.resources.library_kotlin
import com.marcosanz.firmo.resources.library_kotlinx_coroutines
import com.marcosanz.firmo.resources.library_kotlinx_datetime
import com.marcosanz.firmo.resources.library_kotlinx_serialization
import com.marcosanz.firmo.resources.library_lifecycle
import com.marcosanz.firmo.resources.library_navigation3
import com.marcosanz.firmo.resources.library_pdfbox
import com.marcosanz.firmo.resources.library_pdfbox_android
import com.marcosanz.firmo.resources.library_room
import com.marcosanz.firmo.resources.library_sqlite
import com.marcosanz.firmo.ui.components.FirmoTag
import com.marcosanz.firmo.ui.theme.FirmoTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Section with a title and its content below. */
@Composable
internal fun LegalSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(FirmoTheme.spacing.sm),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        content()
    }
}

/**
 * Bordered card of the legal screens. Clickable, with [trailingIcon] at the end, when [onClick]
 * is set.
 *
 * @param trailingIcon hint of where the click leads; a chevron (another screen) by default.
 */
@Composable
internal fun LegalCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailingIcon: Painter = painterResource(Res.drawable.ic_chevron_right),
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = FirmoTheme.spacing
    val body: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(spacing.md),
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
                content = content,
            )
            if (onClick != null) {
                Icon(
                    painter = trailingIcon,
                    contentDescription = null,
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
    val shape = MaterialTheme.shapes.medium
    val border = BorderStroke(1.dp, scheme.outlineVariant)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = scheme.surfaceContainerLowest,
            border = border,
            content = body,
        )
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = scheme.surfaceContainerLowest,
            border = border,
            content = body,
        )
    }
}

/**
 * Library card: name, what it does in the app and the version in use. Tapping it opens the
 * library's website ([onClick]), hinted by an "open in new" icon.
 */
@Composable
internal fun LibraryItem(
    library: UsedLibrary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = FirmoTheme.spacing
    LegalCard(
        modifier = modifier,
        onClick = onClick,
        trailingIcon = painterResource(Res.drawable.ic_open_in_new),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                Text(
                    text = library.library.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(library.library.description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FirmoTag(text = stringResource(Res.string.app_version_label, library.version))
        }
    }
}

/** One label/value row of [TechDetailsCard]. */
internal data class TechDetail(val label: String, val value: String)

/** Card with label/value rows separated by hairlines ("Technical details"). */
@Composable
internal fun TechDetailsCard(
    rows: List<TechDetail>,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = FirmoTheme.spacing
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = scheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, scheme.outlineVariant),
    ) {
        Column {
            rows.forEachIndexed { index, row ->
                if (index > 0) HorizontalDivider(color = scheme.outlineVariant)
                Row(
                    modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = row.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = row.value,
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurface,
                        textAlign = TextAlign.End,
                    )
                }
            }
        }
    }
}

/** What the library does in the app, shown under its name. */
internal val OpenSourceLibrary.description: StringResource
    get() = when (this) {
        OpenSourceLibrary.ComposeMultiplatform -> Res.string.library_compose_multiplatform
        OpenSourceLibrary.Kotlin -> Res.string.library_kotlin
        OpenSourceLibrary.KotlinxCoroutines -> Res.string.library_kotlinx_coroutines
        OpenSourceLibrary.KotlinxSerialization -> Res.string.library_kotlinx_serialization
        OpenSourceLibrary.KotlinxDatetime -> Res.string.library_kotlinx_datetime
        OpenSourceLibrary.Lifecycle -> Res.string.library_lifecycle
        OpenSourceLibrary.Navigation3 -> Res.string.library_navigation3
        OpenSourceLibrary.Koin -> Res.string.library_koin
        OpenSourceLibrary.Room -> Res.string.library_room
        OpenSourceLibrary.Sqlite -> Res.string.library_sqlite
        OpenSourceLibrary.FileKit -> Res.string.library_filekit
        OpenSourceLibrary.ComposeUnstyled -> Res.string.library_compose_unstyled
        OpenSourceLibrary.ActivityCompose -> Res.string.library_activity_compose
        OpenSourceLibrary.PdfBoxAndroid -> Res.string.library_pdfbox_android
        OpenSourceLibrary.PdfBox -> Res.string.library_pdfbox
    }

/** Sample data for the previews of the legal screens. */
internal object LegalPreviewData {
    val libraries = listOf(
        UsedLibrary(OpenSourceLibrary.ComposeMultiplatform, "1.13.0"),
        UsedLibrary(OpenSourceLibrary.Koin, "4.2.2"),
        UsedLibrary(OpenSourceLibrary.Room, "2.8.5"),
        UsedLibrary(OpenSourceLibrary.FileKit, "0.17.1"),
        UsedLibrary(OpenSourceLibrary.PdfBoxAndroid, "2.0.27.0"),
    )
}

@Preview
@Composable
private fun LegalComponentsPreview() {
    FirmoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                LegalSection(title = "Librerías utilizadas") {
                    LegalPreviewData.libraries.take(2).forEach { LibraryItem(it, onClick = {}) }
                }
                LegalCard(onClick = {}) {
                    Text("Tarjeta pulsable", style = MaterialTheme.typography.bodyMedium)
                }
                TechDetailsCard(
                    rows = listOf(
                        TechDetail("Versión instalada", "1.0.0 (1)"),
                        TechDetail("Almacenamiento", "Solo en el dispositivo"),
                    ),
                )
            }
        }
    }
}
