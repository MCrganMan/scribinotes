package com.scribinotes.app.data

import com.scribinotes.app.model.MathToolType
import com.scribinotes.app.model.ShapeType
import com.scribinotes.app.model.Stroke
import com.scribinotes.app.model.StrokePoint
import com.scribinotes.app.model.TapeStrip
import java.util.UUID
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

object StrokeGeometry {

    fun distancePointToSegment(
        px: Float,
        py: Float,
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float
    ): Float {
        val dx = x2 - x1
        val dy = y2 - y1
        val lenSq = dx * dx + dy * dy
        if (lenSq == 0f) return hypot(px - x1, py - y1)
        val t = ((px - x1) * dx + (py - y1) * dy) / lenSq
        val clamped = t.coerceIn(0f, 1f)
        val projX = x1 + clamped * dx
        val projY = y1 + clamped * dy
        return hypot(px - projX, py - projY)
    }

    fun isStrokeHit(stroke: Stroke, x: Float, y: Float, radius: Float): Boolean {
        val pts = stroke.points
        if (pts.isEmpty()) return false
        val threshold = radius + stroke.strokeWidth * 0.5f
        if (pts.size == 1) {
            return hypot(x - pts[0].x, y - pts[0].y) <= threshold
        }
        for (i in 0 until pts.size - 1) {
            val d = distancePointToSegment(x, y, pts[i].x, pts[i].y, pts[i + 1].x, pts[i + 1].y)
            if (d <= threshold) return true
        }
        return false
    }

    fun isTapeHit(tape: TapeStrip, x: Float, y: Float, extraRadius: Float = 8f): Boolean {
        val threshold = tape.thickness * 0.5f + extraRadius
        return distancePointToSegment(x, y, tape.startX, tape.startY, tape.endX, tape.endY) <= threshold
    }

    fun isPointInPolygon(x: Float, y: Float, polygon: List<StrokePoint>): Boolean {
        if (polygon.size < 3) return false
        var inside = false
        var j = polygon.size - 1
        for (i in polygon.indices) {
            val xi = polygon[i].x
            val yi = polygon[i].y
            val xj = polygon[j].x
            val yj = polygon[j].y
            val intersects = ((yi > y) != (yj > y)) &&
                (x < (xj - xi) * (y - yi) / ((yj - yi).takeIf { it != 0f } ?: 1e-6f) + xi)
            if (intersects) inside = !inside
            j = i
        }
        return inside
    }

    fun isStrokeInLasso(stroke: Stroke, polygon: List<StrokePoint>): Boolean {
        if (stroke.points.isEmpty() || polygon.size < 3) return false
        return stroke.points.any { isPointInPolygon(it.x, it.y, polygon) }
    }

    fun translateStroke(stroke: Stroke, dx: Float, dy: Float): Stroke {
        return stroke.copy(
            points = stroke.points.map { it.copy(x = it.x + dx, y = it.y + dy) }
        )
    }

    fun scaleStroke(stroke: Stroke, scaleFactor: Float, centerX: Float, centerY: Float): Stroke {
        return stroke.copy(
            points = stroke.points.map { pt ->
                pt.copy(
                    x = centerX + (pt.x - centerX) * scaleFactor,
                    y = centerY + (pt.y - centerY) * scaleFactor
                )
            },
            strokeWidth = (stroke.strokeWidth * scaleFactor).coerceIn(1f, 60f)
        )
    }

    fun boundingBox(strokes: List<Stroke>): FloatArray? {
        var minX = Float.POSITIVE_INFINITY
        var minY = Float.POSITIVE_INFINITY
        var maxX = Float.NEGATIVE_INFINITY
        var maxY = Float.NEGATIVE_INFINITY
        var found = false
        for (stroke in strokes) {
            val pad = stroke.strokeWidth * 0.5f
            for (pt in stroke.points) {
                found = true
                minX = min(minX, pt.x - pad)
                minY = min(minY, pt.y - pad)
                maxX = max(maxX, pt.x + pad)
                maxY = max(maxY, pt.y + pad)
            }
        }
        return if (found) floatArrayOf(minX, minY, maxX, maxY) else null
    }

