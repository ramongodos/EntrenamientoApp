package es.ramongodos.entrenamientoapp

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
//import entrenamientoapp.shared.generated.resources.*





@Composable
fun Consejo(
    texto: String,
    //icono: Painter,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth()
            .height(160.dp),

        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.LightGray,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
//            Image(
//                painter = icono,
//                contentDescription = null,
//
//            )
            Text(
                text = texto,
                style = MaterialTheme.typography.labelLargeEmphasized,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun PantallaInicio(
    onIniciarRutina: (Rutina) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Entrena sin tocar",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Text(
                text = "Entrena en casa sin tocar la pantalla: con la voz y con el cuerpo",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Consejo(
                texto = "Apoya el móvil o el portátil a 2-3 metros",
                //icono = Res.drawable.smartphone,
            )
            Consejo(
                texto = "Di «ayuda» para ver todas las órdenes",
                //icono = Res.drawable.message,
            )
            Consejo(
                texto = "Cruza los brazos para empezar o descansar",
                //icono = Res.drawable.user,
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = { onIniciarRutina(Rutina.SUAVE) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                shape = RoundedCornerShape(28.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            ) {
                Text(
                    text = "Rutina Suave",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            OutlinedButton(
                onClick = { onIniciarRutina(Rutina.INTENSA) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            ) {
                Text(
                    text = "Rutina Intensa",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}


//@Composable
//fun PantallaInicio(
//    onIniciarRutina: (Rutina) -> Unit,
//    modifier: Modifier = Modifier,
//) {
//    Column(
//        modifier = modifier
//            .fillMaxSize()
//            .padding(24.dp),
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.Center,
//    ) {
//        Text(
//            text = "Entrenamiento App",
//            style = MaterialTheme.typography.headlineMedium,
//            fontWeight = FontWeight.Bold,
//        )
//
//        Spacer(modifier = Modifier.height(8.dp))
//
//        Text(
//            text = "Elige cómo quieres empezar tu sesión.",
//            style = MaterialTheme.typography.bodyMedium,
//        )
//
//        Spacer(modifier = Modifier.height(24.dp))
//
//        Card(modifier = Modifier.fillMaxWidth()) {
//            Column(
//                modifier = Modifier.padding(16.dp),
//                verticalArrangement = Arrangement.spacedBy(6.dp),
//            ) {
//                Text(
//                    text = "Modos disponibles",
//                    style = MaterialTheme.typography.titleMedium,
//                    fontWeight = FontWeight.SemiBold,
//                )
//                Text(
//                    text = "-Rutina suave (${Rutina.SUAVE.pasos.size} bloques): ritmo ligero para empezar o calentar",
//                    style = MaterialTheme.typography.bodySmall,
//                )
//                Text(
//                    text = "Rutina intensa (${Rutina.INTENSA.pasos.size} bloques): mayor exigencia y repeticiones",
//                    style = MaterialTheme.typography.bodySmall,
//                )
//            }
//        }
//
//        Spacer(modifier = Modifier.height(28.dp))
//
//        Button(
//            onClick = {onIniciarRutina(Rutina.SUAVE) },
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(54.dp),
//        ) {
//            Text(text = "Iniciar rutina suave")
//        }
//
//        Spacer(modifier = Modifier.height(12.dp))
//
//        Button(
//            onClick = { onIniciarRutina(Rutina.INTENSA)},
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(54.dp),
//        ) {
//            Text(text = "Iniciar rutina intensa")
//        }
//    }
//}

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
