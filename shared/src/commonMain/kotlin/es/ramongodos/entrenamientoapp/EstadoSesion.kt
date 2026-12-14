package es.ramongodos.entrenamientoapp

enum class FaseSesion(val texto: String) {
    PAUSA("En pausa"),
    ENTRENANDO("Entrenando"),
}

data class EstadoSesion(
    val rutina: Rutina,
    val indice: Int = 0,
    /** Repeticiones hechas en cada ejercicio de la rutina */
    val repeticiones: List<Int> = List(rutina.pasos.size) { 0 },
    val fase: FaseSesion = FaseSesion.PAUSA,
    val segundos: Int = 0,
) {
    val paso: PasoRutina get() = rutina.pasos[indice]
    val repsActuales: Int get() = repeticiones[indice]
    val objetivo: Int get() = paso.objetivo
    val objetivoAlcanzado: Boolean get() = repsActuales >= objetivo
    val esUltimo: Boolean get() = indice == rutina.pasos.lastIndex
    val siguientePaso: PasoRutina? get() = rutina.pasos.getOrNull(indice + 1)

    fun empezar() = copy(fase = FaseSesion.ENTRENANDO)
    fun pausar() = copy(fase = FaseSesion.PAUSA)

    /** +1 repetición. Solo cuenta entrenando y sin pasarse del objetivo; si no cuenta, devuelve este mismo estado. */
    fun sumarRepeticion(): EstadoSesion {
        if (fase != FaseSesion.ENTRENANDO || objetivoAlcanzado) return this
        return copy(repeticiones = repeticiones.mapIndexed { i, r -> if (i == indice) r + 1 else r })
    }

    /** Pasa al siguiente ejercicio. En el último no hace nada: ahí se termina la sesión, no se da la vuelta. */
    fun siguiente(): EstadoSesion = if (esUltimo) this else copy(indice = indice + 1)

    /** El cronómetro solo avanza entrenando. */
    fun conSegundo(): EstadoSesion = if (fase == FaseSesion.ENTRENANDO) copy(segundos = segundos + 1) else this

    fun resultado() = ResultadoSesion(rutina, repeticiones, segundos)
}

/** Lo que recibe la pantalla de Resumen. */
data class ResultadoSesion(
    val rutina: Rutina,
    val repeticiones: List<Int>,
    val segundos: Int,
) {
    val totalRepeticiones: Int get() = repeticiones.sum()
    val ejerciciosCompletados: Int
        get() = rutina.pasos.indices.count { repeticiones.getOrElse(it) { 0 } >= rutina.pasos[it].objetivo }
}

/** 75 → "01:15". */
fun formatoTiempo(segundos: Int): String {
    val m = segundos / 60
    val s = segundos % 60
    return "${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
}
