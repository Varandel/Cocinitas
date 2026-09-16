package com.example.cocinitas.ui.presentation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.animation.core.Animatable
import kotlinx.coroutines.launch

@Composable
fun ItemPasoReordenable(
    paso: String,
    index: Int,
    listaPasos: MutableList<String>
) {


    // ################## FASE DE GEOMETRÍA Y FÍSICAS DEL SCROLL ##################
    val density = LocalDensity.current

    // 1. Sumamos el espacio que tiene tu Column principal: Arrangement.spacedBy(16.dp)
    val spacingPx = remember { with(density) { 16.dp.toPx() } }

    // 2. Aquí guardaremos la altura exacta que ocupa este elemento en pantalla
    var itemHeightPx by remember { mutableFloatStateOf(0f) }

    // La distancia real exacta entre este elemento y el siguiente
    val displacementPx = itemHeightPx + spacingPx


    // ################## FASE DE ANIMACIONES VISUALES Y ELEMENTOS REACTIVOS (RESPONSIVE) ##################
    // Cuánto se ha movido el dedo en vertical
    val offsetY = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()

    // Si está arrastrándose
    var isDragging by remember { mutableStateOf(false) }


    val elevation by animateDpAsState(targetValue = if (isDragging) 6.dp else 0.dp, label = "elevation")
    val scale by animateFloatAsState(targetValue = if (isDragging) 1.02f else 1f, label = "scale")
    val zIndex = if (isDragging) 1f else 0f

    val bgColor by animateColorAsState(
        targetValue = if (isDragging) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        else Color.Transparent,
        label = "bgColor"
    )

    // DEFINICIÓN DE TARJETA VISUAL CUANDO SE ARRASTRE UN ELEMENTO
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(zIndex)
            .graphicsLayer {
                translationY = offsetY.value
                scaleX = scale
                scaleY = scale
            }
            // 3. MEDIMOS EL TAMAÑO REAL DEL ELEMENTO AL RENDERIZARSE
            .onGloballyPositioned { coordinates ->
                itemHeightPx = coordinates.size.height.toFloat()
            },
        color = bgColor,
        shadowElevation = elevation,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .pointerInput(paso) {
                        detectDragGestures(
                            onDragStart = { isDragging = true },
                            onDrag = { change, dragAmount ->
                                change.consume()

                                coroutineScope.launch {
                                    // 1. Movemos instantáneamente en el mismo frame
                                    val nuevoOffset = offsetY.value + dragAmount.y
                                    offsetY.snapTo(nuevoOffset)

                                    if (displacementPx > 0f) {
                                        val actualIdx = listaPasos.indexOf(paso)
                                        val threshold = displacementPx * 0.6f

                                        if (actualIdx != -1) {
                                            if (offsetY.value > threshold && actualIdx < listaPasos.lastIndex) {
                                                // Intercambio en la lista
                                                val temp = listaPasos[actualIdx]
                                                listaPasos[actualIdx] = listaPasos[actualIdx + 1]
                                                listaPasos[actualIdx + 1] = temp

                                                // 2. Compensación SÍNCRONA e inmediata: cero tirones
                                                offsetY.snapTo(offsetY.value - displacementPx)

                                            } else if (offsetY.value < -threshold && actualIdx > 0) {
                                                // Intercambio hacia arriba
                                                val temp = listaPasos[actualIdx]
                                                listaPasos[actualIdx] = listaPasos[actualIdx - 1]
                                                listaPasos[actualIdx - 1] = temp

                                                // Compensación síncrona
                                                offsetY.snapTo(offsetY.value + displacementPx)
                                            }
                                        }
                                    }
                                }
                            },
                            onDragEnd = {
                                isDragging = false
                                coroutineScope.launch {
                                    // Muelle suave al soltar el dedo
                                    offsetY.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                    )
                                }
                            },
                            onDragCancel = {
                                isDragging = false
                                coroutineScope.launch {
                                    offsetY.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                    )
                                }
                            }
                        )
                    }
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Reordenar",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "${index + 1}. $paso",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge
            )

            IconButton(onClick = { listaPasos.remove(paso) }) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}