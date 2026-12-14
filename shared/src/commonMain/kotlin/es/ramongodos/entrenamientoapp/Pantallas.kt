package es.ramongodos.entrenamientoapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.time.TimeSource

// ======================================================================================
//  INICIO: permisos de cámara y micrófono, elección de rutina y acceso a la Zona RA
// ======================================================================================

@Composable
fun PantallaInicio(
    rutina: Rutina,
    favoritas: Set<Rutina>,
    alElegirRutina: (Rutina) -> Unit,
    alEntrenar: () -> Unit,
    alIrAZonaRA: () -> Unit,
) {
    val camara = rememberPermiso(Recurso.CAMARA)
    val micro = rememberPermiso(Recurso.MICROFONO)

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("💪 Entrenamiento en casa", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            "Apoya el móvil en el suelo a 2–3 metros, colócate delante y entrena sin tocarlo: " +
                "te guía, cuenta tus repeticiones y obedece tu voz, tus gestos y tus posturas.",
            style = MaterialTheme.typography.bodyLarge,
        )

        Seccion("1 · Permisos") {
            TarjetaPermiso(
                camara.estado, Recurso.CAMARA.nombre,
                "La cámara te ve para contar tus repeticiones y entender tus gestos. Las imágenes se analizan en el propio dispositivo y no se guardan.",
                camara.pedir, camara.abrirAjustes,
            )
            TarjetaPermiso(
                micro.estado, Recurso.MICROFONO.nombre,
                "El micrófono escucha tus órdenes: «pausa», «sigue», «siguiente»… Si lo prefieres, todo se puede hacer también tocando la pantalla.",
                micro.pedir, micro.abrirAjustes,
            )
        }

        Seccion("2 · Elige tu rutina") {
            for (r in Rutina.entries) {
                val elegida = r == rutina
                Row(
                    Modifier.fillMaxWidth()
                        .background(
                            if (elegida) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            RoundedCornerShape(12.dp),
                        )
                        .selectable(selected = elegida, role = Role.RadioButton, onClick = { alElegirRutina(r) })
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    RadioButton(selected = elegida, onClick = null)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "${r.nombre}${if (r in favoritas) "  ⭐ favorita" else ""}",
                            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                        )
                        r.pasos.forEachIndexed { i, p ->
                            Text("${i + 1}. ${p.ejercicio.etiqueta} · objetivo ${p.objetivo} repeticiones", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        Seccion("3 · Prepara el sitio") {
            Text(
                "La Zona RA usa la cámara trasera para poner una esterilla virtual en el suelo y medir a qué distancia " +
                    "dejar el móvil. Es opcional pero te ahorra tanteos.",
                style = MaterialTheme.typography.bodyMedium,
            )
            BotonGrande("📍 Zona RA: colocar la esterilla", alIrAZonaRA, Modifier.fillMaxWidth(), destacado = false)
        }

        BotonGrande("▶ Empezar rutina ${rutina.nombre.lowercase()}", alEntrenar, Modifier.fillMaxWidth())
    }
}

// ======================================================================================
//  RESUMEN: repeticiones por ejercicio, tiempo total y favorito con una sonrisa
// ======================================================================================

@Composable
fun PantallaResumen(
    resultado: ResultadoSesion,
    favorita: Boolean,
    alFavorito: (OrigenEntrada) -> Unit,
    alRepetir: () -> Unit,
    alVolverInicio: () -> Unit,
) {
    val hablante = rememberHablante()
    val permisoCamara = rememberPermiso(Recurso.CAMARA)
    val reloj = remember { TimeSource.Monotonic.markNow() }
    val sonrisaMantenida = remember { Mantenida(800) }          // «Sonrisa 0,8 s» del mapa de órdenes
    var progreso by remember { mutableFloatStateOf(0f) }
    var hayCara by remember { mutableStateOf(false) }
    var simular by remember { mutableStateOf(false) }
    var camaraLista by remember { mutableStateOf(false) }

    // La cámara frontal acaba de usarse en el entrenamiento: se le da un momento antes de volver a abrirla.
    LaunchedEffect(Unit) {
        hablante.decir(
            "Sesión terminada. Has hecho ${resultado.totalRepeticiones} repeticiones en " +
                "${resultado.segundos / 60} minutos y ${resultado.segundos % 60} segundos. " +
                "Sonríe para guardar la rutina como favorita.",
        )
        delay(800)
        camaraLista = true
    }

    fun alVerCara(c: Cara) {
        val ahora = reloj.elapsedNow().inWholeMilliseconds
        hayCara = c.hayCara
        val completada = sonrisaMantenida.actualizar(c.hayCara && c.sonrisa > 0.8f, ahora)
        progreso = sonrisaMantenida.progreso
        if (completada && !favorita) alFavorito(OrigenEntrada.CARA)
    }

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("🏁 ¡Sesión terminada!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        Row(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp)).padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Tiempo total", style = MaterialTheme.typography.titleMedium)
                Text("⏱ ${formatoTiempo(resultado.segundos)}", fontSize = 40.sp, fontWeight = FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Repeticiones", style = MaterialTheme.typography.titleMedium)
                Text("${resultado.totalRepeticiones}", fontSize = 40.sp, fontWeight = FontWeight.Bold)
            }
        }

        Seccion("Repeticiones por ejercicio · rutina ${resultado.rutina.nombre}") {
            resultado.rutina.pasos.forEachIndexed { i, paso ->
                val hechas = resultado.repeticiones.getOrElse(i) { 0 }
                val completo = hechas >= paso.objetivo
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${i + 1}. ${paso.ejercicio.etiqueta}", style = MaterialTheme.typography.titleMedium)
                    // Color Y texto: el estado nunca depende solo del color.
                    EtiquetaEstado(
                        "$hechas / ${paso.objetivo} · ${if (completo) "completado" else "incompleto"}",
                        if (completo) ColoresEstado.Correcto else ColoresEstado.Aviso,
                        if (completo) PaletaApp.Blanco else ColoresEstado.TextoSobreAviso,
                    )
                }
            }
        }

        Seccion("⭐ Guardar como favorita") {
            Text(
                "Sonríe a la cámara durante 0,8 segundos o pulsa el botón.",
                style = MaterialTheme.typography.bodyMedium,
            )
            val estado = when {
                favorita -> EstadoAccion.HECHA
                progreso > 0f -> EstadoAccion.MANTENIENDO
                else -> EstadoAccion.INACTIVA
            }
            AccionMantenida(
                estado,
                when {
                    favorita -> "⭐ Rutina ${resultado.rutina.nombre} guardada como favorita"
                    progreso > 0f -> "Sigue sonriendo…"
                    hayCara -> "Te veo: sonríe 0,8 s"
                    else -> "No veo tu cara: mira al móvil"
                },
                progreso,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Switch(checked = simular, onCheckedChange = { simular = it })
                Text("Sin cámara: simular la sonrisa")
            }
            if (simular) {
                SimulacionCara(::alVerCara)
            } else if (permisoCamara.estado == EstadoPermiso.CONCEDIDO) {
                if (camaraLista) {
                    Box(Modifier.size(width = 150.dp, height = 200.dp).align(Alignment.CenterHorizontally)) {
                        CamaraCara(Modifier.fillMaxWidth().height(200.dp), ::alVerCara)
                    }
                } else {
                    Text("Encendiendo la cámara frontal…")
                }
            } else {
                TarjetaPermiso(
                    permisoCamara.estado, Recurso.CAMARA.nombre,
                    "Sin cámara no puedo ver tu sonrisa; usa el botón.",
                    permisoCamara.pedir, permisoCamara.abrirAjustes,
                )
            }
            BotonGrande(
                if (favorita) "⭐ Ya es favorita" else "⭐ Guardar como favorita",
                { alFavorito(OrigenEntrada.TOQUE) },
                Modifier.fillMaxWidth(),
                activo = !favorita,
            )
        }

        BotonGrande("🔁 Repetir la rutina", alRepetir, Modifier.fillMaxWidth())
        BotonGrande("🏠 Volver al inicio", alVolverInicio, Modifier.fillMaxWidth(), destacado = false)
    }
}
