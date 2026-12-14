package es.ramongodos.entrenamientoapp

/** (Tema 7) Lo que devuelve el reconocedor de gestos en cada imagen. */
class Gesto(
    val nombre: String,      // "Thumb_Up", "Open_Palm", "Closed_Fist", "Victory", "Pointing_Up", "Thumb_Down", "ILoveYou" o "None"
    val confianza: Float,    // 0 a 1
)

/** Los 7 gestos que reconoce el modelo, más "None" (ninguno). */
val GESTOS = listOf("None", "Thumb_Up", "Thumb_Down", "Open_Palm", "Closed_Fist", "Victory", "Pointing_Up", "ILoveYou")

/** Nombre en castellano de cada gesto de MediaPipe. */
fun enCastellano(nombre: String) = when (nombre) {
    "Thumb_Up" -> "👍 Pulgar arriba"
    "Thumb_Down" -> "👎 Pulgar abajo"
    "Open_Palm" -> "✋ Palma abierta"
    "Closed_Fist" -> "✊ Puño cerrado"
    "Victory" -> "✌ Victoria"
    "Pointing_Up" -> "☝ Señalar arriba"
    "ILoveYou" -> "🤟 Te quiero"
    else -> "Sin gesto"
}

/** (Tema 7) Lo que devuelve el detector de caras en cada imagen. */
class Cara(
    val hayCara: Boolean,
    val sonrisa: Float,      // probabilidad de 0 a 1
    val ojoIzquierdo: Float, // probabilidad de que esté abierto
    val ojoDerecho: Float,
)

/** Lo que ve la cámara frontal durante el entrenamiento: el cuerpo (Tema 6) y la mano (Tema 7), de la MISMA imagen. */
class Deteccion(val postura: Postura, val gesto: Gesto)
