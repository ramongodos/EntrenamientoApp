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


object PaletaApp {
    // --- Los que ya están en Figma ---
    val TurquesaPrincipal = Color(0xFF00796B)   // botones, entrenando, escuchando, bien colocado
    val TurquesaClarito = Color(0xFFB2DFDB)     // contador, rutina elegida, totales
    val NaranjaRojizo = Color(0xFFD84315)       // acción en curso, «listo para colocar»
    val AmarilloAviso = Color(0xFFFFB300)       // pausa, procesando, buscando suelo
    val RojoError = Color(0xFFC62828)           // algo falla
    val GrisNeutro = Color(0xFF546E7A)          // micrófono parado
    val ColorFondo = Color(0xFFF3F7F6)          // fondo de las pantallas
    val AzulExtrano = Color(0xFF3949AB)         // la app está hablando
    val Crema = Color(0xFFFFF3E0)               // tarjeta de permiso sin pedir
    val Salmon = Color(0xFFFF9797)              // tarjeta de permiso denegado

    val Blanco = Color(0xFFFFFFFF)              // tarjetas y texto sobre colores fuertes
    val TextoOscuro = Color(0xFF14201E)         // texto principal
    val TextoSecundario = Color(0xFF34413F)     // texto de apoyo
    val TextoSobreClaro = Color(0xFF1B1B1B)     // texto fijo sobre amarillo y pasteles
    val Contorno = Color(0xFF6F7977)            // borde de los botones secundarios
    val TurquesaPermiso = Color(0xFFB2F0E6)     // tarjeta de permiso concedido
    val TurquesaGrisaceo = Color(0xFFDDE8E6)    // fila de rutina sin elegir
    val TurquesaTexto = Color(0xFF00201C)       // texto sobre Turquesa clarito
    val NaranjaClaro = Color(0xFFFFDBCF)
    val NaranjaTexto = Color(0xFF3B0A00)
    val AmarilloOscuro = Color(0xFF8D6200)      // encuadre parcial (con texto blanco)
    val GrisInactivo = Color(0xFF616161)        // acción mantenida sin detectar
    val GrisSuave = Color(0xFFF1F4F3)           // fondo de «acción mantenida»
    val GrisBarra = Color(0xFFD7DDDC)           // pista de la barra de progreso
    val FondoCamara = Color(0xFF263238)         // detrás del vídeo
    val CianEsqueleto = Color(0xFF00E5FF)       // huesos dibujados sobre el vídeo
    val Negro = Color(0xFF000000)
}

/** Colores de estado de la app. Siempre van con un texto: el color solo nunca es la única pista. */
object ColoresEstado {
    val Correcto = PaletaApp.TurquesaPrincipal   // entrenando, escuchando, bien colocado
    val Aviso = PaletaApp.AmarilloAviso          // pausa, procesando, ajustando (texto oscuro encima)
    val Error = PaletaApp.RojoError              // algo falla
    val Neutro = PaletaApp.GrisNeutro            // parado
    val Habla = PaletaApp.AzulExtrano            // la app está hablando
    val TextoSobreAviso = PaletaApp.TextoSobreClaro
}

private val EsquemaClaro = lightColorScheme(
    primary = PaletaApp.TurquesaPrincipal,
    onPrimary = PaletaApp.Blanco,
    primaryContainer = PaletaApp.TurquesaClarito,
    onPrimaryContainer = PaletaApp.TurquesaTexto,
    secondary = PaletaApp.NaranjaRojizo,
    onSecondary = PaletaApp.Blanco,
    secondaryContainer = PaletaApp.NaranjaClaro,
    onSecondaryContainer = PaletaApp.NaranjaTexto,
    tertiary = PaletaApp.AzulExtrano,
    onTertiary = PaletaApp.Blanco,
    background = PaletaApp.ColorFondo,
    onBackground = PaletaApp.TextoOscuro,
    surface = PaletaApp.Blanco,
    onSurface = PaletaApp.TextoOscuro,
    surfaceVariant = PaletaApp.TurquesaGrisaceo,
    onSurfaceVariant = PaletaApp.TextoSecundario,
    error = PaletaApp.RojoError,
    onError = PaletaApp.Blanco,
    outline = PaletaApp.Contorno,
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
    colorTexto: Color = PaletaApp.Blanco,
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
