package es.ramongodos.entrenamientoapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


enum class EstadoPermiso { SIN_PEDIR, CONCEDIDO, DENEGADO }

/**
 * Componente «Tarjeta de permiso» de Figma.
 * Propiedades de Figma → parámetros: Estado → [estado], Recurso → [recurso], Motivo → [motivo].
 */
@Composable
fun TarjetaPermiso(
    estado: EstadoPermiso,
    recurso: String,
    motivo: String,
    alPedir: () -> Unit,
    alAbrirAjustes: () -> Unit,
) {
    // Variables de color de Figma: fondo de cada variante.
    val fondo = when (estado) {
        EstadoPermiso.SIN_PEDIR -> Color(0xFFFFF3E0)
        EstadoPermiso.CONCEDIDO -> Color(0xFFB2F0E6)
        EstadoPermiso.DENEGADO -> Color(0xFFFF9797)
    }
    val titulo = when (estado) {
        EstadoPermiso.SIN_PEDIR -> "Necesito el $recurso"
        EstadoPermiso.CONCEDIDO -> "✅ $recurso permitido"
        EstadoPermiso.DENEGADO -> "Has rechazado el $recurso"
    }
    Column(
        Modifier.fillMaxWidth().background(fondo, RoundedCornerShape(16.dp)).padding(16.dp).regionViva(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Texto oscuro fijo: los fondos pastel de Figma no cambian con el tema.
        Text(titulo, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B1B1B))
        if (estado != EstadoPermiso.CONCEDIDO) Text(motivo, fontSize = 16.sp, color = Color(0xFF1B1B1B))
        when (estado) {
            EstadoPermiso.SIN_PEDIR -> Button(onClick = alPedir, modifier = Modifier.heightIn(min = 56.dp)) { Text("Permitir $recurso") }
            EstadoPermiso.DENEGADO -> {
                Button(onClick = alPedir, modifier = Modifier.heightIn(min = 56.dp)) { Text("Volver a pedir permiso") }
                Text("Si no aparece la pregunta, pulsa Abrir Ajustes y permítelo allí", fontSize = 16.sp, color = Color(0xFF1B1B1B))
                Button(onClick = alAbrirAjustes, modifier = Modifier.heightIn(min = 56.dp)) { Text("Abrir Ajustes") }
            }
            EstadoPermiso.CONCEDIDO -> {}
        }
    }
}
