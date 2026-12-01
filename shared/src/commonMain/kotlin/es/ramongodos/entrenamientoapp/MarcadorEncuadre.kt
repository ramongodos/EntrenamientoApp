package es.ramongodos.entrenamientoapp

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.round

/** Variantes del componente «Marcador de encuadre» de Figma. */
enum class Encuadre(val texto: String, val color: Color) {
    SIN_PERSONA("No te veo nada", Color(0xFFC43736)),
    PARCIAL("No te veo entero aún", Color(0xFF82653B)),
    CORRECTO("Te veo perfecto!", Color(0xFF26A69A)),
}


fun encuadre(p: Postura?): Encuadre {
    if (p == null || p.puntos.values.none { it.confianza > 0.7f }) return Encuadre.SIN_PERSONA
    val necesarias = listOf(Parte.HOMBRO_IZQ, Parte.HOMBRO_DER, Parte.CADERA_IZQ, Parte.CADERA_DER, Parte.TOBILLO_IZQ, Parte.TOBILLO_DER)
    return if (necesarias.all { p.visible(it) != null }) Encuadre.CORRECTO else Encuadre.PARCIAL
}

/** Componente «Marcador de encuadre»: una pastilla de color con una instrucción. */
@Composable
fun MarcadorEncuadre(encuadre: Encuadre, modifier: Modifier = Modifier) {
    Text(
        text = encuadre.texto,
        modifier = modifier.width(188.dp)
            .height(40.dp)
            .background(encuadre.color, RoundedCornerShape(size = 16.dp))
            .padding(horizontal = 5.dp, vertical = 5.dp),
        color = Color.White,
        fontSize = 15.sp,
        textAlign = TextAlign.Center

    )
}


