package com.marcosanz.firmo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.action_back
import com.marcosanz.firmo.resources.ic_add
import com.marcosanz.firmo.resources.ic_chevron_left
import com.marcosanz.firmo.ui.theme.FirmoTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val TitleMinFontSize = 11.sp

/**
 * Screen header: optional back button, title, optional subtitle, trailing actions and a bottom
 * hairline.
 *
 * @param onBack when set, a back button is shown at the start of the title row.
 * @param backDescription accessibility label of the back button.
 * @param backIcon icon of the back button (e.g. a close icon to leave a selection mode).
 * @param horizontalPadding horizontal page margin of the header content.
 * @param trailing actions aligned to the end of the title row.
 */
@Composable
fun FirmoHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    backDescription: String = stringResource(Res.string.action_back),
    backIcon: Painter = painterResource(Res.drawable.ic_chevron_left),
    horizontalPadding: Dp = FirmoTheme.spacing.pageMargin,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    FirmoHeader(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                // autoSize only shrinks text that overflows: a single line makes a long title
                // overflow its width instead of wrapping onto a second line.
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = TitleMinFontSize,
                    maxFontSize = MaterialTheme.typography.headlineSmall.fontSize,
                    stepSize = 0.5.sp,
                ),
                modifier = Modifier.semantics { heading() },
            )
        },
        modifier = modifier,
        subtitle = subtitle,
        onBack = onBack,
        backDescription = backDescription,
        backIcon = backIcon,
        horizontalPadding = horizontalPadding,
        trailing = trailing,
    )
}

/**
 * [FirmoHeader] with a custom title slot, e.g. an editable title ([FirmoEditableTitle]).
 */
@Composable
fun FirmoHeader(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    backDescription: String = stringResource(Res.string.action_back),
    backIcon: Painter = painterResource(Res.drawable.ic_chevron_left),
    horizontalPadding: Dp = FirmoTheme.spacing.pageMargin,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val spacing = FirmoTheme.spacing

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = horizontalPadding,
                    end = horizontalPadding,
                    top = spacing.xs,
                    bottom = spacing.xs,
                ),
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                FirmoSmallIconButton(
                    icon = backIcon,
                    contentDescription = backDescription,
                    onClick = onBack,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                title()
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            trailing()
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Preview
@Composable
private fun FirmoHeaderBackPreview() {
    FirmoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            FirmoHeader(title = "Mis firmas", onBack = {}) {
                FirmoPillButton(
                    text = "Nueva",
                    onClick = {},
                    variant = FirmoButtonVariant.Tonal,
                    size = FirmoButtonSize.Small,
                    leadingIcon = painterResource(Res.drawable.ic_add),
                )
            }
        }
    }
}

@Preview
@Composable
private fun FirmoHeaderSubtitlePreview() {
    FirmoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            FirmoHeader(
                title = "Nueva firma",
                subtitle = "Elige color o goma y traza tu firma.",
                onBack = {},
                horizontalPadding = 16.dp,
            )
        }
    }
}
