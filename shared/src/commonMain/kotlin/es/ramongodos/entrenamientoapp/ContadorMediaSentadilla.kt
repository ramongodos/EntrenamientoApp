package es.ramongodos.entrenamientoapp

class ContadorMediaSentadilla {

    var abajo = false
        private set

    fun nuevoAngulo(grados: Float): Boolean {
        if (!abajo && grados < 130f) {
            abajo = true
            return false
        }
        if (abajo && grados > 160f) {
            abajo = false
            return true
        }
        return false
    }

    fun reiniciar() {
        abajo = false
    }
}