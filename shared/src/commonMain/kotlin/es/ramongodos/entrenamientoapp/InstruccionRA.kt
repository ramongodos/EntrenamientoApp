package es.ramongodos.entrenamientoapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** (Tema 8) Variantes del componente «Instrucción de RA» de Figma: una por fase de la experiencia. */
enum class FaseRA(val icono: String, val fondo: Color, val colorTexto: Color) {
    BUSCANDO("📱", PaletaApp.AmarilloAviso, PaletaApp.TextoSobreClaro),   // aún no hay suelo: hay que mover el dispositivo
    LISTO("👆", PaletaApp.NaranjaRojizo, PaletaApp.Blanco),            // hay suelo: ya se puede colocar
    COLOCADO("✅", PaletaApp.TurquesaPrincipal, PaletaApp.Blanco),          // el objeto está en su sitio
    PROBLEMA("⚠", PaletaApp.RojoError, PaletaApp.Blanco),          // poca luz, movimiento brusco…
}

/** En qué fase está la experiencia de RA. El aviso de un problema tiene prioridad sobre lo demás. */
fun faseRA(estado: EstadoRA): FaseRA = when {
    estado.aviso != null -> FaseRA.PROBLEMA
    estado.colocado -> FaseRA.COLOCADO
    estado.sueloEncontrado -> FaseRA.LISTO
    else -> FaseRA.BUSCANDO
}

/** Texto de la instrucción en cada fase. */
fun textoInstruccion(fase: FaseRA, estado: EstadoRA) = when (fase) {
    FaseRA.PROBLEMA -> estado.aviso ?: "Hay un problema con la cámara"
    FaseRA.BUSCANDO -> comoBuscar
    FaseRA.LISTO -> comoColocar
    FaseRA.COLOCADO -> "Esterilla colocada: muévete, no se mueve"
}


@Composable
fun InstruccionRA(fase: FaseRA, texto: String, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().background(fase.fondo, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp).regionViva(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(fase.icono, fontSize = 28.sp)
        Text(texto, color = fase.colorTexto, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}
