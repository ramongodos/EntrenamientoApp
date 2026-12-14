package es.ramongodos.entrenamientoapp

import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay

/** Deslizadores del maniquí (el cuerpo de mentira está en PosturaManiqui.kt). Cada 100 ms manda la postura, como haría la cámara. */
@Composable
fun Maniqui(alDetectar: (Postura) -> Unit) {
    var rodilla by remember { mutableFloatStateOf(175f) }
    var brazos by remember { mutableFloatStateOf(0f) }
    val avisar by rememberUpdatedState(alDetectar)
    val r by rememberUpdatedState(rodilla)
    val b by rememberUpdatedState(brazos)

    Text("Rodilla: ${rodilla.toInt()}°  (180 = de pie, 90 = abajo)")
    Slider(value = rodilla, onValueChange = { rodilla = it }, valueRange = 60f..180f)
    Text("Brazos: ${brazos.toInt()}°  (0 = abajo, 90 = en cruz)")
    Slider(value = brazos, onValueChange = { brazos = it }, valueRange = 0f..90f)

    LaunchedEffect(Unit) {
        while (true) {
            avisar(posturaManiqui(r, b))
            delay(100)
        }
    }
}
