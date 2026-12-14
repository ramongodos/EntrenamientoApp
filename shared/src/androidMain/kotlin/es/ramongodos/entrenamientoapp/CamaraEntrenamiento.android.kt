package es.ramongodos.entrenamientoapp

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions

// Qué constante de ML Kit corresponde a cada parte.
private val PARTES = mapOf(
    Parte.HOMBRO_IZQ to PoseLandmark.LEFT_SHOULDER, Parte.HOMBRO_DER to PoseLandmark.RIGHT_SHOULDER,
    Parte.CODO_IZQ to PoseLandmark.LEFT_ELBOW, Parte.CODO_DER to PoseLandmark.RIGHT_ELBOW,
    Parte.MUNECA_IZQ to PoseLandmark.LEFT_WRIST, Parte.MUNECA_DER to PoseLandmark.RIGHT_WRIST,
    Parte.CADERA_IZQ to PoseLandmark.LEFT_HIP, Parte.CADERA_DER to PoseLandmark.RIGHT_HIP,
    Parte.RODILLA_IZQ to PoseLandmark.LEFT_KNEE, Parte.RODILLA_DER to PoseLandmark.RIGHT_KNEE,
    Parte.TOBILLO_IZQ to PoseLandmark.LEFT_ANKLE, Parte.TOBILLO_DER to PoseLandmark.RIGHT_ANKLE,
)

/** (Tema 6) Cuerpo con ML Kit Pose. */
internal class AnalizadorPostura : Analizador<Postura> {
    private val detector = PoseDetection.getClient(
        PoseDetectorOptions.Builder().setDetectorMode(PoseDetectorOptions.STREAM_MODE).build()
    )

    override fun analizar(imagen: Bitmap, instanteMs: Long): Postura {
        val pose = Tasks.await(detector.process(InputImage.fromBitmap(imagen, 0)))
        val puntos = PARTES.mapNotNull { (parte, tipo) ->
            pose.getPoseLandmark(tipo)?.let {
                parte to Punto(it.position.x / imagen.width, it.position.y / imagen.height, it.inFrameLikelihood)
            }
        }.toMap()
        return Postura(puntos)
    }

    override fun cerrar() = detector.close()
}

/** Cuerpo y mano de la MISMA imagen: una sola cámara frontal sirve para contar y para los gestos. */
private class AnalizadorEntrenamiento(context: Context) : Analizador<Deteccion> {
    private val cuerpo = AnalizadorPostura()
    private val mano = AnalizadorGestos(context)

    override fun analizar(imagen: Bitmap, instanteMs: Long) =
        Deteccion(cuerpo.analizar(imagen, instanteMs), mano.analizar(imagen, instanteMs))

    override fun cerrar() { cuerpo.cerrar(); mano.cerrar() }
}

@Composable
actual fun CamaraEntrenamiento(modifier: Modifier, alDetectar: (Deteccion) -> Unit) =
    CamaraAnalizada(modifier, { AnalizadorEntrenamiento(it) }, alDetectar)
