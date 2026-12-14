package es.ramongodos.entrenamientoapp

/** Pantallas de la app. TRANSICION es la que explica el cambio de cámara. */
enum class PantallaApp { INICIO, ZONA_RA, TRANSICION, ENTRENANDO, RESUMEN }

/** Qué cámara está encendida. Solo puede haber una a la vez. */
enum class UsoCamara(val nombre: String) {
    NINGUNA("ninguna"),
    TRASERA("trasera"),
    FRONTAL("frontal"),
}

/** La cámara que usa cada pantalla: la Zona RA mira el suelo (trasera); entrenar y el resumen te miran a ti (frontal). */
fun camaraDe(pantalla: PantallaApp): UsoCamara = when (pantalla) {
    PantallaApp.ZONA_RA -> UsoCamara.TRASERA
    PantallaApp.ENTRENANDO, PantallaApp.RESUMEN -> UsoCamara.FRONTAL
    PantallaApp.INICIO, PantallaApp.TRANSICION -> UsoCamara.NINGUNA
}

/** Hay que parar a explicarlo cuando interviene la cámara trasera (se enciende o se apaga para dar paso a la frontal). */
fun necesitaExplicacion(de: UsoCamara, a: UsoCamara): Boolean =
    de != a && (de == UsoCamara.TRASERA || a == UsoCamara.TRASERA)

/** Una transición pendiente: qué cámara se apaga, cuál se enciende y a qué pantalla se va después. */
data class Transicion(val destino: PantallaApp, val de: UsoCamara, val a: UsoCamara)
