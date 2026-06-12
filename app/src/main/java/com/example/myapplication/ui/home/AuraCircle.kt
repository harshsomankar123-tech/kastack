package com.example.myapplication.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Composable
fun AuraCircle(
    isListening: Boolean,
    amplitude: Float,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "AuraBreathing")
    
    // Slow breathing animation (idle state)
    val breatheProgression by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BreatheRadius"
    )

    val breatheAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BreatheAlpha"
    )

    // Smooth color transition between idle and listening states
    val coreColor by animateColorAsState(
        targetValue = if (isListening) Color(0xFFEC4899) else Color(0xFF8B5CF6),
        animationSpec = tween(500),
        label = "CoreColor"
    )
    val glowColor by animateColorAsState(
        targetValue = if (isListening) Color(0xFFF43F5E) else Color(0xFFC084FC),
        animationSpec = tween(500),
        label = "GlowColor"
    )

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val centerX = width / 2f
        val centerY = height / 2f
        val maxRadius = minOf(width, height) / 3.2f

        // Dynamic parameters based on state
        val scaleFactor = if (isListening) {
            // Amplified response during voice recording
            1.0f + (amplitude * 0.8f)
        } else {
            breatheProgression
        }

        val alphaFactor = if (isListening) {
            0.5f + (amplitude * 0.5f)
        } else {
            breatheAlpha
        }

        // Draw Layer 3: Ultra outer soft glow
        val outerGlowRadius = maxRadius * 2.2f * scaleFactor
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor.copy(alpha = alphaFactor * 0.15f), Color.Transparent),
                center = Offset(centerX, centerY),
                radius = outerGlowRadius
            ),
            radius = outerGlowRadius,
            center = Offset(centerX, centerY)
        )

        // Draw Layer 2: Main outer glow ring
        val glowRadius = maxRadius * 1.5f * scaleFactor
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor.copy(alpha = alphaFactor * 0.4f), Color.Transparent),
                center = Offset(centerX, centerY),
                radius = glowRadius
            ),
            radius = glowRadius,
            center = Offset(centerX, centerY)
        )

        // Draw Layer 1: Medium ambient ring
        val midRadius = maxRadius * 1.2f * scaleFactor
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(coreColor.copy(alpha = alphaFactor * 0.6f), Color.Transparent),
                center = Offset(centerX, centerY),
                radius = midRadius
            ),
            radius = midRadius,
            center = Offset(centerX, centerY)
        )

        // Draw Layer 0: Core solid glowing circle
        val coreRadius = maxRadius * 0.9f * (if (isListening) 1.0f + (amplitude * 0.2f) else 1.0f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(coreColor, coreColor.copy(alpha = 0.6f), Color.Transparent),
                center = Offset(centerX, centerY),
                radius = coreRadius
            ),
            radius = coreRadius,
            center = Offset(centerX, centerY)
        )
    }
}
