package es.ramongodos.entrenamientoapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import com.google.ar.core.Anchor
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Config
import com.google.ar.core.Frame
import com.google.ar.core.Plane
import com.google.ar.core.TrackingFailureReason
import com.google.ar.core.TrackingState
import io.github.sceneview.SurfaceType
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelInstance
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberOnGestureListener
import kotlinx.coroutines.delay
import kotlin.math.sqrt

actual val comoBuscar = "Mueve el móvil despacio apuntando al suelo"
actual val comoColocar = "Toca la rejilla (o di «colocar») para poner la esterilla"

@Composable
actual fun compatibilidadRA(): String {
    val context = LocalContext.current
    return when (ArCoreApk.getInstance().checkAvailability(context)) {
        ArCoreApk.Availability.SUPPORTED_INSTALLED -> "✅ Compatible y listo"
        ArCoreApk.Availability.SUPPORTED_NOT_INSTALLED,
        ArCoreApk.Availability.SUPPORTED_APK_TOO_OLD -> "⚠ Compatible: falta instalar o actualizar «Servicios de Google Play para RA»"
        ArCoreApk.Availability.UNSUPPORTED_DEVICE_NOT_CAPABLE -> "❌ Este móvil no es compatible con RA"
        else -> "… Comprobando (vuelve a entrar en unos segundos)"
    }
}

@Composable
actual fun EscenaRA(
    modifier: Modifier,
    permitirColocar: Boolean,
    colocar: Int,
    quitar: Int,
    alTocarSuelo: () -> Unit,
    alCambiar: (EstadoRA) -> Unit,
) {
    val motor = rememberEngine()
    val cargador = rememberModelLoader(motor)
    val modelo = rememberModelInstance(cargador, "models/esterilla.glb")   // null mientras carga
    val avisar by rememberUpdatedState(alCambiar)
    val avisarToque by rememberUpdatedState(alTocarSuelo)

    var ancla by remember { mutableStateOf<Anchor?>(null) }
    var suelo by remember { mutableStateOf(false) }
    var distancia by remember { mutableStateOf<Float?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var avisoColocar by remember { mutableStateOf<String?>(null) }
    var pedirColocar by remember { mutableStateOf(false) }
    var tamano by remember { mutableStateOf(IntSize.Zero) }
    val ultimoFrame = remember { arrayOfNulls<Frame>(1) }

    LaunchedEffect(quitar) { ancla?.detach(); ancla = null; distancia = null }
    // «colocar» por voz o botón: se pide aquí y se resuelve en el siguiente frame de ARCore (más abajo).
    LaunchedEffect(colocar) { if (colocar > 0) pedirColocar = true }
    LaunchedEffect(avisoColocar) { if (avisoColocar != null) { delay(2500); avisoColocar = null } }
    LaunchedEffect(suelo, ancla, distancia, aviso, avisoColocar) {
        avisar(EstadoRA(suelo, ancla != null, distancia, aviso ?: avisoColocar))
    }

    ARSceneView(
        modifier = modifier.onSizeChanged { tamano = it },
        // TextureView en vez de SurfaceView: se pinta DENTRO de Compose. Con SurfaceView (por defecto) algunos móviles
        // dejan el resto de la ventana en negro porque la vista "hace un agujero" en la pantalla.
        surfaceType = SurfaceType.TextureSurface,
        engine = motor,
        modelLoader = cargador,
        planeRenderer = ancla == null,                       // rejilla solo mientras no hay nada colocado
        sessionConfiguration = { _, config ->
            config.planeFindingMode = Config.PlaneFindingMode.HORIZONTAL   // solo suelos y mesas
        },
        onTrackingFailureChanged = { razon ->
            aviso = when (razon) {
                null, TrackingFailureReason.NONE -> null
                TrackingFailureReason.INSUFFICIENT_LIGHT -> "Hay poca luz"
                TrackingFailureReason.EXCESSIVE_MOTION -> "Mueve el móvil más despacio"
                TrackingFailureReason.INSUFFICIENT_FEATURES -> "Apunta a una zona con más textura"
                else -> "He perdido la referencia"
            }
        },
        onSessionUpdated = { _, frame ->
            ultimoFrame[0] = frame
            if (!suelo) suelo = frame.getUpdatedTrackables(Plane::class.java).any { it.trackingState == TrackingState.TRACKING }

            if (pedirColocar) {
                pedirColocar = false
                // Sin dedo que apunte, se lanza el rayo desde el CENTRO de la imagen.
                val impacto = if (tamano.width > 0) {
                    frame.hitTest(tamano.width / 2f, tamano.height / 2f).firstOrNull { it.trackable is Plane }
                } else null
                if (impacto != null) { val nueva = impacto.createAnchor(); ancla?.detach(); ancla = nueva }
                else avisoColocar = "Apunta al suelo con el centro de la pantalla"
            }

            val a = ancla
            if (a != null) {
                val c = frame.camera.pose; val p = a.pose
                val dx = c.tx() - p.tx(); val dy = c.ty() - p.ty(); val dz = c.tz() - p.tz()
                val d = sqrt(dx * dx + dy * dy + dz * dz)
                if (distancia == null || kotlin.math.abs(d - distancia!!) > 0.05f) distancia = d
            }
        },
        onGestureListener = rememberOnGestureListener(
            onSingleTapConfirmed = { evento, _ ->
                if (permitirColocar) {
                    // Rayo desde el dedo: el primer plano que toca es donde se coloca.
                    val impacto = ultimoFrame[0]?.hitTest(evento)?.firstOrNull { it.trackable is Plane }
                    impacto?.createAnchor()?.let { nueva -> ancla?.detach(); ancla = nueva; avisarToque() }
                }
            },
        ),
    ) {
        ancla?.let { a ->
            AnchorNode(anchor = a) {
                modelo?.let { ModelNode(modelInstance = it, scaleToUnits = 1.8f) }   // 1,8 m de largo
            }
        }
    }
}
