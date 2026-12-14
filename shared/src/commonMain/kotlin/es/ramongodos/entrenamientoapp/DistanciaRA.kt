package es.ramongodos.entrenamientoapp

import kotlin.math.roundToInt

/** (Tema 8) Lo que la escena de RA cuenta a la pantalla. */
class EstadoRA(
    val sueloEncontrado: Boolean = false,
    val colocado: Boolean = false,
    val distanciaM: Float? = null,   // del móvil a la esterilla, en metros
    val aviso: String? = null,       // poca luz, movimiento brusco…
)

/** Si el móvil está a buena distancia para que la cámara frontal vea el cuerpo entero. */
enum class NivelDistancia { CERCA, BUENA, LEJOS }

fun nivelDistancia(metros: Float): NivelDistancia = when {
    metros < 1.8f -> NivelDistancia.CERCA
    metros <= 3.2f -> NivelDistancia.BUENA
    else -> NivelDistancia.LEJOS
}

/** Consejo para que la cámara frontal vea el cuerpo entero al entrenar sobre la esterilla. */
fun consejo(metros: Float) = when (nivelDistancia(metros)) {
    NivelDistancia.CERCA -> "Demasiado cerca"
    NivelDistancia.BUENA -> "Distancia buena para entrenar"
    NivelDistancia.LEJOS -> "Demasiado lejos"
}

/** 2.345 → "2,3". Con una cifra decimal basta: la medida tiene un error de varios centímetros. */
fun metrosConComa(d: Float): String {
    val decimas = (d * 10).roundToInt()
    return "${decimas / 10},${decimas % 10}"
}
