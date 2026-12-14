package es.ramongodos.entrenamientoapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp


@Composable
fun PantallaZonaRA(
    control: ControlEntrenamiento,
    alVolver: () -> Unit,
    alEntrenar: () -> Unit,
) {
    val reconocedor = rememberReconocedor()
    val hablante = rememberHablante()
    val permisoCamara = rememberPermiso(Recurso.CAMARA)
    val permisoMicro = rememberPermiso(Recurso.MICROFONO)

    var estado by remember { mutableStateOf(EstadoRA()) }
    var colocar by remember { mutableIntStateOf(0) }
    var quitar by remember { mutableIntStateOf(0) }
    var ultimaOrden by remember { mutableStateOf<RegistroOrden?>(null) }


    fun ejecutar(accion: AccionControl, origen: OrigenEntrada, pedirAEscena: Boolean = true) {
        if (!control.procesarAccion(accion, origen)) return
        ultimaOrden = control.ultima
        when (accion) {
            AccionControl.COLOCAR_RA -> {
                if (pedirAEscena) colocar++
            }
            AccionControl.QUITAR_RA -> { quitar++; hablante.decir("Esterilla retirada") }
            else -> {}
        }
    }

    EscuchaContinua(reconocedor, hablante, activa = permisoMicro.estado == EstadoPermiso.CONCEDIDO) { frase ->
        val accion = interpretarVoz(frase, ACCIONES_ZONA_RA)
        if (accion != null) ejecutar(accion, OrigenEntrada.VOZ)
    }

    val fase = faseRA(estado)
    val d = estado.distanciaM


    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("📍 Zona RA", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Coloca la esterilla donde vayas a entrenar y apoya el móvil a 1,8–3,2 m.",
            style = MaterialTheme.typography.bodyMedium,
        )

        if (fase == FaseRA.COLOCADO && d != null) {
            val nivel = nivelDistancia(d)
            InstruccionRA(
                if (nivel == NivelDistancia.BUENA) FaseRA.COLOCADO else FaseRA.BUSCANDO,
                "${metrosConComa(d)} m · ${consejo(d)}",
            )
        } else {
            InstruccionRA(fase, textoInstruccion(fase, estado))
        }

        if (permisoCamara.estado == EstadoPermiso.CONCEDIDO) {
            EscenaRA(
                modifier = Modifier.fillMaxWidth().weight(1f),
                permitirColocar = true,
                colocar = colocar,
                quitar = quitar,
                alTocarSuelo = { ejecutar(AccionControl.COLOCAR_RA, OrigenEntrada.TOQUE, pedirAEscena = false) },
                alCambiar = { estado = it },
            )
        } else {
            TarjetaPermiso(
                permisoCamara.estado, Recurso.CAMARA.nombre,
                "La cámara trasera ve el suelo para colocar la esterilla.",
                permisoCamara.pedir, permisoCamara.abrirAjustes,
            )
        }

        if (permisoMicro.estado == EstadoPermiso.CONCEDIDO) {
            IndicadorMicro(reconocedor.estado, reconocedor.error, hablante.hablando, ultimaOrden, "«colocar» · «quitar»")
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonGrande("📍 Colocar", { ejecutar(AccionControl.COLOCAR_RA, OrigenEntrada.TOQUE) }, Modifier.weight(1f), activo = !estado.colocado)
            BotonGrande("🗑 Quitar", { ejecutar(AccionControl.QUITAR_RA, OrigenEntrada.TOQUE) }, Modifier.weight(1f), destacado = false, activo = estado.colocado)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonGrande("← Volver", alVolver, Modifier.weight(1f), destacado = false)
            BotonGrande("🏋 Ir a entrenar", alEntrenar, Modifier.weight(1f))
        }
    }
}