    fun pointsBounds(points: List<StrokePoint>): FloatArray? {
        if (points.isEmpty()) return null
        var minX = Float.POSITIVE_INFINITY
        var minY = Float.POSITIVE_INFINITY
        var maxX = Float.NEGATIVE_INFINITY
        var maxY = Float.NEGATIVE_INFINITY
        for (pt in points) {
            minX = min(minX, pt.x)
            minY = min(minY, pt.y)
            maxX = max(maxX, pt.x)
            maxY = max(maxY, pt.y)
        }
        return floatArrayOf(minX, minY, maxX, maxY)
    }

    fun isScribbleGesture(points: List<StrokePoint>): Boolean {
        if (points.size < 10) return false
        var totalLength = 0f
        var prevUx = 0f
        var prevUy = 0f
        var hasPrevDir = false
        var reversals = 0

        for (i in 1 until points.size) {
            val dx = points[i].x - points[i - 1].x
            val dy = points[i].y - points[i - 1].y
            val segLen = hypot(dx, dy)
            totalLength += segLen
            if (segLen >= 8f) {
                val ux = dx / segLen
                val uy = dy / segLen
                if (hasPrevDir) {
                    val dot = prevUx * ux + prevUy * uy
                    if (dot < -0.35f) {
                        reversals++
                    }
                }
                prevUx = ux
                prevUy = uy
                hasPrevDir = true
            }
        }

        if (totalLength < 120f) return false
        val bounds = pointsBounds(points) ?: return false
        val bboxDiag = hypot(bounds[2] - bounds[0], bounds[3] - bounds[1]).coerceAtLeast(1f)
        return reversals >= 4 && (totalLength / bboxDiag) >= 2.6f
    }

    fun strokesIntersectingBounds(
        strokes: List<Stroke>,
        bounds: FloatArray,
        padding: Float = 8f
    ): Set<String> {
        val minX = bounds[0] - padding
        val minY = bounds[1] - padding
        val maxX = bounds[2] + padding
        val maxY = bounds[3] + padding
        return strokes.filter { stroke ->
            stroke.points.any { pt -> pt.x in minX..maxX && pt.y in minY..maxY }
        }.map { it.id }.toSet()
    }

    fun recognizeAndSnapShape(points: List<StrokePoint>): List<StrokePoint>? {
        if (points.size < 6) return null
        var pathLength = 0f
        for (i in 1 until points.size) {
            pathLength += hypot(points[i].x - points[i - 1].x, points[i].y - points[i - 1].y)
        }
        if (pathLength < 40f) return null

        val first = points.first()
        val last = points.last()
        val straightDist = hypot(last.x - first.x, last.y - first.y)

        // 1. Check straight line
        if (straightDist >= 30f) {
            val maxDev = points.maxOf { pt ->
                distancePointToSegment(pt.x, pt.y, first.x, first.y, last.x, last.y)
            }
            if (maxDev <= max(14f, straightDist * 0.12f)) {
                return listOf(first.copy(pressure = 1f), last.copy(pressure = 1f))
            }
        }

        val bounds = pointsBounds(points) ?: return null
        val bboxW = bounds[2] - bounds[0]
        val bboxH = bounds[3] - bounds[1]
        val bboxDiag = hypot(bboxW, bboxH)

        // 2. Check closed shapes
        val closeDist = hypot(last.x - first.x, last.y - first.y)
        if (closeDist <= max(45f, bboxDiag * 0.32f) && bboxW >= 25f && bboxH >= 25f) {
            val cx = (bounds[0] + bounds[2]) * 0.5f
            val cy = (bounds[1] + bounds[3]) * 0.5f
            val rx = (bboxW * 0.5f).coerceAtLeast(1f)
            val ry = (bboxH * 0.5f).coerceAtLeast(1f)

            // Fit against ellipse equation: ((x-cx)/rx)^2 + ((y-cy)/ry)^2 == 1
            val meanErr = points.map { pt ->
                val nx = (pt.x - cx) / rx
                val ny = (pt.y - cy) / ry
                abs(hypot(nx, ny) - 1f)
            }.average().toFloat()

            if (meanErr < 0.18f) {
                return if (abs(rx - ry) / max(rx, ry) < 0.18f) {
                    generateCirclePoints(cx, cy, (rx + ry) * 0.5f)
                } else {
                    generateShapePoints(
                        ShapeType.OVAL,
                        StrokePoint(bounds[0], bounds[1]),
                        StrokePoint(bounds[2], bounds[3])
                    )
                }
            }

            // Simplify closed polygon to distinguish triangle vs rectangle
            val simplified = rdpSimplify(points, epsilon = bboxDiag * 0.08f)
            val vertices = if (simplified.size >= 2 &&
                hypot(simplified.last().x - simplified.first().x, simplified.last().y - simplified.first().y) < bboxDiag * 0.15f
            ) {
                simplified.dropLast(1)
            } else {
                simplified
            }

            return if (vertices.size == 3) {
                listOf(vertices[0], vertices[1], vertices[2], vertices[0]).map { it.copy(pressure = 1f) }
            } else {
                generateShapePoints(
                    ShapeType.RECTANGLE,
                    StrokePoint(bounds[0], bounds[1]),
                    StrokePoint(bounds[2], bounds[3])
                )
            }
        }

        return null
    }

