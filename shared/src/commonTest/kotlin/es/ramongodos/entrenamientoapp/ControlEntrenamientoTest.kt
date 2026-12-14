package es.ramongodos.entrenamientoapp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests de ControlEntrenamiento. El reloj es falso: no se espera de verdad. */
class ControlEntrenamientoTest {
    private var t = 0L
    private val control = ControlEntrenamiento(ahoraMs = { t })

    private fun en(ms: Long, accion: AccionControl, origen: OrigenEntrada): Boolean {
        t = ms
        return control.procesarAccion(accion, origen)
    }

    @Test fun laPrimeraOrdenSeAcepta() = assertTrue(en(0, AccionControl.PAUSA, OrigenEntrada.VOZ))

    @Test fun laMismaAccionEnMenosDeUnSegundoSeIgnora() {
        assertTrue(en(0, AccionControl.PAUSA, OrigenEntrada.VOZ))
        assertFalse(en(500, AccionControl.PAUSA, OrigenEntrada.VOZ))
    }

    @Test fun elLimiteSonExactamenteMilMilisegundos() {
        assertTrue(en(0, AccionControl.SIGUIENTE_EJERCICIO, OrigenEntrada.TOQUE))
        assertFalse(en(999, AccionControl.SIGUIENTE_EJERCICIO, OrigenEntrada.TOQUE))
        assertTrue(en(1000, AccionControl.SIGUIENTE_EJERCICIO, OrigenEntrada.TOQUE))
    }

    @Test fun daIgualElOrigen() {
        // Voz y gesto a la vez: «pausa» dicho y palma abierta son la misma acción.
        assertTrue(en(0, AccionControl.PAUSA, OrigenEntrada.VOZ))
        assertFalse(en(300, AccionControl.PAUSA, OrigenEntrada.GESTO))
        assertFalse(en(600, AccionControl.PAUSA, OrigenEntrada.POSTURA))
        assertFalse(en(900, AccionControl.PAUSA, OrigenEntrada.TOQUE))
    }

    @Test fun lasOrdenesIgnoradasNoAlargaElPlazo() {
        assertTrue(en(0, AccionControl.AYUDA, OrigenEntrada.VOZ))
        assertFalse(en(600, AccionControl.AYUDA, OrigenEntrada.TOQUE))
        // Si la ignorada hubiese reiniciado el reloj, aquí (1000 ms desde la primera) seguiría ignorándose.
        assertTrue(en(1000, AccionControl.AYUDA, OrigenEntrada.TOQUE))
    }

    @Test fun accionesDistintasNoSeMolestan() {
        assertTrue(en(0, AccionControl.EMPEZAR_SEGUIR, OrigenEntrada.VOZ))
        assertTrue(en(10, AccionControl.AYUDA, OrigenEntrada.TOQUE))
        assertTrue(en(20, AccionControl.SIGUIENTE_EJERCICIO, OrigenEntrada.GESTO))
    }

    @Test fun unaAccionIntercaladaNoRompeElPlazoDeLaOtra() {
        assertTrue(en(0, AccionControl.AYUDA, OrigenEntrada.VOZ))
        assertTrue(en(100, AccionControl.TERMINAR, OrigenEntrada.TOQUE))
        assertFalse(en(200, AccionControl.AYUDA, OrigenEntrada.TOQUE))   // otra vez ayuda, a los 200 ms
    }

    @Test fun elHistorialGuardaSoloLasAceptadasConSuOrigen() {
        en(0, AccionControl.PAUSA, OrigenEntrada.VOZ)
        en(100, AccionControl.PAUSA, OrigenEntrada.GESTO)          // ignorada
        en(2000, AccionControl.EMPEZAR_SEGUIR, OrigenEntrada.POSTURA)
        assertEquals(
            listOf(
                RegistroOrden(AccionControl.PAUSA, OrigenEntrada.VOZ, 0),
                RegistroOrden(AccionControl.EMPEZAR_SEGUIR, OrigenEntrada.POSTURA, 2000),
            ),
            control.historial,
        )
        assertEquals(AccionControl.EMPEZAR_SEGUIR, control.ultima?.accion)
    }

    @Test fun sinOrdenesNoHayUltima() = assertNull(control.ultima)

    @Test fun cadaOrigenDelMapaSeAcepta() {
        var ms = 0L
        for (origen in OrigenEntrada.entries) {
            assertTrue(en(ms, AccionControl.AYUDA, origen), "origen $origen")
            ms += 1000
        }
        assertEquals(OrigenEntrada.entries.size, control.historial.size)
    }

    // ---- Conflicto entre modalidades ----

    @Test fun unGestoNoDeshaceUnEmpezarDeHaceUnMomento() {
        // Brazos en cruz (con las palmas abiertas) empieza; la palma, detectada tarde, no puede pausar al instante.
        assertTrue(en(0, AccionControl.EMPEZAR_SEGUIR, OrigenEntrada.POSTURA))
        assertFalse(en(400, AccionControl.PAUSA, OrigenEntrada.GESTO))
        assertTrue(en(1500, AccionControl.PAUSA, OrigenEntrada.GESTO))
    }

    @Test fun laPosturaNoDeshaceUnaPausaDeGesto() {
        assertTrue(en(0, AccionControl.PAUSA, OrigenEntrada.GESTO))
        assertFalse(en(1200, AccionControl.EMPEZAR_SEGUIR, OrigenEntrada.POSTURA))
    }

    @Test fun laVozYElToqueSiempreMandan() {
        assertTrue(en(0, AccionControl.EMPEZAR_SEGUIR, OrigenEntrada.POSTURA))
        assertTrue(en(100, AccionControl.PAUSA, OrigenEntrada.VOZ))
        // EMPEZAR_SEGUIR se aceptó hace 200 ms con POSTURA: repetirlo con TOQUE es la misma acción → se ignora.
        assertFalse(en(200, AccionControl.EMPEZAR_SEGUIR, OrigenEntrada.TOQUE))
        // …pero un toque sí puede deshacer una pausa de voz hecha hace un momento.
        assertTrue(en(1100, AccionControl.EMPEZAR_SEGUIR, OrigenEntrada.TOQUE))
    }

    @Test fun laGraciaSoloAfectaAEmpezarYPausa() {
        assertTrue(en(0, AccionControl.EMPEZAR_SEGUIR, OrigenEntrada.POSTURA))
        assertTrue(en(100, AccionControl.SIGUIENTE_EJERCICIO, OrigenEntrada.GESTO))
    }
}
