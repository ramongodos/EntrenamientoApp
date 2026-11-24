package es.ramongodos.entrenamientoapp

enum class TipoEjercicio(val etiqueta: String) {
    SENTADILLAS("Sentadillas"),
    ZANCADAS("Zancadas"),
}

data class PasoRutina(val ejercicio: TipoEjercicio, val objetivo: Int)

enum class Rutina(val nombre: String, val pasos: List<PasoRutina>) {
    SUAVE(
        "Suave",
        listOf(
            PasoRutina(TipoEjercicio.SENTADILLAS, 8),
            PasoRutina(TipoEjercicio.ZANCADAS, 8),
            PasoRutina(TipoEjercicio.SENTADILLAS, 8),
        ),
    ),
    INTENSA(
        "Intensa",
        listOf(
            PasoRutina(TipoEjercicio.SENTADILLAS, 15),
            PasoRutina(TipoEjercicio.ZANCADAS, 16),
            PasoRutina(TipoEjercicio.SENTADILLAS, 20),
        ),
    ),
}