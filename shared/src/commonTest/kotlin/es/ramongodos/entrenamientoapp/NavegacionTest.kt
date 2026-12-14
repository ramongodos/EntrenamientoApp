package es.ramongodos.entrenamientoapp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** «Una sola cámara a la vez»: qué cámara usa cada pantalla y cuándo hay que explicar el cambio. */
class NavegacionTest {
    @Test fun laZonaRAUsaLaTrasera() = assertEquals(UsoCamara.TRASERA, camaraDe(PantallaApp.ZONA_RA))
    @Test fun entrenarUsaLaFrontal() = assertEquals(UsoCamara.FRONTAL, camaraDe(PantallaApp.ENTRENANDO))
    @Test fun elResumenUsaLaFrontalParaLaSonrisa() = assertEquals(UsoCamara.FRONTAL, camaraDe(PantallaApp.RESUMEN))
    @Test fun elInicioNoUsaCamara() = assertEquals(UsoCamara.NINGUNA, camaraDe(PantallaApp.INICIO))
    @Test fun ningunaPantallaUsaDosCamaras() = assertEquals(1, UsoCamara.entries.count { it != UsoCamara.NINGUNA && camaraDe(PantallaApp.ZONA_RA) == it })

    @Test fun deLaTraseraALaFrontalSeExplica() = assertTrue(necesitaExplicacion(UsoCamara.TRASERA, UsoCamara.FRONTAL))
    @Test fun alEncenderLaTraseraSeExplica() = assertTrue(necesitaExplicacion(UsoCamara.NINGUNA, UsoCamara.TRASERA))
    @Test fun alVolverALaFrontalDesdeLaTraseraSeExplica() = assertTrue(necesitaExplicacion(UsoCamara.TRASERA, UsoCamara.NINGUNA))
    @Test fun entrenarYResumenComparteFrontal() = assertFalse(necesitaExplicacion(UsoCamara.FRONTAL, UsoCamara.FRONTAL))
    @Test fun delInicioAEntrenarNoHaceFalta() = assertFalse(necesitaExplicacion(UsoCamara.NINGUNA, UsoCamara.FRONTAL))
}
