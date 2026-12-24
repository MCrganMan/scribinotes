package com.scribinotes.app.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke as ComposeStroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.scribinotes.app.model.MathToolType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

data class MathToolTransform(
    val centerX: Float = PAGE_WIDTH * 0.5f,
    val centerY: Float = PAGE_HEIGHT * 0.35f,
    val angleDeg: Float = 0f,
    val sizeParam: Float = 340f
)

fun defaultMathToolTransform(tool: MathToolType): MathToolTransform {
    return MathToolTransform(
        centerX = PAGE_WIDTH * 0.5f,
        centerY = PAGE_HEIGHT * 0.35f,
        angleDeg = 0f,
        sizeParam = when (tool) {
            MathToolType.RULER -> 340f
            MathToolType.PROTRACTOR -> 130f
            MathToolType.COMPASS -> 110f
            MathToolType.TRIANGLE -> 210f
        }
    )
}

@Composable
fun MathToolOverlay(
    mathTool: MathToolType,
    transform: MathToolTransform,
    onTransformChange: (MathToolTransform) -> Unit,
    scale: Float,
    panOffset: Offset,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentScale by rememberUpdatedState(scale)
    val currentPan by rememberUpdatedState(panOffset)
    val currentTransform by rememberUpdatedState(transform)
    val currentOnChange by rememberUpdatedState(onTransformChange)

    val screenCenterX = transform.centerX * scale + panOffset.x
    val screenCenterY = transform.centerY * scale + panOffset.y
    val angleRad = (transform.angleDeg * PI / 180.0).toFloat()

    Box(modifier = modifier.fillMaxSize()) {
        // Translucent instrument canvas — interior drags move the tool, edges let pens draw directly
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(mathTool) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val t = currentTransform
                        val pageTouchX = (down.position.x - currentPan.x) / currentScale
                        val pageTouchY = (down.position.y - currentPan.y) / currentScale
                        val aRad = (t.angleDeg * PI / 180.0).toFloat()
                        val relX = pageTouchX - t.centerX
                        val relY = pageTouchY - t.centerY
                        val lx = relX * cos(aRad) + relY * sin(aRad)
                        val ly = -relX * sin(aRad) + relY * cos(aRad)

                        // Only intercept drag when clearly inside the body (leave outer rim free for pen snapping)
                        val isInteriorHit = when (mathTool) {
                            MathToolType.RULER -> abs(lx) <= t.sizeParam * 0.5f - 10f && abs(ly) <= 22f
                            MathToolType.COMPASS -> hypot(lx, ly) <= (t.sizeParam - 24f).coerceAtLeast(24f)
                            MathToolType.PROTRACTOR -> ly <= -8f && hypot(lx, ly) <= (t.sizeParam - 18f).coerceAtLeast(24f)
                            MathToolType.TRIANGLE -> {
                                val hw = t.sizeParam * 0.5f
                                val hh = t.sizeParam * 0.4f
                                lx > -hw + 10f && ly < hh - 10f && (lx / hw + (-ly) / hh) < 0.72f
                            }
                        }

                        if (!isInteriorHit) {
                            return@awaitEachGesture
                        }
                        down.consume()

                        var lastPos = down.position
                        while (true) {
                            val event = awaitPointerEvent()
                            val pressed = event.changes.firstOrNull { it.id == down.id }
                            if (pressed == null || !pressed.pressed) break
                            val delta = pressed.position - lastPos
                            lastPos = pressed.position
                            val latest = currentTransform
                            currentOnChange(
                                latest.copy(
                                    centerX = (latest.centerX + delta.x / currentScale).coerceIn(40f, PAGE_WIDTH - 40f),
                                    centerY = (latest.centerY + delta.y / currentScale).coerceIn(40f, PAGE_HEIGHT - 40f)
                                )
                            )
                            pressed.consume()
                        }
                    }
                }
        ) {
            val accent = Color(0xFF2B5B84)
            val fill = Color(0xFF90CDF4).copy(alpha = 0.24f)
            val sc = Offset(screenCenterX, screenCenterY)

            when (mathTool) {
                MathToolType.RULER -> {
                    val lengthPx = transform.sizeParam * scale
                    val heightPx = 56f * scale
                    rotate(degrees = transform.angleDeg, pivot = sc) {
                        val left = sc.x - lengthPx * 0.5f
                        val top = sc.y - heightPx * 0.5f
                        drawRect(
                            color = fill,
                            topLeft = Offset(left, top),
                            size = Size(lengthPx, heightPx)
                        )
                        drawRect(
                            color = accent.copy(alpha = 0.9f),
                            topLeft = Offset(left, top),
                            size = Size(lengthPx, heightPx),
                            style = ComposeStroke(width = 2.4f)
                        )
                        val step = 12f * scale
                        var x = left + step
                        var idx = 1
                        while (x < left + lengthPx - 4f) {
                            val tickH = if (idx % 5 == 0) 18f * scale else 10f * scale
                            drawLine(
                                color = accent,
                                start = Offset(x, top),
                                end = Offset(x, top + tickH),
                                strokeWidth = if (idx % 5 == 0) 2f else 1.2f
                            )
                            x += step
                            idx++
                        }
                    }
                }

                MathToolType.PROTRACTOR -> {
                    val rPx = transform.sizeParam * scale
                    rotate(degrees = transform.angleDeg, pivot = sc) {
                        val arcPath = Path().apply {
                            arcTo(
                                rect = Rect(
                                    left = sc.x - rPx,
                                    top = sc.y - rPx,
                                    right = sc.x + rPx,
                                    bottom = sc.y + rPx
                                ),
                                startAngleDegrees = 180f,
                                sweepAngleDegrees = 180f,
                                forceMoveTo = true
                            )
                            close()
                        }
                        drawPath(path = arcPath, color = fill)
                        drawPath(
                            path = arcPath,
                            color = accent.copy(alpha = 0.9f),
                            style = ComposeStroke(width = 2.4f)
                        )
                        for (deg in 0..180 step 10) {
                            val rad = ((180 + deg) * PI / 180.0).toFloat()
                            val inner = if (deg % 30 == 0) rPx - 18f * scale else rPx - 10f * scale
                            drawLine(
                                color = accent,
                                start = Offset(sc.x + inner * cos(rad), sc.y + inner * sin(rad)),
                                end = Offset(sc.x + rPx * cos(rad), sc.y + rPx * sin(rad)),
                                strokeWidth = if (deg % 30 == 0) 2f else 1.2f
                            )
                        }
                        drawCircle(accent, radius = 4f, center = sc)
                    }
                }

                MathToolType.COMPASS -> {
                    val rPx = transform.sizeParam * scale
                    drawCircle(
                        color = accent.copy(alpha = 0.8f),
                        radius = rPx,
                        center = sc,
                        style = ComposeStroke(
                            width = 2.4f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                        )
                    )
                    drawLine(accent, Offset(sc.x - 10f, sc.y), Offset(sc.x + 10f, sc.y), 2f)
                    drawLine(accent, Offset(sc.x, sc.y - 10f), Offset(sc.x, sc.y + 10f), 2f)
                    val endArm = Offset(sc.x + rPx * cos(angleRad), sc.y + rPx * sin(angleRad))
                    drawLine(accent, sc, endArm, strokeWidth = 2.5f, cap = StrokeCap.Round)
                    drawCircle(accent, radius = 7f, center = endArm)
                }

                MathToolType.TRIANGLE -> {
                    val wPx = transform.sizeParam * scale
                    val hPx = transform.sizeParam * 0.8f * scale
                    rotate(degrees = transform.angleDeg, pivot = sc) {
                        val triPath = Path().apply {
                            moveTo(sc.x - wPx * 0.5f, sc.y + hPx * 0.5f)
                            lineTo(sc.x + wPx * 0.5f, sc.y + hPx * 0.5f)
                            lineTo(sc.x - wPx * 0.5f, sc.y - hPx * 0.5f)
                            close()
                        }
                        drawPath(path = triPath, color = fill)
                        drawPath(
                            path = triPath,
                            color = accent.copy(alpha = 0.9f),
                            style = ComposeStroke(width = 2.4f, join = StrokeJoin.Miter)
                        )
                        val sq = 16f * scale
                        val bx = sc.x - wPx * 0.5f
                        val by = sc.y + hPx * 0.5f
                        drawLine(accent, Offset(bx + sq, by), Offset(bx + sq, by - sq), 1.5f)
                        drawLine(accent, Offset(bx, by - sq), Offset(bx + sq, by - sq), 1.5f)
                    }
                }
            }
        }

        // Non-overlapping control pill docked cleanly at top-center
        Surface(
            shape = RoundedCornerShape(50),
            shadowElevation = 6.dp,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (mathTool == MathToolType.COMPASS) {
                        "${mathTool.label} • r=${transform.sizeParam.roundToInt()}"
                    } else {
                        "${mathTool.label} • ${((transform.angleDeg % 360f + 360f) % 360f).roundToInt()}°"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )

                if (mathTool == MathToolType.COMPASS) {
                    TextButton(
                        onClick = {
                            onTransformChange(
                                transform.copy(sizeParam = (transform.sizeParam - 15f).coerceIn(40f, 320f))
                            )
                        },
                        modifier = Modifier.size(32.dp)
                    ) { Text("−") }
                    TextButton(
                        onClick = {
                            onTransformChange(
                                transform.copy(sizeParam = (transform.sizeParam + 15f).coerceIn(40f, 320f))
                            )
                        },
                        modifier = Modifier.size(32.dp)
                    ) { Text("+") }
                } else {
                    IconButton(
                        onClick = {
                            onTransformChange(
                                transform.copy(angleDeg = (transform.angleDeg + 15f) % 360f)
                            )
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Rotate 15°",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    TextButton(
                        onClick = {
                            onTransformChange(
                                transform.copy(sizeParam = (transform.sizeParam - 25f).coerceIn(100f, 520f))
                            )
                        },
                        modifier = Modifier.size(30.dp)
                    ) { Text("−") }
                    TextButton(
                        onClick = {
                            onTransformChange(
                                transform.copy(sizeParam = (transform.sizeParam + 25f).coerceIn(100f, 520f))
                            )
                        },
                        modifier = Modifier.size(30.dp)
                    ) { Text("+") }
                }

                IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Close math tool",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
