package io.appfactory.ironrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.ironrack.R
import io.appfactory.ironrack.platform.RestTimerState
import io.appfactory.ironrack.ui.theme.TabularMetricStyle
import io.appfactory.ironrack.ui.theme.accentPrimaryTextColor

@Composable
fun RestTimerBanner(state: RestTimerState, onAdd30s: () -> Unit, onSkip: () -> Unit, modifier: Modifier = Modifier) {
    if (!state.isRunning) return

    Column(
        modifier =
        modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(12.dp))
            .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("rest_timer_banner"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                val label =
                    if (state.label == "Rest Timer") {
                        stringResource(R.string.rest_timer_default_label)
                    } else {
                        state.label
                    }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = state.formattedTime,
                    style = TabularMetricStyle,
                    color = accentPrimaryTextColor(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("rest_timer_countdown"),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilledTonalButton(
                    onClick = onAdd30s,
                    modifier = Modifier.testTag("rest_timer_add_30"),
                ) {
                    Text(stringResource(R.string.notif_rest_action_add_30), maxLines = 1)
                }
                TextButton(
                    onClick = onSkip,
                    modifier = Modifier.testTag("rest_timer_skip"),
                ) {
                    Text(stringResource(R.string.notif_rest_action_skip), maxLines = 1)
                }
            }
        }
        LinearProgressIndicator(
            progress = { state.progress },
            modifier = Modifier.fillMaxWidth().height(4.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainer,
        )
    }
}
