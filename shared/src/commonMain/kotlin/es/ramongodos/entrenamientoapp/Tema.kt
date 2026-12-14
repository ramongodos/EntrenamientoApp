package es.ramongodos.entrenamientoapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Colores de estado de la app. Siempre van con un texto: el color solo nunca es la única pista. */
object ColoresEstado {
    val Correcto = Color(0xFF00796B)      // verde azulado: entrenando, escuchando, bien colocado
    val Aviso = Color(0xFFFFB300)         // ámbar: pausa, procesando, ajustando (texto oscuro encima)
    val Error = Color(0xFFC62828)         // rojo: algo falla
    val Neutro = Color(0xFF546E7A)        // gris azulado: parado
    val Habla = Color(0xFF3949AB)         // índigo: la app está hablando
    val TextoSobreAviso = Color(0xFF1B1B1B)
}

private val EsquemaClaro = lightColorScheme(
    primary = Color(0xFF00796B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB2DFDB),
    onPrimaryContainer = Color(0xFF00201C),
    secondary = Color(0xFFD84315),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDBCF),
    onSecondaryContainer = Color(0xFF3B0A00),
    tertiary = Color(0xFF3949AB),
    onTertiary = Color.White,
    background = Color(0xFFF3F7F6),
    onBackground = Color(0xFF14201E),
    surface = Color.White,
    onSurface = Color(0xFF14201E),
    surfaceVariant = Color(0xFFDDE8E6),
    onSurfaceVariant = Color(0xFF34413F),
    error = Color(0xFFB3261E),
    onError = Color.White,
    outline = Color(0xFF6F7977),
)

/** Tema de la app: claro y de mucho contraste, para leerlo desde 2–3 metros. */
@Composable
fun TemaEntrenamiento(contenido: @Composable () -> Unit) {
    MaterialTheme(colorScheme = EsquemaClaro, content = contenido)
}

/** El lector de pantalla anuncia los cambios de este elemento sin que el usuario tenga que pulsar nada. */
fun Modifier.regionViva(): Modifier = semantics { liveRegion = LiveRegionMode.Polite }

/** Botón de 56 dp o más (requisito de accesibilidad), con el texto grande. */
@Composable
fun BotonGrande(
    texto: String,
    alPulsar: () -> Unit,
    modifier: Modifier = Modifier,
    destacado: Boolean = true,
    activo: Boolean = true,
) {
    val tamano = modifier.heightIn(min = 56.dp)
    val etiqueta: @Composable () -> Unit = {
        Text(texto, fontSize = 17.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
    if (destacado) Button(onClick = alPulsar, modifier = tamano, enabled = activo, content = { etiqueta() })
    else OutlinedButton(onClick = alPulsar, modifier = tamano, enabled = activo, content = { etiqueta() })
}

/** Pastilla de estado: un punto de color y un texto. [viva] la convierte en región viva para el lector de pantalla. */
@Composable
fun EtiquetaEstado(
    texto: String,
    fondo: Color,
    colorTexto: Color = Color.White,
    modifier: Modifier = Modifier,
    viva: Boolean = false,
) {
    val base = modifier.background(fondo, RoundedCornerShape(50)).padding(horizontal = 14.dp, vertical = 8.dp)
    Row(
        if (viva) base.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite } else base,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(10.dp).background(colorTexto, CircleShape))
        Text(texto, color = colorTexto, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

/** Tarjeta con un título y contenido; sustituye a repetir Card + Column + padding en cada pantalla. */
@Composable
fun Seccion(titulo: String, modifier: Modifier = Modifier, contenido: @Composable () -> Unit) {
    Column(
        modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        contenido()
    }
}
