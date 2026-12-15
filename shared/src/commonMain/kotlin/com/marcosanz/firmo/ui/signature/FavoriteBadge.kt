package com.marcosanz.firmo.ui.signature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marcosanz.firmo.ui.theme.FirmoTheme
import com.marcosanz.firmo.resources.Res
import com.marcosanz.firmo.resources.ic_star
import com.marcosanz.firmo.resources.signature_favorite_badge
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Amber "Favorite" pill shown on the favorite signature. */
@Composable
fun FavoriteBadge(modifier: Modifier = Modifier) {
    val colors = FirmoTheme.colors
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = colors.favoriteBadge,
        contentColor = colors.onFavoriteBadge,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_star),
                contentDescription = null,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = stringResource(Res.string.signature_favorite_badge),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Preview
@Composable
private fun FavoriteBadgePreview() {
    FirmoTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            FavoriteBadge(modifier = Modifier.padding(16.dp))
        }
    }
}
