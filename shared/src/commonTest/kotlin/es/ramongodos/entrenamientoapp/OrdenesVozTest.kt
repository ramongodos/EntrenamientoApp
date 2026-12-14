package es.ramongodos.entrenamientoapp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** La columna «Voz» del mapa de órdenes, fila por fila. */
class OrdenesVozTest {
    private fun entrenamiento(frase: String) = interpretarVoz(frase, ACCIONES_ENTRENAMIENTO)
    private fun zonaRA(frase: String) = interpretarVoz(frase, ACCIONES_ZONA_RA)

    @Test fun empezar() = assertEquals(AccionControl.EMPEZAR_SEGUIR, entrenamiento("empezar"))
    @Test fun sigue() = assertEquals(AccionControl.EMPEZAR_SEGUIR, entrenamiento("sigue"))
    @Test fun pausa() = assertEquals(AccionControl.PAUSA, entrenamiento("pausa"))
    @Test fun para() = assertEquals(AccionControl.PAUSA, entrenamiento("para"))
    @Test fun siguiente() = assertEquals(AccionControl.SIGUIENTE_EJERCICIO, entrenamiento("siguiente"))
    @Test fun terminar() = assertEquals(AccionControl.TERMINAR, entrenamiento("terminar"))
    @Test fun ayuda() = assertEquals(AccionControl.AYUDA, entrenamiento("ayuda"))
    @Test fun colocar() = assertEquals(AccionControl.COLOCAR_RA, zonaRA("colocar"))
    @Test fun quitar() = assertEquals(AccionControl.QUITAR_RA, zonaRA("quitar"))

    @Test fun mayusculasTildesYSignos() {
        assertEquals(AccionControl.PAUSA, entrenamiento("¡PAUSA!"))
        assertEquals(AccionControl.AYUDA, entrenamiento("  Ayúdame. "))
    }

    @Test fun frasesCortasConLaOrden() = assertEquals(AccionControl.PAUSA, entrenamiento("pausa por favor"))

    @Test fun unaConversacionNoEsUnaOrden() {
        assertNull(entrenamiento("para que lo sepas hoy he entrenado mucho"))
        assertNull(entrenamiento("oye mira esto para ver si funciona"))
    }

    @Test fun unaOrdenDeOtraPantallaSeIgnora() {
        assertNull(entrenamiento("colocar"))
        assertNull(entrenamiento("quitar"))
        assertNull(zonaRA("pausa"))
        assertNull(zonaRA("siguiente"))
    }

    @Test fun silencioONoEntendido() {
        assertNull(entrenamiento(""))
        assertNull(entrenamiento("   "))
        assertNull(entrenamiento("hola buenas"))
    }

    @Test fun favoritoNoTieneVoz() {
        // En el mapa de órdenes, el favorito solo se hace con la sonrisa o el botón.
        assertNull(interpretarVoz("favorito", AccionControl.entries.toSet()))
    }
}