    private fun rdpSimplify(points: List<StrokePoint>, epsilon: Float): List<StrokePoint> {
        if (points.size <= 2) return points
        var maxDist = 0f
        var index = 0
        val start = points.first()
        val end = points.last()
        for (i in 1 until points.size - 1) {
            val d = distancePointToSegment(points[i].x, points[i].y, start.x, start.y, end.x, end.y)
            if (d > maxDist) {
                maxDist = d
                index = i
            }
        }
        return if (maxDist > epsilon) {
            val left = rdpSimplify(points.subList(0, index + 1), epsilon)
            val right = rdpSimplify(points.subList(index, points.size), epsilon)
            left.dropLast(1) + right
        } else {
            listOf(start, end)
        }
    }

    fun generateShapePoints(
        shapeType: ShapeType,
        start: StrokePoint,
        end: StrokePoint
    ): List<StrokePoint> {
        return when (shapeType) {
            ShapeType.AUTO, ShapeType.LINE -> listOf(
                start.copy(pressure = 1f),
                end.copy(pressure = 1f)
            )
            ShapeType.RECTANGLE -> listOf(
                StrokePoint(start.x, start.y),
                StrokePoint(end.x, start.y),
                StrokePoint(end.x, end.y),
                StrokePoint(start.x, end.y),
                StrokePoint(start.x, start.y)
            )
            ShapeType.OVAL -> {
                val cx = (start.x + end.x) * 0.5f
                val cy = (start.y + end.y) * 0.5f
                val rx = abs(end.x - start.x) * 0.5f
                val ry = abs(end.y - start.y) * 0.5f
                val segments = 36
                List(segments + 1) { i ->
                    val angle = (2.0 * Math.PI * i) / segments
                    StrokePoint(
                        x = cx + (rx * cos(angle)).toFloat(),
                        y = cy + (ry * sin(angle)).toFloat()
                    )
                }
            }
        }
    }

    fun generateRulerLine(cx: Float, cy: Float, length: Float, angleRad: Float): List<StrokePoint> {
        val half = length * 0.5f
        val dx = cos(angleRad) * half
        val dy = sin(angleRad) * half
        return listOf(
            StrokePoint(cx - dx, cy - dy, 1f),
            StrokePoint(cx + dx, cy + dy, 1f)
        )
    }

    fun generateCirclePoints(cx: Float, cy: Float, radius: Float): List<StrokePoint> {
        val segments = 36
        return List(segments + 1) { i ->
            val angle = (2.0 * Math.PI * i) / segments
            StrokePoint(
                x = cx + (radius * cos(angle)).toFloat(),
                y = cy + (radius * sin(angle)).toFloat(),
                pressure = 1f
            )
        }
    }

