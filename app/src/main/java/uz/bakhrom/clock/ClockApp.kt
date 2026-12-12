package uz.bakhrom.clock

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import uz.bakhrom.clock.alarm.AlarmScreen
import uz.bakhrom.clock.core.ClockIcons_Alarm
import uz.bakhrom.clock.core.ClockIcons_Globe
import uz.bakhrom.clock.core.ClockIcons_Hourglass
import uz.bakhrom.clock.core.ClockIcons_Stopwatch
import uz.bakhrom.clock.stopwatch.StopwatchScreen
import uz.bakhrom.clock.timer.TimerScreen
import uz.bakhrom.clock.world.WorldClockScreen

private enum class ClockTab(val title: String, val icon: ImageVector) {
    ALARM("Alarm", ClockIcons_Alarm),
    WORLD("World clock", ClockIcons_Globe),
    STOPWATCH("Stopwatch", ClockIcons_Stopwatch),
    TIMER("Timer", ClockIcons_Hourglass),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClockApp() {
    var selected by rememberSaveable { mutableStateOf(ClockTab.ALARM) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(selected.title) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        bottomBar = {
            NavigationBar {
                ClockTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selected == tab,
                        onClick = { selected = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.title) },
                        label = { Text(tab.title, maxLines = 1) },
                    )
                }
            }
        },
    ) { innerPadding ->
        // Har bir bo'lim o'z ViewModel'iga ega; ViewModel Activity bilan yashaydi,
        // shuning uchun bo'lim almashtirilganda ham sekundomer va taymer ishlashda davom etadi.
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (selected) {
                ClockTab.ALARM -> AlarmScreen()
                ClockTab.WORLD -> WorldClockScreen()
                ClockTab.STOPWATCH -> StopwatchScreen()
                ClockTab.TIMER -> TimerScreen()
            }
        }
    }
}
