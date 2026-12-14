package es.ramongodos.entrenamientoapp

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** (Tema 8) Qué tiene que hacer el usuario para que se encuentre el suelo. Cambia entre móvil y escritorio. */
expect val comoBuscar: String

/** Qué tiene que hacer el usuario para colocar el objeto: tocar el suelo o hacer clic. */
expect val comoColocar: String

/** "Compatible", "No compatible" o "Hay que instalar los servicios de RA". */
@Composable
expect fun compatibilidadRA(): String

/**
 * Escena de RA con la CÁMARA TRASERA (en escritorio, el marcador impreso).
 * @param permitirColocar si es true, tocar el suelo (o hacer clic) coloca la esterilla.
 * @param colocar cada vez que este número sube, se coloca la esterilla en el centro de la imagen (voz «colocar» o botón).
 * @param quitar cada vez que este número sube, se quita la esterilla (voz «quitar» o botón).
 * @param alTocarSuelo la escena avisa cuando el usuario ha colocado la esterilla TOCANDO: así la orden llega
 *   a [ControlEntrenamiento] con origen TOQUE igual que las demás.
 */
@Composable
expect fun EscenaRA(
    modifier: Modifier,
    permitirColocar: Boolean,
    colocar: Int,
    quitar: Int,
    alTocarSuelo: () -> Unit,
    alCambiar: (EstadoRA) -> Unit,
)
