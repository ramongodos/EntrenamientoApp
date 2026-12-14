package es.ramongodos.entrenamientoapp

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.opencv.core.Mat
import org.opencv.dnn.Dnn

// Número de cada articulación en el modelo MediaPipe Pose (33 puntos).
private val PARTES = mapOf(
    Parte.HOMBRO_IZQ to 11, Parte.HOMBRO_DER to 12, Parte.CODO_IZQ to 13, Parte.CODO_DER to 14,
    Parte.MUNECA_IZQ to 15, Parte.MUNECA_DER to 16, Parte.CADERA_IZQ to 23, Parte.CADERA_DER to 24,
    Parte.RODILLA_IZQ to 25, Parte.RODILLA_DER to 26, Parte.TOBILLO_IZQ to 27, Parte.TOBILLO_DER to 28,
)

/**
 * (Tema 6) Escritorio: el mismo modelo que usa MediaPipe (versión ONNX de OpenCV Zoo), ejecutado con OpenCV.
 * Funciona bien si la persona ocupa casi toda la imagen, como al entrenar delante de la cámara.
 */
internal class AnalizadorPosturaEscritorio : AnalizadorEscritorio<Postura> {
    private val red = Dnn.readNet(modelo("pose_estimation_mediapipe_2023mar.onnx"))

    override fun analizar(imagen: Mat): Postura {
        val c = Cuadrada(imagen, 256)                          // 256 × 256, como pide el modelo
        red.setInput(c.entrada)
        val salidas = ArrayList<Mat>()
        red.forward(salidas, red.unconnectedOutLayersNames)
        if (numeros(salidas[1])[0] < 0.5f) return Postura(emptyMap())   // no hay nadie
        val p = numeros(salidas[0])                           // 39 puntos × (x, y, z, visibilidad, presencia)
        val puntos = PARTES.mapValues { (_, i) ->
            // De píxeles de la imagen de 256 a 0..1 de la imagen original.
            val x = (p[i * 5] / 256f * c.ladoOriginal - c.izquierda) / imagen.width()
            val y = (p[i * 5 + 1] / 256f * c.ladoOriginal - c.arriba) / imagen.height()
            Punto(x, y, sigmoide(p[i * 5 + 3]))
        }
        return Postura(puntos)
    }
}

/**
 * Cuerpo y mano de la MISMA imagen de la webcam. La mano son dos modelos más, así que se analiza una imagen
 * de cada dos y se repite el último gesto entre medias: el ordenador sigue yendo fluido.
 */
private class AnalizadorEntrenamientoEscritorio : AnalizadorEscritorio<Deteccion> {
    private val cuerpo = AnalizadorPosturaEscritorio()
    private val mano = AnalizadorGestosEscritorio()
    private var contador = 0
    private var ultimoGesto = Gesto("None", 0f)

    override fun analizar(imagen: Mat): Deteccion {
        val postura = cuerpo.analizar(imagen)
        if (contador++ % 2 == 0) ultimoGesto = mano.analizar(imagen)
        return Deteccion(postura, ultimoGesto)
    }
}

@Composable
actual fun CamaraEntrenamiento(modifier: Modifier, alDetectar: (Deteccion) -> Unit) =
    CamaraWeb(modifier, crearAnalizador = { AnalizadorEntrenamientoEscritorio() }, alResultado = alDetectar)
