package es.ramongodos.entrenamientoapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** (Tema 7) Variantes del componente «Acción mantenida» de Figma. */
enum class EstadoAccion(val color: Color) {
    INACTIVA(PaletaApp.GrisInactivo),      // no se detecta nada
    MANTENIENDO(PaletaApp.NaranjaRojizo),   // se detecta: la barra se llena
    HECHA(PaletaApp.TurquesaPrincipal),         // acción ejecutada
}

/**
 * (Tema 7) Componente «Acción mantenida» de Figma: le dice al usuario qué gesto, postura o sonrisa se ve y cuánto
 * falta para que cuente. Propiedades → parámetros: Estado → [estado], Texto → [texto], Progreso → [progreso].
 * Es una región viva: el lector de pantalla anuncia cuando cambia el texto.
 */
@Composable
fun AccionMantenida(estado: EstadoAccion, texto: String, progreso: Float, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().background(PaletaApp.GrisSuave, RoundedCornerShape(16.dp)).padding(14.dp).regionViva(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(texto, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = estado.color)
        Box(Modifier.fillMaxWidth().height(10.dp).background(PaletaApp.GrisBarra, RoundedCornerShape(5.dp))) {
            val lleno = if (estado == EstadoAccion.HECHA) 1f else progreso.coerceIn(0f, 1f)
            Box(Modifier.fillMaxWidth(lleno).height(10.dp).background(estado.color, RoundedCornerShape(5.dp)))
        }
    }
}
