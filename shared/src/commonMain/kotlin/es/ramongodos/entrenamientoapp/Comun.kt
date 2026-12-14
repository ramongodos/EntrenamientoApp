package es.ramongodos.entrenamientoapp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

private fun claveFavorita(r: Rutina) = "favorita_${r.name}"

/**
 * Navegación de la app: Inicio → (Zona RA) → Entrenamiento → Resumen.
 * Hay UN solo [ControlEntrenamiento] para toda la app, así el plazo de 1 s vale entre pantallas y el
 * historial de órdenes es único. Antes de usar la cámara trasera (o de volver a la frontal) se pasa por
 * una pantalla que lo explica, y que además da tiempo a que se apague la cámara anterior.
 */
@Composable
fun MenuApp() {
    val control = remember { ControlEntrenamiento() }
    val almacen = rememberAlmacen()

    var pantalla by remember { mutableStateOf(PantallaApp.INICIO) }
    var transicion by remember { mutableStateOf<Transicion?>(null) }
    var rutina by remember { mutableStateOf(Rutina.SUAVE) }
    var resultado by remember { mutableStateOf<ResultadoSesion?>(null) }
    var favoritas by remember { mutableStateOf(Rutina.entries.filter { almacen.leer(claveFavorita(it)) }.toSet()) }

    fun navegar(destino: PantallaApp) {
        val de = camaraDe(pantalla)
        val a = camaraDe(destino)
        if (necesitaExplicacion(de, a)) {
            transicion = Transicion(destino, de, a)
            pantalla = PantallaApp.TRANSICION
        } else {
            pantalla = destino
        }
    }

    TemaEntrenamiento {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            when (pantalla) {
                PantallaApp.INICIO -> PantallaInicio(
                    rutina = rutina,
                    favoritas = favoritas,
                    alElegirRutina = { rutina = it },
                    alEntrenar = { navegar(PantallaApp.ENTRENANDO) },
                    alIrAZonaRA = { navegar(PantallaApp.ZONA_RA) },
                )

                PantallaApp.ZONA_RA -> PantallaZonaRA(
                    control = control,
                    alVolver = { navegar(PantallaApp.INICIO) },
                    alEntrenar = { navegar(PantallaApp.ENTRENANDO) },
                )

                PantallaApp.TRANSICION -> {
                    val t = transicion
                    if (t == null) pantalla = PantallaApp.INICIO
                    else PantallaTransicion(
                        transicion = t,
                        alContinuar = { pantalla = t.destino },
                        alCancelar = { pantalla = PantallaApp.INICIO },
                    )
                }

                PantallaApp.ENTRENANDO -> PantallaMultimodal(
                    rutina = rutina,
                    control = control,
                    alTerminar = { resultado = it; pantalla = PantallaApp.RESUMEN },
                )

                PantallaApp.RESUMEN -> {
                    val r = resultado
                    if (r == null) pantalla = PantallaApp.INICIO
                    else PantallaResumen(
                        resultado = r,
                        favorita = r.rutina in favoritas,
                        alFavorito = { origen ->
                            if (control.procesarAccion(AccionControl.FAVORITO_RESUMEN, origen)) {
                                almacen.guardar(claveFavorita(r.rutina), true)
                                favoritas = favoritas + r.rutina
                            }
                        },
                        alRepetir = { rutina = r.rutina; pantalla = PantallaApp.ENTRENANDO },
                        alVolverInicio = { pantalla = PantallaApp.INICIO },
                    )
                }
            }
        }
    }
}
