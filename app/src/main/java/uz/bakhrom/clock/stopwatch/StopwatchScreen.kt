package uz.bakhrom.clock.stopwatch

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.bakhrom.clock.core.ClockIcons_Play
import uz.bakhrom.clock.core.ClockIcons_Refresh
import uz.bakhrom.clock.core.ClockIcons_Flag
import uz.bakhrom.clock.core.ClockIcons_Pause
import uz.bakhrom.clock.core.formatStopwatch

@Composable
fun StopwatchScreen(vm: StopwatchViewModel = viewModel()) {
    val elapsed by vm.elapsedMs.collectAsState()
    val running by vm.running.collectAsState()
    val laps by vm.laps.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .aspectRatio(1f),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(
                progress = { (elapsed % 60_000L) / 60_000f },
                modifier = Modifier.fillMaxSize(),
                strokeWidth = 6.dp,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Text(
                text = formatStopwatch(elapsed),
                fontSize = 46.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Light,
            )
        }

        Spacer(Modifier.height(28.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilledTonalIconButton(
                onClick = { vm.reset() },
                enabled = vm.hasStarted,
                modifier = Modifier.size(64.dp),
            ) {
                Icon(
                    ClockIcons_Refresh,
                    contentDescription = "Nolga qaytarish",
                    modifier = Modifier.size(28.dp),
                )
            }

            FilledIconButton(
                onClick = { vm.startOrPause() },
                modifier = Modifier.size(84.dp),
                colors = if (running) {
                    IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    )
                } else {
                    IconButtonDefaults.filledIconButtonColors()
                },
            ) {
                Icon(
                    imageVector = if (running) ClockIcons_Pause else ClockIcons_Play,
                    contentDescription = if (running) "Pauza" else "Boshlash",
                    modifier = Modifier.size(40.dp),
                )
            }

            FilledTonalIconButton(
                onClick = { vm.lap() },
                enabled = running,
                modifier = Modifier.size(64.dp),
            ) {
                Icon(
                    ClockIcons_Flag,
                    contentDescription = "Krug",
                    modifier = Modifier.size(26.dp),
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        if (laps.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
            ) {
                LapCell("Krug", Modifier.weight(1f))
                LapCell("Oraliq", Modifier.weight(1.4f))
                LapCell("Umumiy", Modifier.weight(1.4f))
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            LazyColumn(Modifier.fillMaxWidth()) {
                items(laps, key = { it.index }) { lap ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                    ) {
                        Text(
                            text = lap.index.toString(),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            text = formatStopwatch(lap.splitMs),
                            modifier = Modifier.weight(1.4f),
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            text = formatStopwatch(lap.totalMs),
                            modifier = Modifier.weight(1.4f),
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}

@Composable
private fun LapCell(text: String, modifier: Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
