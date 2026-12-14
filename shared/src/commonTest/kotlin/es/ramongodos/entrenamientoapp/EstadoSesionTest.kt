package es.ramongodos.entrenamientoapp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class EstadoSesionTest {
    private val s0 = EstadoSesion(Rutina.SUAVE)

    @Test fun empiezaEnPausaEnElPrimerEjercicio() {
        assertEquals(FaseSesion.PAUSA, s0.fase)
        assertEquals(TipoEjercicio.SENTADILLAS, s0.paso.ejercicio)
        assertEquals(listOf(0, 0, 0), s0.repeticiones)
    }

    @Test fun enPausaNoSeCuentan() = assertSame(s0, s0.sumarRepeticion())

    @Test fun entrenandoSeCuentaEnSuEjercicio() {
        val s = s0.empezar().sumarRepeticion().sumarRepeticion()
        assertEquals(2, s.repsActuales)
        assertEquals(listOf(2, 0, 0), s.repeticiones)
    }

    @Test fun noSePasaDelObjetivo() {
        var s = s0.empezar()
        repeat(20) { s = s.sumarRepeticion() }
        assertEquals(8, s.repsActuales)
        assertTrue(s.objetivoAlcanzado)
    }

    @Test fun siguienteGuardaLasRepsDeCadaEjercicio() {
        var s = s0.empezar()
        repeat(3) { s = s.sumarRepeticion() }
        s = s.siguiente()
        repeat(5) { s = s.sumarRepeticion() }
        assertEquals(listOf(3, 5, 0), s.repeticiones)
        assertEquals(TipoEjercicio.ZANCADAS, s.paso.ejercicio)
    }

    @Test fun enElUltimoSiguienteNoDaLaVuelta() {
        val s = s0.copy(indice = 2)
        assertTrue(s.esUltimo)
        assertSame(s, s.siguiente())
    }

    @Test fun elCronometroSoloAvanzaEntrenando() {
        assertEquals(0, s0.conSegundo().segundos)
        assertEquals(1, s0.empezar().conSegundo().segundos)
        assertEquals(1, s0.empezar().conSegundo().pausar().conSegundo().segundos)
    }

    @Test fun elResultadoCuentaLosEjerciciosCompletados() {
        val r = ResultadoSesion(Rutina.SUAVE, listOf(8, 8, 3), 90)
        assertEquals(19, r.totalRepeticiones)
        assertEquals(2, r.ejerciciosCompletados)
    }

    @Test fun lasRutinasTienenTresEjerciciosConObjetivo() {
        for (r in Rutina.entries) {
            assertEquals(3, r.pasos.size)
            assertTrue(r.pasos.all { it.objetivo > 0 })
        }
    }

    @Test fun siguientePasoDelUltimoNoExiste() = assertFalse(s0.copy(indice = 2).siguientePaso != null)

    @Test fun formatoDeTiempo() {
        assertEquals("00:00", formatoTiempo(0))
        assertEquals("01:15", formatoTiempo(75))
        assertEquals("10:05", formatoTiempo(605))
    }
}
