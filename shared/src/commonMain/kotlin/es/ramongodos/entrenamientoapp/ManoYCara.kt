package es.ramongodos.entrenamientoapp

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Cámara frontal del entrenamiento. Analiza CADA imagen dos veces —cuerpo y mano— para que una sola
 * cámara sirva a la vez para contar repeticiones y para obedecer gestos.
 * Android: ML Kit Pose + MediaPipe Gesture Recognizer. Escritorio: MediaPipe en ONNX con OpenCV.
 */
@Composable
expect fun CamaraEntrenamiento(modifier: Modifier, alDetectar: (Deteccion) -> Unit)

/** Cámara frontal que mira la cara (Resumen: sonrisa). Android: ML Kit Face. Escritorio: clasificadores Haar de OpenCV. */
@Composable
expect fun CamaraCara(modifier: Modifier, alDetectar: (Cara) -> Unit)
