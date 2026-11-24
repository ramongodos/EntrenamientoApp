package es.ramongodos.entrenamientoapp

class ContadorZancadas {
    var enZancada = false
        private set

    fun actualizar(postura: Postura): Boolean {
        val anguloIzq = run {
            val c = postura.visible(Parte.CADERA_IZQ) ?: return@run null
            val r = postura.visible(Parte.RODILLA_IZQ) ?: return@run null
            val t = postura.visible(Parte.TOBILLO_IZQ) ?: return@run null
            angulo(c, r, t)
        }
        val anguloDer = run {
            val c = postura.visible(Parte.CADERA_DER) ?: return@run null
            val r = postura.visible(Parte.RODILLA_DER) ?: return@run null
            val t = postura.visible(Parte.TOBILLO_DER) ?: return@run null
            angulo(c, r, t)
        }

        val flexMinima = listOfNotNull(anguloIzq, anguloDer).minOrNull() ?: return false
        val extensionMaxima = listOfNotNull(anguloIzq, anguloDer).maxOrNull() ?: return false

        if (!enZancada && flexMinima < 105f) {
            enZancada = true
            return false
        }
        if (enZancada && extensionMaxima > 160f) {
            enZancada = false
            return true
        }
        return false
    }

    fun reiniciar() {
        enZancada = false
    }
}