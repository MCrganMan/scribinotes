package com.scribinotes.app

import com.scribinotes.app.data.StrokeGeometry
import com.scribinotes.app.model.ShapeType
import com.scribinotes.app.model.Stroke
import com.scribinotes.app.model.StrokePoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StrokeGeometryTest {

    @Test
    fun isStrokeHit_detectsNearSegmentAndRejectsFarPoint() {
        val stroke = Stroke(
            points = listOf(StrokePoint(0f, 0f), StrokePoint(100f, 0f)),
            colorArgb = 0xFF000000,
            strokeWidth = 4f
        )
        assertTrue(StrokeGeometry.isStrokeHit(stroke, 50f, 5f, radius = 10f))
        assertFalse(StrokeGeometry.isStrokeHit(stroke, 50f, 40f, radius = 10f))
    }

    @Test
    fun isStrokeInLasso_selectsInsideAndIgnoresOutside() {
        val lasso = listOf(
            StrokePoint(0f, 0f),
            StrokePoint(100f, 0f),
            StrokePoint(100f, 100f),
            StrokePoint(0f, 100f)
        )
        val inside = Stroke(
            points = listOf(StrokePoint(20f, 20f), StrokePoint(40f, 60f)),
            colorArgb = 0xFF000000,
            strokeWidth = 4f
        )
        val outside = Stroke(
            points = listOf(StrokePoint(150f, 150f), StrokePoint(200f, 200f)),
            colorArgb = 0xFF000000,
            strokeWidth = 4f
        )
        assertTrue(StrokeGeometry.isPointInPolygon(50f, 50f, lasso))
        assertFalse(StrokeGeometry.isPointInPolygon(150f, 50f, lasso))
        assertTrue(StrokeGeometry.isStrokeInLasso(inside, lasso))
        assertFalse(StrokeGeometry.isStrokeInLasso(outside, lasso))
    }

    @Test
    fun translateStroke_shiftsAllPoints() {
        val stroke = Stroke(
            points = listOf(StrokePoint(10f, 20f, 0.5f), StrokePoint(30f, 40f, 0.9f)),
            colorArgb = 0xFF112233,
            strokeWidth = 3f
        )
        val moved = StrokeGeometry.translateStroke(stroke, 15f, -5f)
        assertEquals(25f, moved.points[0].x, 0.001f)
        assertEquals(15f, moved.points[0].y, 0.001f)
        assertEquals(0.5f, moved.points[0].pressure, 0.001f)
        assertEquals(45f, moved.points[1].x, 0.001f)
        assertEquals(35f, moved.points[1].y, 0.001f)
    }

    @Test
    fun generateShapePoints_returnsExpectedGeometry() {
        val start = StrokePoint(10f, 20f)
        val end = StrokePoint(110f, 70f)

        val line = StrokeGeometry.generateShapePoints(ShapeType.LINE, start, end)
        assertEquals(2, line.size)

        val rect = StrokeGeometry.generateShapePoints(ShapeType.RECTANGLE, start, end)
        assertEquals(5, rect.size)
        assertEquals(rect.first().x, rect.last().x, 0.001f)
        assertEquals(rect.first().y, rect.last().y, 0.001f)

        val oval = StrokeGeometry.generateShapePoints(ShapeType.OVAL, start, end)
        assertTrue(oval.size > 16)
        assertNotNull(StrokeGeometry.boundingBox(listOf(
            Stroke(points = oval, colorArgb = 0xFF000000, strokeWidth = 2f)
        )))
    }

    @Test
    fun scaleStroke_scalesPointsAroundCenter() {
        val stroke = Stroke(
            points = listOf(StrokePoint(40f, 50f), StrokePoint(60f, 50f)),
            colorArgb = 0xFF112233,
            strokeWidth = 4f
        )
        val scaled = StrokeGeometry.scaleStroke(stroke, scaleFactor = 1.5f, centerX = 50f, centerY = 50f)
        assertEquals(35f, scaled.points[0].x, 0.001f)
        assertEquals(50f, scaled.points[0].y, 0.001f)
        assertEquals(65f, scaled.points[1].x, 0.001f)
        assertEquals(50f, scaled.points[1].y, 0.001f)
        assertEquals(6f, scaled.strokeWidth, 0.001f)
    }

    @Test
    fun isScribbleGesture_detectsBackAndForthAndRejectsStraightLine() {
        val scribble = (0..12).map { i ->
            StrokePoint(x = if (i % 2 == 0) 10f else 90f, y = 10f + i * 4f)
        }
        assertTrue(StrokeGeometry.isScribbleGesture(scribble))

        val line = (0..12).map { i -> StrokePoint(x = i * 10f, y = 50f) }
        assertFalse(StrokeGeometry.isScribbleGesture(line))
    }

    @Test
    fun recognizeAndSnapShape_recognizesLineCircleAndRectangle() {
        // Slightly wobbly line
        val roughLine = listOf(
            StrokePoint(0f, 0f),
            StrokePoint(25f, 3f),
            StrokePoint(50f, -2f),
            StrokePoint(75f, 1f),
            StrokePoint(100f, -1f),
            StrokePoint(120f, 0f)
        )
        val snappedLine = StrokeGeometry.recognizeAndSnapShape(roughLine)
        assertNotNull(snappedLine)
        assertEquals(2, snappedLine!!.size)

        // Approximate circle
        val roughCircle = List(24) { i ->
            val a = (2.0 * Math.PI * i) / 24
            StrokePoint(
                x = 100f + (50f * kotlin.math.cos(a)).toFloat(),
                y = 100f + (50f * kotlin.math.sin(a)).toFloat()
            )
        } + StrokePoint(150f, 100f)
        val snappedCircle = StrokeGeometry.recognizeAndSnapShape(roughCircle)
        assertNotNull(snappedCircle)
        assertEquals(37, snappedCircle!!.size)

        // Approximate rectangle
        val roughRect = listOf(
            StrokePoint(10f, 10f),
            StrokePoint(60f, 11f),
            StrokePoint(110f, 10f),
            StrokePoint(110f, 60f),
            StrokePoint(110f, 110f),
            StrokePoint(60f, 109f),
            StrokePoint(10f, 110f),
            StrokePoint(10f, 60f),
            StrokePoint(11f, 12f)
        )
        val snappedRect = StrokeGeometry.recognizeAndSnapShape(roughRect)
        assertNotNull(snappedRect)
        assertEquals(5, snappedRect!!.size)
    }

    @Test
    fun eraseStrokePartial_splitsStrokeIntoTwoSubStrokes() {
        val stroke = Stroke(
            points = (0..10).map { i -> StrokePoint(i * 10f, 50f) },
            colorArgb = 0xFF000000,
            strokeWidth = 4f
        )
        val result = StrokeGeometry.eraseStrokePartial(stroke, x = 50f, y = 50f, radius = 14f)
        assertEquals(2, result.size)
        assertTrue(result[0].points.all { it.x < 50f })
        assertTrue(result[1].points.all { it.x > 50f })
    }

    @Test
    fun snapPointToMathTool_snapsToRulerAndCompassEdges() {
        // Horizontal ruler centered at (200, 200), length 300, angle 0
        val rulerSnap = StrokeGeometry.snapPointToMathTool(
            tool = com.scribinotes.app.model.MathToolType.RULER,
            cx = 200f,
            cy = 200f,
            angleRad = 0f,
            sizeParam = 300f,
            px = 210f,
            py = 165f,
            snapEdgeIndex = -1
        )
        assertNotNull(rulerSnap)
        assertEquals(210f, rulerSnap!!.first.x, 0.5f)
        assertEquals(172f, rulerSnap.first.y, 1.5f)

        // Compass centered at (200, 200), radius 80
        val compassSnap = StrokeGeometry.snapPointToMathTool(
            tool = com.scribinotes.app.model.MathToolType.COMPASS,
            cx = 200f,
            cy = 200f,
            angleRad = 0f,
            sizeParam = 80f,
            px = 285f,
            py = 200f,
            snapEdgeIndex = -1
        )
        assertNotNull(compassSnap)
        assertEquals(280f, compassSnap!!.first.x, 0.5f)
        assertEquals(200f, compassSnap.first.y, 0.5f)
    }
}
