package es.ramongodos.entrenamientoapp


import kotlin.time.Clock

enum class AccionControl {
    EMPEZAR_SEGUIR,
    PAUSA,
    SIGUIENTE_EJERCICIO,
    TERMINAR,
    AYUDA,
    FAVORITO_RESUMEN,
    REPETIR,

    SUMA_REPETICION,

}

enum class OrigenEntrada{
    VOZ,POSTURA, TOQUE
}

data class RegistroOrden(
    val accion: AccionControl,
    val origen: OrigenEntrada,
    val momentoMs: Long,
)

class ControlEntrenamiento(
    private val timeProvider: () -> Long = { Clock.System.now().toEpochMilliseconds()}
) {
    private var ultimaAccionTimestamp: Long = 0
    private var ultimaAccionTipo: AccionControl? = null
    private val COOLDOWN_MS = 1000L // Menos de 1 segundo

    private val _historial = mutableListOf<RegistroOrden>()
    val historial: List<RegistroOrden> get() = _historial.toList()

    /**
     * Intenta registrar una orden. Si la misma acción se repite en < 1s, devuelve false (ignorada).
     * Si pasa el filtro, devuelve true.
     */
    fun procesarAccion(accion: AccionControl, origen: OrigenEntrada): Boolean {
        val ahora = timeProvider()

        // La misma acción repetida en menos de 1 s desde cualquier origen se ignora
        if (accion == ultimaAccionTipo && (ahora - ultimaAccionTimestamp) < COOLDOWN_MS) {
            return false // Ignorada
        }

        ultimaAccionTimestamp = ahora
        ultimaAccionTipo = accion
        _historial.add(RegistroOrden(accion, origen, ahora))
        return true // Aceptada
    }
}



