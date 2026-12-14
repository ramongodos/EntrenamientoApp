package es.ramongodos.entrenamientoapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private const val SEGUNDOS_TRANSICION = 4

/** Texto de la explicación según qué cámara se apaga y cuál se enciende. */
fun explicacionTransicion(t: Transicion): String = when {
    t.a == UsoCamara.TRASERA ->
        "La Zona RA necesita la cámara TRASERA para ver el suelo y colocar la esterilla. " +
            "Solo puede haber una cámara encendida a la vez, así que la frontal permanece apagada mientras tanto."
    t.de == UsoCamara.TRASERA && t.a == UsoCamara.FRONTAL ->
        "Apagamos la cámara TRASERA y encendemos la FRONTAL, que es la que te ve entrenar y cuenta tus repeticiones. " +
            "Solo puede haber una cámara encendida a la vez. Apoya el móvil en el suelo, mirando hacia ti, a la distancia que has medido."
    t.de == UsoCamara.TRASERA -> "Apagamos la cámara TRASERA de la Zona RA. Solo puede haber una cámara encendida a la vez."
    else -> "Cambiamos de cámara: solo puede haber una encendida a la vez."
}

/**
 * Pantalla intermedia entre dos cámaras. Explica el cambio, da tiempo a que se libere la cámara anterior
 * y continúa sola a los [SEGUNDOS_TRANSICION] s (o antes, con el botón).
 */
@Composable
fun PantallaTransicion(transicion: Transicion, alContinuar: () -> Unit, alCancelar: () -> Unit) {
    var restantes by remember { mutableIntStateOf(SEGUNDOS_TRANSICION) }
    val continuar by rememberUpdatedState(alContinuar)
    LaunchedEffect(transicion) {
        while (restantes > 0) { delay(1000); restantes-- }
        continuar()
    }
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("📷 ${transicion.de.nombre}".takeIf { transicion.de != UsoCamara.NINGUNA } ?: "📴 sin cámara", fontSize = 20.sp)
            Text("→", fontSize = 28.sp)
            Text("📷 ${transicion.a.nombre}".takeIf { transicion.a != UsoCamara.NINGUNA } ?: "📴 sin cámara", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Text("Cambiamos de cámara", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(explicacionTransicion(transicion), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.regionViva())
        LinearProgressIndicator(
            progress = { 1f - restantes.toFloat() / SEGUNDOS_TRANSICION },
            modifier = Modifier.fillMaxWidth(),
        )
        Text("Continuamos en $restantes s…", style = MaterialTheme.typography.titleMedium, modifier = Modifier.regionViva())
        BotonGrande("Continuar ahora", alContinuar, Modifier.fillMaxWidth())
        BotonGrande("Cancelar", alCancelar, Modifier.fillMaxWidth(), destacado = false)
    }
}
