package es.ramongodos.entrenamientoapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.ui.tooling.preview.Preview


enum class PantallaApp {
    INICIO,
    ENTRENANDO,
    RESUMEN,
}

@Composable
fun MenuApp() {
    var pantalla by remember { mutableStateOf(PantallaApp.INICIO) }
    var repeticionesTotales by remember { mutableStateOf(0) }
    var ejerciciosCompletados by remember { mutableStateOf(0) }
    var rutinaSeleccionada by remember { mutableStateOf(Rutina.SUAVE) }
    var segundosEntrenados by remember { mutableIntStateOf(0) }

    val reiniciarMetricas = {
        repeticionesTotales = 0
        ejerciciosCompletados = 0
        segundosEntrenados = 0
    }

    MaterialTheme {
        when (pantalla) {
            PantallaApp.INICIO -> {
                PantallaInicio(
                    onIniciarRutina = { rutinaElegida ->
                        rutinaSeleccionada = rutinaElegida
                        reiniciarMetricas()
                        pantalla = PantallaApp.ENTRENANDO
                    },
                )
            }

            PantallaApp.ENTRENANDO -> {
                PantallaMultimodal(
                    rutina = rutinaSeleccionada,
                    segundosEntrenados = segundosEntrenados,
                    onSegundoTranscurrido = { segundosEntrenados++ },
                    onRepeticionSumada = { repeticionesTotales++ },
                    onEjercicioCompletado = { ejerciciosCompletados++ },
                    onTerminarSesion = { pantalla = PantallaApp.RESUMEN },
                )
            }

            PantallaApp.RESUMEN -> {
                PantallaResumen(
                    repeticionesTotales = repeticionesTotales,
                    ejerciciosCompletados = ejerciciosCompletados,
                    segundosEntrenados = segundosEntrenados,
                    onRepetir = {
                        reiniciarMetricas()
                        pantalla = PantallaApp.ENTRENANDO
                    },
                    onVolverInicio = {
                        reiniciarMetricas()
                        pantalla = PantallaApp.INICIO
                    },
                )
            }
        }
    }
}

//
//@Composable
//@Preview
//fun previewPantalla(){
//    var pantalla by remember { mutableStateOf(PantallaApp.INICIO) }
//    var repeticionesTotales by remember { mutableStateOf(0) }
//    var ejerciciosCompletados by remember { mutableStateOf(0) }
//    var rutinaSeleccionada by remember { mutableStateOf(Rutina.SUAVE) }
//    var segundosEntrenados by remember { mutableIntStateOf(0) }
//
//    PantallaInicio(
//        onIniciarRutina = {
//        })
//}