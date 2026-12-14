package es.ramongodos.entrenamientoapp

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.util.Locale

/** Reconocedor de Android. La primera vez que se pulsa pide el permiso de micrófono. */
private class ReconocedorAndroid(private val context: Context) : Reconocedor {
    override var estado by mutableStateOf(EstadoVoz.PARADO)
    override var error by mutableStateOf<String?>(null)

    /** El reconocedor del sistema. Es null si el móvil no tiene ninguno  */
    val sistema: SpeechRecognizer? =
        if (SpeechRecognizer.isRecognitionAvailable(context)) SpeechRecognizer.createSpeechRecognizer(context) else null


    var pedirPermiso: () -> Unit = {}

    var pendiente: ((String) -> Unit)? = null

    /** true desde que se pide escuchar hasta que llega el resultado o el error: evita pedirlo dos veces seguidas (ERROR_RECOGNIZER_BUSY). */
    private var ocupado = false

    override fun escuchar(alTerminar: (String) -> Unit) {
        if (ocupado) return
        error = null
        if (sistema == null) {
            error = "Este dispositivo no tiene reconocimiento de voz. En el emulador usa una imagen con Google Play."
            return
        }
        val tienePermiso = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (!tienePermiso) {
            pendiente = alTerminar   // se escuchará en cuanto el usuario diga «Permitir»
            pedirPermiso()
            return
        }

        ocupado = true
        // 1. Qué hacer en cada momento de la escucha.
        sistema.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { estado = EstadoVoz.ESCUCHANDO }
            override fun onEndOfSpeech() { estado = EstadoVoz.PROCESANDO }
            override fun onResults(results: Bundle?) {
                ocupado = false
                estado = EstadoVoz.PARADO
                val frases = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                alTerminar(frases?.firstOrNull() ?: "")
            }
            override fun onError(codigo: Int) {
                ocupado = false
                estado = EstadoVoz.PARADO
                when (codigo) {
                    // No ha oído nada o nada reconocible: no es un fallo, se entrega "".
                    SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> alTerminar("")
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> error = "Sin conexión a Internet"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> error = "Falta el permiso de micrófono"
                    else -> error = "El reconocedor ha fallado (código $codigo)"
                }
            }
            // Momentos que este ejemplo no usa, pero que la interfaz obliga a escribir.
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        // 2. Qué queremos que escuche: habla libre, en español de España.
        val peticion = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES")
        }

        // 3. A escuchar.
        sistema.startListening(peticion)
    }
}

@Composable
actual fun rememberReconocedor(): Reconocedor {
    val context = LocalContext.current
    val reconocedor = remember { ReconocedorAndroid(context) }

    // Diálogo del permiso. Al contestar: si dice que sí, se escucha lo que estaba pendiente.
    val lanzador = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        val avisar = reconocedor.pendiente
        reconocedor.pendiente = null
        if (concedido && avisar != null) reconocedor.escuchar(avisar)
        else reconocedor.error = "Sin permiso de micrófono no puedo escucharte. Puedes darlo en Ajustes › Aplicaciones."
    }
    reconocedor.pedirPermiso = { lanzador.launch(Manifest.permission.RECORD_AUDIO) }

    // Al salir de la pantalla se suelta el micrófono.
    DisposableEffect(Unit) { onDispose { reconocedor.sistema?.destroy() } }
    return reconocedor
}

/** Habla con el motor de voz de Android y avisa de cuándo está hablando (el micrófono se calla entonces). */
private class HablanteAndroid(context: Context) : Hablante {
    override var hablando by mutableStateOf(false)
        private set

    private var motor: TextToSpeech? = null
    private var contador = 0
    private var idActual = ""

    init {
        // Cuando el motor de voz está listo, se le pone el idioma español.
        motor = TextToSpeech(context) { ok ->
            if (ok == TextToSpeech.SUCCESS) motor?.language = Locale.forLanguageTag("es-ES")
        }
        motor?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            // Solo cuenta el final de la frase ACTUAL: al cortar una con otra, la vieja no apaga el aviso de la nueva.
            override fun onDone(utteranceId: String?) { if (utteranceId == idActual) hablando = false }
            @Deprecated("Lo exige la interfaz; Android moderno llama a la otra versión.")
            override fun onError(utteranceId: String?) { if (utteranceId == idActual) hablando = false }
        })
    }

    fun cerrar() { motor?.stop(); motor?.shutdown() }

    // QUEUE_FLUSH: si estaba diciendo otra cosa, la corta y dice esta.
    override fun decir(texto: String) {
        idActual = "respuesta-${contador++}"
        hablando = true
        val r = motor?.speak(texto, TextToSpeech.QUEUE_FLUSH, null, idActual)
        if (r != TextToSpeech.SUCCESS) hablando = false
    }
}

@Composable
actual fun rememberHablante(): Hablante {
    val context = LocalContext.current
    val hablante = remember { HablanteAndroid(context) }
    DisposableEffect(Unit) { onDispose { hablante.cerrar() } }
    return hablante
}
