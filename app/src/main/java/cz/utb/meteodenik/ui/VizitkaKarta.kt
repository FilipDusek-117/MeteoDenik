package cz.utb.meteodenik.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

@Composable
fun VizitkaKarta(
    jmeno: String,
    obor: String,
    email: String,
    modifier: Modifier = Modifier
) {
    // Read before the semantics lambda: stringResource is @Composable, the lambda is not.
    val avatarPopis = stringResource(R.string.vizitka_avatar_popis, jmeno)

    // Material 3 Card has no shadow by default (ElevatedCard does); the surface colour is ours.
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)   // clip first, then background -> round avatar
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    // TalkBack reads the name, not the initials
                    .semantics { contentDescription = avatarPopis },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = inicialy(jmeno),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // weight(1f): the text column takes only the remaining width, so long texts
            // are cut with an ellipsis instead of growing out of the card.
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = jmeno,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = obor,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.vizitka_email_popis, email),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** First letters of the first two words, e.g. "Jan Novák" -> "JN". */
private fun inicialy(jmeno: String): String =
    jmeno.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString(separator = "") { it.take(1) }
        .uppercase()

@Preview(name = "Vizitka — světlá", showBackground = true)
@Preview(name = "Vizitka — tmavá", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VizitkaKartaPreview() {
    MeteoDenikTheme {
        VizitkaKarta(
            jmeno = "Jan Novák",
            obor = "Informační technologie, 2. ročník",
            email = "j_novak@utb.cz",
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(name = "Vizitka — písmo 1,5×", showBackground = true, fontScale = 1.5f)
@Composable
private fun VizitkaKartaVelkePismoPreview() {
    MeteoDenikTheme {
        VizitkaKarta(
            jmeno = "Jan Maximilián Novák-Dvořáček",
            obor = "Softwarové inženýrství a informační technologie, 2. ročník",
            email = "jan.maximilian.novak-dvoracek@utb.cz",
            modifier = Modifier.padding(16.dp)
        )
    }
}
