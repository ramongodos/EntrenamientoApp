package es.ramongodos.entrenamientoapp

import kotlin.time.TimeSource

/**
 * Todas las órdenes del mapa de órdenes de la práctica. Da igual de dónde vengan (voz, gesto, postura,
 * cara o toque): la acción es la misma y pasa por [ControlEntrenamiento].
 */
enum class AccionControl(val etiqueta: String) {
    EMPEZAR_SEGUIR("Empezar / seguir"),
    PAUSA("Pausa"),
    SIGUIENTE_EJERCICIO("Siguiente ejercicio"),
    TERMINAR("Terminar"),
    AYUDA("Ayuda"),
    FAVORITO_RESUMEN("Favorito"),
    COLOCAR_RA("Colocar esterilla"),
    QUITAR_RA("Quitar esterilla"),
}

/** Por dónde ha llegado una orden. Las columnas del mapa de órdenes. */
enum class OrigenEntrada(val etiqueta: String) {
    VOZ("Voz"),
    GESTO("Gesto"),
    POSTURA("Postura"),
    CARA("Cara"),
    TOQUE("Toque"),
}

data class RegistroOrden(
    val accion: AccionControl,
    val origen: OrigenEntrada,
    val momentoMs: Long,
)

/**
 * Entrada ÚNICA de acciones de la app (commonMain). Todas las pantallas mandan aquí sus órdenes
 * con su origen y solo se ejecutan las que devuelven `true`.
 *
 * Reglas:
 *  1. La misma acción repetida en menos de 1 s, desde cualquier origen, se ignora
 *     (un «pausa» dicho y gesticulado a la vez, un doble toque…). La orden ignorada NO reinicia el plazo.
 *  2. Conflicto entre modalidades: los orígenes «automáticos» (gesto, postura, cara) pueden dispararse
 *     sin querer —una mano abierta mientras haces los brazos en cruz—, así que no pueden DESHACER un
 *     empezar/pausa que se haya aceptado hace menos de 1,5 s. La voz y el toque son deliberados y siempre mandan.
 *
 * @param ahoraMs reloj en milisegundos; se puede cambiar en los tests para no esperar de verdad.
 */
class ControlEntrenamiento(
    private val ahoraMs: () -> Long = relojMonotonico(),
) {
    companion object {
        /** Plazo en el que la misma acción repetida se ignora. */
        const val ESPERA_MISMA_ACCION_MS = 1000L

        /** Plazo en el que un origen automático no puede contradecir un empezar/pausa recién aceptado. */
        const val GRACIA_AUTOMATICA_MS = 1500L

        private val AUTOMATICOS = setOf(OrigenEntrada.GESTO, OrigenEntrada.POSTURA, OrigenEntrada.CARA)
    }

    private val ultimaAceptada = mutableMapOf<AccionControl, Long>()
    private val _historial = mutableListOf<RegistroOrden>()

    /** Las órdenes aceptadas, de la más antigua a la más nueva. */
    val historial: List<RegistroOrden> get() = _historial.toList()

    /** La última orden aceptada, o null si aún no ha habido ninguna. */
    val ultima: RegistroOrden? get() = _historial.lastOrNull()

    /** @return true si la orden se acepta (hay que ejecutarla); false si se ignora. */
    fun procesarAccion(accion: AccionControl, origen: OrigenEntrada): Boolean {
        val ahora = ahoraMs()

        // Regla 1: la misma acción, en menos de 1 s, venga de donde venga.
        val anterior = ultimaAceptada[accion]
        if (anterior != null && ahora - anterior < ESPERA_MISMA_ACCION_MS) return false

        // Regla 2: un origen automático no contradice un empezar/pausa de hace un momento.
        val contraria = when (accion) {
            AccionControl.EMPEZAR_SEGUIR -> AccionControl.PAUSA
            AccionControl.PAUSA -> AccionControl.EMPEZAR_SEGUIR
            else -> null
        }
        if (contraria != null && origen in AUTOMATICOS) {
            val t = ultimaAceptada[contraria]
            if (t != null && ahora - t < GRACIA_AUTOMATICA_MS) return false
        }

        ultimaAceptada[accion] = ahora
        _historial.add(RegistroOrden(accion, origen, ahora))
        return true
    }
}

/** Reloj que solo avanza (no depende de la hora del móvil): milisegundos desde que se crea. */
fun relojMonotonico(): () -> Long {
    val marca = TimeSource.Monotonic.markNow()
    return { marca.elapsedNow().inWholeMilliseconds }
}
