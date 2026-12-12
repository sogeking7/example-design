package io.baseui.foundation

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import io.baseui.theme.BaseMotion
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Whether to show the pressed look. Unlike `collectIsPressedAsState`, a press stays for at least
 * [BaseMotion.timing200], so that a quick tap is seen too.
 */
@Composable
internal fun InteractionSource.collectIsShownPressedAsState(): State<Boolean> {
    val shown = remember(this) { mutableStateOf(false) }
    LaunchedEffect(this) {
        var held: Job? = null
        interactions.collect {
            when (it) {
                is PressInteraction.Press -> {
                    held?.cancel()
                    shown.value = true
                    held = launch { delay(BaseMotion.timing200.toLong()) }
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    val pressing = held
                    held = launch {
                        pressing?.join()
                        shown.value = false
                    }
                }
            }
        }
    }
    return shown
}
