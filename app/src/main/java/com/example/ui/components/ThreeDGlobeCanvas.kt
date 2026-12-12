package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.IndigoGlow
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.RoyalBlue
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private data class Vec3(val x: Float, val y: Float, val z: Float)

@Composable
fun InteractiveThreeDGlobe(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "globe_motion")
    val autoYaw by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auto_yaw"
    )
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    var dragYaw by remember { mutableFloatStateOf(0.4f) }
    var dragPitch by remember { mutableFloatStateOf(0.28f) }

    val spherePoints = remember {
        val list = mutableListOf<Vec3>()
        val latSteps = 7
        val lonSteps = 14
        for (i in 1 until latSteps) {
            val phi = PI * i / latSteps - PI / 2.0
            for (j in 0 until lonSteps) {
                val theta = 2.0 * PI * j / lonSteps
                list.add(
                    Vec3(
                        x = (cos(phi) * cos(theta)).toFloat(),
                        y = sin(phi).toFloat(),
                        z = (cos(phi) * sin(theta)).toFloat()
                    )
                )
            }
        }
        list
    }

    val particles = remember {
        List(24) { idx ->
            val a = idx * 1.37f
            Vec3(
                x = cos(a) * (1.25f + (idx % 3) * 0.16f),
                y = sin(idx * 0.91f) * 0.95f,
                z = sin(a) * (1.25f + (idx % 4) * 0.12f)
            )
        }
    }

    Box(
        modifier = modifier.pointerInput(Unit) {
            detectDragGestures { change, dragAmount ->
                change.consume()
                dragYaw += dragAmount.x * 0.008f
                dragPitch = (dragPitch + dragAmount.y * 0.006f).coerceIn(-1.1f, 1.1f)
            }
        }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val radius = (minOf(size.width, size.height) * 0.36f).coerceAtLeast(48f)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        RoyalBlue.copy(alpha = 0.28f + pulse * 0.08f),
                        ElectricBlue.copy(alpha = 0.08f),
                        NavyAbyss.copy(alpha = 0f)
                    ),
                    center = Offset(cx, cy),
                    radius = radius * 1.65f
                ),
                radius = radius * 1.65f,
                center = Offset(cx, cy)
            )

            drawCircle(
                color = ElectricBlue.copy(alpha = 0.25f),
                radius = radius,
                center = Offset(cx, cy),
                style = Stroke(width = 1.5f)
            )

            // Orbital ring
            val ringRadius = radius * 1.28f
            val yaw = autoYaw + dragYaw
            val pitch = dragPitch

            fun project(v: Vec3, scale: Float = radius): Pair<Offset, Float> {
                val cosY = cos(yaw)
                val sinY = sin(yaw)
                val x1 = v.x * cosY - v.z * sinY
                val z1 = v.x * sinY + v.z * cosY

                val cosP = cos(pitch)
                val sinP = sin(pitch)
                val y2 = v.y * cosP - z1 * sinP
                val z2 = v.y * sinP + z1 * cosP

                val perspective = 2.6f / (2.6f - z2 * 0.55f)
                return Offset(cx + x1 * scale * perspective, cy + y2 * scale * perspective) to z2
            }

            // Draw orbital satellite ring
            val ringPoints = 36
            var prevRing: Offset? = null
            for (i in 0..ringPoints) {
                val angle = (2.0 * PI * i / ringPoints).toFloat()
                val rv = Vec3(cos(angle) * 1.24f, sin(angle) * 0.28f, sin(angle) * 1.24f)
                val (pt, depth) = project(rv, radius)
                if (prevRing != null) {
                    drawLine(
                        color = IndigoGlow.copy(alpha = if (depth > 0f) 0.45f else 0.16f),
                        start = prevRing,
                        end = pt,
                        strokeWidth = 1.2f
                    )
                }
                prevRing = pt
            }

            // Project globe vertices
            val projected = spherePoints.map { project(it, radius) }

            // Connect nearby front-facing vertices for wireframe tech mesh
            for (i in projected.indices) {
                val (p1, z1) = projected[i]
                if (z1 < -0.35f) continue
                for (j in i + 1 until projected.size) {
                    val (p2, z2) = projected[j]
                    if (z2 < -0.35f) continue
                    val dx = p1.x - p2.x
                    val dy = p1.y - p2.y
                    val dist = sqrt(dx * dx + dy * dy)
                    if (dist < radius * 0.56f) {
                        val alpha = ((z1 + z2 + 1.2f) * 0.22f).coerceIn(0.05f, 0.48f)
                        drawLine(
                            color = ElectricBlue.copy(alpha = alpha),
                            start = p1,
                            end = p2,
                            strokeWidth = 1.1f
                        )
                    }
                }
            }

            // Draw vertices
            projected.forEach { (pt, z) ->
                val depthAlpha = ((z + 1f) / 2f).coerceIn(0.18f, 1f)
                val nodeColor = if (z > 0.35f) NeonCyan else RoyalBlue
                drawCircle(
                    color = nodeColor.copy(alpha = depthAlpha),
                    radius = if (z > 0.35f) 3.4f else 2.1f,
                    center = pt
                )
            }

            // Floating ambient particles
            particles.forEachIndexed { index, vec ->
                val drift = Vec3(
                    x = vec.x,
                    y = vec.y + sin(autoYaw * 2f + index) * 0.08f,
                    z = vec.z
                )
                val (pt, z) = project(drift, radius)
                val alpha = ((z + 1.2f) * 0.25f).coerceIn(0.12f, 0.75f)
                drawCircle(
                    color = if (index % 2 == 0) NeonCyan.copy(alpha = alpha) else Color.White.copy(alpha = alpha * 0.7f),
                    radius = if (index % 3 == 0) 2.8f else 1.8f,
                    center = pt
                )
            }

            // Outer tech reticle arc
            drawCircle(
                color = NeonCyan.copy(alpha = 0.14f + pulse * 0.1f),
                radius = ringRadius,
                center = Offset(cx, cy),
                style = Stroke(width = 1f)
            )
        }
    }
}