    fun generateSemiCirclePoints(cx: Float, cy: Float, radius: Float, angleRad: Float): List<StrokePoint> {
        val cosA = cos(angleRad)
        val sinA = sin(angleRad)
        val segments = 24
        val pts = mutableListOf<StrokePoint>()
        for (i in 0..segments) {
            val theta = Math.PI + (Math.PI * i) / segments
            val lx = (radius * cos(theta)).toFloat()
            val ly = (radius * sin(theta)).toFloat()
            pts.add(
                StrokePoint(
                    x = cx + lx * cosA - ly * sinA,
                    y = cy + lx * sinA + ly * cosA,
                    pressure = 1f
                )
            )
        }
        // Close flat base back to start
        pts.add(pts.first().copy(pressure = 1f))
        return pts
    }

    fun generateRightTrianglePoints(
        cx: Float,
        cy: Float,
        width: Float,
        height: Float,
        angleRad: Float
    ): List<StrokePoint> {
        val cosA = cos(angleRad)
        val sinA = sin(angleRad)
        val hw = width * 0.5f
        val hh = height * 0.5f
        val local = listOf(
            Offset2D(-hw, hh),
            Offset2D(hw, hh),
            Offset2D(-hw, -hh),
            Offset2D(-hw, hh)
        )
        return local.map { p ->
            StrokePoint(
                x = cx + p.x * cosA - p.y * sinA,
                y = cy + p.x * sinA + p.y * cosA,
                pressure = 1f
            )
        }
    }

    fun eraseStrokePartial(stroke: Stroke, x: Float, y: Float, radius: Float): List<Stroke> {
        val pts = stroke.points
        if (pts.isEmpty()) return emptyList()
        val threshold = radius + stroke.strokeWidth * 0.5f
        val remainingRuns = mutableListOf<MutableList<StrokePoint>>()
        var current = mutableListOf<StrokePoint>()
        var hitAny = false

        for (pt in pts) {
            val d = hypot(pt.x - x, pt.y - y)
            if (d <= threshold) {
                hitAny = true
                if (current.size >= 2) {
                    remainingRuns.add(current)
                }
                current = mutableListOf()
            } else {
                current.add(pt)
            }
        }
        if (current.size >= 2) {
            remainingRuns.add(current)
        }

        if (!hitAny) {
            // Check if eraser cuts across a segment between two kept points
            if (isStrokeHit(stroke, x, y, radius)) {
                if (pts.size <= 2) return emptyList()
                val splitRuns = mutableListOf<MutableList<StrokePoint>>()
                var run = mutableListOf<StrokePoint>()
                for (i in 0 until pts.size) {
                    run.add(pts[i])
                    if (i < pts.size - 1) {
                        val d = distancePointToSegment(x, y, pts[i].x, pts[i].y, pts[i + 1].x, pts[i + 1].y)
                        if (d <= threshold) {
                            if (run.size >= 2) splitRuns.add(run)
                            run = mutableListOf()
                        }
                    }
                }
                if (run.size >= 2) splitRuns.add(run)
                return splitRuns.map {
                    stroke.copy(id = UUID.randomUUID().toString(), points = it)
                }
            }
            return listOf(stroke)
        }

        return remainingRuns.mapIndexed { idx, run ->
            stroke.copy(
                id = if (idx == 0 && remainingRuns.size == 1) stroke.id else UUID.randomUUID().toString(),
                points = run
            )
        }
    }

