package es.ramongodos.entrenamientoapp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.time.TimeSource

// --- PANTALLA PRINCIPAL ---

@Composable
fun PantallaMultimodal(
    rutina: Rutina = Rutina.SUAVE,
    segundosEntrenados: Int = 0,
    onSegundoTranscurrido: () -> Unit = {},
    onRepeticionSumada: () -> Unit = {},
    onEjercicioCompletado: () -> Unit = {},
    onTerminarSesion: () -> Unit = {},
) {
    val controlEntrenamiento = remember { ControlEntrenamiento() }
    val reconocedor = rememberReconocedor()
    val hablante = rememberHablante()

    val relojPostura = remember { TimeSource.Monotonic.markNow() }
    val posturaCruz = remember { PosturaMantenida(2000) }
    var posturaActual by remember { mutableStateOf<Postura?>(null) }
    var progresoCruz by remember { mutableFloatStateOf(0f) }

    val contadorSentadillas = remember { ContadorSentadillas() }
    val contadorZancadas = remember { ContadorZancadas() }

    var estadoSesion by remember { mutableStateOf("En Pausa") }
    var repeticionesActuales by remember { mutableIntStateOf(0) }

    var indicePaso by remember { mutableIntStateOf(0) }
    val pasoActual = rutina.pasos[indicePaso]
    val ejercicio = pasoActual.ejercicio.etiqueta
    val objetivoRepeticiones = pasoActual.objetivo

    var ultimoOrigen by remember { mutableStateOf("Ninguno") }
    var ultimaAccionTexto by remember { mutableStateOf("Esperando orden...") }
    var mostrarDialogoTerminar by remember { mutableStateOf(false) }

    val minutos = segundosEntrenados / 60
    val segundos = segundosEntrenados % 60
    val tiempoFormateado = "${minutos.toString().padStart(2, '0')}:${segundos.toString().padStart(2, '0')}"

    val reiniciarContadores = {
        contadorSentadillas.reiniciar()
        contadorZancadas.reiniciar()
        progresoCruz = 0f
    }

    // Función para procesar acciones
    val procesarAccionConOrigen = { accion: AccionControl, origen: OrigenEntrada ->
        val aceptada = controlEntrenamiento.procesarAccion(accion, origen)
        if (aceptada) {
            ultimoOrigen = origen.name
            ultimaAccionTexto = accion.name

            when (accion) {
                AccionControl.EMPEZAR_SEGUIR -> {
                    estadoSesion = "Entrenando"
                    hablante.decir("Venga! A darle caña!")
                }

                AccionControl.PAUSA -> {
                    estadoSesion = "En Pausa"
                    hablante.decir("Entrenamiento Pausado")
                }

                AccionControl.TERMINAR -> {
                    estadoSesion = "Finalizado"
                    hablante.decir("Sesión de entrenamiento finalizada")
                    indicePaso = 0
                    repeticionesActuales = 0
                    reiniciarContadores()
                }

                AccionControl.SIGUIENTE_EJERCICIO -> {
                    reiniciarContadores()
                    if (indicePaso < rutina.pasos.lastIndex) {
                        indicePaso += 1
                        repeticionesActuales = 0
                        onEjercicioCompletado()
                    } else {
                        hablante.decir("Tramo completado, reiniciamos el ciclo")
                        indicePaso = 0
                        repeticionesActuales = 0
                        onEjercicioCompletado()
                    }
                }

                AccionControl.FAVORITO_RESUMEN -> {
                    hablante.decir("Llevas ${segundos} segundos entrenando")
                }

                AccionControl.AYUDA -> {
                    hablante.decir("Pulsa los botones grandes o habla con claridad")
                }

                AccionControl.SUMA_REPETICION -> {
                    if (estadoSesion == "Entrenando") {
                        repeticionesActuales =
                            (repeticionesActuales + 1).coerceAtMost(objetivoRepeticiones)
                        hablante.decir("Llevas $repeticionesActuales en$ejercicio")
                        onRepeticionSumada()
                    } else {
                        hablante.decir("No has comenzado a entrenar aún")
                    }
                }
                AccionControl.REPETIR -> {
                    hablante.decir(
                        texto = "Llevas $repeticionesActuales en $ejercicio"
                    )
                }

                else -> {}
            }
        }
    }

    val aplicarFraseOrden: (String) -> Unit = { frase ->
        when (interpretarOrdenEntrenamiento(frase)) {

            is OrdenEntrenamiento.Empezar ->
                procesarAccionConOrigen(AccionControl.EMPEZAR_SEGUIR, OrigenEntrada.VOZ)

            is OrdenEntrenamiento.Pausa ->
                procesarAccionConOrigen(AccionControl.PAUSA, OrigenEntrada.VOZ)

            is OrdenEntrenamiento.Siguiente ->
                procesarAccionConOrigen(AccionControl.SIGUIENTE_EJERCICIO, OrigenEntrada.VOZ)

            is OrdenEntrenamiento.Terminar ->
                mostrarDialogoTerminar = true

            is OrdenEntrenamiento.Ayuda ->
                procesarAccionConOrigen(AccionControl.AYUDA, OrigenEntrada.VOZ)

            is OrdenEntrenamiento.Favorito ->
                procesarAccionConOrigen(AccionControl.FAVORITO_RESUMEN, OrigenEntrada.VOZ)

            is OrdenEntrenamiento.Repeticion ->
                procesarAccionConOrigen(AccionControl.SUMA_REPETICION, OrigenEntrada.VOZ)

            is OrdenEntrenamiento.NoEntendida -> {
                // Si pongo voz aquí se queda moñeca hablando consigo misma
            }

            is OrdenEntrenamiento.Repite -> {
                procesarAccionConOrigen(AccionControl.REPETIR, OrigenEntrada.VOZ)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- INDICADOR DE MICROFON

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Rutina ${rutina.nombre} (${indicePaso + 1} / ${rutina.pasos.size})",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(4.dp))
            ConPermiso(
                recurso = Recurso.MICROFONO,
                motivo = "Necesitamos el micrófono para reconocer tus órdenes de voz"
            ){
            Surface(
                color = when (reconocedor.estado) {
                    EstadoVoz.ESCUCHANDO -> Color.Green.copy(alpha = 0.2f)
                    EstadoVoz.PROCESANDO -> Color.Yellow.copy(alpha = 0.2f)
                    EstadoVoz.PARADO -> Color.LightGray
                    EstadoVoz.SIN_MICRO -> Color.Gray
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = """
                        🎤 Micrófono: ${reconocedor.estado} 
                        Última: $ultimoOrigen ($ultimaAccionTexto)""".trimIndent(),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (reconocedor.error != null) {
                Text(
                    text = "Aviso: ${reconocedor.error}",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        }

        // --- CONTADOR CENTRAL ---
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "$estadoSesion",
                style = MaterialTheme.typography.titleMedium)
            Text(
                text = """
                    ⏱️ $tiempoFormateado
                    $repeticionesActuales / $objetivoRepeticiones""".trimIndent(),
                style = MaterialTheme.typography.titleSmall,
            )
            Text("$ejercicio")

            // --- CÁMARA ---
            ConPermiso(
                recurso = Recurso.CAMARA,
                motivo = "Necesitamos la cámara para detectar cuando mantienes los brazos en cruz durante 2 segundos.",
            ) {
                LinearProgressIndicator(
                    progress = { progresoCruz },
                    modifier = Modifier.fillMaxWidth(),
                )
                CamaraConEsqueleto(postura = posturaActual) { nuevaPostura ->
                    posturaActual = nuevaPostura
                    val ahoraMs = relojPostura.elapsedNow().inWholeMilliseconds
                    val completada = posturaCruz.actualizar(brazosEnCruz(nuevaPostura), ahoraMs)
                    progresoCruz = posturaCruz.progreso

                    if (completada) {
                        val accionPostura = if (estadoSesion != "Entrenando") {
                            AccionControl.EMPEZAR_SEGUIR
                        } else {
                            AccionControl.PAUSA
                        }
                        procesarAccionConOrigen(accionPostura, OrigenEntrada.POSTURA)
                    }

                    if (estadoSesion == "Entrenando") {
                        val repCompletada = when (pasoActual.ejercicio) {
                            TipoEjercicio.SENTADILLAS -> {
                                val grados = anguloRodilla(nuevaPostura)
                                if (grados != null) contadorSentadillas.nuevoAngulo(grados) else false
                            }

                            TipoEjercicio.ZANCADAS -> {
                                contadorZancadas.actualizar(nuevaPostura)
                            }
                            TipoEjercicio.MEDIA_SENTADILLA -> {
                                val grados = anguloRodilla(nuevaPostura)
                                if (grados != null) contadorSentadillas.nuevoAngulo(grados) else false
                            }
                        }

                        if (repCompletada) {
                            procesarAccionConOrigen(AccionControl.SUMA_REPETICION, OrigenEntrada.POSTURA)
                        }
                    }
                }
            }

            // --- GUÍA DE COMANDOS
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("💡 Controles activos:", style = MaterialTheme.typography.titleSmall)
                    Text("• Voz: «empezar», «sigue», «pausa», «para», «siguiente», «terminar», «ayuda», «favorito», «otro»")
                    Text("• Táctil: Botones inferiores")
                    Text("Voz: <<repite>> si quieres que repita el ejercicio que estás haciendo y el numero de repeticiones")
                }
            }

            // --- BOTÓN DE VOZ  ---
            Spacer(Modifier.size(10.dp))
            Button(
                onClick = {
                    reconocedor.escuchar { frase ->
                        aplicarFraseOrden(frase)
                    }
                },
                modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(if (reconocedor.estado == EstadoVoz.ESCUCHANDO) "Escuchando comando..." else "🎙️ Hablar comando por voz")
            }
            Spacer(Modifier.size(10.dp))

            // --- BOTONES  ---
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            procesarAccionConOrigen(
                                AccionControl.EMPEZAR_SEGUIR,
                                OrigenEntrada.TOQUE
                            )
                        },
                        modifier = Modifier.weight(1f).sizeIn(minWidth = 56.dp, minHeight = 56.dp)
                    ) {
                        Text("Empezar")
                    }

                    Button(
                        onClick = {
                            procesarAccionConOrigen(
                                AccionControl.SUMA_REPETICION,
                                OrigenEntrada.TOQUE
                            )
                        },
                        modifier = Modifier.weight(1f).sizeIn(minWidth = 56.dp, minHeight = 56.dp)
                    ) {
                        Text("Suma Repetición")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            procesarAccionConOrigen(
                                AccionControl.SIGUIENTE_EJERCICIO,
                                OrigenEntrada.TOQUE
                            )
                        },
                        modifier = Modifier.weight(1f).sizeIn(minWidth = 56.dp, minHeight = 56.dp)
                    ) {
                        Text("Siguiente")
                    }

                    Button(
                        onClick = {
                            procesarAccionConOrigen(
                                AccionControl.REPETIR,
                                OrigenEntrada.TOQUE
                            )
                        },
                        modifier = Modifier.weight(1f).sizeIn(minWidth = 56.dp, minHeight = 56.dp)
                    ) {
                        Text("REPÍTEMELO")
                    }

                   Button(
                            onClick = { mostrarDialogoTerminar = true },
                            modifier = Modifier.weight(1f).sizeIn(minWidth = 56.dp, minHeight = 56.dp)
                        ) {
                            Text("Terminar")
                        }
                }
            }
        }

        // --- ALERTA DE CONFIRMACIÓN PARA TERMINAR ---
        if (mostrarDialogoTerminar) {
            AlertDialog(
                onDismissRequest = { mostrarDialogoTerminar = false },
                title = { Text("Confirmar salida") },
                text = { Text("¿Deseas finalizar la sesión de entrenamiento?") },
                confirmButton = {
                    Button(
                        onClick = {
                            procesarAccionConOrigen(AccionControl.TERMINAR, OrigenEntrada.TOQUE)
                            mostrarDialogoTerminar = false
                            estadoSesion = "En Pausa"
                            onTerminarSesion()
                        },
                        modifier = Modifier.sizeIn(minWidth = 56.dp, minHeight = 56.dp)
                    ) {
                        Text("Sí, terminar")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { mostrarDialogoTerminar = false },
                        modifier = Modifier.sizeIn(minWidth = 56.dp, minHeight = 56.dp)
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }

        // --- CRONÓMETRO activo cuando se está entrenando ---
        LaunchedEffect(estadoSesion) {
            while (isActive && estadoSesion == "Entrenando") {
                delay(1000L)
                if (estadoSesion == "Entrenando") {
                    onSegundoTranscurrido()
                }
            }
        }

        LaunchedEffect(repeticionesActuales, estadoSesion, indicePaso) {
            if (estadoSesion == "Entrenando" && repeticionesActuales >= objetivoRepeticiones) {
                hablante.decir("Objetivo logrado, en tres segundos cambiamos de bloque")
                delay(3000L)
                if (estadoSesion == "Entrenando") {
                    procesarAccionConOrigen(AccionControl.SIGUIENTE_EJERCICIO, OrigenEntrada.TOQUE)
                }
            }
        }

        LaunchedEffect(estadoSesion) {
            while (isActive && estadoSesion == "Entrenando") {
                if (reconocedor.estado == EstadoVoz.PARADO) {
                    reconocedor.escuchar { frase ->
                        val limpia = frase.trim()
                        if (limpia.length >= 2) {
                            aplicarFraseOrden(limpia)
                        }
                    }
                }
                delay(600L)
            }
        }
    }
}