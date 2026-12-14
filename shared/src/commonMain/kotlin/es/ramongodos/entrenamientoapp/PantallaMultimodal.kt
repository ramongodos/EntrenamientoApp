package es.ramongodos.entrenamientoapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.time.TimeSource

private const val AYUDA_VOZ =
    "Puedes decir: empezar, pausa, siguiente, terminar o ayuda. " +
        "Con la palma abierta haces una pausa y con el pulgar arriba cambias de ejercicio. " +
        "Con los brazos en cruz dos segundos, empiezas o haces una pausa."

/**
 * ENTRENAMIENTO. Cámara frontal con esqueleto, contador, ejercicio, objetivo, cronómetro, indicador de voz y ayuda.
 * Todas las órdenes (voz, gesto, postura, toque) pasan por [control] y se ejecutan en [ejecutar].
 */
@Composable
fun PantallaMultimodal(
    rutina: Rutina,
    control: ControlEntrenamiento,
    alTerminar: (ResultadoSesion) -> Unit,
) {
    val reconocedor = rememberReconocedor()
    val hablante = rememberHablante()
    val permisoMicro = rememberPermiso(Recurso.MICROFONO)
    val permisoCamara = rememberPermiso(Recurso.CAMARA)

    var sesion by remember { mutableStateOf(EstadoSesion(rutina)) }
    val sentadillas = remember { ContadorSentadillas() }
    val zancadas = remember { ContadorZancadas() }
    val reloj = remember { TimeSource.Monotonic.markNow() }
    val brazosCruz = remember { Mantenida(2000) }
    val estabilizador = remember { Estabilizador(5) }

    var postura by remember { mutableStateOf<Postura?>(null) }
    var gestoVisto by remember { mutableStateOf("None") }
    var progresoCruz by remember { mutableFloatStateOf(0f) }
    var progresoGesto by remember { mutableFloatStateOf(0f) }
    var ultimaOrden by remember { mutableStateOf<RegistroOrden?>(null) }
    var confirmando by remember { mutableStateOf(false) }
    var mostrandoAyuda by remember { mutableStateOf(false) }
    var cuentaAtras by remember { mutableStateOf<Int?>(null) }
    var modoPrueba by remember { mutableStateOf(false) }

    fun reiniciarContadores() { sentadillas.reiniciar(); zancadas.reiniciar() }

    fun finalizar() { alTerminar(sesion.resultado()) }

    /** ¿Tiene sentido la orden ahora? Las que no, ni se mandan al control (no ensucian el historial ni el plazo de 1 s). */
    fun aplicable(a: AccionControl) = when (a) {
        AccionControl.EMPEZAR_SEGUIR -> sesion.fase == FaseSesion.PAUSA || confirmando
        AccionControl.PAUSA -> sesion.fase == FaseSesion.ENTRENANDO
        else -> true
    }

    fun ejecutar(accion: AccionControl, origen: OrigenEntrada) {
        if (!aplicable(accion)) return
        if (!control.procesarAccion(accion, origen)) return
        ultimaOrden = control.ultima
        when (accion) {
            AccionControl.EMPEZAR_SEGUIR ->
                if (confirmando) confirmando = false
                else { reiniciarContadores(); sesion = sesion.empezar(); hablante.decir("¡Venga, a por ello!") }

            AccionControl.PAUSA -> { sesion = sesion.pausar(); hablante.decir("Entrenamiento detenido") }

            AccionControl.SIGUIENTE_EJERCICIO ->
                if (sesion.esUltimo) { confirmando = true; hablante.decir("Es el último ejercicio. Confirma para cerrar la sesión") }
                else {
                    sesion = sesion.siguiente(); reiniciarContadores()
                    hablante.decir("Ahora, ${sesion.paso.ejercicio.etiqueta}")
                }

            AccionControl.TERMINAR ->
                if (confirmando) finalizar()
                else { confirmando = true; hablante.decir("Confirma para cerrar la sesión") }

            AccionControl.AYUDA -> { mostrandoAyuda = true; hablante.decir(AYUDA_VOZ) }

            else -> {}
        }
    }

    /** Contar repeticiones no es una orden del mapa: va directa a la sesión (sin el plazo de 1 s, que perdería repeticiones rápidas). */
    fun repeticion() {
        val nueva = sesion.sumarRepeticion()
        if (nueva !== sesion) { sesion = nueva; hablante.decir("${nueva.repsActuales}") }
    }

    fun alDetectar(d: Deteccion) {
        postura = d.postura
        val ahora = reloj.elapsedNow().inWholeMilliseconds

        // Postura: brazos en cruz 2 s = empezar (en pausa) o pausa (entrenando).
        val cruzCompleta = brazosCruz.actualizar(brazosEnCruz(d.postura), ahora)
        progresoCruz = brazosCruz.progreso
        if (cruzCompleta) {
            ejecutar(if (sesion.fase == FaseSesion.ENTRENANDO) AccionControl.PAUSA else AccionControl.EMPEZAR_SEGUIR, OrigenEntrada.POSTURA)
        }

        // Gesto: palma abierta = pausa, pulgar arriba = siguiente. Solo si se mantiene 5 imágenes y se suelta para repetir.
        val nombre = if (d.gesto.confianza > 0.6f) d.gesto.nombre else "None"
        gestoVisto = nombre
        if (estabilizador.confirmar(nombre)) {
            when (nombre) {
                "Open_Palm" -> ejecutar(AccionControl.PAUSA, OrigenEntrada.GESTO)
                "Thumb_Up" -> ejecutar(AccionControl.SIGUIENTE_EJERCICIO, OrigenEntrada.GESTO)
            }
        }
        progresoGesto = estabilizador.progreso

        // Contador: solo entrenando y mientras falten repeticiones.
        if (sesion.fase == FaseSesion.ENTRENANDO && !sesion.objetivoAlcanzado) {
            val hecha = when (sesion.paso.ejercicio) {
                TipoEjercicio.SENTADILLAS -> anguloRodilla(d.postura)?.let { sentadillas.nuevoAngulo(it) } ?: false
                TipoEjercicio.ZANCADAS -> zancadas.actualizar(d.postura)
            }
            if (hecha) repeticion()
        }
    }

    // La voz escucha SIEMPRE que esté la pantalla (también en pausa, para poder decir «sigue»).
    EscuchaContinua(reconocedor, hablante, activa = permisoMicro.estado == EstadoPermiso.CONCEDIDO) { frase ->
        val accion = interpretarVoz(frase, ACCIONES_ENTRENAMIENTO)
        if (accion != null) ejecutar(accion, OrigenEntrada.VOZ)
    }

    // Cronómetro: solo corre entrenando.
    LaunchedEffect(sesion.fase) {
        while (isActive && sesion.fase == FaseSesion.ENTRENANDO) {
            delay(1000)
            sesion = sesion.conSegundo()
        }
    }

    // Avance automático: al llegar al objetivo se anuncia y a los 3 s se pasa al siguiente, salvo que digas «pausa».
    val objetivoLogrado = sesion.objetivoAlcanzado
    LaunchedEffect(objetivoLogrado, sesion.fase, sesion.indice) {
        if (objetivoLogrado && sesion.fase == FaseSesion.ENTRENANDO) {
            val siguiente = sesion.siguientePaso
            hablante.decir(
                if (siguiente == null) "¡Rutina completada! En tres segundos vemos tu resumen. Di pausa para detenerlo."
                else "¡Objetivo conseguido! En tres segundos, ${siguiente.ejercicio.etiqueta}. Di pausa para detenerlo.",
            )
            for (i in 3 downTo 1) { cuentaAtras = i; delay(1000) }
            cuentaAtras = null
            if (siguiente == null) finalizar()
            else { sesion = sesion.siguiente(); reiniciarContadores() }
        } else {
            cuentaAtras = null
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
        val altoCamara: Dp = minOf(maxHeight * 0.38f, maxWidth * 4f / 3f)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // --- Cabecera: rutina, cronómetro y estado (color + texto) ---
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Rutina ${rutina.nombre} · ${sesion.indice + 1}/${rutina.pasos.size}", style = MaterialTheme.typography.titleMedium)
                Text("⏱ ${formatoTiempo(sesion.segundos)}", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            if (sesion.fase == FaseSesion.ENTRENANDO) EtiquetaEstado("Entrenando", ColoresEstado.Correcto, viva = true)
            else EtiquetaEstado("En pausa", ColoresEstado.Aviso, ColoresEstado.TextoSobreAviso, viva = true)

            // --- Cámara frontal con esqueleto ---
            if (permisoCamara.estado == EstadoPermiso.CONCEDIDO || modoPrueba) {
                CamaraConEsqueleto(
                    postura = postura,
                    usarCamara = !modoPrueba,
                    modifier = Modifier.size(width = altoCamara * 0.75f, height = altoCamara),
                    alDetectar = ::alDetectar,
                )
            } else {
                TarjetaPermiso(
                    permisoCamara.estado, Recurso.CAMARA.nombre,
                    "Sin cámara no puedo contar tus repeticiones, pero puedes seguir con la voz o los botones (+1 repetición).",
                    permisoCamara.pedir, permisoCamara.abrirAjustes,
                )
            }

            // --- Contador: ejercicio, repeticiones y objetivo (región viva) ---
            Column(
                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp)).padding(14.dp).regionViva(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(sesion.paso.ejercicio.etiqueta.uppercase(), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("${sesion.repsActuales} / ${sesion.objetivo}", fontSize = 64.sp, fontWeight = FontWeight.ExtraBold)
                Text("repeticiones (objetivo: ${sesion.objetivo})", style = MaterialTheme.typography.bodyMedium)
                LinearProgressIndicator(
                    progress = { (sesion.repsActuales.toFloat() / sesion.objetivo).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
            }

            // --- Aviso del avance automático ---
            val cuenta = cuentaAtras
            if (cuenta != null) {
                val sig = sesion.siguientePaso
                EtiquetaEstado(
                    if (sig == null) "¡Rutina completada! Resumen en $cuenta · di «pausa» para detenerlo"
                    else "¡Objetivo conseguido! ${sig.ejercicio.etiqueta} en $cuenta · di «pausa» para detenerlo",
                    ColoresEstado.Habla, viva = true,
                )
            } else if (sesion.objetivoAlcanzado) {
                EtiquetaEstado("Objetivo conseguido · di «sigue» para continuar", ColoresEstado.Aviso, ColoresEstado.TextoSobreAviso, viva = true)
            }

            // --- Postura mantenida y gesto visto ---
            AccionMantenida(
                when {
                    progresoCruz >= 1f -> EstadoAccion.HECHA
                    progresoCruz > 0f -> EstadoAccion.MANTENIENDO
                    else -> EstadoAccion.INACTIVA
                },
                if (progresoCruz > 0f) "Brazos en cruz… mantén 2 s para ${if (sesion.fase == FaseSesion.ENTRENANDO) "pausar" else "empezar"}"
                else "Brazos en cruz 2 s = ${if (sesion.fase == FaseSesion.ENTRENANDO) "pausa" else "empezar"}",
                progresoCruz,
            )
            AccionMantenida(
                if (gestoVisto == "None") EstadoAccion.INACTIVA else EstadoAccion.MANTENIENDO,
                if (gestoVisto == "None") "✋ palma = pausa · 👍 pulgar = siguiente" else "Veo: ${enCastellano(gestoVisto)}",
                progresoGesto,
            )

            // --- Indicador de voz ---
            if (permisoMicro.estado == EstadoPermiso.CONCEDIDO) {
                IndicadorMicro(
                    reconocedor.estado, reconocedor.error, hablante.hablando, ultimaOrden,
                    "«empezar» · «sigue» · «pausa» · «para» · «siguiente» · «terminar» · «ayuda»",
                )
            } else {
                TarjetaPermiso(
                    permisoMicro.estado, Recurso.MICROFONO.nombre,
                    "Sin micrófono no oigo tus órdenes; los botones de abajo hacen lo mismo.",
                    permisoMicro.pedir, permisoMicro.abrirAjustes,
                )
            }

            // --- Botones ---
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (sesion.fase == FaseSesion.ENTRENANDO) {
                    BotonGrande("⏸ Pausa", { ejecutar(AccionControl.PAUSA, OrigenEntrada.TOQUE) }, Modifier.weight(1f))
                } else {
                    BotonGrande("▶ Empezar / seguir", { ejecutar(AccionControl.EMPEZAR_SEGUIR, OrigenEntrada.TOQUE) }, Modifier.weight(1f))
                }
                BotonGrande("⏭ Siguiente", { ejecutar(AccionControl.SIGUIENTE_EJERCICIO, OrigenEntrada.TOQUE) }, Modifier.weight(1f), destacado = false)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BotonGrande("❓ Ayuda", { ejecutar(AccionControl.AYUDA, OrigenEntrada.TOQUE) }, Modifier.weight(1f), destacado = false)
                BotonGrande("🏁 Terminar", { ejecutar(AccionControl.TERMINAR, OrigenEntrada.TOQUE) }, Modifier.weight(1f), destacado = false)
            }
            BotonGrande("+1 repetición (manual)", { repeticion() }, Modifier.fillMaxWidth(), destacado = false)

            // --- Modo de prueba sin cámara ---
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Switch(checked = modoPrueba, onCheckedChange = { modoPrueba = it })
                Text("Sin cámara: usar el maniquí y gestos simulados")
            }
            if (modoPrueba) SimulacionEntrenamiento(::alDetectar)
        }
    }

    if (confirmando) {
        AlertDialog(
            onDismissRequest = { confirmando = false },
            title = { Text("¿Terminar la sesión?") },
            text = { Text("Verás el resumen con lo que llevas. Pulsa el botón, o di «terminar» otra vez para confirmar; «sigue» cancela.") },
            confirmButton = { BotonGrande("Sí, terminar", { confirmando = false; finalizar() }) },
            dismissButton = { BotonGrande("Cancelar", { confirmando = false }, destacado = false) },
        )
    }

    if (mostrandoAyuda) {
        AlertDialog(
            onDismissRequest = { mostrandoAyuda = false },
            title = { Text("Órdenes disponibles") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("🎤 Voz: «empezar» o «sigue», «pausa» o «para», «siguiente», «terminar», «ayuda».")
                    Text("✋ Palma abierta: pausa.")
                    Text("👍 Pulgar arriba: siguiente ejercicio.")
                    Text("🙆 Brazos en cruz 2 s: empezar (en pausa) o pausa (entrenando).")
                    Text("👆 Botones: todo lo anterior, y «Terminar» pide confirmación.")
                    Text("Al llegar al objetivo, en 3 s pasa solo al siguiente; di «pausa» para detenerlo.", textAlign = TextAlign.Start)
                }
            },
            confirmButton = { BotonGrande("Entendido", { mostrandoAyuda = false }) },
        )
    }
}
