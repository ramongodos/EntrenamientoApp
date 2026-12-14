# EntrenamientoApp

Aplicación multiplataforma (**Android** y **Escritorio JVM**) desarrollada en **Kotlin Multiplatform + Compose Multiplatform** 

Permite realizar rutinas de ejercicio en casa a 2–3 metros de distancia combinando **órdenes por voz**, **detección de postura por cámara** y **controles táctiles**.

## Funcionalidades principales

- **3 pantallas conectadas (PantallaApp)**:
    - **Inicio**: gestión de permisos de cámara y micrófono (ConPermiso) y elección de rutina (**Suave**: 8-8-8 reps / **Intensa**: 15-16-20 reps).
    - **Entrenamiento (PantallaMultimodal)**: detección de esqueleto en tiempo real, marcador de encuadre, contador de repeticiones (sentadillas y zancadas), cronómetro pausable, indicador de voz, barra de postura en cruz (2 s para empezar/pausar) y avance automático de ejercicio a los 3 s al llegar al objetivo.
    - **Resumen**: tiempo total entrenado, repeticiones por ejercicio, últimas órdenes con su origen y guardado como favorito (por voz o botón).
- **Control centralizado (ControlEntrenamiento)**: todas las entradas (VOZ, POSTURA, TOQUE) se procesan pero se omiten si no han pasado 1000ms
- **Órdenes implementadas**:
    - **Empezar / seguir**: voz ("empezar", "comenzar", "seguir", "dale"), brazos en cruz 2s o botón.
    - **Pausa**: voz ("pausa", "parar", "espera"), brazos en cruz 2s o botón.
    - **Siguiente ejercicio**: voz ("siguiente", "cambiar") o botón.
    - **Terminar**: voz ("terminar", "acabar", "finalizar", "salir") o botón con diálogo de confirmación.
    - **Sumar repetición**: voz ("suma", "otro", "otra", "repeticion"), detección por cámara o botón.
    - **Ayuda**: voz ("ayuda", "ayudame") o botón.
    - **Favorito (FAVORITO_RESUMEN)**: voz ("favorito", "favoritos") o botón; en entrenamiento lee en voz alta el tiempo que llevas entrenando.



## Cómo ejecutarlo
Necesita Internet la primera vez (descarga modelos).
- **Android** (móvil real; la RA necesita ARCore): abrir en Android Studio y ejecutar `androidApp`. Gradle descarga `gesture_recognizer.task`.
- **Escritorio:** `  ./gradlew :desktopApp:clean :desktopApp:run --refresh-dependencies`. Gradle descarga los modelos en `~/.di-modelos` (cuerpo, mano, cara) y `~/.vosk` (voz). En Linux, para que la app hable: `sudo apt install espeak-ng`.
  - La Zona RA de escritorio usa un marcador impreso: imprime `docs/marcador_7.png` con el cuadrado negro de **15 cm**.
  - Sin cámara: interruptores «Sin cámara» (maniquí con gestos simulados en Entrenamiento, deslizador de sonrisa en Resumen, imagen de prueba en la Zona RA).
- **Tests:** `./gradlew :shared:jvmTest`.

## Consejos para la grabación
Móvil a 2–3 m, luz frontal, cuerpo entero en el encuadre (el marcador debe ponerse verde: «¡Te veo perfecto!»). Los gestos se detectan peor a distancia: acerca la mano al pecho y mantén el gesto un segundo. Android puede emitir un pitido del sistema cada vez que el reconocedor vuelve a escuchar.

- **Android**: abrir el proyecto en Android Studio / IntelliJ IDEA y ejecutar
- **Ordenador (JVM)**: ejecutar desde terminal con:
  ```bash
