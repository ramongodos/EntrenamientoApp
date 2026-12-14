package es.ramongodos.entrenamientoapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/**
 * Mantiene el micrófono escuchando órdenes MIENTRAS la pantalla está abierta y [activa] es true (con el permiso
 * concedido). Los reconocedores escuchan una frase cada vez, así que esto vuelve a pedirles otra en cuanto acaban.
 *
 * Detalles que importan:
 *  - No escucha mientras la app habla ([Hablante.hablando]): si no, «siguiente ejercicio» dicho por la app
 *    la obedecería a ella misma. Y se descarta lo que se oyera justo entonces.
 *  - Si hay un error, espera 3 s antes de reintentar en vez de martillear al reconocedor.
 *  - Funciona también EN PAUSA: así se puede decir «sigue».
 */
@Composable
fun EscuchaContinua(reconocedor: Reconocedor, hablante: Hablante, activa: Boolean, alOir: (String) -> Unit) {
    val avisar by rememberUpdatedState(alOir)
    LaunchedEffect(activa) {
        while (isActive && activa) {
            if (!hablante.hablando && reconocedor.estado == EstadoVoz.PARADO) {
                reconocedor.escuchar { frase ->
                    if (frase.isNotBlank() && !hablante.hablando) avisar(frase)
                }
            }
            delay(if (reconocedor.error != null) 3000L else 400L)
        }
    }
}
