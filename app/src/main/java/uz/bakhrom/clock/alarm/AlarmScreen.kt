package uz.bakhrom.clock.alarm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.bakhrom.clock.core.ClockIcons_Add
import uz.bakhrom.clock.core.ClockIcons_Delete
import uz.bakhrom.clock.core.ClockIcons_Alarm
import uz.bakhrom.clock.core.WEEK_DAYS
import uz.bakhrom.clock.core.formatClock
import uz.bakhrom.clock.core.is24HourFormat
import uz.bakhrom.clock.core.timeUntilLabel
import java.util.Calendar
import java.util.TimeZone

@Composable
fun AlarmScreen(vm: AlarmViewModel = viewModel()) {
    val context = LocalContext.current
    val alarms by vm.alarms.collectAsState()
    val nextSystemAlarm by vm.nextSystemAlarm.collectAsState()
    val use24h = remember { context.is24HourFormat() }

    var editing by remember { mutableStateOf<Alarm?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    LaunchedEffect(alarms) { vm.refreshSystemAlarm() }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                SystemAlarmCard(
                    nextSystemAlarm = nextSystemAlarm,
                    use24h = use24h,
                    onOpenSystemClock = { vm.openSystemAlarms(context) },
                )
            }

            if (alarms.isEmpty()) {
                item { EmptyAlarms() }
            } else {
                items(alarms, key = { it.id }) { alarm ->
                    AlarmRow(
                        alarm = alarm,
                        use24h = use24h,
                        onToggle = { vm.toggle(alarm.id, it) },
                        onDelete = { vm.remove(alarm.id) },
                        onClick = {
                            editing = alarm
                            showEditor = true
                        },
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editing = null
                showEditor = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
        ) {
            Icon(ClockIcons_Add, contentDescription = "Signal qo'shish")
        }
    }

    if (showEditor) {
        val current = editing
        AlarmEditorDialog(
            initial = current,
            use24h = use24h,
            onDismiss = { showEditor = false },
            onSave = { alarm, alsoSystem ->
                showEditor = false
                val added = if (alsoSystem) vm.addToSystemClock(context, alarm) else false
                val toSave = alarm.copy(inSystemClock = added)
                if (current == null) vm.add(toSave) else vm.replace(toSave)
                vm.refreshSystemAlarm()
            },
        )
    }
}

@Composable
private fun SystemAlarmCard(
    nextSystemAlarm: Long?,
    use24h: Boolean,
    onOpenSystemClock: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    ClockIcons_Alarm,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Telefondagi signallar",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (nextSystemAlarm != null) {
                    val time = formatClock(nextSystemAlarm, TimeZone.getDefault(), use24h)
                    "Eng yaqin signal: " + time + " — " + timeUntilLabel(nextSystemAlarm)
                } else {
                    "Hozircha rejalashtirilgan signal yo'q."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(Modifier.height(12.dp))
            FilledTonalButton(onClick = onOpenSystemClock) {
                Text("Telefon signallarini ochish")
            }
        }
    }
}

@Composable
private fun EmptyAlarms() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            ClockIcons_Alarm,
            contentDescription = null,
            modifier = Modifier
                .size(56.dp)
                .alpha(0.4f),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Hali signal yo'q",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            "Qo'shish uchun + tugmasini bosing",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlarmRow(
    alarm: Alarm,
    use24h: Boolean,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = formatClock(alarm.hour, alarm.minute, use24h),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Light,
                    color = if (alarm.enabled) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
                Text(
                    text = buildString {
                        append(daysLabel(alarm))
                        if (alarm.label.isNotBlank()) append(" · " + alarm.label)
                        if (alarm.inSystemClock) append(" · telefon soatida")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (alarm.enabled) {
                    Text(
                        text = timeUntilLabel(alarm.nextTriggerAt()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Switch(checked = alarm.enabled, onCheckedChange = onToggle)
            IconButton(onClick = onDelete) {
                Icon(
                    ClockIcons_Delete,
                    contentDescription = "O'chirish",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private val WORKDAYS = setOf(
    Calendar.MONDAY,
    Calendar.TUESDAY,
    Calendar.WEDNESDAY,
    Calendar.THURSDAY,
    Calendar.FRIDAY,
)

private fun daysLabel(alarm: Alarm): String = when {
    alarm.days.isEmpty() -> "Bir marta"
    alarm.days.size == 7 -> "Har kuni"
    alarm.days == WORKDAYS -> "Ish kunlari"
    alarm.days == setOf(Calendar.SATURDAY, Calendar.SUNDAY) -> "Dam olish kunlari"
    else -> WEEK_DAYS.filter { it.first in alarm.days }.joinToString(", ") { it.second }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlarmEditorDialog(
    initial: Alarm?,
    use24h: Boolean,
    onDismiss: () -> Unit,
    onSave: (Alarm, Boolean) -> Unit,
) {
    val nowCal = remember { Calendar.getInstance() }
    val state = rememberTimePickerState(
        initialHour = initial?.hour ?: nowCal.get(Calendar.HOUR_OF_DAY),
        initialMinute = initial?.minute ?: nowCal.get(Calendar.MINUTE),
        is24Hour = use24h,
    )
    var label by remember { mutableStateOf(initial?.label ?: "") }
    var days by remember { mutableStateOf(initial?.days ?: emptySet()) }
    var alsoSystem by remember { mutableStateOf(initial?.inSystemClock ?: true) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 24.dp),
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    if (initial == null) "Yangi signal" else "Signalni tahrirlash",
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(16.dp))

                TimePicker(state = state)

                Spacer(Modifier.height(8.dp))
                Text(
                    "Takrorlash",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    WEEK_DAYS.forEach { day ->
                        FilterChip(
                            selected = day.first in days,
                            onClick = {
                                days = if (day.first in days) days - day.first else days + day.first
                            },
                            label = { Text(day.second, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Nomi (ixtiyoriy)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = alsoSystem, onCheckedChange = { alsoSystem = it })
                    Column {
                        Text("Telefon soat ilovasiga ham qo'shish")
                        Text(
                            "Shunda signalni telefonning o'zi jiringlatadi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) { Text("Bekor qilish") }
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = {
                        val alarm = Alarm(
                            id = initial?.id ?: System.currentTimeMillis(),
                            hour = state.hour,
                            minute = state.minute,
                            label = label.trim(),
                            days = days,
                            enabled = true,
                        )
                        onSave(alarm, alsoSystem)
                    }) { Text("Saqlash") }
                }
            }
        }
    }
}
