package uz.bakhrom.clock.world

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.bakhrom.clock.core.ClockIcons_Add
import uz.bakhrom.clock.core.ClockIcons_Check
import uz.bakhrom.clock.core.ClockIcons_Close
import uz.bakhrom.clock.core.ClockIcons_Search
import uz.bakhrom.clock.core.AnalogClock
import uz.bakhrom.clock.core.ClockIcons_Globe
import uz.bakhrom.clock.core.dayOffsetLabel
import uz.bakhrom.clock.core.formatClock
import uz.bakhrom.clock.core.formatClockWithSeconds
import uz.bakhrom.clock.core.formatDate
import uz.bakhrom.clock.core.is24HourFormat
import uz.bakhrom.clock.core.offsetLabel
import uz.bakhrom.clock.core.rememberNowTicker
import java.util.Locale
import java.util.TimeZone

@Composable
fun WorldClockScreen(vm: WorldClockViewModel = viewModel()) {
    val context = LocalContext.current
    val use24h = remember { context.is24HourFormat() }
    val zones by vm.zones.collectAsState()
    val now by rememberNowTicker()
    var showPicker by remember { mutableStateOf(false) }

    val localZone = remember { TimeZone.getDefault() }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                LocalClockCard(now = now, zone = localZone, use24h = use24h)
            }

            if (zones.isNotEmpty()) {
                item {
                    Text(
                        "Boshqa shaharlar",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }

            items(zones, key = { it }) { zoneId ->
                CityRow(
                    zoneId = zoneId,
                    now = now,
                    use24h = use24h,
                    onRemove = { vm.remove(zoneId) },
                )
            }

            if (zones.isEmpty()) {
                item {
                    Text(
                        "Shahar qo'shish uchun + tugmasini bosing",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { showPicker = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
        ) {
            Icon(ClockIcons_Add, contentDescription = "Shahar qo'shish")
        }
    }

    if (showPicker) {
        CityPickerDialog(
            now = now,
            use24h = use24h,
            selected = zones.toSet(),
            onDismiss = { showPicker = false },
            onToggle = { city ->
                if (city.zoneId in zones) vm.remove(city.zoneId) else vm.add(city.zoneId)
            },
        )
    }
}

@Composable
private fun LocalClockCard(now: Long, zone: TimeZone, use24h: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AnalogClock(
                millis = now,
                zone = zone,
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .aspectRatio(1f),
                dialColor = MaterialTheme.colorScheme.surface,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = formatClockWithSeconds(now, zone, use24h),
                fontSize = 44.sp,
                fontWeight = FontWeight.Light,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = formatDate(now, zone),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = cityForZone(zone.id).let { it.city + " · " + zone.id },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CityRow(
    zoneId: String,
    now: Long,
    use24h: Boolean,
    onRemove: () -> Unit,
) {
    val city = remember(zoneId) { cityForZone(zoneId) }
    val zone = remember(zoneId) { TimeZone.getTimeZone(zoneId) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(city.city, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = offsetLabel(zone, now) + " · " + dayOffsetLabel(zone, now),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = formatClock(now, zone, use24h),
                fontSize = 30.sp,
                fontWeight = FontWeight.Light,
            )
            IconButton(onClick = onRemove) {
                Icon(
                    ClockIcons_Close,
                    contentDescription = "O'chirish",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CityPickerDialog(
    now: Long,
    use24h: Boolean,
    selected: Set<String>,
    onDismiss: () -> Unit,
    onToggle: (WorldCity) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        val q = query.trim().lowercase(Locale.getDefault())
        if (q.isEmpty()) {
            WORLD_CITIES
        } else {
            WORLD_CITIES.filter {
                it.city.lowercase(Locale.getDefault()).contains(q) ||
                    it.country.lowercase(Locale.getDefault()).contains(q) ||
                    it.zoneId.lowercase(Locale.getDefault()).contains(q)
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        ClockIcons_Globe,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.size(8.dp))
                    Text("Shahar qo'shish", style = MaterialTheme.typography.titleLarge)
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Qidirish") },
                    leadingIcon = { Icon(ClockIcons_Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(Modifier.height(340.dp)) {
                    items(filtered, key = { it.zoneId }) { city ->
                        val zone = remember(city.zoneId) { TimeZone.getTimeZone(city.zoneId) }
                        val isSelected = city.zoneId in selected
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggle(city) }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(city.city, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    city.country + " · " + offsetLabel(zone, now),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                formatClock(now, zone, use24h),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (isSelected) {
                                Spacer(Modifier.size(8.dp))
                                Icon(
                                    ClockIcons_Check,
                                    contentDescription = "Qo'shilgan",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) { Text("Tayyor") }
                }
            }
        }
    }
}
