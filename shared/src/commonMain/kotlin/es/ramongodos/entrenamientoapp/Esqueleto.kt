package es.ramongodos.entrenamientoapp

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private val HUESOS = listOf(
    Parte.HOMBRO_IZQ to Parte.HOMBRO_DER, Parte.CADERA_IZQ to Parte.CADERA_DER,
    Parte.HOMBRO_IZQ to Parte.CADERA_IZQ, Parte.HOMBRO_DER to Parte.CADERA_DER,
    Parte.HOMBRO_IZQ to Parte.CODO_IZQ, Parte.CODO_IZQ to Parte.MUNECA_IZQ,
    Parte.HOMBRO_DER to Parte.CODO_DER, Parte.CODO_DER to Parte.MUNECA_DER,
    Parte.CADERA_IZQ to Parte.RODILLA_IZQ, Parte.RODILLA_IZQ to Parte.TOBILLO_IZQ,
    Parte.CADERA_DER to Parte.RODILLA_DER, Parte.RODILLA_DER to Parte.TOBILLO_DER,
)

/**
 * Cámara FRONTAL con el esqueleto y el marcador de encuadre encima. El borde cambia de color con el encuadre
 * (rojo / amarillo / verde) y el texto del marcador lo dice con palabras.
 * [modifier] debe darle proporción 3:4 (así coinciden los puntos del modelo con la imagen).
 * Con [usarCamara] = false no se enciende la cámara: la postura llega del maniquí (SimulacionEntrenamiento).
 */
@Composable
fun CamaraConEsqueleto(
    postura: Postura?,
    usarCamara: Boolean,
    modifier: Modifier = Modifier,
    alDetectar: (Deteccion) -> Unit,
) {
    val estadoEncuadre = encuadre(postura)
    Box(modifier.background(PaletaApp.FondoCamara)) {
        if (usarCamara) {
            CamaraEntrenamiento(Modifier.fillMaxSize(), alDetectar)
        } else {
            Text(
                "Cámara apagada: modo de prueba con el maniquí",
                color = PaletaApp.Blanco,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center).padding(16.dp),
            )
        }
        Canvas(Modifier.fillMaxSize()) {
            val p = postura ?: return@Canvas
            fun Punto.enPantalla() = Offset(x * size.width, y * size.height)
            for ((a, b) in HUESOS) {
                val pa = p.visible(a) ?: continue
                val pb = p.visible(b) ?: continue
                drawLine(PaletaApp.CianEsqueleto, pa.enPantalla(), pb.enPantalla(), strokeWidth = 6f)
            }
            p.puntos.values.filter { it.confianza > 0.6f }
                .forEach { drawCircle(PaletaApp.Blanco, 6f, it.enPantalla()) }
        }
        Box(Modifier.fillMaxSize().border(4.dp, estadoEncuadre.color))   // borde del encuadre, sobre el vídeo
        MarcadorEncuadre(estadoEncuadre, Modifier.align(Alignment.BottomCenter).padding(8.dp))
    }
}
