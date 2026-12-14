package es.ramongodos.entrenamientoapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.util.prefs.Preferences

@Composable
actual fun rememberAlmacen(): Almacen = remember {
    val prefs = Preferences.userRoot().node("es/ramongodos/entrenamientoapp")
    object : Almacen {
        override fun leer(clave: String) = runCatching { prefs.getBoolean(clave, false) }.getOrDefault(false)
        override fun guardar(clave: String, valor: Boolean) { runCatching { prefs.putBoolean(clave, valor); prefs.flush() } }
    }
}
