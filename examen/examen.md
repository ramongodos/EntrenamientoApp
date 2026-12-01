## EXAMEN De RAMON GODOS RODRIGO PARA DESARROLLO INTERFACES

## 1.1 - 3

Marco y componentes creados en figma:

https://www.figma.com/design/cMyocXlSIYLwG0i3iKzEpR/Examen-DI?node-id=0-1&m=dev

## 1.4
Componente Consejo (código extraído de figma dev)

Modifier
.width(346.dp)
.height(102.dp)
.background(color = Color(0xFFD9D9D9), shape = RoundedCornerShape(size = 16.dp))
.padding(start = 47.dp, top = 32.dp, end = 31.dp, bottom = 30.dp)

Row(
    horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.Start),
    verticalAlignment = Alignment.Top,) {
        // Child views.}


-- En este caso no podríamos utilizar el .width del código ya que no se estária amoldando a todo el horizontal que ocupa la pantalla.
También,  pese a que hemos utilizado un color de material básico, nos ha hardcodeado el color tambiém.
Además, la Row tampoco la podemos usar tal cual porque tenemos que poner el texto y los iconos.
Además, solo nos dice el Modifier, tendríamos que saber qué tipo de componente utilizar, que en este caso utilizaremos una Card.


### 1.8

En este caso hemos utilizado el componente Card para representar la funcion Consejo, que son las tarjetitas que nos aparecen.
Hemos utilizado dos botones también para las rutinas y hemos utilizado la tipografía base de Material.
También hemos usado PainterResource para poner las imagenes, sin embargo, el proyecto no me está detectando bien los imports de los recursos, por lo cual, he dejado comentado como sería el código para que pinte las imagenes.

## 2.1

En este caso aumentaría el caso de falsos negativos, ya que le hemos puesto que sea más exigente a la hora de detectar el movimiento.
El usuario notaría que el sistema es más inestable a la hora de detectarle el cuerpo si su figura no está claramente definida y también será más reticente a detectar su movimiento por lo que es probable que haga una sentadilla por ejemplo y el sistema no se lo haya detectado.
Para el reconocimiento de voz usamos Voks para escritorio y SpeechRecognizer en android.
Para la camara usamos el Kit Pose detector MediaPipe de google en android y MediaPipe a secas en escritorio.



## Codigo cambiado en general:
1.algo 
pantallas.kt toda la función Pantalla inicio

2.1 
En marcador encuadre.kt 28
Esqueleto.kt 67
Cuerpo.kt 14

2.2
Añadido en VOZ: en enum EstadoVoz 

2.3
Añadido en Pantallamultimodal.kt procesarAccionConOrigen Dentro del when: lineas 120-124
En orden Entrenamiento: Lineas 12, 24-25, 38
ControlEntrenamiento.kt: linea 13



2.4
Añadido ejercicio Media sentadilla en Rutinas.kt TipoEjercicio (MEDIA_SENTADILLA)
Y como paso de rutina en ambas suave e intensa

----- FIN ---