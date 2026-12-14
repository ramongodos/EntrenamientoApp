package es.ramongodos.entrenamientoapp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Los tests del Tema 6 */
class AnguloTest {
    @Test fun rectoSon180() = assertEquals(180f, angulo(Punto(0.5f, 0.2f, 1f), Punto(0.5f, 0.5f, 1f), Punto(0.5f, 0.8f, 1f)), 0.5f)
    @Test fun esquinaSon90() = assertEquals(90f, angulo(Punto(0.5f, 0.2f, 1f), Punto(0.5f, 0.5f, 1f), Punto(0.8f, 0.5f, 1f)), 0.5f)

    @Test fun elManiquiDeLaRodillaAcierta() {
        assertEquals(175f, anguloRodilla(posturaManiqui(175f, 0f))!!, 1f)
        assertEquals(90f, anguloRodilla(posturaManiqui(90f, 0f))!!, 1f)
    }

    @Test fun sinPuntosFiablesNoHayAngulo() {
        val dudoso = Postura(mapOf(Parte.CADERA_IZQ to Punto(0.5f, 0.5f, 0.2f)))
        assertNull(anguloRodilla(dudoso))
        assertNull(anguloRodilla(Postura(emptyMap())))
    }
}

class ContadorSentadillasTest {
    private fun cuenta(vararg grados: Float): Int {
        val c = ContadorSentadillas()
        return grados.count { c.nuevoAngulo(it) }
    }

    @Test fun bajarYSubirSuma1() = assertEquals(1, cuenta(175f, 120f, 90f, 120f, 170f))
    @Test fun sinBajarDelTodoNoSuma() = assertEquals(0, cuenta(175f, 120f, 110f, 120f, 170f))
    @Test fun sinSubirDelTodoNoSuma() = assertEquals(0, cuenta(175f, 90f, 150f, 155f))
    @Test fun temblorEntre100y160NoCuenta() = assertEquals(0, cuenta(175f, 130f, 150f, 125f, 158f, 130f))
    @Test fun dosSentadillasSuman2() = assertEquals(2, cuenta(175f, 90f, 170f, 90f, 170f))
    @Test fun reiniciarOlvida() {
        val c = ContadorSentadillas()
        c.nuevoAngulo(90f)
        assertTrue(c.abajo)
        c.reiniciar()
        assertFalse(c.abajo)
    }
}

class ContadorZancadasTest {
    @Test fun bajarYSubirSuma1() {
        val c = ContadorZancadas()
        assertFalse(c.actualizar(posturaManiqui(175f, 0f)))
        assertFalse(c.actualizar(posturaManiqui(90f, 0f)))
        assertTrue(c.enZancada)
        assertTrue(c.actualizar(posturaManiqui(175f, 0f)))
        assertFalse(c.enZancada)
    }

    @Test fun sinSuficienteFlexionNoCuenta() {
        val c = ContadorZancadas()
        assertFalse(c.actualizar(posturaManiqui(120f, 0f)))
        assertFalse(c.actualizar(posturaManiqui(175f, 0f)))
    }

    @Test fun sinPersonaNoCuenta() = assertFalse(ContadorZancadas().actualizar(Postura(emptyMap())))
}

class BrazosEnCruzTest {
    @Test fun brazosEnCruzSeReconocen() = assertTrue(brazosEnCruz(posturaManiqui(175f, 90f)))
    @Test fun brazosAbajoNo() = assertFalse(brazosEnCruz(posturaManiqui(175f, 0f)))
    @Test fun brazosALaMitadNo() = assertFalse(brazosEnCruz(posturaManiqui(175f, 40f)))
    @Test fun sinPersonaNo() = assertFalse(brazosEnCruz(Postura(emptyMap())))
}

class PosturaMantenidaTest {
    @Test fun avisaALos2Segundos() {
        val p = PosturaMantenida(2000)
        assertFalse(p.actualizar(true, 0))
        assertFalse(p.actualizar(true, 1500))
        assertEquals(0.75f, p.progreso, 0.001f)
        assertTrue(p.actualizar(true, 2000))
    }

    @Test fun avisaUnaSolaVezAunqueSigaLaPostura() {
        val p = PosturaMantenida(2000)
        p.actualizar(true, 0)
        assertTrue(p.actualizar(true, 2100))
        assertFalse(p.actualizar(true, 2200))
        assertFalse(p.actualizar(true, 9000))
    }

    @Test fun soltarReiniciaYPermiteRepetir() {
        val p = PosturaMantenida(2000)
        p.actualizar(true, 0)
        p.actualizar(false, 1000)
        assertEquals(0f, p.progreso)
        p.actualizar(true, 1100)
        assertFalse(p.actualizar(true, 2900))      // desde 1100 solo han pasado 1800 ms
        assertTrue(p.actualizar(true, 3100))
    }

    @Test fun laSonrisaDe08Segundos() {
        val s: Mantenida = Mantenida(800)
        assertFalse(s.actualizar(true, 0))
        assertFalse(s.actualizar(true, 700))
        assertTrue(s.actualizar(true, 800))
    }

    @Test fun reiniciarOlvida() {
        val p = PosturaMantenida(1000)
        p.actualizar(true, 0)
        p.reiniciar()
        assertEquals(0f, p.progreso)
        assertNotNull(p)
    }
}
