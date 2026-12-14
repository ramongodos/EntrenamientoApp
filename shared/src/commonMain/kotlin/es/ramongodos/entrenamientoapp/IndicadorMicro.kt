package es.ramongodos.entrenamientoapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics

/** Los cinco estados que se ven en el indicador de voz (el reconocedor tiene tres; el error y «hablando» se suman). */
enum class EstadoIndicador(val texto: String, val fondo: Color, val colorTexto: Color) {
    PARADO("Micrófono en espera", ColoresEstado.Neutro, PaletaApp.Blanco),
    ESCUCHANDO("Te escucho", ColoresEstado.Correcto, PaletaApp.Blanco),
    PROCESANDO("Procesando lo que has dicho…", ColoresEstado.Aviso, ColoresEstado.TextoSobreAviso),
    HABLANDO("Hablando: no te oigo ahora", ColoresEstado.Habla, PaletaApp.Blanco),
    ERROR("Problema con el micrófono", ColoresEstado.Error, PaletaApp.Blanco),
}

fun estadoIndicador(estado: EstadoVoz, error: String?, hablando: Boolean): EstadoIndicador = when {
    error != null -> EstadoIndicador.ERROR
    hablando -> EstadoIndicador.HABLANDO
    estado == EstadoVoz.ESCUCHANDO -> EstadoIndicador.ESCUCHANDO
    estado == EstadoVoz.PROCESANDO -> EstadoIndicador.PROCESANDO
    else -> EstadoIndicador.PARADO
}

/**
 * El componente «IndicadorMicro» de Figma. Estado con COLOR Y TEXTO y región viva: el lector de pantalla
 * anuncia cuando el micrófono pasa de escuchar a procesar, o cuando falla.
 * @param ayuda las palabras que valen en esta pantalla, p. ej. «pausa · sigue · siguiente».
 */
@Composable
fun IndicadorMicro(
    estado: EstadoVoz,
    error: String?,
    hablando: Boolean,
    ultimaOrden: RegistroOrden?,
    ayuda: String,
    modifier: Modifier = Modifier,
) {
    val e = estadoIndicador(estado, error, hablando)
    Column(
        modifier.fillMaxWidth().semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        EtiquetaEstado("🎤 ${e.texto}", e.fondo, e.colorTexto)
        if (error != null) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        Text("Di: $ayuda", style = MaterialTheme.typography.bodyMedium)
        Text(
            if (ultimaOrden == null) "Aún no has dado ninguna orden"
            else "Última orden: ${ultimaOrden.accion.etiqueta} (por ${ultimaOrden.origen.etiqueta.lowercase()})",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
