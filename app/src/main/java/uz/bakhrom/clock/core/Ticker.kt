package uz.bakhrom.clock.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay

/**
 * Har [periodMs] millisekundda joriy vaqtni yangilab turadigan state.
 * Ekran ko'rinmay qolganda LaunchedEffect to'xtaydi.
 */
@Composable
fun rememberNowTicker(periodMs: Long = 1000L): State<Long> {
    val now = remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(periodMs) {
        while (true) {
            now.longValue = System.currentTimeMillis()
            // keyingi to'liq sekundgacha kutamiz, shunda soat "sakramaydi"
            val wait = periodMs - (System.currentTimeMillis() % periodMs)
            delay(if (wait <= 0) periodMs else wait)
        }
    }
    return now
}
