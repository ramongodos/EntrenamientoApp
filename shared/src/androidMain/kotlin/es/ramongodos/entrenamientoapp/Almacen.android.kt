package es.ramongodos.entrenamientoapp

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberAlmacen(): Almacen {
    val context = LocalContext.current
    return remember {
        val prefs = context.getSharedPreferences("entrenamiento", Context.MODE_PRIVATE)
        object : Almacen {
            override fun leer(clave: String) = prefs.getBoolean(clave, false)
            override fun guardar(clave: String, valor: Boolean) { prefs.edit().putBoolean(clave, valor).apply() }
        }
    }
}