    /**
     * Snaps a page-space point to the nearest drawable edge of the active math tool.
     * Returns (snappedPoint, lockedEdgeIndex) or null if outside snap tolerance (when unlocked).
     */
    fun snapPointToMathTool(
        tool: MathToolType,
        cx: Float,
        cy: Float,
        angleRad: Float,
        sizeParam: Float,
        px: Float,
        py: Float,
        snapEdgeIndex: Int,
        snapThreshold: Float = 42f
    ): Pair<StrokePoint, Int>? {
        val cosA = cos(angleRad)
        val sinA = sin(angleRad)
        val relX = px - cx
        val relY = py - cy
        // Transform into tool-local coordinates
        val lx = relX * cosA + relY * sinA
        val ly = -relX * sinA + relY * cosA

        fun toPage(tx: Float, ty: Float): StrokePoint {
            return StrokePoint(
                x = cx + tx * cosA - ty * sinA,
                y = cy + tx * sinA + ty * cosA,
                pressure = 1f
            )
        }

        return when (tool) {
            MathToolType.RULER -> {
                val halfLen = sizeParam * 0.5f
                val halfH = 28f
                val clampedX = lx.coerceIn(-halfLen, halfLen)
                when (snapEdgeIndex) {
                    0 -> toPage(clampedX, -halfH) to 0
                    1 -> toPage(clampedX, halfH) to 1
                    else -> {
                        val dTop = if (abs(lx) <= halfLen + snapThreshold) abs(ly - (-halfH)) else Float.MAX_VALUE
                        val dBot = if (abs(lx) <= halfLen + snapThreshold) abs(ly - halfH) else Float.MAX_VALUE
                        when {
                            dTop <= dBot && dTop <= snapThreshold -> toPage(clampedX, -halfH) to 0
                            dBot <= snapThreshold -> toPage(clampedX, halfH) to 1
                            else -> null
                        }
                    }
                }
            }
            MathToolType.COMPASS -> {
                val radius = sizeParam
                val dist = hypot(lx, ly)
                if (snapEdgeIndex == 0 || abs(dist - radius) <= snapThreshold) {
                    val theta = atan2(ly, lx)
                    toPage(radius * cos(theta), radius * sin(theta)) to 0
                } else {
                    null
                }
            }
            MathToolType.PROTRACTOR -> {
                val radius = sizeParam
                val dist = hypot(lx, ly)
                // Edge 0: curved top semicircle rim (ly <= 0)
                // Edge 1: flat bottom base (ly == 0, |lx| <= radius)
                val arcPoint: () -> StrokePoint = {
                    var theta = atan2(ly, lx)
                    if (theta > 0f) {
                        theta = if (lx >= 0f) 0f else (-Math.PI).toFloat()
                    }
                    toPage(radius * cos(theta), radius * sin(theta))
                }
                when (snapEdgeIndex) {
                    0 -> arcPoint() to 0
                    1 -> toPage(lx.coerceIn(-radius, radius), 0f) to 1
                    else -> {
                        val dArc = if (ly <= snapThreshold * 0.6f) abs(dist - radius) else Float.MAX_VALUE
                        val dBase = if (abs(lx) <= radius + snapThreshold) abs(ly) else Float.MAX_VALUE
                        when {
                            dArc <= dBase && dArc <= snapThreshold -> arcPoint() to 0
                            dBase <= snapThreshold -> toPage(lx.coerceIn(-radius, radius), 0f) to 1
                            else -> null
                        }
                    }
                }
            }
            MathToolType.TRIANGLE -> {
                val hw = sizeParam * 0.5f
                val hh = (sizeParam * 0.8f) * 0.5f
                val v0 = Pair(-hw, hh)
                val v1 = Pair(hw, hh)
                val v2 = Pair(-hw, -hh)
                val edges = listOf(v0 to v1, v1 to v2, v2 to v0)

                fun projectToEdge(idx: Int): Pair<StrokePoint, Float> {
                    val (a, b) = edges[idx]
                    val dx = b.first - a.first
                    val dy = b.second - a.second
                    val lenSq = (dx * dx + dy * dy).coerceAtLeast(1e-6f)
                    val t = (((lx - a.first) * dx + (ly - a.second) * dy) / lenSq).coerceIn(0f, 1f)
                    val pxLocal = a.first + t * dx
                    val pyLocal = a.second + t * dy
                    val d = hypot(lx - pxLocal, ly - pyLocal)
                    return toPage(pxLocal, pyLocal) to d
                }

                if (snapEdgeIndex in 0..2) {
                    projectToEdge(snapEdgeIndex).first to snapEdgeIndex
                } else {
                    var bestIdx = -1
                    var bestDist = snapThreshold
                    var bestPt: StrokePoint? = null
                    for (i in edges.indices) {
                        val (pt, d) = projectToEdge(i)
                        if (d <= bestDist) {
                            bestDist = d
                            bestIdx = i
                            bestPt = pt
                        }
                    }
                    if (bestPt != null && bestIdx >= 0) bestPt to bestIdx else null
                }
            }
        }
    }

    private data class Offset2D(val x: Float, val y: Float)
}
