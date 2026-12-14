package es.ramongodos.entrenamientoapp

import androidx.compose.runtime.Composable

/** Guarda sí/no entre una ejecución y otra de la app (las rutinas favoritas). Android: SharedPreferences. Escritorio: Preferences. */
interface Almacen {
    fun leer(clave: String): Boolean
    fun guardar(clave: String, valor: Boolean)
}

@Composable
expect fun rememberAlmacen(): Almacen
