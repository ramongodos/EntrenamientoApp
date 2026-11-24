package es.ramongodos.entrenamientoapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun PantallaInicio(
    onIniciarRutina: (Rutina) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Entrenamiento App",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Elige cómo quieres empezar tu sesión.",
            style = MaterialTheme.typography.bodyMedium,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "Modos disponibles",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "-Rutina suave (${Rutina.SUAVE.pasos.size} bloques): ritmo ligero para empezar o calentar",
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    text = "Rutina intensa (${Rutina.INTENSA.pasos.size} bloques): mayor exigencia y repeticiones",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = {onIniciarRutina(Rutina.SUAVE) },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
        ) {
            Text(text = "Iniciar rutina suave")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { onIniciarRutina(Rutina.INTENSA)},
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
        ) {
            Text(text = "Iniciar rutina intensa")
        }
    }
}

@Composable
fun PantallaResumen(
    repeticionesTotales: Int,
    ejerciciosCompletados: Int,
    segundosEntrenados: Int,
    onRepetir: () -> Unit,
    onVolverInicio: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val minutos = segundosEntrenados / 60
    val segundos = segundosEntrenados % 60
    val tiempoFormateado = "${minutos.toString().padStart(2, '0')}:${segundos.toString().padStart(2, '0')}"

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Sesión completada",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Tiempo entrenado: $tiempoFormateado",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "Ejercicios completados: $ejerciciosCompletados",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "Repeticiones acumuladas: $repeticionesTotales",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onRepetir,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Text(text = "Repetir sesión")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onVolverInicio,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Text(text = "Volver al inicio")
        }
    }
}