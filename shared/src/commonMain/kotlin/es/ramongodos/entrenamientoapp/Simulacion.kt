package es.ramongodos.entrenamientoapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** Los gestos que obedece la app y que se pueden simular sin cámara. */
private val GESTOS_SIMULABLES = listOf("None", "Open_Palm", "Thumb_Up")

/**
 * Modo «Sin cámara» del entrenamiento (para probar en un ordenador sin webcam o grabar la demo con control total):
 * el maniquí (rodilla y brazos) y tres botones de gesto. Manda una [Deteccion] igual que la cámara real.
 */
@Composable
fun SimulacionEntrenamiento(alDetectar: (Deteccion) -> Unit) {
    var gesto by remember { mutableStateOf("None") }
    val actual by rememberUpdatedState(gesto)
    Text("Gesto simulado:")
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (g in GESTOS_SIMULABLES) FilterChip(selected = g == gesto, onClick = { gesto = g }, label = { Text(enCastellano(g)) })
    }
    Maniqui { postura -> alDetectar(Deteccion(postura, Gesto(actual, if (actual == "None") 0f else 0.95f))) }
}

/** Modo «Sin cámara» del Resumen: un deslizador de sonrisa (0 a 100 %) mandado 15 veces por segundo. */
@Composable
fun SimulacionCara(alDetectar: (Cara) -> Unit) {
    var sonrisa by remember { mutableFloatStateOf(0f) }
    val s by rememberUpdatedState(sonrisa)
    val avisar by rememberUpdatedState(alDetectar)
    Column {
        Text("Sonrisa simulada: ${(sonrisa * 100).toInt()} %")
        Slider(value = sonrisa, onValueChange = { sonrisa = it })
    }
    LaunchedEffect(Unit) {
        while (true) {
            avisar(Cara(true, s, 1f, 1f))
            delay(66)
        }
    }
}
