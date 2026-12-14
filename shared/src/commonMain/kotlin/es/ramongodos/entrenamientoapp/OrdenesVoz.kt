package es.ramongodos.entrenamientoapp

/** Órdenes de voz que vale cada pantalla. Una orden que no es de la pantalla se ignora (ni se registra). */
val ACCIONES_ENTRENAMIENTO = setOf(
    AccionControl.EMPEZAR_SEGUIR,
    AccionControl.PAUSA,
    AccionControl.SIGUIENTE_EJERCICIO,
    AccionControl.TERMINAR,
    AccionControl.AYUDA,
)
val ACCIONES_ZONA_RA = setOf(AccionControl.COLOCAR_RA, AccionControl.QUITAR_RA)

/**
 * Palabras de voz → acción. Las de la columna «Voz» del mapa de órdenes son: empezar, sigue, pausa, para,
 * siguiente, terminar, ayuda, colocar y quitar; el resto son sinónimos que el reconocedor suele devolver.
 */
private val VOCABULARIO: Map<String, AccionControl> = buildMap {
    for (p in listOf("empezar", "empieza", "comenzar", "sigue", "seguir", "continuar", "dale")) put(p, AccionControl.EMPEZAR_SEGUIR)
    for (p in listOf("pausa", "para", "parar", "espera")) put(p, AccionControl.PAUSA)
    for (p in listOf("siguiente", "cambiar")) put(p, AccionControl.SIGUIENTE_EJERCICIO)
    for (p in listOf("terminar", "acabar", "finalizar", "salir")) put(p, AccionControl.TERMINAR)
    for (p in listOf("ayuda", "ayudame")) put(p, AccionControl.AYUDA)
    for (p in listOf("colocar", "coloca")) put(p, AccionControl.COLOCAR_RA)
    for (p in listOf("quitar", "quita")) put(p, AccionControl.QUITAR_RA)
}

/** Más palabras que esto es una conversación, no una orden: «para que lo sepas…» no pausa nada. */
private const val MAX_PALABRAS_ORDEN = 3

/** Minúsculas, sin tildes ni signos y con un solo espacio entre palabras. */
fun normalizarFrase(frase: String): String =
    frase.lowercase()
        .replace('á', 'a').replace('é', 'e').replace('í', 'i').replace('ó', 'o').replace('ú', 'u').replace('ü', 'u')
        .replace(Regex("[^\\p{L}\\p{N} ]"), " ")
        .replace(Regex(" +"), " ")
        .trim()

/**
 * Convierte lo que ha oído el reconocedor en una acción, o null si no es una orden de [permitidas].
 * Solo cuentan las frases cortas (hasta 3 palabras) para que una conversación cerca del móvil no dé órdenes.
 */
fun interpretarVoz(frase: String, permitidas: Set<AccionControl>): AccionControl? {
    val palabras = normalizarFrase(frase).split(' ').filter { it.isNotEmpty() }
    if (palabras.isEmpty() || palabras.size > MAX_PALABRAS_ORDEN) return null
    return palabras.mapNotNull { VOCABULARIO[it] }.firstOrNull { it in permitidas }
}
