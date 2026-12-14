package es.ramongodos.entrenamientoapp

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(showBackground = true)
@Composable
fun InstruccionRAPreview() {
    TemaEntrenamiento {
        InstruccionRA(FaseRA.LISTO, "Toca la rejilla para colocar la esterilla")
    }
}
