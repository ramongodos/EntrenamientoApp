package es.ramongodos.entrenamientoapp

import androidx.compose.runtime.Composable

/** Los tres momentos del micrófono. La pantalla los enseña para que el usuario sepa si le están oyendo. */
enum class EstadoVoz { PARADO, ESCUCHANDO, PROCESANDO }

/**
 * Convierte voz en texto. Cada plataforma lo hace a su manera:
 *   Android    → el reconocedor de voz del móvil (SpeechRecognizer).
 *   Escritorio → Vosk, un reconocedor que funciona sin Internet.
 * La pantalla solo usa esto; no sabe en qué plataforma está.
 */
interface Reconocedor {
    /** En qué momento está. Es estado de Compose: si cambia, la pantalla se repinta sola. */
    val estado: EstadoVoz
    /** Si algo ha ido mal (sin permiso, sin micrófono…), aquí está el motivo. Si no, null. */
    val error: String?
    /** Escucha UNA frase. Al terminar llama a [alTerminar] con lo que ha entendido ("" si no ha oído nada). */
    fun escuchar(alTerminar: (frase: String) -> Unit)
}

/** Convierte texto en voz: la app contesta hablando. */
interface Hablante {
    /** True mientras la app habla. Es estado de Compose. El micrófono no escucha entonces, para no obedecerse a sí misma. */
    val hablando: Boolean
    /** Dice [texto]; si estaba diciendo otra cosa, la corta. */
    fun decir(texto: String)
}

/** Cada plataforma da su propio Reconocedor (ficheros Voz.android.kt y Voz.jvm.kt). */
@Composable
expect fun rememberReconocedor(): Reconocedor

@Composable
expect fun rememberHablante(): Hablante
