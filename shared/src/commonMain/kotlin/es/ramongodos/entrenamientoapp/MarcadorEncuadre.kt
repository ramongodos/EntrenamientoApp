package es.ramongodos.entrenamientoapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Variantes del componente «Marcador de encuadre» de Figma. Color y texto, siempre juntos. */
enum class Encuadre(val texto: String, val color: Color) {
    SIN_PERSONA("No te veo nada", PaletaApp.RojoError),
    PARCIAL("No te veo entero aún", PaletaApp.AmarilloOscuro),
    CORRECTO("¡Te veo perfecto!", PaletaApp.TurquesaPrincipal),
}

fun encuadre(p: Postura?): Encuadre {
    if (p == null || p.puntos.values.none { it.confianza > 0.6f }) return Encuadre.SIN_PERSONA
    val necesarias = listOf(Parte.HOMBRO_IZQ, Parte.HOMBRO_DER, Parte.CADERA_IZQ, Parte.CADERA_DER, Parte.TOBILLO_IZQ, Parte.TOBILLO_DER)
    return if (necesarias.all { p.visible(it) != null }) Encuadre.CORRECTO else Encuadre.PARCIAL
}

/** Componente «Marcador de encuadre»: una pastilla de color con una instrucción. Es región viva. */
@Composable
fun MarcadorEncuadre(encuadre: Encuadre, modifier: Modifier = Modifier) {
    Text(
        text = encuadre.texto,
        modifier = modifier
            .background(encuadre.color, RoundedCornerShape(size = 16.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .regionViva(),
        color = PaletaApp.Blanco,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
}
