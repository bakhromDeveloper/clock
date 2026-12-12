package uz.bakhrom.clock.timer

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.bakhrom.clock.core.ClockIcons_Add
import uz.bakhrom.clock.core.ClockIcons_Close
import uz.bakhrom.clock.core.ClockIcons_Play
import uz.bakhrom.clock.core.ClockIcons_Refresh
import uz.bakhrom.clock.core.ClockIcons_Hourglass
import uz.bakhrom.clock.core.ClockIcons_Pause
import uz.bakhrom.clock.core.ClockIcons_Stop
import uz.bakhrom.clock.core.formatCountdown

private val PRESETS = listOf(1, 5, 10, 15, 30, 60)

@Composable
fun TimerScreen(vm: TimerViewModel = viewModel()) {
    val state by vm.state.collectAsState()

    when (state) {
        TimerState.IDLE -> TimerSetup(vm)
        else -> TimerRunning(vm, state)
    }
}

@Composable
private fun TimerSetup(vm: TimerViewModel) {
    val input by vm.input.collectAsState()
    val millis = vm.inputMillis

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))
        DurationDisplay(input)
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
            PRESETS.take(3).forEach { minutes ->
                AssistChip(
                    onClick = { vm.startPreset(minutes) },
                    label = { Text(minutes.toString() + " daq") },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
            PRESETS.drop(3).forEach { minutes ->
                AssistChip(
                    onClick = { vm.startPreset(minutes) },
                    label = { Text(minutes.toString() + " daq") },
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Keypad(
            onDigit = vm::onDigit,
            onBackspace = vm::onBackspace,
            onClear = vm::clearInput,
        )

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { vm.startFromInput() },
            enabled = millis > 0L,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            Icon(ClockIcons_Play, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Boshlash", fontSize = 17.sp)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun DurationDisplay(input: String) {
    val padded = input.padStart(6, '0')
    val hours = padded.substring(0, 2)
    val minutes = padded.substring(2, 4)
    val seconds = padded.substring(4, 6)
    val activeFrom = 6 - input.length

    Row(verticalAlignment = Alignment.Bottom) {
        DurationPart(hours, "s", 0, activeFrom)
        Spacer(Modifier.width(10.dp))
        DurationPart(minutes, "d", 2, activeFrom)
        Spacer(Modifier.width(10.dp))
        DurationPart(seconds, "s", 4, activeFrom)
    }
}

@Composable
private fun DurationPart(value: String, unit: String, startIndex: Int, activeFrom: Int) {
    val isActive = startIndex + 1 >= activeFrom
    val color = if (isActive) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    }
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = value,
            fontSize = 56.sp,
            fontWeight = FontWeight.Light,
            fontFamily = FontFamily.Monospace,
            color = color,
        )
        Text(
            text = unit,
            fontSize = 20.sp,
            color = color,
            modifier = Modifier.padding(bottom = 10.dp, start = 2.dp),
        )
    }
}

@Composable
private fun Keypad(
    onDigit: (Int) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
) {
    val rows = listOf(
        listOf(1, 2, 3),
        listOf(4, 5, 6),
        listOf(7, 8, 9),
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                row.forEach { digit ->
                    KeypadButton(
                        modifier = Modifier.weight(1f),
                        onClick = { onDigit(digit) },
                    ) {
                        Text(digit.toString(), fontSize = 24.sp)
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            KeypadButton(modifier = Modifier.weight(1f), onClick = onClear) {
                Icon(ClockIcons_Close, contentDescription = "Tozalash")
            }
            KeypadButton(modifier = Modifier.weight(1f), onClick = { onDigit(0) }) {
                Text("0", fontSize = 24.sp)
            }
            KeypadButton(modifier = Modifier.weight(1f), onClick = onBackspace) {
                Text("⌫", fontSize = 22.sp)
            }
        }
    }
}

@Composable
private fun KeypadButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.height(58.dp),
        colors = ButtonDefaults.textButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        content()
    }
}

@Composable
private fun TimerRunning(vm: TimerViewModel, state: TimerState) {
    val remaining by vm.remainingMs.collectAsState()
    val total by vm.totalMs.collectAsState()
    val finished = state == TimerState.FINISHED
    val volumeIsZero = remember(finished) { finished && vm.alarmVolumeIsZero() }

    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseAlpha",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(32.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .aspectRatio(1f),
            contentAlignment = Alignment.Center,
        ) {
            val progress = if (total > 0L) remaining.toFloat() / total.toFloat() else 0f
            CircularProgressIndicator(
                progress = { if (finished) 1f else progress },
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (finished) pulse else 1f),
                strokeWidth = 8.dp,
                color = if (finished) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                },
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (finished) {
                    Icon(
                        ClockIcons_Hourglass,
                        contentDescription = null,
                        modifier = Modifier.size(36.dp),
                        tint = MaterialTheme.colorScheme.error,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Vaqt tugadi!",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.error,
                    )
                } else {
                    Text(
                        text = formatCountdown(remaining),
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Light,
                        fontFamily = FontFamily.Monospace,
                    )
                    if (state == TimerState.PAUSED) {
                        Text(
                            "Pauzada",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (volumeIsZero) {
            Text(
                "Signal ovozi 0 ga qo'yilgan — telefon faqat tebranadi",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(12.dp))

        if (finished) {
            Button(
                onClick = { vm.stopAlarm() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = Color.White,
                ),
            ) {
                Icon(ClockIcons_Stop, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("To'xtatish", fontSize = 18.sp)
            }
            Spacer(Modifier.height(10.dp))
            TextButton(onClick = { vm.restart() }) {
                Icon(ClockIcons_Refresh, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Yana shu vaqtga qo'yish")
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalIconButton(
                    onClick = { vm.reset() },
                    modifier = Modifier.size(64.dp),
                ) {
                    Icon(
                        ClockIcons_Stop,
                        contentDescription = "Bekor qilish",
                        modifier = Modifier.size(26.dp),
                    )
                }

                FilledIconButton(
                    onClick = {
                        if (state == TimerState.RUNNING) vm.pause() else vm.resume()
                    },
                    modifier = Modifier.size(84.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(),
                ) {
                    Icon(
                        imageVector = if (state == TimerState.RUNNING) {
                            ClockIcons_Pause
                        } else {
                            ClockIcons_Play
                        },
                        contentDescription = if (state == TimerState.RUNNING) {
                            "Pauza"
                        } else {
                            "Davom ettirish"
                        },
                        modifier = Modifier.size(40.dp),
                    )
                }

                FilledTonalIconButton(
                    onClick = { vm.addMinute() },
                    modifier = Modifier.size(64.dp),
                ) {
                    Icon(
                        ClockIcons_Add,
                        contentDescription = "+1 daqiqa",
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "+1 daqiqa qo'shish uchun o'ng tugmani bosing",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
