package es.ramongodos.entrenamientoapp

sealed interface OrdenEntrenamiento {
    data object Empezar : OrdenEntrenamiento
    data object Pausa : OrdenEntrenamiento
    data object Siguiente : OrdenEntrenamiento
    data object Terminar : OrdenEntrenamiento
    data object NoEntendida : OrdenEntrenamiento
    data object Repeticion : OrdenEntrenamiento
    data object Ayuda : OrdenEntrenamiento
    data object Favorito : OrdenEntrenamiento
    data object Repite : OrdenEntrenamiento
}

// Palabras clave para interpretar la voz en el entrenamiento
private val PALABRAS_EMPEZAR = listOf("empezar", "comenzar", "seguir", "dale")
private val PALABRAS_PAUSA = listOf("pausa", "parar", "espera", "detente")
private val PALABRAS_SIGUIENTE = listOf("siguiente", "cambiar")
private val PALABRAS_TERMINAR = listOf("terminar", "acabar", "finalizar", "salir")
private val PALABRAS_SUMA_REPETICION = listOf("suma", "otro", "otra", "repeticion")
private val PALABRAS_AYUDA = listOf("ayuda", "ayudame")
private val PALABRAS_FAVORITO = listOf("favorito", "favoritos")

private val PALABRAS_REPETIR = listOf("repite")

fun interpretarOrdenEntrenamiento(frase: String): OrdenEntrenamiento {
    val limpia = frase.lowercase().replace(Regex("[^\\p{L}\\p{N} ]"), " ").replace(Regex(" +"), " ").trim()
    val primera = limpia.split(" ").firstOrNull() ?: return OrdenEntrenamiento.NoEntendida

    return when {
        primera in PALABRAS_EMPEZAR -> OrdenEntrenamiento.Empezar
        primera in PALABRAS_PAUSA -> OrdenEntrenamiento.Pausa
        primera in PALABRAS_SIGUIENTE -> OrdenEntrenamiento.Siguiente
        primera in PALABRAS_TERMINAR -> OrdenEntrenamiento.Terminar
        primera in PALABRAS_SUMA_REPETICION -> OrdenEntrenamiento.Repeticion
        primera in PALABRAS_AYUDA -> OrdenEntrenamiento.Ayuda
        primera in PALABRAS_FAVORITO -> OrdenEntrenamiento.Favorito
        primera in PALABRAS_REPETIR -> OrdenEntrenamiento.Repite
        else -> OrdenEntrenamiento.NoEntendida
    }
}